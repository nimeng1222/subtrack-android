package com.subtrack.ui

import android.content.Context
import com.subtrack.AppContainer
import com.subtrack.data.backup.BackupCodec
import com.subtrack.data.backup.BackupFormatException
import com.subtrack.domain.model.AppSettings
import com.subtrack.domain.model.Subscription
import com.subtrack.ui.state.UiMessage
import java.time.LocalDate

/**
 * 备份的导出/导入编排。
 *
 * 单独抽出来是因为这块逻辑（SAF、文件读写、导入摘要、错误兜底）跟界面无关，
 * 留在 MainActivity 里会把导航逻辑冲淡，也没法单独测。
 *
 * 导入的失败边界（v1.3.2 审查结论）：
 * 1. **解析阶段**（纯函数）任何一条失败 → 一个字节都不写；
 * 2. **数据库阶段**（订阅 + 流水）在单个 Room 事务里执行，中途失败整体回滚；
 * 3. **设置阶段**（DataStore）在事务提交之后单独执行，失败不回滚库，
 *    但摘要必须如实报告"数据已导入、设置未能写入"；
 * 4. **调度阶段**（重排提醒）失败只影响提醒，不影响已落库的数据，摘要照常返回。
 *    绝不允许报"新增 0"却已经改了库。
 */
class BackupController(
    private val container: AppContainer,
) {
    /** AC-53：文件名默认含日期。 */
    fun jsonFileName(today: LocalDate): String = BackupCodec.defaultFileName(today)

    fun csvFileName(today: LocalDate): String = com.subtrack.data.backup.CsvImporter.defaultFileName(today)

    /** 导出全量备份：未删除订阅 + 它们的流水 + 设置。
     *
     * 流水按"未删除订阅"过滤，与统计口径一致（删除订阅的历史流水不再计入统计，
     * 也不应随备份流窜到新设备上变成孤立流水）。 */
    suspend fun exportJson(context: Context, uri: android.net.Uri, subs: List<Subscription>, settings: AppSettings) {
        val exportedIds = subs.map { it.id }.toSet()
        val payments = container.repository.allPayments()
            .filter { it.subscriptionId in exportedIds }
            .map {
                com.subtrack.data.backup.PaymentRecord(
                    id = it.id, subscriptionId = it.subscriptionId, paidAt = it.paidAt,
                    amountMinor = it.amountMinor, currency = it.currency, note = it.note,
                )
            }
        val text = BackupCodec.exportJson(subs, payments, settings, container.clock.nowMillis())
        val out = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("无法写入导出文件")
        out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    /** AC-59：CSV 首字符是 UTF-8 BOM。 */
    suspend fun exportCsv(context: Context, uri: android.net.Uri, subs: List<Subscription>) {
        val text = BackupCodec.exportCsv(subs)
        val out = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("无法写入导出文件")
        out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    /**
     * CSV 导入（P1）。与 JSON 的严格全量语义相反：CSV 逐行容错，
     * 用户只错一行不该让整份文件失败。返回摘要含成功/跳过/失败行数。
     * 已有 id（含软删除）跳过；成功行在单个事务里写入。
     */
    suspend fun importCsv(context: Context, uri: android.net.Uri, today: LocalDate): UiMessage.ImportSummary {
        return runCatching {
            val text = readTextBounded(context, uri)
            val existing = container.repository.allIds()
            val result = com.subtrack.data.backup.CsvImporter.parse(text, existing, today)
            if (result.subscriptions.isNotEmpty()) {
                container.repository.runInTransaction {
                    result.subscriptions.forEach { container.repository.upsert(it) }
                }
            }
            runCatching { container.reminderService.reconcile() }
            UiMessage.ImportSummary(
                added = result.subscriptions.size,
                skipped = result.skipped,
                corrected = 0,
                addedPayments = 0,
                csvErrors = result.errors.map { "第 ${it.lineNumber} 行：${it.message}" },
            )
        }.getOrElse { e ->
            UiMessage.ImportSummary(0, 0, 0, 0, error = e.message ?: "CSV 导入失败")
        }
    }

    /**
     * AC-54~58：导入并返回摘要。
     * 解析失败（版本过新 / 文件损坏 / 字段越界）时不写任何数据，直接返回带 error 的摘要。
     */
    suspend fun import(context: Context, uri: android.net.Uri): UiMessage.ImportSummary {
        val parsed = runCatching {
            val text = readTextBounded(context, uri)
            // 已存在判断必须包含软删除记录：只看未删除会让旧备份"复活"已删除的订阅
            val existingIds = container.repository.allIds()
            val keys = container.repository.allPayments()
                .map { com.subtrack.data.backup.PaymentKey(it.subscriptionId, it.paidAt) }.toSet()
            BackupCodec.importBackup(text, existingIds, keys)
        }

        return parsed.fold(
            onSuccess = { r ->
                // 流水只能挂在"文件里有、或本地仍未删除"的订阅上，避免写入绑定到软删除条目的不可见孤立流水
                val activeIds = container.repository.observeAllSnapshot().map { it.id }.toSet()
                val knownIds = r.subscriptions.map { it.id }.toSet() + activeIds
                val writablePayments = r.payments.filter { it.subscriptionId in knownIds }

                val dbResult = runCatching {
                    container.repository.runInTransaction {
                        r.subscriptions.forEach { container.repository.upsert(it) }
                        container.repository.insertPayments(
                            writablePayments.map {
                                com.subtrack.domain.repository.PaymentRecord(
                                    id = it.id, subscriptionId = it.subscriptionId, paidAt = it.paidAt,
                                    amountMinor = it.amountMinor, currency = it.currency, note = it.note,
                                )
                            },
                        )
                    }
                }
                dbResult.fold(
                    onSuccess = {
                        // 库已提交；设置与调度是独立边界，失败不影响"数据已导入"的事实，
                        // 但必须如实写进摘要，不能让用户以为一切顺利
                        var warning: String? = null
                        r.settings?.let { s ->
                            var imported = s.copy(network = container.awaitSettings().network)
                            var lockNotice: String? = null
                            if (imported.appLockEnabled &&
                                com.subtrack.ui.lock.AppLock.availability(context) != com.subtrack.ui.lock.AppLock.Availability.READY
                            ) {
                                imported = imported.copy(appLockEnabled = false)
                                lockNotice = "当前设备生物识别不可用，已自动关闭备份中的「应用锁」以防无法进入"
                            }
                            runCatching { container.settingsStore.update(imported) }
                                .onSuccess { if (lockNotice != null) warning = lockNotice }
                                .onFailure { warning = "订阅已导入，但设置未能恢复：${it.message}" }
                        }
                        runCatching { container.reminderService.reconcile() }
                            .onFailure { if (warning == null) warning = "订阅已导入，但提醒重排失败：${it.message}" }
                        UiMessage.ImportSummary(
                            r.added, r.skipped, r.corrected,
                            addedPayments = writablePayments.size,
                            error = warning,
                        )
                    },
                    onFailure = { e ->
                        // 事务回滚 = 数据库一个字节都没动，摘要如报 0
                        UiMessage.ImportSummary(0, 0, 0, 0, error = e.message ?: "写入失败，已回滚")
                    },
                )
            },
            onFailure = { e ->
                UiMessage.ImportSummary(0, 0, 0, 0, error = e.message ?: "导入失败")
            },
        )
    }

    private fun readTextBounded(context: Context, uri: android.net.Uri, maxBytes: Int = MAX_IMPORT_BYTES): String {
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw BackupFormatException("无法读取文件")
        stream.use { input ->
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val n = input.read(buffer)
                if (n <= 0) break
                total += n
                if (total > maxBytes) {
                    throw BackupFormatException("备份文件过大（超过 ${maxBytes / (1024 * 1024)} MB）")
                }
                out.write(buffer, 0, n)
            }
            return out.toString(Charsets.UTF_8.name())
        }
    }

    companion object {
        private const val MAX_IMPORT_BYTES = 16 * 1024 * 1024
    }
}
