package com.subtrack.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.R
import com.subtrack.domain.stats.StatsEngine
import com.subtrack.ui.Categories
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Chevron
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.PageBg
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.Separator
import com.subtrack.ui.theme.SubTrackTheme
import com.subtrack.ui.theme.Success
import com.subtrack.ui.theme.Warning

/**
 * 极简开放画布（浅色纯白 #FFFFFF / 深色曜石黑 #09090B）。
 */
@Composable
fun AmbientBackground(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(PageBg)) {
        content()
    }
}

/** 原生阴影：仅用于钛金主卡、悬浮 Dock 与 Toast，绝不用于普通表单盒子。 */
fun Modifier.nativeShadow(
    corner: Dp,
    blur: Dp = 18.dp,
    dy: Dp = 8.dp,
    color: Int = 0x1A000000,
): Modifier = drawBehind {
    val paint = Paint().apply {
        this.color = Color.Transparent
        asFrameworkPaint().apply {
            this.color = 0
            setShadowLayer(blur.toPx(), 0f, dy.toPx(), color)
        }
    }
    drawIntoCanvas { canvas ->
        canvas.nativeCanvas.drawRoundRect(
            0f, 0f, size.width, size.height,
            corner.toPx(), corner.toPx(), paint.asFrameworkPaint(),
        )
    }
}

/**
 * Apple Titanium Card 标志性深色钛金主卡：
 * 三段拉丝钛金渐变 + 细腻微光反射光斑 + 1dp 金属顶部高光描边 + 轻浮投影。
 */
@Composable
fun TitaniumCard(
    modifier: Modifier = Modifier,
    corner: Dp = 24.dp,
    padding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = SubTrackTheme.colors
    val shape = RoundedCornerShape(corner)
    val shadow = if (colors.isDark) 0x80000000 else 0x260A0A14
    val baseBrush = Brush.linearGradient(
        colors = listOf(colors.titaniumStart, colors.titaniumMid, colors.titaniumEnd),
        start = Offset.Zero,
        end = Offset(1000f, 700f),
    )
    val rimBrush = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.05f)),
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .nativeShadow(corner = corner, blur = 26.dp, dy = 12.dp, color = shadow.toInt())
            .clip(shape)
            .background(baseBrush)
            .border(1.dp, rimBrush, shape),
    ) {
        // 极柔和的苹果钛金光学反射微光（不做刺眼霓虹）
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF78AAFF).copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(size.width * 0.92f, -size.height * 0.08f),
                    radius = size.width * 0.56f,
                ),
                radius = size.width * 0.56f,
                center = Offset(size.width * 0.92f, -size.height * 0.08f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF34C759).copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.05f, size.height * 1.05f),
                    radius = size.width * 0.48f,
                ),
                radius = size.width * 0.48f,
                center = Offset(size.width * 0.05f, size.height * 1.05f),
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding),
            content = content,
        )
    }
}

/**
 * Apple Card 消费分类光谱条：根据真实订阅分类占比动态分段着色的 6dp 胶囊条。
 */
@Composable
fun CategorySpectrumBar(
    categories: List<StatsEngine.CategorySlice>,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
) {
    val total = categories.sumOf { it.annualMinor }.coerceAtLeast(1L)
    Row(
        modifier = modifier.fillMaxWidth().height(height),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (categories.isEmpty()) {
            Box(
                Modifier
                    .weight(1f)
                    .height(height)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
            )
        } else {
            categories.take(5).forEach { slice ->
                val w = (slice.annualMinor.toFloat() / total.toFloat()).coerceAtLeast(0.06f)
                Box(
                    Modifier
                        .weight(w)
                        .height(height)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Categories.of(slice.categoryId).color),
                )
            }
        }
    }
}

/**
 * 极简边界容器：仅在需要轻微视觉区隔的次级模块使用（纯平表面 + 0.75dp 极细描边，无任何阴影）。
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 18.dp,
    padding: PaddingValues = PaddingValues(16.dp),
    @Suppress("UNUSED_PARAMETER") alpha: Float = 1f,
    @Suppress("UNUSED_PARAMETER") elevation: Dp = 0.dp,
    borderColor: Color? = null,
    backgroundColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = SubTrackTheme.colors
    val shape = RoundedCornerShape(corner)
    val fill = backgroundColor ?: colors.surfaceSecondary
    val stroke = borderColor ?: colors.glassStroke
    Column(
        modifier = modifier
            .clip(shape)
            .background(fill, shape)
            .border(0.75.dp, stroke, shape)
            .padding(padding),
        content = content,
    )
}

/** 实色方圆徽标（Continuous Squircle）。 */
@Composable
fun CategoryBadge(
    iconRes: Int,
    color: Color,
    size: Dp = 36.dp,
    brush: Brush? = null,
) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .then(
                if (brush != null) Modifier.background(brush)
                else Modifier.background(color),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.54f),
        )
    }
}

/** 极简淡底圆形分类徽标（Direction C 杂志排印风列表用）。 */
@Composable
fun EditorialCategoryIcon(
    iconRes: Int,
    color: Color,
    size: Dp = 38.dp,
) {
    val isDark = SubTrackTheme.colors.isDark
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = if (isDark) 0.18f else 0.11f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(size * 0.50f),
        )
    }
}

/** 顶栏圆形轻操作按钮。 */
@Composable
fun AppleCircleActionButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tinted: Boolean = false,
    showBadge: Boolean = false,
    tag: String? = null,
) {
    val colors = SubTrackTheme.colors
    val bg = if (tinted) colors.accent.copy(alpha = if (colors.isDark) 0.20f else 0.11f) else colors.segmentBg
    val tint = if (tinted) colors.accent else colors.ink
    Box(
        modifier = modifier
            .size(42.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(17.dp),
            )
        }
        if (showBadge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 5.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Warning)
                    .border(1.5.dp, PageBg, CircleShape),
            )
        }
    }
}

/** Apple 返回按钮：「‹ 返回」或「‹ 上级页」。 */
@Composable
fun AppleBackButton(
    label: String = "返回",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String? = null,
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_back),
            contentDescription = label,
            modifier = Modifier.size(19.dp),
            tint = Ink,
        )
        Spacer(Modifier.width(2.dp))
        Text(
            label,
            style = TextStyle(fontSize = 16.sp, color = Ink, fontWeight = FontWeight.Medium),
        )
    }
}

/** Apple 开关：51×31dp、系统绿开启态、弹性滑块。 */
@Composable
fun AppleSwitch(
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> Success.copy(alpha = 0.45f)
            !enabled -> SegmentBg.copy(alpha = 0.55f)
            checked -> Success
            else -> SegmentBg
        },
        label = "apple-switch-track",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
        label = "apple-switch-thumb",
    )
    Box(
        modifier = modifier
            .size(51.dp, 31.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(trackColor)
            .then(
                if (onCheckedChange != null) {
                    Modifier.clickable(enabled = enabled) { onCheckedChange(!checked) }
                } else Modifier,
            )
            .padding(2.dp),
    ) {
        Box(
            Modifier
                .offset(x = thumbOffset)
                .size(27.dp)
                .nativeShadow(corner = 14.dp, blur = 4.dp, dy = 1.5.dp, color = 0x26000000)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (enabled) 1f else 0.8f)),
        )
    }
}

/** 杂志排印风格小节标题：紧致加粗、微字距，左侧自然对齐内容。 */
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
                color = InkSecondary,
            ),
        )
        if (trailing != null) {
            Spacer(Modifier.weight(1f))
            trailing()
        }
    }
}

/** 等宽表格金额文本。 */
@Composable
fun AmountText(
    text: String,
    size: Int = 17,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.SemiBold,
    color: Color = Ink,
) {
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontSize = size.sp,
            lineHeight = (size * 1.12f).sp,
            fontWeight = weight,
            letterSpacing = if (size >= 32) (-1.2).sp else if (size >= 22) (-0.6).sp else (-0.3).sp,
            fontFeatureSettings = "tnum",
            color = color,
        ),
    )
}

/** 底部柔滑渐隐。 */
@Composable
fun BottomFade(modifier: Modifier = Modifier, height: Int = 118) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height.dp)
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, PageBg.copy(alpha = 0.88f), PageBg),
                ),
            ),
    )
}

/** 全宽发丝分割线（Direction C 瑞士排印网格）。 */
@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(0.5.dp).background(Separator))
}

/** 内缩发丝分割线。 */
@Composable
fun InsetDivider(startIndent: Int = 52) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = startIndent.dp)
            .height(0.5.dp)
            .background(Separator),
    )
}

@Composable
fun ChevronIcon(size: Dp = 13.dp) {
    Icon(
        painter = painterResource(R.drawable.ic_chevron_right),
        contentDescription = null,
        modifier = Modifier.size(size),
        tint = Chevron,
    )
}
