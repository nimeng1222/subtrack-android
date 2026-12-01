package com.subtrack.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.core.money.Money
import com.subtrack.domain.model.Subscription
import com.subtrack.domain.model.SubscriptionStatus
import com.subtrack.domain.state.SubscriptionDisplayState
import com.subtrack.ui.Categories
import com.subtrack.ui.components.ChevronIcon
import com.subtrack.ui.components.EditorialCategoryIcon
import com.subtrack.ui.components.InsetDivider
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.Warning
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** 无外框开放式订阅清单（Direction C 杂志排印：宽裕留白 + 柔和圆形徽标 + 发丝分隔线）。 */
@Composable
internal fun Rows(
    list: List<Subscription>,
    states: Map<Subscription, SubscriptionDisplayState> = emptyMap(),
    today: LocalDate,
    onOpen: (Subscription) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        list.forEachIndexed { index, sub ->
            SubscriptionRow(sub, states[sub], sub.currentChargeDate(), today, onOpen)
            if (index != list.lastIndex) InsetDivider(70)
        }
    }
}

@Composable
internal fun SubscriptionRow(
    sub: Subscription,
    state: SubscriptionDisplayState?,
    next: LocalDate?,
    today: LocalDate,
    onOpen: (Subscription) -> Unit,
) {
    val category = Categories.of(sub.categoryId)
    val isPending = state is SubscriptionDisplayState.PendingConfirm
    val isPaused = sub.status == SubscriptionStatus.PAUSED
    val isEnded = sub.status == SubscriptionStatus.CANCELED || sub.status == SubscriptionStatus.EXPIRED
    val isUrgent = !isPaused && !isEnded && next != null && ChronoUnit.DAYS.between(today, next) in 0..1

    val subtitle = when {
        isPaused -> "${cycleLabel(sub.cycle)} · 已暂停"
        sub.status == SubscriptionStatus.CANCELED -> "${cycleLabel(sub.cycle)} · 已取消"
        sub.status == SubscriptionStatus.EXPIRED -> "${cycleLabel(sub.cycle)} · 已过期"
        sub.status == SubscriptionStatus.TRIAL -> "试用中 · ${relativeLabel(next, today)}"
        else -> "${cycleLabel(sub.cycle)} · ${relativeLabel(next, today)}"
    }

    val rowAlpha = when {
        isEnded -> 0.50f
        isPaused -> 0.68f
        else -> 1f
    }

    Row(
        Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .clickable { onOpen(sub) }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EditorialCategoryIcon(category.iconRes, category.color, 38.dp)
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(
                sub.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, color = Ink, letterSpacing = (-0.2).sp),
            )
            Text(
                subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = if (isPending || isUrgent) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isPending || isUrgent) Warning else InkSecondary,
                ),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            Money.formatCurrency(sub.priceMinor, sub.currency),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.3).sp,
                fontFeatureSettings = "tnum",
                color = if (isEnded) InkSecondary else Ink,
                textDecoration = if (isEnded) TextDecoration.LineThrough else TextDecoration.None,
            ),
        )
        Spacer(Modifier.width(7.dp))
        ChevronIcon()
    }
}
