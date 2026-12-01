package com.subtrack.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.domain.cycle.CycleEngine
import com.subtrack.domain.model.AppSettings
import com.subtrack.domain.model.BillingCycleType
import com.subtrack.domain.model.Subscription
import com.subtrack.domain.model.SubscriptionStatus
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.components.SectionHeader
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Danger
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.InkTertiary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SheetBg
import java.time.LocalDate
import java.util.UUID

/**
 * 新建 / 编辑订阅（Apple Editorial 无框极简表单）：
 * 纯净白/深黑弹层，顶部开放式大金额 + 币种胶囊，下方发丝线分隔各模块，底部炭黑/纯白高对比胶囊保存键。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorSheet(
    today: LocalDate,
    initial: Subscription? = null,
    prefill: com.subtrack.domain.parse.PaymentTextParser.Parsed? = null,
    defaultSettings: AppSettings = AppSettings(),
    template: com.subtrack.domain.model.SubscriptionTemplate? = null,
    saveError: String? = null,
    saving: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (Subscription) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val submissionId = remember(initial?.id) { initial?.id ?: UUID.randomUUID().toString() }
    var name by remember(initial, prefill) {
        mutableStateOf(
            initial?.name ?: template?.serviceName ?: prefill?.merchant?.takeUnless { it == com.subtrack.domain.parse.PaymentTextParser.UNKNOWN_MERCHANT } ?: "",
        )
    }
    var amount by remember(initial, prefill) {
        mutableStateOf(
            initial?.let { "${it.priceMinor / 100}.${(it.priceMinor % 100).toString().padStart(2, '0')}" }
                ?: prefill?.let { "${it.amountMinor / 100}.${(it.amountMinor % 100).toString().padStart(2, '0')}" }
                ?: template?.referencePriceMinor?.toBigDecimal()?.movePointLeft(2)?.toPlainString() ?: "",
        )
    }
    var currency by remember(initial, template) { mutableStateOf(initial?.currency ?: template?.currency ?: "CNY") }
    var cycle by remember(initial, prefill) {
        mutableStateOf(
            initial?.cycle
                ?: prefill?.suggestedCycle
                ?: template?.billingPeriod?.let { runCatching { BillingCycleType.valueOf(it) }.getOrNull() }
                ?: BillingCycleType.MONTHLY,
        )
    }
    var customDays by remember(initial) { mutableStateOf(initial?.customCycleDays?.toString() ?: "30") }
    var categoryId by remember(initial) { mutableStateOf(initial?.categoryId ?: "video") }
    var autoRenew by remember(initial) { mutableStateOf(initial?.autoRenew ?: true) }
    var anchor by remember(initial) { mutableStateOf(initial?.anchorDate ?: today) }
    var nextCharge by remember(initial) {
        mutableStateOf(
            initial?.nextChargeDate
                ?: if (cycle == BillingCycleType.ONE_TIME) today
                else CycleEngine.nextOccurrenceAfter(today, cycle, customDays.toIntOrNull(), today) ?: today,
        )
    }
    var note by remember(initial) { mutableStateOf(initial?.note ?: "") }
    var isTrial by remember(initial) { mutableStateOf(initial?.status == SubscriptionStatus.TRIAL) }
    var trialEnd by remember(initial) { mutableStateOf(initial?.trialEndDate ?: today.plusDays(7)) }
    var offsets by remember(initial) {
        mutableStateOf(initial?.reminderOffsets ?: defaultSettings.defaultReminderOffsets)
    }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var showMore by remember { mutableStateOf(false) }

    val minor = remember(amount) { com.subtrack.core.money.MoneyInput.price(amount) }
    val days = customDays.trim().toIntOrNull()
    val validationError = validate(
        name = name,
        minor = minor,
        anchor = anchor,
        today = today,
        cycle = cycle,
        customDays = days,
    )
    val valid = validationError == null
    val recomputeNext: (BillingCycleType) -> Unit = { newCycle ->
        cycle = newCycle
        val decision = recalculateEditorDate(anchor, newCycle, days, today, nextCharge)
        nextCharge = decision.date
        error = decision.error
    }
    val submit: () -> Unit = submit@{
        if (saving) return@submit
        val err = validate(name, minor, anchor, today, cycle, days)
        if (!currency.matches(Regex("[A-Z]{3}"))) {
            error = "币种需为三字母代码"
        } else if (err != null) {
            error = err
        } else {
            onSave(
                Subscription(
                    id = submissionId,
                    name = name.trim(),
                    categoryId = categoryId,
                    paymentMethodId = initial?.paymentMethodId,
                    cycle = cycle,
                    customCycleDays = if (cycle == BillingCycleType.CUSTOM_DAYS) days else null,
                    anchorDate = anchor,
                    nextChargeDate = nextCharge,
                    priceMinor = minor ?: 0L,
                    currency = currency,
                    status = when {
                        isTrial -> SubscriptionStatus.TRIAL
                        initial != null && initial.status == SubscriptionStatus.TRIAL -> SubscriptionStatus.ACTIVE
                        initial != null -> initial.status
                        else -> SubscriptionStatus.ACTIVE
                    },
                    autoRenew = autoRenew,
                    trialEndDate = if (isTrial) trialEnd else null,
                    canceledAt = initial?.canceledAt,
                    reminderOffsets = offsets,
                    mutedUntil = initial?.mutedUntil,
                    note = note.trim().ifBlank { null },
                    deletedAtUtcMillis = initial?.deletedAtUtcMillis,
                ),
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SheetBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = 0.45f),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp),
        ) {
            Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(36.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(InkTertiary))
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "取消",
                    Modifier.clickable(onClick = onDismiss).padding(vertical = 8.dp),
                    style = TextStyle(fontSize = 16.sp, color = InkSecondary),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    if (initial == null) "新建订阅" else "编辑订阅",
                    style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "保存",
                    Modifier.testTag("editor-save-top").clickable(enabled = !saving) { submit() }.padding(vertical = 8.dp),
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Accent),
                )
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                saveError?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, style = TextStyle(fontSize = 13.sp, color = Danger))
                }
                Spacer(Modifier.height(8.dp))

                AmountField(
                    value = amount,
                    currency = currency,
                    onCurrencyChange = { currency = it; error = null },
                    onChange = { amount = it; error = null },
                )
                HairlineDivider()
                Spacer(Modifier.height(12.dp))

                NameField(name) { name = it; error = null }

                if (initial == null) {
                    Spacer(Modifier.height(4.dp))
                    com.subtrack.ui.network.TemplatePicker(defaultSettings.network) { selected ->
                        name = selected.serviceName
                        amount = selected.referencePriceMinor?.toBigDecimal()?.movePointLeft(2)?.toPlainString() ?: ""
                        currency = selected.currency ?: "CNY"
                        selected.billingPeriod?.let { raw ->
                            runCatching { BillingCycleType.valueOf(raw) }.getOrNull()?.let(recomputeNext)
                        }
                        notice = "模板仅作参考：请确认实付金额、币种与扣费日期"
                        error = null
                    }
                }

                Spacer(Modifier.height(14.dp))
                CycleAndDates(
                    cycle = cycle,
                    onCycle = { recomputeNext(it) },
                    customDays = customDays,
                    onCustomDays = { customDays = it.filter { c -> c.isDigit() }.take(8) },
                    anchor = anchor,
                    onAnchor = { anchor = it },
                    nextCharge = nextCharge,
                    onNextCharge = { nextCharge = it },
                    onRecalc = { recomputeNext(cycle) },
                    today = today,
                    isNew = initial == null,
                )
                CategoryPicker(categoryId) { categoryId = it }
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showMore = !showMore }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionHeader(
                        text = "更多设置",
                        trailing = {
                            Text(
                                if (showMore) "收起" else "展开",
                                style = TextStyle(fontSize = 13.sp, color = Accent, fontWeight = FontWeight.SemiBold),
                            )
                        },
                    )
                }
                if (showMore) {
                    Spacer(Modifier.height(10.dp))
                    MoreSettings(
                        autoRenew = autoRenew,
                        onAutoRenew = { autoRenew = it },
                        isTrial = isTrial,
                        onTrial = { isTrial = it },
                        trialEnd = trialEnd,
                        onTrialEnd = { trialEnd = it },
                        offsets = offsets,
                        onOffsets = { offsets = it },
                        note = note,
                        onNote = { note = it },
                        today = today,
                    )
                }
                if (notice != null && error == null) {
                    Spacer(Modifier.height(10.dp))
                    Text(notice!!, style = TextStyle(fontSize = 13.sp, color = InkSecondary))
                }
                if (error != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(error!!, style = TextStyle(fontSize = 13.sp, color = Danger))
                }
                Spacer(Modifier.height(20.dp))
            }

            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .testTag("editor-save-bottom")
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (valid) PrimaryAction else PrimaryAction.copy(alpha = 0.25f))
                    .clickable(enabled = valid && !saving) { submit() },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "保存订阅",
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = OnPrimaryAction),
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
