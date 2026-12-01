package com.subtrack.ui.reminders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.core.money.Money
import com.subtrack.domain.model.Subscription
import com.subtrack.domain.state.DisplayStateResolver
import com.subtrack.domain.state.SubscriptionDisplayState
import com.subtrack.ui.Categories
import com.subtrack.ui.components.AmbientBackground
import com.subtrack.ui.components.AmountText
import com.subtrack.ui.components.AppleBackButton
import com.subtrack.ui.components.BottomFade
import com.subtrack.ui.components.ChevronIcon
import com.subtrack.ui.components.EditorialCategoryIcon
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.components.InsetDivider
import com.subtrack.ui.home.FloatingTabBar
import com.subtrack.ui.home.cycleLabel
import com.subtrack.ui.home.relativeLabel
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.Warning
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** 提醒中心（开放式杂志排印）。 */
@Composable
fun ReminderCenterScreen(
    subscriptions: List<Subscription>,
    today: LocalDate,
    onBack: () -> Unit,
    onOpen: (Subscription) -> Unit,
    onSelectTab: (Int) -> Unit,
    onSnooze: (Subscription) -> Unit,
    onMute: (Subscription) -> Unit,
    onAdd: (() -> Unit)? = null,
) {
    val states = subscriptions.associateWith { DisplayStateResolver.resolve(it, today, hasPaymentOnDueDate = false) }
    val pending = subscriptions.filter { states[it] is SubscriptionDisplayState.PendingConfirm }
    val upcoming = subscriptions
        .filter { states[it] == SubscriptionDisplayState.Active || states[it] == SubscriptionDisplayState.Trial }
        .filter { sub ->
            val next = sub.currentChargeDate() ?: return@filter false
            !next.isBefore(today) && ChronoUnit.DAYS.between(today, next) <= 7
        }
        .sortedBy { it.currentChargeDate() }

    AmbientBackground {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.fillMaxSize().statusBarsPadding(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 132.dp),
            ) {
                item {
                    Box(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 16.dp)) {
                        AppleBackButton(
                            label = "订阅",
                            onClick = onBack,
                            modifier = Modifier.align(Alignment.CenterStart),
                        )
                        Text(
                            "提醒中心",
                            style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ink),
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                    HairlineDivider()
                }
                item {
                    Text(
                        "待确认 · ${pending.size}",
                        style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp, color = InkSecondary),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp),
                    )
                    HairlineDivider()
                }
                if (pending.isEmpty()) {
                    item {
                        Text(
                            "没有待确认的扣费。",
                            style = TextStyle(fontSize = 14.sp, color = InkSecondary),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                        )
                        HairlineDivider()
                    }
                } else {
                    item {
                        Column(Modifier.fillMaxWidth()) {
                            pending.forEachIndexed { index, sub ->
                                ReminderRow(sub, today, true, onOpen, onSnooze, onMute)
                                if (index != pending.lastIndex) InsetDivider(70)
                            }
                        }
                        HairlineDivider()
                    }
                }
                item {
                    Text(
                        "未来 7 天 · ${upcoming.size}",
                        style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp, color = InkSecondary),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 8.dp),
                    )
                    HairlineDivider()
                }
                if (upcoming.isEmpty()) {
                    item {
                        Text(
                            "未来 7 天没有要扣的订阅。",
                            style = TextStyle(fontSize = 14.sp, color = InkSecondary),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                        )
                        HairlineDivider()
                    }
                } else {
                    item {
                        Column(Modifier.fillMaxWidth()) {
                            upcoming.forEachIndexed { index, sub ->
                                ReminderRow(sub, today, false, onOpen, onSnooze, onMute)
                                if (index != upcoming.lastIndex) InsetDivider(70)
                            }
                        }
                        HairlineDivider()
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
            BottomFade(Modifier.align(Alignment.BottomCenter))
            FloatingTabBar(
                selected = 0,
                onSelect = onSelectTab,
                onAdd = onAdd,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun ReminderRow(
    sub: Subscription,
    today: LocalDate,
    pending: Boolean,
    onOpen: (Subscription) -> Unit,
    onSnooze: (Subscription) -> Unit,
    onMute: (Subscription) -> Unit,
) {
    val category = Categories.of(sub.categoryId)
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { onOpen(sub) }
                .padding(horizontal = 20.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EditorialCategoryIcon(category.iconRes, category.color, 38.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(sub.name, style = TextStyle(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, color = Ink))
                Text(
                    "${cycleLabel(sub.cycle)} · ${relativeLabel(sub.currentChargeDate(), today)}",
                    style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = if (pending) Warning else InkSecondary),
                )
            }
            AmountText(Money.formatCurrency(sub.priceMinor, sub.currency), size = 16, weight = FontWeight.SemiBold)
            Spacer(Modifier.width(6.dp))
            ChevronIcon()
        }
        if (pending) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 70.dp, end = 20.dp, bottom = 13.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(PrimaryAction)
                        .clickable { onSnooze(sub) }
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                ) {
                    Text("明天再说", style = TextStyle(fontSize = 12.sp, color = OnPrimaryAction, fontWeight = FontWeight.SemiBold))
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SegmentBg)
                        .clickable { onMute(sub) }
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                ) {
                    Text("本期不再提醒", style = TextStyle(fontSize = 12.sp, color = InkSecondary, fontWeight = FontWeight.Medium))
                }
            }
        }
    }
}
