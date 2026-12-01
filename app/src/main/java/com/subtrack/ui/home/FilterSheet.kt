package com.subtrack.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.R
import com.subtrack.domain.stats.SubscriptionQuery
import com.subtrack.ui.Categories
import com.subtrack.ui.components.AppleSwitch
import com.subtrack.ui.components.DismissibleOverlay
import com.subtrack.ui.components.SectionHeader
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.InkTertiary
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.SheetBg

/** 高级筛选面板：金额档位 + 分类多选 + 排序 + 包含已结束开关。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    criteria: SubscriptionQuery.Criteria,
    onChange: (SubscriptionQuery.Criteria) -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.activity.compose.BackHandler(enabled = true, onBack = onDismiss)
    DismissibleOverlay(onDismiss = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(SheetBg)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(36.dp, 5.dp).clip(RoundedCornerShape(3.dp)).background(InkTertiary))
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "重置",
                    modifier = Modifier
                        .clickable {
                            onChange(criteria.copy(minMinor = null, maxMinor = null, categoryIds = emptySet()))
                        }
                        .padding(vertical = 6.dp),
                    style = TextStyle(fontSize = 16.sp, color = InkSecondary),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "筛选与排序",
                    style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ink),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "完成",
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 6.dp),
                    style = TextStyle(fontSize = 16.sp, color = Accent, fontWeight = FontWeight.SemiBold),
                )
            }

            Column(Modifier.verticalScroll(rememberScrollState())) {
                Spacer(Modifier.height(18.dp))
                SectionHeader("金额档位")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SubscriptionQuery.PRICE_PRESETS.forEach { (label, min, max) ->
                        FilterCapsuleChip(label, criteria.minMinor == min && criteria.maxMinor == max) {
                            onChange(criteria.copy(minMinor = min, maxMinor = max))
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                SectionHeader("分类")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Categories.all.forEach { cat ->
                        FilterCapsuleChip(cat.name, cat.id in criteria.categoryIds) {
                            val next = if (cat.id in criteria.categoryIds) {
                                criteria.categoryIds - cat.id
                            } else {
                                criteria.categoryIds + cat.id
                            }
                            onChange(criteria.copy(categoryIds = next))
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                SectionHeader("排序")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SubscriptionQuery.SortBy.entries.forEach { s ->
                        FilterCapsuleChip(s.label, criteria.sortBy == s) {
                            onChange(criteria.copy(sortBy = s))
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SegmentBg)
                        .clickable { onChange(criteria.copy(includeEnded = !criteria.includeEnded)) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "包含已取消 / 已过期",
                        style = TextStyle(fontSize = 15.sp, color = Ink),
                        modifier = Modifier.weight(1f),
                    )
                    AppleSwitch(checked = criteria.includeEnded, onCheckedChange = null)
                }
                Spacer(Modifier.height(22.dp))
            }
        }
    }
}

@Composable
private fun FilterCapsuleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) com.subtrack.ui.theme.PrimaryAction else SegmentBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
    ) {
        Text(
            label,
            style = TextStyle(
                fontSize = 13.sp,
                color = if (selected) com.subtrack.ui.theme.OnPrimaryAction else Ink,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
        )
    }
}

/** 紧凑筛选图标钮：融入下划线筛选栏右侧，激活时高对比黑白高亮。 */
@Composable
fun FilterButton(criteria: SubscriptionQuery.Criteria, resultCount: Int, onClick: () -> Unit) {
    val active = criteria.hasAdvancedFilter
    Row(
        Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) com.subtrack.ui.theme.PrimaryAction else SegmentBg)
            .clickable(onClick = onClick)
            .padding(horizontal = if (active) 10.dp else 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.ic_sliders),
            contentDescription = "筛选",
            tint = if (active) com.subtrack.ui.theme.OnPrimaryAction else InkSecondary,
            modifier = Modifier.size(14.dp),
        )
        if (active) {
            Spacer(Modifier.width(4.dp))
            Text(
                "$resultCount",
                style = TextStyle(
                    fontSize = 11.sp,
                    color = com.subtrack.ui.theme.OnPrimaryAction,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
            )
        }
    }
}
