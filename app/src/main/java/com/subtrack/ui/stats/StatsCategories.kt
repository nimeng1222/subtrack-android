package com.subtrack.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.core.money.Money
import com.subtrack.domain.stats.StatsEngine
import com.subtrack.ui.Categories
import com.subtrack.ui.components.AmountText
import com.subtrack.ui.components.InsetDivider
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.SegmentBg
import kotlin.math.min

/** 开放式分类占比区：无外框、超细圆环 + 瑞士发丝排印明细列表。 */
@Composable
internal fun CategoryCard(stats: StatsEngine.Snapshot, total: Long) {
    val trackColor = SegmentBg
    Column(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp)) {
        Text(
            "分类占比",
            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink, letterSpacing = (-0.3).sp),
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(14.dp))

        if (stats.categories.isEmpty()) {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text("暂无生效中的订阅", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium, color = InkSecondary))
                Spacer(Modifier.height(4.dp))
                Text("录入第一项订阅后，这里会显示分类占比。", style = TextStyle(fontSize = 12.sp, color = InkSecondary))
            }
            return
        }

        if (stats.categories.size == 1) {
            Box(Modifier.padding(horizontal = 20.dp)) {
                SingleCategoryBar(stats.categories.first())
            }
            return
        }

        Box(Modifier.fillMaxWidth().height(150.dp).padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 13.dp.toPx()
                val diameter = min(size.width, size.height) - stroke
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                val arcSize = Size(diameter, diameter)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke),
                )
                var start = -90f
                stats.categories.forEach { slice ->
                    val sweep = 360f * slice.basisPoints(total) / 10_000f
                    drawArc(
                        color = Categories.of(slice.categoryId).color,
                        startAngle = start + 2.5f,
                        sweepAngle = (sweep - 5f).coerceAtLeast(1.5f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    start += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AmountText(Money.format(stats.forecastAnnualMinor), size = 21, weight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text("年度合计", style = TextStyle(fontSize = 11.sp, color = InkSecondary))
            }
        }

        Spacer(Modifier.height(14.dp))
        stats.categories.forEachIndexed { index, slice ->
            val category = Categories.of(slice.categoryId)
            val ratio = (slice.basisPoints(total) / 10_000f).coerceIn(0.03f, 1f)
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(category.color))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        category.name,
                        style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${slice.count} 项",
                        style = TextStyle(fontSize = 12.sp, color = InkSecondary),
                        modifier = Modifier.padding(end = 10.dp),
                    )
                    AmountText(Money.format(slice.annualMinor), size = 15, weight = FontWeight.SemiBold)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${"%.1f".format(slice.basisPoints(total) / 100.0)}%",
                        style = TextStyle(fontSize = 12.sp, color = InkSecondary, fontFeatureSettings = "tnum"),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(44.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 19.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(SegmentBg),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(ratio)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(category.color),
                    )
                }
            }
            if (index != stats.categories.lastIndex) InsetDivider(39)
        }
    }
}

@Composable
private fun SingleCategoryBar(slice: StatsEngine.CategorySlice) {
    val category = Categories.of(slice.categoryId)
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(category.color))
            Spacer(Modifier.width(10.dp))
            Text(category.name, style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink), modifier = Modifier.weight(1f))
            AmountText(Money.format(slice.annualMinor), size = 17, weight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(category.color),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "占比 100.0% · ${slice.count} 项（只有一个分类时不画环形图）",
            style = TextStyle(fontSize = 12.sp, color = InkSecondary),
        )
    }
}
