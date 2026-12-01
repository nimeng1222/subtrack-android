package com.subtrack.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.domain.model.Subscription
import com.subtrack.domain.stats.BillingCalendar
import com.subtrack.ui.components.AmbientBackground
import com.subtrack.ui.components.AppleBackButton
import com.subtrack.ui.components.BottomFade
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.home.FloatingTabBar
import com.subtrack.ui.home.Title
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.SegmentBg
import java.time.LocalDate
import java.time.YearMonth

/** 账单日历（开放式极简排印布局）。 */
@Composable
fun CalendarScreen(
    subscriptions: List<Subscription>,
    today: LocalDate,
    onOpen: (Subscription) -> Unit,
    onSelectTab: (Int) -> Unit,
    fxRates: Map<String, Long>? = null,
    onBack: (() -> Unit)? = null,
    onAdd: (() -> Unit)? = null,
) {
    var month by remember { mutableStateOf(YearMonth.of(today.year, today.monthValue)) }
    val bills = remember(subscriptions, month, fxRates) { BillingCalendar.month(subscriptions, month, fxRates) }
    var selected by remember(month) { mutableStateOf<LocalDate?>(null) }

    val yearTotals = remember(subscriptions, month.year, fxRates) {
        BillingCalendar.monthlyTotals(subscriptions, month.year, fxRates)
    }
    val maxDay = bills.values.maxOfOrNull { it.totalMinor } ?: 0L

    AmbientBackground {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.fillMaxSize().statusBarsPadding(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 132.dp),
            ) {
                if (onBack != null) {
                    item {
                        Box(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 16.dp)) {
                            AppleBackButton(
                                label = "统计",
                                onClick = onBack,
                                modifier = Modifier.align(Alignment.CenterStart),
                            )
                            Text(
                                "账单日历",
                                style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ink),
                                modifier = Modifier.align(Alignment.Center),
                            )
                            Text(
                                "今天",
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .clickable {
                                        month = YearMonth.of(today.year, today.monthValue)
                                        selected = null
                                    }
                                    .padding(horizontal = 6.dp, vertical = 10.dp),
                                style = TextStyle(fontSize = 15.sp, color = Accent, fontWeight = FontWeight.SemiBold),
                            )
                        }
                        HairlineDivider()
                    }
                } else {
                    item { Box(Modifier.padding(horizontal = 20.dp)) { Title("账单日历") } }
                }
                item {
                    Spacer(Modifier.height(14.dp))
                    MonthSwitcher(
                        month = month,
                        onPrev = { month = month.minusMonths(1); selected = null },
                        onNext = { month = month.plusMonths(1); selected = null },
                    )
                }
                item {
                    Spacer(Modifier.height(12.dp))
                    MonthGrid(
                        month = month,
                        bills = bills,
                        today = today,
                        maxDay = maxDay,
                        selected = selected,
                        onSelect = { selected = if (selected == it) null else it },
                    )
                    Spacer(Modifier.height(12.dp))
                    HairlineDivider(Modifier.padding(horizontal = 20.dp))
                }
                item {
                    MonthSummary(month, bills)
                    HairlineDivider(Modifier.padding(horizontal = 20.dp))
                }

                selected?.let { date ->
                    item {
                        val dayBill = bills[date]
                        DayDetail(
                            date = date,
                            subs = dayBill?.subscriptions.orEmpty(),
                            dayTotalMinor = dayBill?.totalMinor,
                            onOpen = onOpen,
                        )
                        HairlineDivider(Modifier.padding(horizontal = 20.dp))
                    }
                }

                item {
                    YearBars(month.year, yearTotals, month.monthValue) { m ->
                        month = YearMonth.of(month.year, m)
                        selected = null
                    }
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
private fun MonthSwitcher(
    month: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${month.year} 年 ${month.monthValue} 月",
            style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, letterSpacing = (-0.4).sp),
        )
        Spacer(Modifier.weight(1f))
        CircleArrowButton("‹", onPrev)
        Spacer(Modifier.width(8.dp))
        CircleArrowButton("›", onNext)
    }
}

@Composable
private fun CircleArrowButton(glyph: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(SegmentBg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, style = TextStyle(fontSize = 18.sp, color = Ink, fontWeight = FontWeight.SemiBold))
    }
}
