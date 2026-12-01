package com.subtrack.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.subtrack.core.money.sumMoney
import com.subtrack.domain.model.Subscription
import com.subtrack.domain.stats.StatsEngine
import com.subtrack.ui.components.AmbientBackground
import com.subtrack.ui.components.AmountText
import com.subtrack.ui.components.BottomFade
import com.subtrack.ui.components.CategorySpectrumBar
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.components.TitaniumCard
import com.subtrack.ui.home.FloatingTabBar
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.Success
import com.subtrack.ui.theme.Type
import com.subtrack.ui.theme.Warning
import java.time.LocalDate

/**
 * 统计页（Apple Titanium Editorial 架构）：
 * 纯白/曜石开放画布 + 顶部钛金年度承诺主卡（内置实时消费光谱条与可点口径明细）+
 * 无外框发丝线分割的预算条、6 个月趋势柱状图与分类占比排行。
 */
@Composable
fun StatsScreen(
    stats: StatsEngine.Snapshot,
    subscriptions: List<Subscription>,
    today: LocalDate,
    insight: StatsEngine.Insight?,
    monthlyTrend: List<com.subtrack.domain.stats.BillingCalendar.MonthTotal>,
    budget: com.subtrack.domain.stats.BudgetWatch.Status?,
    priceChanges: List<com.subtrack.domain.stats.PriceWatch.Change>,
    healthFindings: List<com.subtrack.domain.stats.SubscriptionHealth.Finding>,
    missingRates: List<String>,
    fxRates: Map<String, Long>? = null,
    onOpenSubscription: (String) -> Unit,
    onOpenCurrencySettings: () -> Unit,
    onOpenBreakdown: (StatsEngine.Breakdown) -> Unit,
    onOpenCalendar: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onAdd: (() -> Unit)? = null,
) {
    val total = stats.categories.sumMoney { it.annualMinor }.coerceAtLeast(1L)

    AmbientBackground {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().statusBarsPadding(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 132.dp),
            ) {
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("统计", style = Type.largeTitle, color = Ink, modifier = Modifier.weight(1f))
                        Text(
                            "账单日历 ›",
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onOpenCalendar)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            style = TextStyle(fontSize = 14.sp, color = Accent, fontWeight = FontWeight.SemiBold),
                        )
                    }
                }

                item {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        SummaryCard(stats, subscriptions, today, fxRates, onOpenBreakdown)
                    }
                }

                insight?.let { card ->
                    item {
                        InsightStrip(card)
                        HairlineDivider(Modifier.padding(horizontal = 20.dp))
                    }
                }
                if (stats.oneTimeCount > 0) {
                    item {
                        OneTimeStrip(stats)
                        HairlineDivider(Modifier.padding(horizontal = 20.dp))
                    }
                }
                budget?.let { b ->
                    item {
                        BudgetCard(b) {}
                        HairlineDivider(Modifier.padding(horizontal = 20.dp))
                    }
                }
                if (missingRates.isNotEmpty()) {
                    item {
                        MissingRateHint(missingRates, onOpenCurrencySettings)
                        HairlineDivider(Modifier.padding(horizontal = 20.dp))
                    }
                }
                if (priceChanges.isNotEmpty()) {
                    item {
                        PriceChangeCard(priceChanges, onOpenSubscription)
                        HairlineDivider(Modifier.padding(horizontal = 20.dp))
                    }
                }
                if (healthFindings.isNotEmpty()) {
                    item {
                        HealthCard(healthFindings, onOpenSubscription)
                        HairlineDivider(Modifier.padding(horizontal = 20.dp))
                    }
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    TrendCard(monthlyTrend)
                    HairlineDivider(Modifier.padding(horizontal = 20.dp))
                }

                item {
                    CalendarEntry(onOpenCalendar)
                    HairlineDivider(Modifier.padding(horizontal = 20.dp))
                }

                item {
                    CategoryCard(stats, total)
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
            BottomFade(Modifier.align(Alignment.BottomCenter))
            FloatingTabBar(
                selected = 1,
                onSelect = onSelectTab,
                onAdd = onAdd,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun SummaryCard(
    stats: StatsEngine.Snapshot,
    subscriptions: List<Subscription>,
    today: LocalDate,
    fxRates: Map<String, Long>?,
    onOpenBreakdown: (StatsEngine.Breakdown) -> Unit,
) {
    val mutedWhite = Color.White.copy(alpha = 0.66f)
    TitaniumCard(corner = 24.dp, padding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("年度订阅承诺", style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = mutedWhite))
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable { onOpenBreakdown(StatsEngine.annualBreakdown(subscriptions, fxRates)) }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text("明细 ›", style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White))
            }
        }
        Spacer(Modifier.height(8.dp))
        AmountText(Money.format(stats.forecastAnnualMinor), size = 38, weight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(14.dp))
        CategorySpectrumBar(categories = stats.categories, height = 6.dp)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenBreakdown(StatsEngine.dueBreakdown(subscriptions, today, fxRates)) },
            ) {
                Text("本月将扣 ›", style = TextStyle(fontSize = 11.sp, color = mutedWhite))
                Spacer(Modifier.height(2.dp))
                AmountText(Money.format(stats.dueThisMonthMinor), size = 16, weight = FontWeight.SemiBold, color = Color.White)
            }
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenBreakdown(StatsEngine.monthlyBreakdown(subscriptions, fxRates)) },
            ) {
                Text("预计月均 ›", style = TextStyle(fontSize = 11.sp, color = mutedWhite))
                Spacer(Modifier.height(2.dp))
                AmountText(Money.format(stats.forecastMonthlyMinor), size = 16, weight = FontWeight.SemiBold, color = Color.White)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("近90天实际", style = TextStyle(fontSize = 11.sp, color = mutedWhite))
                Spacer(Modifier.height(2.dp))
                if (stats.actualMonthlyMinor == null) {
                    Text("满90天可核对", style = TextStyle(fontSize = 12.sp, color = mutedWhite))
                } else {
                    AmountText(Money.format(stats.actualMonthlyMinor), size = 16, weight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun InsightStrip(insight: StatsEngine.Insight) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
        Text(
            insight.headline,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (insight.suggestAdd) Warning else Success,
            ),
        )
        Spacer(Modifier.height(2.dp))
        Text(insight.detail, style = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, color = InkSecondary))
    }
}

@Composable
private fun OneTimeStrip(stats: StatsEngine.Snapshot) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("一次性支出", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink))
            Text("${stats.oneTimeCount} 项买断，不参与摊销", style = TextStyle(fontSize = 12.sp, color = InkSecondary))
        }
        AmountText(Money.format(stats.oneTimeTotalMinor), size = 16, weight = FontWeight.SemiBold)
    }
}
