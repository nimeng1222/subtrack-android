package com.subtrack.ui.editor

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.domain.model.BillingCycleType
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.Separator
import java.time.LocalDate

internal fun validate(
    name: String,
    minor: Long?,
    anchor: LocalDate,
    today: LocalDate,
    cycle: BillingCycleType = BillingCycleType.MONTHLY,
    customDays: Int? = null,
): String? = when {
    name.isBlank() -> "填个名字才能保存"
    name.length > 40 -> "名称最多 40 个字符"
    minor == null || minor < 0L -> "填入有效金额（0~100 亿元）"
    minor > com.subtrack.domain.model.Limits.MAX_PRICE_MINOR -> "金额超出可安全计算的上限"
    anchor.isAfter(today) -> "开始日期不能晚于今天"
    cycle == BillingCycleType.CUSTOM_DAYS &&
        !com.subtrack.domain.model.Limits.isValidCustomCycleDays(customDays) ->
        "自定义天数需在 ${com.subtrack.domain.model.Limits.CUSTOM_CYCLE_DAYS_MIN}" +
            "~${com.subtrack.domain.model.Limits.CUSTOM_CYCLE_DAYS_MAX} 之间"
    else -> null
}

/** 分组卡片内部的日期行：左侧标签 + 右侧严格对齐的 Apple 风格微调器。 */
@Composable
internal fun DateRowContent(
    label: String,
    date: LocalDate,
    onChange: (LocalDate) -> Unit,
    tag: String? = null,
    highlight: Boolean = false,
    onPickDate: (() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = TextStyle(fontSize = 16.sp, color = Ink), modifier = Modifier.weight(1f))
        Stepper(
            text = "${date.year}-${"%02d".format(date.monthValue)}-${"%02d".format(date.dayOfMonth)}",
            onDelta = { onChange(date.plusDays(it)) },
            onOpen = onPickDate,
            highlight = highlight,
            tag = tag,
        )
    }
}

/** 日期微调器：[−] 日期胶囊 [+]，保留 48dp 命中区与固定 208dp 宽严格对齐。 */
@Composable
internal fun Stepper(
    text: String,
    onDelta: (Long) -> Unit,
    onOpen: (() -> Unit)? = null,
    highlight: Boolean = false,
    tag: String? = null,
) {
    val pillBg = if (highlight) Accent.copy(alpha = 0.12f) else SegmentBg
    val pillColor = if (highlight) Accent else Ink
    Row(
        Modifier.width(208.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SegmentBg)
                .clickable { onDelta(-1) }
                .testTag("${tag ?: "stepper"}-minus"),
            contentAlignment = Alignment.Center,
        ) {
            Text("−", style = TextStyle(fontSize = 18.sp, color = Ink, fontWeight = FontWeight.Medium))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp)
                .clip(RoundedCornerShape(10.dp))
                .then(if (onOpen != null) Modifier.background(pillBg).clickable(onClick = onOpen) else Modifier)
                .then(if (tag != null) Modifier.testTag(tag) else Modifier)
                .height(44.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text,
                style = TextStyle(
                    fontSize = 14.sp,
                    color = pillColor,
                    fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
                modifier = Modifier.semantics {
                    if (onOpen != null) contentDescription = "选择日期 $text"
                },
            )
        }
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SegmentBg)
                .clickable { onDelta(1) }
                .testTag("${tag ?: "stepper"}-plus"),
            contentAlignment = Alignment.Center,
        ) {
            Text("＋", style = TextStyle(fontSize = 18.sp, color = Ink, fontWeight = FontWeight.Medium))
        }
    }
}

@Composable
internal fun ToggleRow(title: String, hint: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = TextStyle(fontSize = 16.sp, color = Ink))
            Spacer(Modifier.height(1.dp))
            Text(hint, style = TextStyle(fontSize = 12.sp, color = InkSecondary))
        }
        Spacer(Modifier.width(10.dp))
        IosSwitch(checked, onChange)
    }
}

@Composable
internal fun InsetLine() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp)
            .height(0.5.dp)
            .background(Separator),
    )
}
