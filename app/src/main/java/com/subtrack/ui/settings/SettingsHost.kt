package com.subtrack.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.subtrack.BuildConfig
import com.subtrack.R
import com.subtrack.SubTrackApp
import com.subtrack.domain.model.AppSettings
import com.subtrack.ui.home.FloatingTabBar
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.CyanSoft
import com.subtrack.ui.theme.Danger
import com.subtrack.ui.theme.Indigo
import com.subtrack.ui.theme.Success
import com.subtrack.ui.theme.Teal
import com.subtrack.ui.theme.Warning
import kotlinx.coroutines.withTimeoutOrNull

enum class SettingsRoute {
    HOME,
    REMINDER,
    BUDGET,
    CURRENCY,
    APPEARANCE,
    DATA_SYNC,
    SYNC,
    NETWORK,
    SECURITY,
    ABOUT;

    val parent: SettingsRoute
        get() = when (this) {
            SYNC -> DATA_SYNC
            HOME -> HOME
            else -> HOME
        }

    companion object {
        fun fromName(name: String?): SettingsRoute =
            entries.firstOrNull { it.name == name } ?: HOME
    }
}

internal data class SyncSummary(
    val configured: Boolean = false,
    val active: Boolean = false,
    val pendingUploads: Int = 0,
    val conflicts: Int = 0,
    val initError: String? = null,
)

@Composable
fun SettingsHost(
    route: SettingsRoute,
    onNavigate: (SettingsRoute) -> Unit,
    settings: AppSettings,
    notificationsEnabled: Boolean,
    healthRefreshKey: Int,
    onUpdateSettings: (AppSettings) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onImportJson: () -> Unit,
    onImportCsv: () -> Unit,
    onSendTestNotification: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onAdd: (() -> Unit)? = null,
) {
    val homeListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val context = LocalContext.current
    var syncSummary by remember { mutableStateOf(SyncSummary()) }
    var overviewTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(route) {
        if (route == SettingsRoute.HOME) overviewTick++
    }
    LaunchedEffect(healthRefreshKey, overviewTick) {
        val service = runCatching { (context.applicationContext as SubTrackApp).container.syncService }.getOrNull()
            ?: return@LaunchedEffect
        withTimeoutOrNull(3_000) { service.ensureInitialized() }
        val status = runCatching { service.status() }.getOrNull()
        syncSummary = SyncSummary(
            configured = service.activeVault != null || service.endpoint != null,
            active = status?.active == true,
            pendingUploads = status?.pendingUploads ?: 0,
            conflicts = status?.unresolvedConflicts ?: 0,
            initError = service.initError,
        )
    }

    when (route) {
        SettingsRoute.HOME -> SettingsHomeScreen(
            settings = settings,
            notificationsEnabled = notificationsEnabled,
            sync = syncSummary,
            listState = homeListState,
            onOpen = onNavigate,
            onSelectTab = onSelectTab,
            onAdd = onAdd,
        )

        SettingsRoute.REMINDER -> ReminderSettingsScreen(
            settings = settings,
            notificationsEnabled = notificationsEnabled,
            healthRefreshKey = healthRefreshKey,
            onUpdate = onUpdateSettings,
            onSendTestNotification = onSendTestNotification,
            onBack = { onNavigate(SettingsRoute.HOME) },
        )

        SettingsRoute.BUDGET -> BudgetStatsScreen(
            settings = settings,
            onUpdate = onUpdateSettings,
            onBack = { onNavigate(SettingsRoute.HOME) },
        )

        SettingsRoute.CURRENCY -> CurrencySettingsScreen(
            settings = settings,
            onUpdate = onUpdateSettings,
            onBack = { onNavigate(SettingsRoute.HOME) },
        )

        SettingsRoute.APPEARANCE -> AppearanceSettingsScreen(
            settings = settings,
            onUpdate = onUpdateSettings,
            onBack = { onNavigate(SettingsRoute.HOME) },
        )

        SettingsRoute.DATA_SYNC -> DataAndSyncScreen(
            sync = syncSummary,
            onOpenSync = { onNavigate(SettingsRoute.SYNC) },
            onExportJson = onExportJson,
            onExportCsv = onExportCsv,
            onImportJson = onImportJson,
            onImportCsv = onImportCsv,
            onBack = { onNavigate(SettingsRoute.HOME) },
        )

        SettingsRoute.SYNC -> SyncManagementScreen(
            onBack = { onNavigate(SettingsRoute.DATA_SYNC) },
        )

        SettingsRoute.NETWORK -> NetworkAndAiScreen(
            settings = settings,
            onUpdate = onUpdateSettings,
            onBack = { onNavigate(SettingsRoute.HOME) },
        )

        SettingsRoute.SECURITY -> SecuritySettingsScreen(
            settings = settings,
            onUpdate = onUpdateSettings,
            onOpenNetwork = { onNavigate(SettingsRoute.NETWORK) },
            onBack = { onNavigate(SettingsRoute.HOME) },
        )

        SettingsRoute.ABOUT -> AboutScreen(
            settings = settings,
            onUpdate = onUpdateSettings,
            onBack = { onNavigate(SettingsRoute.HOME) },
        )
    }
}

/**
 * Apple Settings 风格首页：34sp Large Title、三个分组、八个带系统语义实色方圆图标的入口。
 */
@Composable
private fun SettingsHomeScreen(
    settings: AppSettings,
    notificationsEnabled: Boolean,
    sync: SyncSummary,
    listState: LazyListState,
    onOpen: (SettingsRoute) -> Unit,
    onSelectTab: (Int) -> Unit,
    onAdd: (() -> Unit)? = null,
) {
    val nowMillis = remember(sync) { System.currentTimeMillis() }
    val manualRates = settings.fxRates.size
    val syncTone = when {
        sync.initError != null -> Tone.Danger
        sync.active && sync.conflicts > 0 -> Tone.Warning
        sync.active -> Tone.Success
        else -> Tone.Muted
    }
    val networkTone = when {
        settings.network.aiEnabled && settings.network.aiBaseUrl.isBlank() -> Tone.Warning
        settings.network.aiEnabled || settings.network.templatesEnabled -> Tone.Success
        else -> Tone.Muted
    }
    val reminderTone = if (notificationsEnabled) Tone.Success else Tone.Warning
    val aiBrush = Brush.linearGradient(listOf(Indigo, CyanSoft))
    val systemGray = Color(0xFF8E8E93)

    SettingsPage(
        title = "设置",
        onBack = null,
        listState = listState,
        listTag = "settings-list",
        bottomContent = {
            FloatingTabBar(
                selected = 3,
                onSelect = onSelectTab,
                onAdd = onAdd,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp, top = 4.dp),
            )
        },
    ) {
        Column(Modifier.fillMaxWidth()) {
            SettingsGroup(title = "常用设置") {
                SettingsNavRow(
                    icon = R.drawable.ic_bell,
                    title = "提醒与通知",
                    status = SettingsSummaries.reminderLine(settings.reminderTime, settings.defaultReminderOffsets, notificationsEnabled),
                    tone = reminderTone,
                    iconColor = Danger,
                    tag = "settings-nav-reminder",
                    onClick = { onOpen(SettingsRoute.REMINDER) },
                )
                SettingsDivider()
                SettingsNavRow(
                    icon = R.drawable.ic_chart,
                    title = "预算与统计",
                    status = SettingsSummaries.budgetLine(settings.monthlyBudgetMinor),
                    tone = if (settings.monthlyBudgetMinor == null) Tone.Muted else Tone.Neutral,
                    iconColor = Success,
                    tag = "settings-nav-budget",
                    onClick = { onOpen(SettingsRoute.BUDGET) },
                )
                SettingsDivider()
                SettingsNavRow(
                    icon = R.drawable.ic_card,
                    title = "币种与汇率",
                    status = SettingsSummaries.currencyLine(
                        multiEnabled = settings.multiCurrencyEnabled,
                        manualCount = manualRates,
                        onlineEnabled = settings.network.fxEnabled,
                        fetchedAtMillis = settings.network.fxFetchedAt,
                        nowMillis = nowMillis,
                    ),
                    tone = if (settings.multiCurrencyEnabled) Tone.Neutral else Tone.Muted,
                    iconColor = Warning,
                    tag = "settings-nav-currency",
                    onClick = { onOpen(SettingsRoute.CURRENCY) },
                )
                SettingsDivider()
                SettingsNavRow(
                    icon = R.drawable.ic_appearance,
                    title = "显示与外观",
                    status = SettingsSummaries.themeLine(settings.themeMode),
                    iconColor = Indigo,
                    tag = "settings-nav-appearance",
                    onClick = { onOpen(SettingsRoute.APPEARANCE) },
                )
            }
        }

        Column(Modifier.fillMaxWidth()) {
            SettingsGroup(title = "数据与服务") {
                SettingsNavRow(
                    icon = R.drawable.ic_cloud,
                    title = "数据与同步",
                    status = SettingsSummaries.syncLine(
                        active = sync.active,
                        pendingUploads = sync.pendingUploads,
                        conflicts = sync.conflicts,
                        initError = sync.initError,
                        configured = sync.configured,
                    ),
                    tone = syncTone,
                    iconColor = Accent,
                    tag = "settings-nav-data",
                    onClick = { onOpen(SettingsRoute.DATA_SYNC) },
                )
                SettingsDivider()
                SettingsNavRow(
                    icon = R.drawable.ic_sparkle,
                    title = "联网与 AI",
                    status = SettingsSummaries.networkLine(settings.network),
                    tone = networkTone,
                    iconColor = Indigo,
                    iconBrush = aiBrush,
                    tag = "settings-nav-network",
                    onClick = { onOpen(SettingsRoute.NETWORK) },
                )
            }
        }

        Column(Modifier.fillMaxWidth()) {
            SettingsGroup(
                title = "应用",
                footer = "本地优先：默认不上传台账。联网服务逐项启用，断网仍可记账、备份和提醒。",
            ) {
                SettingsNavRow(
                    icon = R.drawable.ic_lock,
                    title = "安全与隐私",
                    status = SettingsSummaries.securityLine(settings.appLockEnabled),
                    tone = if (settings.appLockEnabled) Tone.Success else Tone.Muted,
                    iconColor = Teal,
                    tag = "settings-nav-security",
                    onClick = { onOpen(SettingsRoute.SECURITY) },
                )
                SettingsDivider()
                SettingsNavRow(
                    icon = R.drawable.ic_info,
                    title = "关于与更新",
                    status = SettingsSummaries.aboutLine(BuildConfig.VERSION_NAME),
                    iconColor = systemGray,
                    tag = "settings-nav-about",
                    onClick = { onOpen(SettingsRoute.ABOUT) },
                )
            }
        }
    }
}
