package com.subtrack.domain.stats

import com.subtrack.core.money.sumMoney
import com.subtrack.domain.cycle.CycleEngine
import com.subtrack.domain.model.Subscription
import java.time.LocalDate
import java.time.YearMonth

/**
 * 账单日历（v1.1）：把一年里的每一天映射成"当天要扣多少钱、扣哪几笔"。
 *
 * 为什么单独一个类而不是塞进 StatsEngine：
 * StatsEngine 回答"总共多少"，日历回答"哪一天"，两者的数据形状完全不同
 * （前者是标量，后者是按日分桶的稀疏表）。混在一起会让两边都难读。
 *
 * 复用的是 [CycleEngine.occurrencesBetween] —— 日历不自己算日期，
 * 否则月末锚点（31 号在小月钳制到月末）这条规则会出现第二份实现。
 */
object BillingCalendar {

    /** 一年内某一天的账单。 */
    data class DayBill(
        val date: LocalDate,
        val subscriptions: List<Subscription>,
        private val convertedTotalMinor: Long? = null,
    ) {
        val totalMinor: Long get() = convertedTotalMinor ?: subscriptions.sumMoney { it.priceMinor }
        val count: Int get() = subscriptions.size
    }

    /**
     * 生成 [year] 全年的按日账单，只包含**有扣费**的日期（稀疏表）。
     */
    fun year(
        subs: List<Subscription>,
        year: Int,
        fxRates: Map<String, Long>? = null,
    ): Map<LocalDate, DayBill> {
        val start = LocalDate.of(year, 1, 1)
        val end = LocalDate.of(year, 12, 31)
        return range(subs, start, end, fxRates)
    }

    fun month(
        subs: List<Subscription>,
        yearMonth: YearMonth,
        fxRates: Map<String, Long>? = null,
    ): Map<LocalDate, DayBill> = range(subs, yearMonth.atDay(1), yearMonth.atEndOfMonth(), fxRates)

    private fun range(
        subs: List<Subscription>,
        start: LocalDate,
        end: LocalDate,
        fxRates: Map<String, Long>?,
    ): Map<LocalDate, DayBill> {
        val buckets = LinkedHashMap<LocalDate, MutableList<Subscription>>()

        subs.filter { it.isForecastIncluded }.forEach { sub ->
            // 一次性买断不进入"未来扣费"的日历，它只在买断当天算一次
            if (sub.cycle == com.subtrack.domain.model.BillingCycleType.ONE_TIME) {
                val d = sub.currentChargeDate() ?: sub.anchorDate
                if (!d.isBefore(start) && !d.isAfter(end)) {
                    buckets.getOrPut(d) { mutableListOf() } += sub
                }
                return@forEach
            }

            // 用当前周期游标向前后展开，而不是从 anchor 起算。
            val cursor = sub.currentChargeDate() ?: sub.anchorDate
            val dates = ArrayList<LocalDate>()

            // 向后：从游标推进到窗口结束
            var d: LocalDate? = cursor
            var guard = 0
            while (d != null && !d.isAfter(end) && guard++ < MAX_STEPS) {
                dates += d
                d = CycleEngine.nextOccurrenceAfter(
                    sub.anchorDate, sub.cycle, sub.customCycleDays, d,
                )
            }

            // 向前：从游标回溯到窗口开始（历史月份要看得到）。
            // 关键约束：回溯必须止步于 anchor——订阅在锚点之前根本不存在。
            var back = CycleEngine.previousOccurrenceBefore(
                sub.anchorDate, sub.cycle, sub.customCycleDays, cursor,
            )
            guard = 0
            while (back != null && !back.isBefore(start) && !back.isBefore(sub.anchorDate) &&
                guard++ < MAX_STEPS
            ) {
                dates += back
                back = CycleEngine.previousOccurrenceBefore(
                    sub.anchorDate, sub.cycle, sub.customCycleDays, back,
                )
            }

            dates.asSequence()
                .filter { !it.isBefore(start) && !it.isAfter(end) }
                .distinct()
                .forEach { date -> buckets.getOrPut(date) { mutableListOf() } += sub }
        }

        return buckets
            .toSortedMap()
            .mapValues { (date, list) ->
                val sorted = list.sortedBy { it.name }
                val total = if (fxRates == null) {
                    null
                } else if (FxAmounts.hasOnline(fxRates)) {
                    FxAmounts.display(
                        sorted.fold(java.math.BigInteger.ZERO) { sum, sub ->
                            sum + (FxAmounts.scaled(sub.priceMinor, sub.currency, fxRates) ?: java.math.BigInteger.ZERO)
                        },
                    )
                } else {
                    sorted.sumMoney { sub -> CurrencyConverter.toCnyMinor(sub.priceMinor, sub.currency, fxRates) ?: 0L }
                }
                DayBill(date, sorted, total)
            }
    }

    /** 防御：一天一期的订阅在 5 年窗口内也只有 ~1826 次，超过就当脏数据。 */
    private const val MAX_STEPS = 600

    /** 12 个月各自的总支出（用于日历下方的月度条与趋势图）。 */
    fun monthlyTotals(subs: List<Subscription>, year: Int, fxRates: Map<String, Long>? = null): List<Long> {
        val byDay = year(subs, year, fxRates)
        return (1..12).map { m ->
            byDay.entries.filter { it.key.monthValue == m }.sumMoney { it.value.totalMinor }
        }
    }

    /** 近 [months] 个月的逐月支出，升序（最早的在前）。用于趋势图。 */
    fun recentMonths(
        subs: List<Subscription>,
        today: LocalDate,
        months: Int = 6,
        fxRates: Map<String, Long>? = null,
    ): List<MonthTotal> {
        val list = ArrayList<MonthTotal>(months)
        val current = YearMonth.of(today.year, today.monthValue)
        for (i in months - 1 downTo 0) {
            val ym = current.minusMonths(i.toLong())
            val bills = month(subs, ym, fxRates)
            list += MonthTotal(
                yearMonth = ym,
                totalMinor = bills.values.sumMoney { it.totalMinor },
                count = bills.values.sumOf { it.count },
            )
        }
        return list
    }

    data class MonthTotal(val yearMonth: YearMonth, val totalMinor: Long, val count: Int)

    /**
     * 一天的热度等级 0..4，用于日历格子着色。
     *
     * 用分位数而不是绝对金额：用户订阅单价跨度可能从 6 元到 999 元，
     * 按绝对金额会把大多数格子都归到最低档，热力图就没信息量了。
     */
    fun heatLevel(totalMinor: Long, maxMinor: Long): Int {
        if (totalMinor <= 0L || maxMinor <= 0L) return 0
        val ratio = totalMinor.toDouble() / maxMinor
        return when {
            ratio >= 0.75 -> 4
            ratio >= 0.5 -> 3
            ratio >= 0.25 -> 2
            else -> 1
        }
    }
}
