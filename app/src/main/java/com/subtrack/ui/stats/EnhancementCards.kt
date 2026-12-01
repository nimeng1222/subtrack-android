package com.subtrack.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.core.money.Money
import com.subtrack.domain.stats.BudgetWatch
import com.subtrack.domain.stats.PriceWatch
import com.subtrack.domain.stats.SubscriptionHealth
import com.subtrack.ui.components.AmountText
import com.subtrack.ui.components.ChevronIcon
import com.subtrack.ui.components.InsetDivider
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.SubTrackTheme
import com.subtrack.ui.theme.Success
import com.subtrack.ui.theme.Warning

/** 开放式排印月度预算进度区。 */
@Composable
fun BudgetCard(status: BudgetWatch.Status, onClick: () -> Unit) {
    val colors = SubTrackTheme.colors
    val fillColor = when {
        status.isOver -> colors.danger
        status.isNearLimit -> Warning
        else -> Success
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        val ratio = status.usedRatio.coerceIn(0.0, 1.0).toFloat()
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("本月预算", style = TextStyle(fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Bold))
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(fillColor.copy(alpha = if (colors.isDark) 0.20f else 0.12f))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                Text(
                    "${(status.usedRatio * 100).toInt()}%",
                    style = TextStyle(fontSize = 12.sp, color = fillColor, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            AmountText(Money.format(status.spentMinor), size = 24, weight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Text(
                "/ ${Money.format(status.budgetMinor)}",
                style = TextStyle(fontSize = 13.sp, color = InkSecondary, fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(SegmentBg),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(ratio)
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(fillColor),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                status.isOver -> "已超支 ${Money.format(-status.remainingMinor)}"
                status.isNearLimit -> "还剩 ${Money.format(status.remainingMinor)}，注意别超"
                else -> "预算健康 · 还剩 ${Money.format(status.remainingMinor)}"
            },
            style = TextStyle(fontSize = 12.sp, color = if (status.isOver) colors.danger else InkSecondary),
        )
    }
}

@Composable
fun PriceChangeCard(
    changes: List<PriceWatch.Change>,
    onOpen: (String) -> Unit,
) {
    if (changes.isEmpty()) return
    Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("价格变化", style = TextStyle(fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Bold))
            Spacer(Modifier.weight(1f))
            Text("${changes.size} 条", style = TextStyle(fontSize = 12.sp, color = InkSecondary))
        }
        changes.take(3).forEachIndexed { index, change ->
            if (index > 0) InsetDivider(20)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(change.subscription.id) }
                    .padding(horizontal = 20.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(change.subscription.name, style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink))
                    Text(
                        "${Money.formatCurrency(change.previousMinor, change.subscription.currency)} → ${Money.formatCurrency(change.currentMinor, change.subscription.currency)}",
                        style = TextStyle(fontSize = 12.sp, color = InkSecondary, fontFeatureSettings = "tnum"),
                    )
                }
                Text(
                    (if (change.isIncrease) "+" else "") + "${change.percent}%",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (change.isIncrease) Warning else Success,
                        fontFeatureSettings = "tnum",
                    ),
                )
                Spacer(Modifier.width(6.dp))
                ChevronIcon()
            }
        }
    }
}

@Composable
fun HealthCard(
    findings: List<SubscriptionHealth.Finding>,
    onOpen: (String) -> Unit,
) {
    if (findings.isEmpty()) return
    Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("订阅体检", style = TextStyle(fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Bold))
            Spacer(Modifier.weight(1f))
            val warns = findings.count { it.severity == SubscriptionHealth.Severity.WARN }
            if (warns > 0) {
                Text("$warns 项需要注意", style = TextStyle(fontSize = 12.sp, color = Warning, fontWeight = FontWeight.SemiBold))
            }
        }
        findings.take(4).forEachIndexed { index, f ->
            if (index > 0) InsetDivider(20)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(f.id) }
                    .padding(horizontal = 20.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (f.severity == SubscriptionHealth.Severity.WARN) Warning else InkSecondary.copy(alpha = 0.4f),
                        ),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(f.title, style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Ink))
                    Text(f.detail, style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = InkSecondary))
                }
                Spacer(Modifier.width(8.dp))
                Text(f.suggestedAction, style = TextStyle(fontSize = 12.sp, color = Accent, fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
fun MissingRateHint(codes: List<String>, onClick: () -> Unit) {
    if (codes.isEmpty()) return
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "还差 ${codes.joinToString("、")} 的汇率",
                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Warning),
            )
            Text("设好汇率才能把这些订阅折算进统计", style = TextStyle(fontSize = 12.sp, color = InkSecondary))
        }
        Text("去设置 ›", style = TextStyle(fontSize = 13.sp, color = Accent, fontWeight = FontWeight.SemiBold))
    }
}
