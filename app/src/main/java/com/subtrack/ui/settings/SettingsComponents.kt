package com.subtrack.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.ui.components.AmbientBackground
import com.subtrack.ui.components.AppleBackButton
import com.subtrack.ui.components.AppleSwitch
import com.subtrack.ui.components.CategoryBadge
import com.subtrack.ui.components.ChevronIcon
import com.subtrack.ui.components.DismissibleOverlay
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.components.InsetDivider
import com.subtrack.ui.components.nativeShadow
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Danger
import com.subtrack.ui.theme.ElevatedSurface
import com.subtrack.ui.theme.FieldBg
import com.subtrack.ui.theme.GlassStroke
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.InkTertiary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.Separator
import com.subtrack.ui.theme.SheetBg
import com.subtrack.ui.theme.SubTrackTheme
import com.subtrack.ui.theme.Success
import com.subtrack.ui.theme.SurfaceSecondary
import com.subtrack.ui.theme.Type
import com.subtrack.ui.theme.Warning

/**
 * Apple Editorial 设置组件集（无框开放排印）：
 * 纯白/曜石开放画布 + 瑞士 0.5dp 发丝分割线 + 实色方圆徽标 + 黑白高对比主按钮。
 */
internal object SettingsMetrics {
    val pagePadding = 20.dp
    val groupCorner = 16.dp
    val rowIcon = 30.dp
    val rowMinHeight = 56.dp
    /** 有图标的行，分隔线缩进到标题左缘：20 左内边距 + 30 图标 + 13 间距。 */
    val iconRowIndent = 63
    val textRowIndent = 20
    val statusMaxWidth = 168.dp
}

enum class Tone { Neutral, Accent, Success, Warning, Danger, Muted }

@Composable
internal fun toneColor(tone: Tone): Color = when (tone) {
    Tone.Neutral -> InkSecondary
    Tone.Accent -> Accent
    Tone.Success -> Success
    Tone.Warning -> Warning
    Tone.Danger -> Danger
    Tone.Muted -> InkTertiary
}

@Composable
internal fun SettingsPage(
    title: String,
    onBack: (() -> Unit)?,
    listState: LazyListState = rememberLazyListState(),
    listTag: String? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AmbientBackground {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .statusBarsPadding()
                    .padding(
                        start = if (onBack == null) SettingsMetrics.pagePadding else 16.dp,
                        end = SettingsMetrics.pagePadding,
                        top = if (onBack == null) 12.dp else 4.dp,
                    ),
            ) {
                SettingsTopBar(title, onBack)
            }
            if (onBack != null) HairlineDivider()
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .imePadding()
                    .then(if (listTag != null) Modifier.testTag(listTag) else Modifier),
                state = listState,
                contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
            ) {
                item("settings-page-content") {
                    Column(Modifier.fillMaxWidth()) { content() }
                }
            }
            bottomContent?.invoke(this)
        }
    }
}

@Composable
private fun SettingsTopBar(title: String, onBack: (() -> Unit)?) {
    if (onBack == null) {
        Text(
            title,
            style = Type.largeTitle,
            color = Ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
    } else {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppleBackButton(
                label = "返回",
                onClick = onBack,
                tag = "settings-back",
            )
            Spacer(Modifier.width(4.dp))
            Text(
                title,
                style = Type.headline,
                color = Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = Type.caption2.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp),
        color = InkSecondary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp),
    )
}

/** 无框开放式分组：不再套外层盒子，靠紧凑标题与上下发丝线形成清爽排印层次。 */
@Composable
internal fun SettingsGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        if (title != null) SettingsSectionLabel(title)
        HairlineDivider()
        Column(Modifier.fillMaxWidth()) { content() }
        HairlineDivider()
        if (footer != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                footer,
                style = Type.caption.copy(lineHeight = 18.sp),
                color = InkSecondary,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
internal fun SettingsDivider(withIcon: Boolean = true) {
    InsetDivider(if (withIcon) SettingsMetrics.iconRowIndent else SettingsMetrics.textRowIndent)
}

@Composable
internal fun SettingsNavRow(
    icon: Int,
    title: String,
    status: String,
    tone: Tone = Tone.Neutral,
    iconColor: Color = Accent,
    iconBrush: Brush? = null,
    tag: String? = null,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = SettingsMetrics.rowMinHeight)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(icon, iconColor, SettingsMetrics.rowIcon, brush = iconBrush)
        Spacer(Modifier.width(13.dp))
        Text(
            title,
            style = Type.body.copy(fontWeight = FontWeight.Medium),
            color = Ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            status,
            style = Type.footnote,
            color = toneColor(tone),
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = SettingsMetrics.statusMaxWidth),
        )
        Spacer(Modifier.width(7.dp))
        ChevronIcon()
    }
}

@Composable
internal fun SettingsToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    tag: String? = null,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = SettingsMetrics.rowMinHeight)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clickable(enabled = enabled) { onToggle(!checked) }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = Type.body.copy(fontWeight = FontWeight.Medium), color = if (enabled) Ink else InkTertiary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = Type.caption.copy(lineHeight = 17.sp), color = InkSecondary)
            }
        }
        Spacer(Modifier.width(12.dp))
        AppleSwitch(checked = checked, enabled = enabled, onCheckedChange = null)
    }
}

@Composable
internal fun SettingsValueRow(
    title: String,
    value: String,
    tag: String? = null,
    valueColor: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = SettingsMetrics.rowMinHeight)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = Type.body.copy(fontWeight = FontWeight.Medium), color = Ink, modifier = Modifier.weight(1f), maxLines = 2)
        Spacer(Modifier.width(10.dp))
        Text(
            value,
            style = Type.callout,
            color = valueColor ?: InkSecondary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = SettingsMetrics.statusMaxWidth),
        )
        if (onClick != null) {
            Spacer(Modifier.width(7.dp))
            ChevronIcon()
        }
    }
}

enum class ActionStyle { Primary, Secondary, Danger }

@Composable
internal fun SettingsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ActionStyle = ActionStyle.Primary,
    enabled: Boolean = true,
    tag: String? = null,
) {
    val shape = RoundedCornerShape(999.dp)
    val background = when (style) {
        ActionStyle.Primary -> if (enabled) PrimaryAction else PrimaryAction.copy(alpha = 0.22f)
        ActionStyle.Secondary -> if (enabled) SegmentBg else SegmentBg.copy(alpha = 0.45f)
        ActionStyle.Danger -> if (enabled) Danger.copy(alpha = 0.12f) else Danger.copy(alpha = 0.06f)
    }
    val textColor = when (style) {
        ActionStyle.Primary -> if (enabled) OnPrimaryAction else OnPrimaryAction.copy(alpha = 0.65f)
        ActionStyle.Secondary -> if (enabled) Ink else InkTertiary
        ActionStyle.Danger -> if (enabled) Danger else Danger.copy(alpha = 0.5f)
    }
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clip(shape)
            .background(background)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = Type.subhead.copy(fontWeight = FontWeight.SemiBold), color = textColor, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun SettingsTextAction(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tone: Tone = Tone.Neutral,
    tag: String? = null,
) {
    Box(
        Modifier
            .heightIn(min = 44.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = Type.subhead.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) toneColor(tone) else InkTertiary,
            maxLines = 1,
        )
    }
}

@Composable
internal fun SettingsButtonCluster(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
        content()
    }
}

@Composable
internal fun SettingsPaddedContent(
    horizontal: Dp = 20.dp,
    top: Dp = 6.dp,
    bottom: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(start = horizontal, end = horizontal, top = top, bottom = bottom)) {
        content()
    }
}

@Composable
internal fun SettingsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String? = null,
    helper: String? = null,
    error: String? = null,
    secret: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    maxLength: Int = 2048,
    enabled: Boolean = true,
    tag: String? = null,
    singleLine: Boolean = true,
    horizontalPadding: Dp = 20.dp,
) {
    val dangerColor = Danger
    Column(Modifier.fillMaxWidth().padding(horizontal = horizontalPadding, vertical = 8.dp)) {
        Text(label, style = Type.caption.copy(fontWeight = FontWeight.Medium), color = InkSecondary)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (enabled) FieldBg else SegmentBg.copy(alpha = 0.5f))
                .border(
                    width = if (error != null) 1.dp else 0.75.dp,
                    color = if (error != null) dangerColor else GlassStroke,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = value,
                onValueChange = { if (it.length <= maxLength) onValueChange(it) },
                enabled = enabled,
                singleLine = singleLine,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = Type.callout.copy(color = if (enabled) Ink else InkTertiary),
                cursorBrush = SolidColor(Accent),
                modifier = Modifier.fillMaxWidth().then(if (tag != null) Modifier.testTag(tag) else Modifier),
                decorationBox = { inner ->
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, style = Type.callout, color = InkTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    inner()
                },
            )
        }
        if (error != null) {
            Spacer(Modifier.height(5.dp))
            Text(error, style = Type.caption, color = dangerColor)
        } else if (helper != null) {
            Spacer(Modifier.height(5.dp))
            Text(helper, style = Type.caption.copy(lineHeight = 17.sp), color = InkSecondary)
        }
    }
}

@Composable
internal fun SettingsStatusCard(
    tone: Tone,
    title: String,
    body: String,
    action: (@Composable RowScope.() -> Unit)? = null,
) {
    val bg = when (tone) {
        Tone.Warning -> Warning.copy(alpha = if (SubTrackTheme.colors.isDark) 0.14f else 0.09f)
        Tone.Danger -> Danger.copy(alpha = if (SubTrackTheme.colors.isDark) 0.14f else 0.09f)
        else -> SurfaceSecondary
    }
    val stroke = when (tone) {
        Tone.Warning -> Warning.copy(alpha = 0.28f)
        Tone.Danger -> Danger.copy(alpha = 0.28f)
        else -> GlassStroke
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(0.75.dp, stroke, RoundedCornerShape(16.dp))
            .padding(15.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(toneColor(tone)))
            Spacer(Modifier.width(9.dp))
            Text(title, style = Type.subhead.copy(fontWeight = FontWeight.SemiBold), color = Ink, modifier = Modifier.weight(1f))
            action?.let { Row(horizontalArrangement = Arrangement.End, content = it) }
        }
        Spacer(Modifier.height(6.dp))
        Text(body, style = Type.footnote.copy(lineHeight = 19.sp), color = InkSecondary)
    }
}

@Composable
internal fun SettingsHelp(title: String = "帮助与说明", content: @Composable ColumnScope.() -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { open = !open }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = Type.footnote.copy(fontWeight = FontWeight.Medium), color = InkSecondary, modifier = Modifier.weight(1f))
            Text(if (open) "收起" else "展开", style = Type.caption, color = Accent)
        }
        AnimatedVisibility(visible = open) {
            Column(Modifier.fillMaxWidth()) {
                content()
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
internal fun SettingsParagraph(text: String) {
    Text(
        text,
        style = Type.footnote.copy(lineHeight = 20.sp),
        color = InkSecondary,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
internal fun SettingsSegmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val isDark = SubTrackTheme.colors.isDark
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SegmentBg)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, label ->
            val active = index == selected
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .then(
                        if (active && !isDark) {
                            Modifier.nativeShadow(corner = 9.dp, blur = 4.dp, dy = 1.dp, color = 0x16000000)
                        } else Modifier,
                    )
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (active) ElevatedSurface else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = Type.footnote.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                    color = if (active) Ink else InkSecondary,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
internal fun SettingsSheet(
    title: String,
    onDismiss: () -> Unit,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    androidx.activity.compose.BackHandler(enabled = true, onBack = onDismiss)
    DismissibleOverlay(onDismiss = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(SheetBg)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp),
        ) {
            Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(width = 36.dp, height = 4.dp).clip(RoundedCornerShape(2.dp)).background(InkTertiary))
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = Type.title3, color = Ink, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                SettingsTextAction("关闭", onClick = onDismiss, tone = Tone.Accent)
            }
            Spacer(Modifier.height(6.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
            ) { content() }
            if (actions != null) {
                Spacer(Modifier.height(10.dp))
                Column(Modifier.fillMaxWidth()) { actions() }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
internal fun SettingsGap(height: Dp = 10.dp) = Spacer(Modifier.height(height))
