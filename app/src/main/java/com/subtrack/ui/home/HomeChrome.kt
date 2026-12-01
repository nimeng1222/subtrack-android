package com.subtrack.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.R
import com.subtrack.ui.components.nativeShadow
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SubTrackTheme
import java.time.LocalDate

/**
 * Apple Titanium Editorial 悬浮底栏 + 黑白高对比圆形 `+` 按钮：
 * 左侧极简半透悬浮胶囊 Dock（黑白克制高亮态），右侧独立炭黑/纯白实心圆形 `+` 操作球。
 */
@Composable
fun FloatingTabBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onAdd: (() -> Unit)? = null,
) {
    val colors = SubTrackTheme.colors
    val items = listOf(
        "订阅" to R.drawable.ic_receipt,
        "统计" to R.drawable.ic_chart,
        "AI" to R.drawable.ic_sparkle,
        "设置" to R.drawable.ic_gear,
    )
    val dockShape = RoundedCornerShape(30.dp)
    val shadowColor = if (colors.isDark) 0x85000000 else 0x1A000000

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .nativeShadow(corner = 30.dp, blur = 22.dp, dy = 9.dp, color = shadowColor.toInt())
                .clip(dockShape)
                .background(colors.liquidGlassBg)
                .border(0.75.dp, colors.liquidGlassBorder, dockShape)
                .padding(horizontal = 5.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, (label, icon) ->
                val active = index == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .then(
                            if (active) Modifier.background(colors.liquidActivePill)
                            else Modifier,
                        )
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            painterResource(icon),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = if (active) Ink else InkSecondary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            label,
                            style = TextStyle(
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                color = if (active) Ink else InkSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            ),
                        )
                    }
                }
            }
        }

        if (onAdd != null) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .nativeShadow(corner = 29.dp, blur = 20.dp, dy = 8.dp, color = shadowColor.toInt())
                    .clip(CircleShape)
                    .background(PrimaryAction)
                    .testTag("fab-add")
                    .clickable(onClick = onAdd),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = "新建订阅",
                    tint = OnPrimaryAction,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
    }
}

internal fun cycleLabel(type: com.subtrack.domain.model.BillingCycleType): String = when (type) {
    com.subtrack.domain.model.BillingCycleType.WEEKLY -> "周付"
    com.subtrack.domain.model.BillingCycleType.BIWEEKLY -> "双周付"
    com.subtrack.domain.model.BillingCycleType.FOUR_WEEKLY -> "四周付"
    com.subtrack.domain.model.BillingCycleType.MONTHLY -> "月付"
    com.subtrack.domain.model.BillingCycleType.QUARTERLY -> "季付"
    com.subtrack.domain.model.BillingCycleType.SEMIANNUAL -> "半年付"
    com.subtrack.domain.model.BillingCycleType.YEARLY -> "年付"
    com.subtrack.domain.model.BillingCycleType.CUSTOM_DAYS -> "自定义"
    com.subtrack.domain.model.BillingCycleType.ONE_TIME -> "一次性"
}

internal fun relativeLabel(date: LocalDate?, today: LocalDate): String {
    if (date == null) return "未设置"
    val days = java.time.temporal.ChronoUnit.DAYS.between(today, date)
    return when {
        days < 0 -> "已过期 ${-days} 天"
        days == 0L -> "今天"
        days == 1L -> "明天"
        days in 2..7 -> "$days 天后"
        else -> date.format(java.time.format.DateTimeFormatter.ofPattern("M月d日"))
    }
}
