package com.subtrack.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.R
import com.subtrack.core.money.Money
import com.subtrack.domain.model.Subscription
import com.subtrack.domain.state.SubscriptionDisplayState
import com.subtrack.domain.stats.StatsEngine
import com.subtrack.ui.Categories
import com.subtrack.ui.components.AmountText
import com.subtrack.ui.components.AppleCircleActionButton
import com.subtrack.ui.components.CategoryBadge
import com.subtrack.ui.components.CategorySpectrumBar
import com.subtrack.ui.components.GlassCard
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.components.TitaniumCard
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.SubTrackTheme
import com.subtrack.ui.theme.SurfaceSecondary
import com.subtrack.ui.theme.Type
import com.subtrack.ui.theme.Warning
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

@Composable
internal fun Title(text: String) {
    Text(text, style = Type.largeTitle, color = Ink)
}

/** 紧凑排印首页顶栏：左侧大标题，右侧搜索圆钮 + 提醒圆钮（不再常驻占高搜索框）。 */
@Composable
internal fun HomeHeader(
    title: String,
    searchActive: Boolean,
    hasReminderBadge: Boolean,
    onToggleSearch: () -> Unit,
    onBell: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = Type.largeTitle, color = Ink, modifier = Modifier.weight(1f))
        AppleCircleActionButton(
            iconRes = R.drawable.ic_search,
            contentDescription = "搜索订阅",
            onClick = onToggleSearch,
            tinted = searchActive,
        )
        Spacer(Modifier.width(2.dp))
        AppleCircleActionButton(
            iconRes = R.drawable.ic_bell,
            contentDescription = "提醒中心",
            onClick = onBell,
            showBadge = hasReminderBadge,
        )
    }
}

@Composable
internal fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SegmentBg)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_search), null, Modifier.size(16.dp), tint = InkSecondary)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("搜索订阅名称或分类", style = TextStyle(fontSize = 15.sp, color = InkSecondary))
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 15.sp, color = Ink),
                cursorBrush = SolidColor(Accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            Box(
                Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(InkSecondary.copy(alpha = 0.28f))
                    .clickable { onQueryChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Text("×", style = TextStyle(fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
internal fun PermissionBanner(onEnable: () -> Unit, onDismiss: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Warning.copy(alpha = if (SubTrackTheme.colors.isDark) 0.16f else 0.10f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(R.drawable.ic_bell, Warning, 30.dp)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("通知已关闭", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink))
            Text("到期不会提醒你，打开后才会看到", style = TextStyle(fontSize = 12.sp, color = InkSecondary))
        }
        if (onDismiss != null) {
            Text(
                "忽略",
                modifier = Modifier.clickable(onClick = onDismiss).padding(horizontal = 6.dp, vertical = 6.dp),
                style = TextStyle(fontSize = 12.sp, color = InkSecondary),
            )
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(PrimaryAction)
                .clickable(onClick = onEnable)
                .padding(horizontal = 11.dp, vertical = 6.dp),
        ) {
            Text("去开启", style = TextStyle(fontSize = 12.sp, color = OnPrimaryAction, fontWeight = FontWeight.SemiBold))
        }
    }
}

/**
 * 标志性 Apple Wallet 钛金总账主卡：
 * 深邃拉丝金属质感 + 实时分类光谱条 + 本月将扣超大白字 + 底部三栏核心指标。
 */
@Composable
internal fun HeroCard(
    stats: StatsEngine.Snapshot,
    today: LocalDate,
    activeCount: Int,
) {
    val monthEnd = today.with(TemporalAdjusters.lastDayOfMonth())
    val mutedWhite = Color.White.copy(alpha = 0.66f)
    TitaniumCard(corner = 24.dp, padding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${today.monthValue} 月订阅账单",
                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = mutedWhite),
            )
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    "${stats.dueThisMonthCount} 笔待扣",
                    style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White, fontFeatureSettings = "tnum"),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        AmountText(
            text = Money.format(stats.dueThisMonthMinor),
            size = 40,
            weight = FontWeight.Bold,
            color = Color.White,
        )
        Spacer(Modifier.height(4.dp))
        val subNote = buildString {
            append("本月将扣 · 至 ${monthEnd.monthValue}月${monthEnd.dayOfMonth}日")
            if (stats.pendingCount > 0) append(" · 含待确认 ${stats.pendingCount} 项")
            else if (stats.trialCount > 0) append(" · 含试用 ${stats.trialCount} 项")
            else if (stats.oneTimeCount > 0) append(" · 另有买断 ${Money.format(stats.oneTimeTotalMinor)}")
        }
        Text(
            subNote,
            style = TextStyle(
                fontSize = 12.sp,
                color = if (stats.pendingCount > 0) Color(0xFFFFB340) else mutedWhite,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(16.dp))
        CategorySpectrumBar(categories = stats.categories, height = 6.dp)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("预计月均", style = TextStyle(fontSize = 11.sp, color = mutedWhite))
                Spacer(Modifier.height(2.dp))
                AmountText(Money.format(stats.forecastMonthlyMinor), size = 16, weight = FontWeight.SemiBold, color = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text("年度总支出", style = TextStyle(fontSize = 11.sp, color = mutedWhite))
                Spacer(Modifier.height(2.dp))
                AmountText(Money.format(stats.forecastAnnualMinor), size = 16, weight = FontWeight.SemiBold, color = Color.White)
            }
            Column(Modifier.weight(0.65f), horizontalAlignment = Alignment.End) {
                Text("生效中", style = TextStyle(fontSize = 11.sp, color = mutedWhite))
                Spacer(Modifier.height(2.dp))
                Text(
                    "$activeCount 项",
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White, fontFeatureSettings = "tnum"),
                )
            }
        }
    }
}

/** 横向滑动「即将扣费」倒计时票据（Apple Wallet 通行证风格）。 */
@Composable
internal fun UpcomingPassCard(
    sub: Subscription,
    today: LocalDate,
    onClick: () -> Unit,
) {
    val category = Categories.of(sub.categoryId)
    val next = sub.currentChargeDate()
    val days = next?.let { ChronoUnit.DAYS.between(today, it) } ?: 99L
    val urgent = days <= 1L
    val badgeColor = if (urgent) Warning else Accent
    val shape = RoundedCornerShape(18.dp)

    Column(
        Modifier
            .width(150.dp)
            .clip(shape)
            .background(SurfaceSecondary)
            .border(0.75.dp, SubTrackTheme.colors.glassStroke, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(category.iconRes, category.color, 30.dp)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(badgeColor.copy(alpha = if (SubTrackTheme.colors.isDark) 0.22f else 0.13f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    relativeLabel(next, today),
                    style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = badgeColor),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            sub.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            cycleLabel(sub.cycle),
            style = TextStyle(fontSize = 11.sp, color = InkSecondary),
        )
        Spacer(Modifier.height(8.dp))
        AmountText(Money.formatCurrency(sub.priceMinor, sub.currency), size = 18, weight = FontWeight.Bold)
    }
}

@Composable
internal fun EmptyState(onAdd: () -> Unit) {
    GlassCard(corner = 20.dp, padding = PaddingValues(22.dp)) {
        Text("还没有订阅", style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink))
        Spacer(Modifier.height(6.dp))
        Text("记一条，30 秒后你会看到每年花掉多少。", style = TextStyle(fontSize = 14.sp, color = InkSecondary))
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(PrimaryAction)
                .clickable(onClick = onAdd)
                .padding(horizontal = 20.dp, vertical = 11.dp),
        ) {
            Text("新建订阅", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = OnPrimaryAction))
        }
    }
}

/** 紧凑票据式待确认条：高对比黑白主操作 + 保留一键已续费/取消/再说（AC-19）。 */
@Composable
internal fun PendingSection(
    pending: List<Subscription>,
    states: Map<Subscription, SubscriptionDisplayState>,
    onOpen: (Subscription) -> Unit,
    onConfirm: (Subscription) -> Unit,
    onCancel: (Subscription) -> Unit,
    onSnooze: (Subscription) -> Unit,
    onOpenAll: (() -> Unit)? = null,
) {
    val bg = Warning.copy(alpha = if (SubTrackTheme.colors.isDark) 0.14f else 0.09f)
    val border = Warning.copy(alpha = if (SubTrackTheme.colors.isDark) 0.28f else 0.22f)
    val shape = RoundedCornerShape(18.dp)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .border(0.75.dp, border, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_clock), null, tint = Warning, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                com.subtrack.ui.state.DashboardState.pendingLabel(pending.size),
                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Warning),
            )
            Spacer(Modifier.weight(1f))
            if (pending.size > 2 && onOpenAll != null) {
                Text(
                    "查看全部 ›",
                    modifier = Modifier.clickable(onClick = onOpenAll),
                    style = TextStyle(fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium),
                )
            }
        }
        pending.take(2).forEachIndexed { index, sub ->
            if (index > 0) {
                Spacer(Modifier.height(10.dp))
                HairlineDivider()
            }
            Spacer(Modifier.height(10.dp))
            val overdue = (states[sub] as? SubscriptionDisplayState.PendingConfirm)?.overdueDays ?: 0
            val category = Categories.of(sub.categoryId)
            Row(
                Modifier.fillMaxWidth().clickable { onOpen(sub) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CategoryBadge(category.iconRes, category.color, 30.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        sub.name,
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "已过期 $overdue 天 · ${cycleLabel(sub.cycle)}",
                        style = TextStyle(fontSize = 11.sp, color = Warning, fontWeight = FontWeight.Medium),
                    )
                }
                Spacer(Modifier.width(8.dp))
                AmountText(Money.formatCurrency(sub.priceMinor, sub.currency), size = 15, weight = FontWeight.Bold)
            }
            Spacer(Modifier.height(9.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                PendingPill("已续费", primary = true, modifier = Modifier.weight(1.25f)) { onConfirm(sub) }
                PendingPill("取消", primary = false, modifier = Modifier.weight(1f)) { onCancel(sub) }
                PendingPill("再说", primary = false, modifier = Modifier.weight(1f)) { onSnooze(sub) }
            }
        }
    }
}

@Composable
private fun PendingPill(
    label: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (primary) PrimaryAction else SubTrackTheme.colors.pageBg.copy(alpha = 0.85f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = TextStyle(
                fontSize = 12.sp,
                color = if (primary) OnPrimaryAction else Ink,
                fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Medium,
            ),
            maxLines = 1,
        )
    }
}
