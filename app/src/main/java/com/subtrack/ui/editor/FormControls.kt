package com.subtrack.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.domain.stats.CurrencyConverter
import com.subtrack.ui.components.AppleSwitch
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.ElevatedSurface
import com.subtrack.ui.theme.GlassStroke
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.InkTertiary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.SurfaceSecondary

/** 极简浅填表单块（纯白/深黑 Sheet 上呈现极淡瓷灰 SurfaceSecondary + 0.75dp 描边）。 */
@Composable
internal fun FieldSurface(
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceSecondary)
            .border(0.75.dp, GlassStroke, shape)
            .padding(padding),
        content = content,
    )
}

@Composable
internal fun androidx.compose.foundation.layout.RowScope.SegmentCell(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .height(32.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (active) ElevatedSurface else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = TextStyle(
                fontSize = 15.sp,
                color = if (active) Ink else InkSecondary,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            ),
        )
    }
}

@Composable
internal fun IosSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    AppleSwitch(checked = checked, onCheckedChange = onChange)
}

private fun currencySymbol(code: String): String = when (code) {
    "CNY", "JPY" -> "¥"
    "USD" -> "$"
    "HKD" -> "HK$"
    "EUR" -> "€"
    "GBP" -> "£"
    "TWD" -> "NT$"
    else -> "$code "
}

/** 开放式居中大金额头 + 币种胶囊（无外框，直接排版在纯净 Sheet 顶部）。 */
@Composable
internal fun AmountField(
    value: String,
    currency: String = "CNY",
    onCurrencyChange: (String) -> Unit = {},
    onChange: (String) -> Unit,
) {
    var pickingCurrency by remember { mutableStateOf(false) }
    val currencyName = CurrencyConverter.nameOf(currency)

    Column(
        Modifier.fillMaxWidth().padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(SegmentBg)
                .clickable { pickingCurrency = !pickingCurrency }
                .padding(horizontal = 13.dp, vertical = 6.dp),
        ) {
            Text(
                "$currency · $currencyName ▾",
                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink),
            )
        }
        if (pickingCurrency) {
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CurrencyConverter.SUPPORTED.forEach { (code, label) ->
                    val active = code == currency
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) PrimaryAction else SegmentBg)
                            .clickable {
                                onCurrencyChange(code)
                                pickingCurrency = false
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            "$code $label",
                            style = TextStyle(
                                fontSize = 12.sp,
                                color = if (active) OnPrimaryAction else Ink,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SegmentBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("其他代码", style = TextStyle(fontSize = 12.sp, color = InkSecondary))
                Spacer(Modifier.width(10.dp))
                BasicTextField(
                    value = currency,
                    onValueChange = { onCurrencyChange(it.uppercase().filter { c -> c.isLetter() }.take(3)) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink),
                    cursorBrush = SolidColor(Accent),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                currencySymbol(currency),
                style = TextStyle(fontSize = 32.sp, color = InkSecondary, fontWeight = FontWeight.Medium),
            )
            Spacer(Modifier.width(4.dp))
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = TextStyle(
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    letterSpacing = (-1.4).sp,
                    fontFeatureSettings = "tnum",
                    textAlign = TextAlign.Start,
                ),
                cursorBrush = SolidColor(Accent),
                modifier = Modifier
                    .width(IntrinsicSize.Min)
                    .testTag("editor-amount"),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                "0.00",
                                maxLines = 1,
                                softWrap = false,
                                style = TextStyle(
                                    fontSize = 42.sp,
                                    color = InkTertiary,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-1.4).sp,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                        inner()
                    }
                },
            )
        }
    }
}

@Composable
internal fun NameField(value: String, onChange: (String) -> Unit) {
    FieldSurface(padding = 14.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("名称", style = TextStyle(fontSize = 15.sp, color = InkSecondary))
            Spacer(Modifier.width(14.dp))
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 16.sp, color = Ink, fontWeight = FontWeight.SemiBold),
                cursorBrush = SolidColor(Accent),
                modifier = Modifier.weight(1f).testTag("editor-name"),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text("如 iCloud+ / ChatGPT Plus", style = TextStyle(fontSize = 16.sp, color = InkTertiary))
                    }
                    inner()
                },
            )
        }
    }
}
