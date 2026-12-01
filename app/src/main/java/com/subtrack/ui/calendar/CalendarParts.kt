package com.subtrack.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.core.money.Money
import com.subtrack.core.money.sumMoney
import com.subtrack.domain.model.Subscription
import com.subtrack.domain.stats.BillingCalendar
import com.subtrack.ui.components.AmountText
import com.subtrack.ui.components.ChevronIcon
import com.subtrack.ui.components.EditorialCategoryIcon
import com.subtrack.ui.components.InsetDivider
import com.subtrack.ui.home.cycleLabel
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.SubTrackTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
internal fun MonthGrid(
    month: YearMonth,
    bills: Map<LocalDate, BillingCalendar.DayBill>,
    today: LocalDate,
    maxDay: Long,
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
) {
    val firstDay = month.atDay(1)
    val leading = firstDay.dayOfWeek.value - 1
    val days = month.lengthOfMonth()
    val cells = leading + days
    val rows = (cells + 6) / 7

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth()) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEach { w ->
                Text(
                    w,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = InkSecondary),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                for (c in 0 until 7) {
                    val index = r * 7 + c
                    val dayNum = index - leading + 1
                    if (dayNum in 1..days) {
                        val date = month.atDay(dayNum)
                        val bill = bills[date]
                        DayCell(
                            day = dayNum,
                            totalMinor = bill?.totalMinor ?: 0L,
                            heat = BillingCalendar.heatLevel(bill?.totalMinor ?: 0L, maxDay),
                            isToday = date == today,
                            isSelected = date == selected,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelect(date) },
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
internal fun DayCell(
    day: Int,
    totalMinor: Long,
    heat: Int,
    isToday: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = SubTrackTheme.colors
    val fill = when {
        isSelected -> colors.primaryAction
        heat == 0 -> Color.Transparent
        else -> colors.accent.copy(alpha = 0.09f + 0.16f * heat)
    }
    val textColor = when {
        isSelected -> colors.onPrimaryAction
        heat >= 3 -> Color.White
        isToday -> colors.accent
        else -> Ink
    }
    val cellShape = RoundedCornerShape(10.dp)
    Box(
        modifier
            .padding(horizontal = 2.dp)
            .aspectRatio(1f)
            .clip(cellShape)
            .background(fill)
            .then(
                if (isToday && !isSelected) Modifier.border(1.5.dp, colors.ink, cellShape)
                else Modifier,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "$day",
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = if (isToday || isSelected || heat >= 2) FontWeight.Bold else FontWeight.Normal,
                    color = textColor,
                ),
            )
            if (totalMinor > 0) {
                Text(
                    Money.formatCompact(totalMinor),
                    style = TextStyle(
                        fontSize = 8.sp,
                        color = if (isSelected) colors.onPrimaryAction.copy(alpha = 0.85f)
                        else if (heat >= 3) Color.White.copy(alpha = 0.9f) else InkSecondary,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }
        }
    }
}

@Composable
internal fun MonthSummary(month: YearMonth, bills: Map<LocalDate, BillingCalendar.DayBill>) {
    val total = bills.values.sumMoney { it.totalMinor }
    val count = bills.values.sumOf { it.count }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("${month.monthValue} 月共扣", style = TextStyle(fontSize = 12.sp, color = InkSecondary))
            Spacer(Modifier.height(3.dp))
            AmountText(Money.format(total), size = 24, weight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${bills.size} 个扣费日", style = TextStyle(fontSize = 12.sp, color = InkSecondary))
            Spacer(Modifier.height(3.dp))
            Text("$count 笔订阅", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink))
        }
    }
}

@Composable
internal fun DayDetail(
    date: LocalDate,
    subs: List<Subscription>,
    onOpen: (Subscription) -> Unit,
    dayTotalMinor: Long? = null,
) {
    val fmt = DateTimeFormatter.ofPattern("M月d日")
    val headerTotal = dayTotalMinor ?: subs.sumMoney { it.priceMinor }
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(date.format(fmt), style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink))
            Spacer(Modifier.weight(1f))
            Text(
                "${subs.size} 笔 · ${Money.format(headerTotal)}",
                style = TextStyle(fontSize = 12.sp, color = InkSecondary, fontFeatureSettings = "tnum"),
            )
        }
        if (subs.isEmpty()) {
            Text(
                "当天没有扣费订阅",
                style = TextStyle(fontSize = 13.sp, color = InkSecondary),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
        } else {
            subs.forEachIndexed { i, sub ->
                if (i > 0) InsetDivider(68)
                val category = com.subtrack.ui.Categories.of(sub.categoryId)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(sub) }
                        .padding(horizontal = 20.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EditorialCategoryIcon(category.iconRes, category.color, 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(sub.name, style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink))
                        Text(cycleLabel(sub.cycle), style = TextStyle(fontSize = 12.sp, color = InkSecondary))
                    }
                    AmountText(Money.formatCurrency(sub.priceMinor, sub.currency), size = 15, weight = FontWeight.SemiBold)
                    Spacer(Modifier.width(6.dp))
                    ChevronIcon()
                }
            }
        }
    }
}

@Composable
internal fun YearBars(
    year: Int,
    totals: List<Long>,
    activeMonth: Int,
    onPick: (Int) -> Unit,
) {
    val max = totals.maxOrNull() ?: 0L
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text(
            "$year 年月度分布",
            style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink),
        )
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth().height(116.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            totals.forEachIndexed { index, value ->
                val m = index + 1
                val ratio = if (max <= 0) 0f else value.toFloat() / max
                val isActive = m == activeMonth
                Column(
                    Modifier
                        .weight(1f)
                        .clickable { onPick(m) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((6 + 80 * ratio).dp)
                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                            .background(if (isActive) PrimaryAction else SegmentBg),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "$m",
                        style = TextStyle(
                            fontSize = 10.sp,
                            color = if (isActive) Ink else InkSecondary,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        ),
                    )
                }
            }
        }
    }
}
