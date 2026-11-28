package com.subtrack.domain.stats

import com.subtrack.core.money.sumMoney
import com.subtrack.domain.cycle.CycleEngine
import com.subtrack.domain.model.BillingCycleType
import com.subtrack.domain.model.Subscription
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * 本月将扣（现金流口径，AC-36）。
 *
 * 与"预计月均"的区别：这里的金额**不做年化**，只看本月内真的有扣款日的条目，
 * 按面额直接相加。高频周期（周付/双周付/自定义短周期）在本月会扣多次，这里按实际扣款次数累计。
 */
object MonthlyCashflow {

    data class Occurrence(val subscription: Subscription, val date: LocalDate)

    /** 本月内将发生的全部扣款事件（按日期升序）；高频周期可能出现多次。 */
    fun dueOccurrencesThisMonth(
        subs: List<Subscription>,
        today: LocalDate,
        excludePaidKeys: Set<Pair<String, LocalDate>> = emptySet(),
    ): List<Occurrence> {
        val start = today.withDayOfMonth(1)
        val end = today.with(TemporalAdjusters.lastDayOfMonth())
        val out = ArrayList<Occurrence>()
        for (sub in subs) {
            if (!sub.isForecastIncluded) continue
            val first = sub.currentChargeDate() ?: continue
            if (first.isBefore(start) || first.isAfter(end)) continue
            if (sub.cycle == BillingCycleType.ONE_TIME) {
                if ((sub.id to first) !in excludePaidKeys) out += Occurrence(sub, first)
                continue
            }
            var cursor: LocalDate? = first
            var guard = 0
            while (cursor != null && !cursor.isAfter(end) && guard++ < 40) {
                if ((sub.id to cursor) !in excludePaidKeys) out += Occurrence(sub, cursor)
                cursor = CycleEngine.nextOccurrenceAfter(sub.anchorDate, sub.cycle, sub.customCycleDays, cursor)
            }
        }
        return out.sortedWith(compareBy<Occurrence> { it.date }.thenBy { it.subscription.name })
    }

    fun dueThisMonth(subs: List<Subscription>, today: LocalDate): List<Subscription> =
        dueOccurrencesThisMonth(subs, today).map { it.subscription }

    fun dueThisMonthMinor(subs: List<Subscription>, today: LocalDate): Long =
        dueOccurrencesThisMonth(subs, today).sumMoney { it.subscription.priceMinor }

    fun dueThisMonthCount(subs: List<Subscription>, today: LocalDate): Int =
        dueOccurrencesThisMonth(subs, today).size

    /**
     * 本月将扣的折算口径。fxRates 为 null（多币种未启用）时完全按原样相加；
     * 非 null 时逐条折算成人民币，缺汇率的条目**跳过**而不是当人民币硬算——
     * 与 StatsEngine 的口径一致，缺什么币种由 missingRates 单独提示。
     */
    fun dueThisMonthMinor(
        subs: List<Subscription>,
        today: LocalDate,
        fxRates: Map<String, Long>?,
        excludePaidKeys: Set<Pair<String, LocalDate>> = emptySet(),
    ): Long {
        val items = dueOccurrencesThisMonth(subs, today, excludePaidKeys)
        return when (fxRates) {
            null -> items.sumMoney { it.subscription.priceMinor }
            else -> if (FxAmounts.hasOnline(fxRates)) FxAmounts.display(
                items.fold(java.math.BigInteger.ZERO) { sum, occ ->
                    sum + (FxAmounts.scaled(occ.subscription.priceMinor, occ.subscription.currency, fxRates) ?: java.math.BigInteger.ZERO)
                },
            ) else items.sumMoney { occ ->
                CurrencyConverter.toCnyMinor(occ.subscription.priceMinor, occ.subscription.currency, fxRates) ?: 0L
            }
        }
    }
}
