package com.subtrack.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.core.money.Money
import com.subtrack.domain.model.Subscription
import com.subtrack.domain.model.SubscriptionStatus
import com.subtrack.domain.state.DisplayStateResolver
import com.subtrack.domain.state.SubscriptionDisplayState
import com.subtrack.domain.stats.Annualizer
import com.subtrack.ui.Categories
import com.subtrack.ui.components.AmbientBackground
import com.subtrack.ui.components.AmountText
import com.subtrack.ui.components.AppleBackButton
import com.subtrack.ui.components.BottomFade
import com.subtrack.ui.components.CategoryBadge
import com.subtrack.ui.components.ChevronIcon
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.components.InsetDivider
import com.subtrack.ui.home.cycleLabel
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Danger
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.Warning
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** 订阅详情（开放式杂志排印：无卡片套娃，全宽发丝线与高对比黑白主操作）。 */
@Composable
fun DetailScreen(
    sub: Subscription,
    today: LocalDate,
    paidTotalMinor: Long,
    paidCount: Int = 0,
    reminderTime: java.time.LocalTime = java.time.LocalTime.of(9, 0),
    onBack: () -> Unit,
    onRenew: () -> Unit,
    onEdit: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onConvertTrial: () -> Unit,
    onExpire: () -> Unit,
) {
    val category = Categories.of(sub.categoryId)
    val dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    val monthly = Annualizer.monthlyAverageMinor(
        Annualizer.annualizeMinor(sub.priceMinor, sub.cycle, sub.customCycleDays),
    )
    val displayState = DisplayStateResolver.resolve(sub, today, hasPaymentOnDueDate = false)
    val pendingConfirm = displayState is SubscriptionDisplayState.PendingConfirm
    val overdueDays = (displayState as? SubscriptionDisplayState.PendingConfirm)?.overdueDays ?: 0
    val cycleUnitText = when (sub.cycle) {
        com.subtrack.domain.model.BillingCycleType.CUSTOM_DAYS -> "每 ${sub.customCycleDays ?: 30} 天"
        com.subtrack.domain.model.BillingCycleType.ONE_TIME -> "一次性买断"
        else -> "每${cycleLabel(sub.cycle).removeSuffix("付")}扣费"
    }

    AmbientBackground {
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState()),
            ) {
            Box(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 16.dp)) {
                AppleBackButton(
                    label = "订阅",
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
                Text(
                    "编辑",
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onEdit)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    style = TextStyle(fontSize = 16.sp, color = Accent, fontWeight = FontWeight.SemiBold),
                )
            }

            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CategoryBadge(category.iconRes, category.color, 64.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    sub.name,
                    style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink, letterSpacing = (-0.5).sp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${cycleLabel(sub.cycle)} · ${if (sub.autoRenew) "自动续费" else "手动续费"} · ${category.name}",
                    style = TextStyle(fontSize = 13.sp, color = InkSecondary),
                )
                Spacer(Modifier.height(16.dp))
                AmountText(Money.formatCurrency(sub.priceMinor, sub.currency), size = 40, weight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(cycleUnitText, style = TextStyle(fontSize = 13.sp, color = InkSecondary))

                if (pendingConfirm) {
                    Spacer(Modifier.height(20.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(PrimaryAction)
                            .clickable(onClick = onRenew),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "标记已续费",
                            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = OnPrimaryAction),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "本期已到期：确认后会按周期推进下次扣费，并补记这一期。",
                        style = TextStyle(fontSize = 12.sp, lineHeight = 17.sp, color = InkSecondary),
                    )
                }
            }

            HairlineDivider()

            EditorialGroupLabel("订阅信息")
            val isTrial = sub.status == SubscriptionStatus.TRIAL
            val dueDate = sub.currentChargeDate()
            InfoRow(
                label = if (isTrial) "试用到期" else "下次扣费",
                value = if (pendingConfirm) "已过期 $overdueDays 天"
                else dueDate?.format(DateTimeFormatter.ofPattern("M月d日")) ?: "未设置",
                valueColor = if (pendingConfirm) Warning else Ink,
            )
            InsetDivider(20)
            InfoRow("开始日期", sub.anchorDate.format(dateFmt))
            InsetDivider(20)
            InfoRow(
                "已付总额",
                if (paidCount <= 0) "还没有付款记录" else "${Money.formatCurrency(paidTotalMinor, sub.currency)}（$paidCount 笔）",
                valueColor = Ink,
            )
            InsetDivider(20)
            InfoRow("折算月均", Money.formatCurrency(monthly, sub.currency), valueColor = Ink)
            HairlineDivider()

            if (!sub.note.isNullOrBlank()) {
                EditorialGroupLabel("备注")
                Text(
                    sub.note,
                    style = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, color = Ink),
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 14.dp),
                )
                HairlineDivider()
            }

            EditorialGroupLabel("提醒")
            InfoRow("提醒规则", reminderSummary(sub.reminderOffsets))
            InsetDivider(20)
            InfoRow("提醒时间", reminderTime.format(timeFmt))
            HairlineDivider()

            EditorialGroupLabel("管理")
            ActionRow("编辑订阅", onEdit)
            when (sub.status) {
                SubscriptionStatus.PAUSED,
                SubscriptionStatus.CANCELED,
                SubscriptionStatus.EXPIRED -> {
                    InsetDivider(20)
                    ActionRow("恢复订阅", onResume, hint = "重选扣费日并继续计入统计")
                }
                SubscriptionStatus.TRIAL -> {
                    InsetDivider(20)
                    ActionRow("试用转正", onConvertTrial, hint = "按周期滚动并记一笔")
                }
                else -> {
                    InsetDivider(20)
                    ActionRow("暂停提醒", onPause)
                }
            }
            if (sub.status != SubscriptionStatus.EXPIRED && sub.status != SubscriptionStatus.CANCELED) {
                InsetDivider(20)
                ActionRow("取消订阅", onCancel, hint = "保留历史，停止提醒")
                InsetDivider(20)
                ActionRow("标记已过期", onExpire, hint = "走完自然生命周期")
            }
            HairlineDivider()

            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Text("删除这条记录", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Danger))
            }
            Spacer(Modifier.navigationBarsPadding().height(28.dp))
            }
            BottomFade(
                height = 36,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun EditorialGroupLabel(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp, color = InkSecondary),
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 6.dp),
    )
}

private fun reminderSummary(offsets: List<Int>): String {
    if (offsets.isEmpty()) return "已关闭"
    val hasOnDay = offsets.contains(0)
    val ahead = offsets.filter { it > 0 }.maxOrNull()
    return when {
        ahead == null && hasOnDay -> "到期当天"
        hasOnDay -> "提前 $ahead 天 + 当天"
        ahead != null -> "提前 $ahead 天"
        else -> "已关闭"
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = InkSecondary,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = TextStyle(fontSize = 15.sp, color = Ink), modifier = Modifier.weight(1f))
        Text(value, style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium, color = valueColor, fontFeatureSettings = "tnum"))
    }
}

@Composable
private fun ActionRow(title: String, onClick: () -> Unit, hint: String? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Ink))
            if (hint != null) {
                Text(hint, style = TextStyle(fontSize = 12.sp, color = InkSecondary))
            }
        }
        ChevronIcon()
    }
}
