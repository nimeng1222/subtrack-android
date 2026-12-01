package com.subtrack.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.domain.model.BillingCycleType
import com.subtrack.ui.Categories
import com.subtrack.ui.components.CategoryBadge
import com.subtrack.ui.components.SectionHeader
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SegmentBg
import java.time.LocalDate

internal val EditorCycleOptions = listOf(
    BillingCycleType.MONTHLY to "月付",
    BillingCycleType.QUARTERLY to "季付",
    BillingCycleType.SEMIANNUAL to "半年付",
    BillingCycleType.YEARLY to "年付",
    BillingCycleType.WEEKLY to "周付",
    BillingCycleType.BIWEEKLY to "双周付",
    BillingCycleType.FOUR_WEEKLY to "四周付",
    BillingCycleType.CUSTOM_DAYS to "自定义",
    BillingCycleType.ONE_TIME to "一次性",
)

@Composable
internal fun CycleAndDates(
    cycle: BillingCycleType,
    onCycle: (BillingCycleType) -> Unit,
    customDays: String,
    onCustomDays: (String) -> Unit,
    anchor: LocalDate,
    onAnchor: (LocalDate) -> Unit,
    nextCharge: LocalDate,
    onNextCharge: (LocalDate) -> Unit,
    onRecalc: () -> Unit,
    today: LocalDate,
    isNew: Boolean = false,
) {
    var picking by remember { mutableStateOf<String?>(null) }

    SectionHeader("扣费周期")
    Spacer(Modifier.height(8.dp))
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        EditorCycleOptions.forEach { (type, label) ->
            val selected = cycle == type
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) PrimaryAction else SegmentBg)
                    .clickable { onCycle(type) }
                    .padding(horizontal = 15.dp, vertical = 9.dp),
            ) {
                Text(
                    label,
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = if (selected) OnPrimaryAction else Ink,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                )
            }
        }
    }
    if (cycle == BillingCycleType.CUSTOM_DAYS) {
        Spacer(Modifier.height(10.dp))
        FieldSurface {
            Text("自定义周期天数（1-3650）", style = TextStyle(fontSize = 13.sp, color = InkSecondary))
            Spacer(Modifier.height(4.dp))
            BasicTextField(
                value = customDays,
                onValueChange = { onCustomDays(it.filter { c -> c.isDigit() }.take(8)) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 20.sp, color = Ink, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                cursorBrush = SolidColor(Accent),
                modifier = Modifier.fillMaxWidth().testTag("editor-custom-days"),
            )
        }
    }
    Spacer(Modifier.height(18.dp))

    SectionHeader(
        text = "日期",
        trailing = {
            Text(
                "按周期重算",
                modifier = Modifier
                    .testTag("editor-recalc")
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onRecalc() }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                style = TextStyle(fontSize = 13.sp, color = Accent, fontWeight = FontWeight.SemiBold),
            )
        },
    )
    Spacer(Modifier.height(8.dp))
    FieldSurface(padding = 0.dp) {
        DateRowContent(
            label = "开始日期",
            date = anchor,
            onChange = { onAnchor(it) },
            tag = "editor-anchor-date",
            onPickDate = { picking = "anchor" },
        )
        InsetLine()
        DateRowContent(
            label = "下次扣费",
            date = nextCharge,
            onChange = { onNextCharge(it) },
            tag = "editor-next-date",
            highlight = true,
            onPickDate = { picking = "next" },
        )
    }
    Spacer(Modifier.height(6.dp))
    Text(
        if (isNew) "保存时会按开始日期记一笔已付；改日期不会重复记。" else "改了周期或开始日期后，可点右上角按周期重算。",
        style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = InkSecondary),
    )
    Spacer(Modifier.height(18.dp))

    when (picking) {
        "anchor" -> EditorDatePickerDialog(
            title = "选择开始日期",
            initial = anchor,
            today = today,
            allowFuture = false,
            onPick = { onAnchor(it); picking = null },
            onDismiss = { picking = null },
        )
        "next" -> EditorDatePickerDialog(
            title = "选择下次扣费日",
            initial = nextCharge,
            today = today,
            allowFuture = true,
            onPick = { onNextCharge(it); picking = null },
            onDismiss = { picking = null },
        )
    }
}

@Composable
internal fun CategoryPicker(selectedId: String, onPick: (String) -> Unit) {
    SectionHeader("分类")
    Spacer(Modifier.height(8.dp))
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Categories.all.forEach { category ->
            val active = category.id == selectedId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (active) SegmentBg else Color.Transparent)
                    .clickable { onPick(category.id) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                CategoryBadge(category.iconRes, category.color, 34.dp)
                Spacer(Modifier.height(5.dp))
                Text(
                    category.name,
                    style = TextStyle(
                        fontSize = 11.sp,
                        color = if (active) Ink else InkSecondary,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    ),
                )
            }
        }
    }
}
