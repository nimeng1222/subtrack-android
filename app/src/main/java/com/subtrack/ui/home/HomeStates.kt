package com.subtrack.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.domain.stats.SubscriptionQuery
import com.subtrack.ui.components.GlassCard
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.state.ListFilter
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary

/**
 * 杂志排印风格下划线筛选栏（Direction C）：
 * 取消灰框分段条，改用极简文字 Tab + 2dp 炭黑/纯白激活下划线 + 全宽 0.5dp 发丝基线。
 */
@Composable
internal fun EditorialFilterBar(
    selected: ListFilter,
    onSelect: (ListFilter) -> Unit,
    criteria: SubscriptionQuery.Criteria,
    resultCount: Int,
    onOpenFilter: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Row(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                ListFilter.entries.forEach { filter ->
                    val active = filter == selected
                    Column(
                        Modifier
                            .clickable { onSelect(filter) }
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            filter.label,
                            style = TextStyle(
                                fontSize = 14.sp,
                                color = if (active) Ink else InkSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            ),
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            Modifier
                                .width(22.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(if (active) Ink else Color.Transparent),
                        )
                    }
                }
            }
            Box(Modifier.padding(bottom = 4.dp)) {
                FilterButton(criteria, resultCount, onOpenFilter)
            }
        }
        HairlineDivider()
    }
}

@Composable
internal fun ErrorCard(reason: String, onRetry: () -> Unit) {
    GlassCard(corner = 18.dp, padding = PaddingValues(16.dp)) {
        Text("读取数据出错", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink))
        Spacer(Modifier.height(3.dp))
        Text(reason, style = TextStyle(fontSize = 13.sp, color = InkSecondary))
        Spacer(Modifier.height(10.dp))
        Text(
            "重试",
            modifier = Modifier.clickable(onClick = onRetry),
            style = TextStyle(fontSize = 15.sp, color = Accent, fontWeight = FontWeight.SemiBold),
        )
    }
}

@Composable
internal fun LoadingCard() {
    GlassCard(corner = 18.dp, padding = PaddingValues(16.dp)) {
        Text("正在读取…", style = TextStyle(fontSize = 15.sp, color = InkSecondary))
    }
}

@Composable
internal fun NoMatchCard(hasAdvanced: Boolean, onReset: () -> Unit) {
    GlassCard(corner = 18.dp, padding = PaddingValues(18.dp)) {
        Text(
            if (hasAdvanced) "没有符合条件的订阅" else "没有订阅",
            style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            if (hasAdvanced) "换个条件试试，或者重置筛选" else "点右下角加号记一条",
            style = TextStyle(fontSize = 13.sp, color = InkSecondary),
        )
        if (hasAdvanced) {
            Spacer(Modifier.height(10.dp))
            Text(
                "重置筛选",
                modifier = Modifier.clickable(onClick = onReset),
                style = TextStyle(fontSize = 14.sp, color = Accent, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}
