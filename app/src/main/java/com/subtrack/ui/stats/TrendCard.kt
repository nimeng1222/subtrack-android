package com.subtrack.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.R
import com.subtrack.core.money.Money
import com.subtrack.core.money.sumMoney
import com.subtrack.domain.stats.BillingCalendar
import com.subtrack.ui.components.ChevronIcon
import com.subtrack.ui.components.EditorialCategoryIcon
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.InkTertiary
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.Separator

/** 开放式排印 6 个月趋势柱状图：无外框、虚线网格、右置刻度、当月炭黑/纯白高对比高亮。 */
@Composable
fun TrendCard(
    monthly: List<BillingCalendar.MonthTotal>,
    modifier: Modifier = Modifier,
) {
    val maxTotal = monthly.maxOfOrNull { it.totalMinor } ?: 0L
    val gridColor = Separator

    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "近 6 个月趋势",
                    style = TextStyle(fontSize = 16.sp, color = Ink, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "按当前订阅推算的月度现金流",
                    style = TextStyle(fontSize = 12.sp, color = InkSecondary),
                )
            }
            val sum = monthly.sumMoney { it.totalMinor }
            val avg = if (monthly.isEmpty()) 0L else if (sum == Long.MAX_VALUE) Long.MAX_VALUE else sum / monthly.size
            Column(horizontalAlignment = Alignment.End) {
                Text("月均", style = TextStyle(fontSize = 11.sp, color = InkSecondary))
                Text(
                    Money.format(avg),
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(Modifier.fillMaxWidth().height(126.dp)) {
            Box(Modifier.weight(1f).fillMaxHeight()) {
                Canvas(Modifier.fillMaxSize().padding(top = 14.dp, bottom = 22.dp)) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    listOf(0f, 0.5f, 1f).forEach { frac ->
                        val y = size.height * frac
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f,
                            pathEffect = dash,
                        )
                    }
                }
                Row(
                    Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    monthly.forEachIndexed { index, m ->
                        val isCurrent = index == monthly.lastIndex
                        val ratio = if (maxTotal <= 0) 0f else m.totalMinor.toFloat() / maxTotal
                        Column(
                            Modifier.weight(1f).fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Text(
                                Money.formatCompact(m.totalMinor),
                                style = TextStyle(
                                    fontSize = 9.sp,
                                    color = if (isCurrent) Ink else InkSecondary,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    fontFeatureSettings = "tnum",
                                ),
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth(0.72f)
                                    .height((8 + 76 * ratio).dp)
                                    .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                    .background(if (isCurrent) PrimaryAction else SegmentBg),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "${m.yearMonth.monthValue}月",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    color = if (isCurrent) Ink else InkSecondary,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                ),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            Column(
                Modifier.width(38.dp).fillMaxHeight().padding(top = 8.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                Text(Money.formatCompact(maxTotal), style = axisStyle(InkTertiary), maxLines = 1, textAlign = TextAlign.End)
                Text(Money.formatCompact(maxTotal / 2), style = axisStyle(InkTertiary), maxLines = 1, textAlign = TextAlign.End)
                Text("¥0", style = axisStyle(InkTertiary), maxLines = 1, textAlign = TextAlign.End)
            }
        }
    }
}

private fun axisStyle(color: Color) = TextStyle(
    fontSize = 9.sp,
    color = color,
    fontFeatureSettings = "tnum",
)

/** 开放式账单日历入口行。 */
@Composable
fun CalendarEntry(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EditorialCategoryIcon(R.drawable.ic_calendar, Accent, 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("账单日历", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink))
            Text("按月查看扣费日与 12 个月热度分布", style = TextStyle(fontSize = 12.sp, color = InkSecondary))
        }
        ChevronIcon()
    }
}
