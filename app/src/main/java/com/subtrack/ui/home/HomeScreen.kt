package com.subtrack.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.domain.model.Subscription
import com.subtrack.domain.state.DisplayStateResolver
import com.subtrack.domain.state.SubscriptionDisplayState
import com.subtrack.domain.stats.StatsEngine
import com.subtrack.domain.stats.SubscriptionQuery
import com.subtrack.ui.components.AmbientBackground
import com.subtrack.ui.components.BottomFade
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.state.ListFilter
import com.subtrack.ui.state.LoadState
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 首页（Apple Titanium Editorial 全新架构）：
 * 紧凑排印顶栏（按需展开搜索）→ 深空钛金总账卡 + 消费光谱条 → 紧凑待确认提示条 →
 * 横向滑动「即将扣费」倒计时票据 → 下划线排印筛选栏 → 无外框开放式订阅清单 → 悬浮 Dock + 黑白 `+` 球。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    subscriptions: List<Subscription>,
    stats: StatsEngine.Snapshot,
    today: LocalDate,
    criteria: SubscriptionQuery.Criteria,
    onCriteriaChange: (SubscriptionQuery.Criteria) -> Unit,
    onAdd: () -> Unit,
    onOpen: (Subscription) -> Unit,
    onOpenReminders: () -> Unit,
    onSelectTab: (Int) -> Unit,
    notificationsEnabled: Boolean,
    notificationsBannerDismissed: Boolean = false,
    onEnableNotifications: () -> Unit,
    onDismissNotificationsBanner: () -> Unit = {},
    onPullRefresh: () -> Unit,
    loadState: LoadState,
    onRetry: () -> Unit,
    clipboardDraft: com.subtrack.domain.parse.PaymentTextParser.Parsed?,
    onUseClipboardDraft: (com.subtrack.domain.parse.PaymentTextParser.Parsed) -> Unit,
    onDismissClipboardDraft: () -> Unit,
    onConfirmPending: (Subscription) -> Unit,
    onCancelPending: (Subscription) -> Unit,
    onSnoozePending: (Subscription) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var showFilter by remember { mutableStateOf(false) }
    var quickFilter by remember { mutableStateOf(ListFilter.ALL) }

    val states = remember(subscriptions, today) {
        subscriptions.associateWith { DisplayStateResolver.resolve(it, today, hasPaymentOnDueDate = false) }
    }
    val activeCount = remember(subscriptions) { subscriptions.count { it.isForecastIncluded } }
    val effectiveCriteria = remember(criteria, query) { criteria.copy(keyword = query) }
    val filtered = remember(subscriptions, effectiveCriteria, quickFilter) {
        val base = SubscriptionQuery.apply(subscriptions, effectiveCriteria)
        when (quickFilter) {
            ListFilter.ALL -> base
            ListFilter.ACTIVE -> base.filter { it.isForecastIncluded }
            ListFilter.PAUSED -> base.filter {
                it.status == com.subtrack.domain.model.SubscriptionStatus.PAUSED
            }
            ListFilter.ENDED -> base.filter {
                it.status == com.subtrack.domain.model.SubscriptionStatus.CANCELED ||
                    it.status == com.subtrack.domain.model.SubscriptionStatus.EXPIRED
            }
        }
    }
    val pending = subscriptions.filter { states[it] is SubscriptionDisplayState.PendingConfirm }
    val upcomingAll = filtered
        .filter { states[it] == SubscriptionDisplayState.Active || states[it] == SubscriptionDisplayState.Trial }
        .filter { sub ->
            val next = sub.currentChargeDate() ?: return@filter false
            !next.isBefore(today) && ChronoUnit.DAYS.between(today, next) <= 7
        }
        .sortedBy { it.currentChargeDate() }
    val showPasses = upcomingAll.isNotEmpty() && query.isBlank() && quickFilter == ListFilter.ALL
    val listItems = if (showPasses) filtered.filter { it !in pending } else filtered.filter { it !in pending }

    AmbientBackground {
        Box(Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = false,
                onRefresh = onPullRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().statusBarsPadding(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 132.dp),
                ) {
                    item {
                        HomeHeader(
                            title = "订阅",
                            searchActive = searchOpen || query.isNotBlank(),
                            hasReminderBadge = pending.isNotEmpty() || upcomingAll.isNotEmpty(),
                            onToggleSearch = {
                                if (searchOpen && query.isNotBlank()) query = ""
                                searchOpen = !searchOpen
                            },
                            onBell = onOpenReminders,
                        )
                    }

                    item {
                        AnimatedVisibility(visible = searchOpen || query.isNotBlank()) {
                            Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp)) {
                                SearchField(query) { query = it }
                            }
                        }
                    }

                    if (loadState is LoadState.Failed) {
                        item {
                            Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                                ErrorCard(loadState.reason, onRetry)
                            }
                        }
                    }
                    if (loadState is LoadState.Loading) {
                        item {
                            Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                                LoadingCard()
                            }
                        }
                    }

                    clipboardDraft?.let { draft ->
                        item {
                            Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)) {
                                com.subtrack.ui.clipboard.ClipboardHintCard(
                                    parsed = draft,
                                    onUse = { onUseClipboardDraft(draft) },
                                    onDismiss = onDismissClipboardDraft,
                                )
                            }
                        }
                    }

                    if (!notificationsEnabled && !notificationsBannerDismissed) {
                        item {
                            Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)) {
                                PermissionBanner(onEnableNotifications, onDismissNotificationsBanner)
                            }
                        }
                    }

                    if (loadState is LoadState.Ready && subscriptions.isEmpty()) {
                        item {
                            Box(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                                EmptyState(onAdd)
                            }
                        }
                    } else if (loadState is LoadState.Ready) {
                        // 标志性 Apple Titanium 总账主卡
                        item {
                            Spacer(Modifier.height(10.dp))
                            Box(Modifier.padding(horizontal = 20.dp)) {
                                HeroCard(stats = stats, today = today, activeCount = activeCount)
                            }
                        }
                    }

                    // 待确认优先提示（紧凑票据条）
                    if (pending.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(14.dp))
                            Box(Modifier.padding(horizontal = 20.dp)) {
                                PendingSection(
                                    pending = pending,
                                    states = states,
                                    onOpen = onOpen,
                                    onConfirm = onConfirmPending,
                                    onCancel = onCancelPending,
                                    onSnooze = onSnoozePending,
                                    onOpenAll = onOpenReminders,
                                )
                            }
                        }
                    }

                    // 横向滑动「即将扣费」倒计时票据（打破纵向列表单调感）
                    if (showPasses) {
                        item {
                            Spacer(Modifier.height(22.dp))
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "即将扣费",
                                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink, letterSpacing = (-0.3).sp),
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    "未来 7 天 · ${upcomingAll.size} 笔",
                                    style = TextStyle(fontSize = 12.sp, color = InkSecondary),
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(upcomingAll, key = { it.id }) { sub ->
                                    UpcomingPassCard(sub = sub, today = today, onClick = { onOpen(sub) })
                                }
                            }
                        }
                    }

                    // 排印下划线筛选栏
                    if (loadState is LoadState.Ready && subscriptions.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(22.dp))
                            EditorialFilterBar(
                                selected = quickFilter,
                                onSelect = { quickFilter = it },
                                criteria = effectiveCriteria,
                                resultCount = filtered.size,
                                onOpenFilter = { showFilter = true },
                            )
                        }
                    }

                    if (filtered.isEmpty() && subscriptions.isNotEmpty() && loadState is LoadState.Ready) {
                        item {
                            Box(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                                NoMatchCard(
                                    hasAdvanced = effectiveCriteria.hasAdvancedFilter || query.isNotBlank() || quickFilter != ListFilter.ALL,
                                    onReset = {
                                        onCriteriaChange(SubscriptionQuery.Criteria())
                                        query = ""
                                        quickFilter = ListFilter.ALL
                                    },
                                )
                            }
                        }
                    }

                    // 无外框开放式订阅清单（Direction C 瑞士发丝排印）
                    if (listItems.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    when (quickFilter) {
                                        ListFilter.ALL -> "全部订阅"
                                        else -> quickFilter.label
                                    } + " · ${listItems.size}",
                                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp, color = InkSecondary),
                                )
                                Spacer(Modifier.weight(1f))
                                if (effectiveCriteria.hasAdvancedFilter) {
                                    Text(
                                        "重置",
                                        modifier = Modifier.clickable {
                                            onCriteriaChange(SubscriptionQuery.Criteria())
                                        },
                                        style = TextStyle(fontSize = 12.sp, color = Accent, fontWeight = FontWeight.Medium),
                                    )
                                }
                            }
                        }
                        item {
                            Rows(list = listItems, states = states, today = today, onOpen = onOpen)
                            HairlineDivider(Modifier.padding(horizontal = 20.dp))
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }

            BottomFade(Modifier.align(Alignment.BottomCenter))
            FloatingTabBar(
                selected = 0,
                onSelect = onSelectTab,
                onAdd = onAdd,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp),
            )
            if (showFilter) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    FilterSheet(
                        criteria = criteria,
                        onChange = onCriteriaChange,
                        onDismiss = { showFilter = false },
                    )
                }
            }
        }
    }
}
