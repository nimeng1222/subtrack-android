package com.subtrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.subtrack.R

/**
 * Apple Titanium Editorial 设计 Token（A 钛金卡包 × C 极简排印融合体系）。
 *
 * 彻底抛弃“灰底堆白框”的传统表单皮肤：
 * - 浅色：纯白开放式画布 (#FFFFFF) + 极轻瓷灰控件表面 (#F4F4F6) + 0.5dp 瑞士发丝线 + 深空钛金主卡；
 * - 深色：深邃曜石黑画布 (#09090B) + 微抬暗岩表面 (#141417) + 亮钛金主卡；
 * - 强对比黑白主操作（浅色炭黑按钮 / 深色纯白按钮），苹果蓝仅用于语义链接与焦点，琥珀仅用于到期/待确认。
 */
@Immutable
data class SubTrackColors(
    val pageBg: Color,
    val sky: Color,
    val blueSoft: Color,
    val mint: Color,
    val cyanSoft: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    /** 主交互高对比色（浅色炭黑 / 深色纯白），用于主按钮、激活指示条与悬浮 `+` 球。 */
    val primaryAction: Color,
    val onPrimaryAction: Color,
    /** 苹果系统蓝，用于返回链接、编辑/重算文本动作与聚焦光标。 */
    val accent: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val indigo: Color,
    val teal: Color,
    val pink: Color,
    val chevron: Color,
    val separator: Color,
    /** 局部轻卡片/通行证表面（浅色 #FFFFFF 配细描边，深色 #141417 配细描边）。 */
    val glass: Color,
    /** 极细描边色（0.75dp）。 */
    val glassStroke: Color,
    /** 输入框/次级浅填表面。 */
    val fieldBg: Color,
    /** 分段轨道与次级胶囊底。 */
    val segmentBg: Color,
    /** 浮起滑块表面。 */
    val elevatedSurface: Color,
    /** 弹层 / 对话框不透明主表面。 */
    val sheetBg: Color,
    /** 次级温和表面（横向票据底 / 助手消息底 / 轻区块）。 */
    val surfaceSecondary: Color,
    /** Apple Titanium Card 三段渐变色。 */
    val titaniumStart: Color,
    val titaniumMid: Color,
    val titaniumEnd: Color,
    /** 底部悬浮胶囊 Dock 表面与描边。 */
    val liquidGlassBg: Color,
    val liquidGlassBorder: Color,
    val liquidActivePill: Color,
    val isDark: Boolean,
)

private val LightColors = SubTrackColors(
    pageBg = Color(0xFFFFFFFF),
    sky = Color(0xFF007AFF),
    blueSoft = Color(0xFF5AC8FA),
    mint = Color(0xFF30B0C7),
    cyanSoft = Color(0xFF32ADE6),
    ink = Color(0xFF0A0A0C),
    inkSecondary = Color(0xFF71717A),
    inkTertiary = Color(0xFFA1A1AA),
    primaryAction = Color(0xFF111114),
    onPrimaryAction = Color(0xFFFFFFFF),
    accent = Color(0xFF007AFF),
    success = Color(0xFF34C759),
    warning = Color(0xFFFF9500),
    danger = Color(0xFFFF3B30),
    indigo = Color(0xFF5856D6),
    teal = Color(0xFF30B0C7),
    pink = Color(0xFFFF2D55),
    chevron = Color(0xFFC4C4CC),
    separator = Color(0x14000000),
    glass = Color(0xFFFFFFFF),
    glassStroke = Color(0x14000000),
    fieldBg = Color(0xFFF4F4F6),
    segmentBg = Color(0xFFF2F2F5),
    elevatedSurface = Color(0xFFFFFFFF),
    sheetBg = Color(0xFFFFFFFF),
    surfaceSecondary = Color(0xFFF6F6F8),
    titaniumStart = Color(0xFF1A1B21),
    titaniumMid = Color(0xFF2B2E39),
    titaniumEnd = Color(0xFF121318),
    liquidGlassBg = Color(0xF0FFFFFF),
    liquidGlassBorder = Color(0x17000000),
    liquidActivePill = Color(0xFF0A0A0C).copy(alpha = 0.07f),
    isDark = false,
)

private val DarkColors = SubTrackColors(
    pageBg = Color(0xFF09090B),
    sky = Color(0xFF0A84FF),
    blueSoft = Color(0xFF64D2FF),
    mint = Color(0xFF40CBE0),
    cyanSoft = Color(0xFF5AC8FA),
    ink = Color(0xFFFAFAFA),
    inkSecondary = Color(0xFF8E8E98),
    inkTertiary = Color(0xFF52525B),
    primaryAction = Color(0xFFFAFAFA),
    onPrimaryAction = Color(0xFF09090B),
    accent = Color(0xFF0A84FF),
    success = Color(0xFF30D158),
    warning = Color(0xFFFF9F0A),
    danger = Color(0xFFFF453A),
    indigo = Color(0xFF5E5CE6),
    teal = Color(0xFF40CBE0),
    pink = Color(0xFFFF375F),
    chevron = Color(0xFF52525B),
    separator = Color(0x1AFFFFFF),
    glass = Color(0xFF141417),
    glassStroke = Color(0x1CFFFFFF),
    fieldBg = Color(0xFF1C1C20),
    segmentBg = Color(0xFF1C1C20),
    elevatedSurface = Color(0xFF2C2C32),
    sheetBg = Color(0xFF121215),
    surfaceSecondary = Color(0xFF151519),
    titaniumStart = Color(0xFF23252F),
    titaniumMid = Color(0xFF343847),
    titaniumEnd = Color(0xFF171820),
    liquidGlassBg = Color(0xEB18181C),
    liquidGlassBorder = Color(0x26FFFFFF),
    liquidActivePill = Color(0x22FFFFFF),
    isDark = true,
)

val LocalSubTrackColors = staticCompositionLocalOf { LightColors }

object SubTrackTheme {
    val colors: SubTrackColors
        @Composable get() = LocalSubTrackColors.current
}

// ── 全局主题感知颜色 getter ─────────────────────────────────
val PageBg: Color @Composable get() = SubTrackTheme.colors.pageBg
val Sky: Color @Composable get() = SubTrackTheme.colors.sky
val BlueSoft: Color @Composable get() = SubTrackTheme.colors.blueSoft
val Mint: Color @Composable get() = SubTrackTheme.colors.mint
val CyanSoft: Color @Composable get() = SubTrackTheme.colors.cyanSoft
val Ink: Color @Composable get() = SubTrackTheme.colors.ink
val InkSecondary: Color @Composable get() = SubTrackTheme.colors.inkSecondary
val InkTertiary: Color @Composable get() = SubTrackTheme.colors.inkTertiary
val PrimaryAction: Color @Composable get() = SubTrackTheme.colors.primaryAction
val OnPrimaryAction: Color @Composable get() = SubTrackTheme.colors.onPrimaryAction
val Accent: Color @Composable get() = SubTrackTheme.colors.accent
val Success: Color @Composable get() = SubTrackTheme.colors.success
val Warning: Color @Composable get() = SubTrackTheme.colors.warning
val Danger: Color @Composable get() = SubTrackTheme.colors.danger
val Indigo: Color @Composable get() = SubTrackTheme.colors.indigo
val Teal: Color @Composable get() = SubTrackTheme.colors.teal
val Pink: Color @Composable get() = SubTrackTheme.colors.pink
val Chevron: Color @Composable get() = SubTrackTheme.colors.chevron
val Separator: Color @Composable get() = SubTrackTheme.colors.separator
val GlassFill: Color @Composable get() = SubTrackTheme.colors.glass
val GlassStroke: Color @Composable get() = SubTrackTheme.colors.glassStroke
val FieldBg: Color @Composable get() = SubTrackTheme.colors.fieldBg
val SegmentBg: Color @Composable get() = SubTrackTheme.colors.segmentBg
val ElevatedSurface: Color @Composable get() = SubTrackTheme.colors.elevatedSurface
val SheetBg: Color @Composable get() = SubTrackTheme.colors.sheetBg
val SurfaceSecondary: Color @Composable get() = SubTrackTheme.colors.surfaceSecondary

private val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

const val TABULAR = "tnum"

private fun num(size: Int, line: Int, weight: FontWeight, spacing: Double = -0.3) = TextStyle(
    fontFamily = InterFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp,
    fontFeatureSettings = TABULAR,
)

/** Apple Editorial 排印字阶。 */
object Type {
    val largeTitle = num(32, 38, FontWeight.Bold, -0.8)
    val title2 = num(22, 28, FontWeight.Bold, -0.5)
    val title3 = num(19, 24, FontWeight.SemiBold, -0.35)
    val headline = num(17, 22, FontWeight.SemiBold, -0.25)
    val body = num(16, 22, FontWeight.Normal, -0.2)
    val callout = num(15, 21, FontWeight.Normal, -0.15)
    val subhead = num(14, 20, FontWeight.Normal, -0.1)
    val footnote = num(13, 18, FontWeight.Normal, 0.0)
    val caption = num(12, 16, FontWeight.Normal, 0.0)
    val caption2 = num(11, 14, FontWeight.Medium, 0.25)
    val tabLabel = num(10, 12, FontWeight.SemiBold, 0.05)

    val amountHero = num(40, 44, FontWeight.Bold, -1.4)
    val amountStat = num(19, 23, FontWeight.SemiBold, -0.4)
    val amountRow = num(16, 21, FontWeight.SemiBold, -0.3)

    fun mono(size: Int, weight: FontWeight = FontWeight.Normal) = num(size, (size * 1.18f).toInt(), weight)
}

private val SubTrackTypography = Typography(
    displayLarge = Type.largeTitle,
    headlineMedium = Type.title2,
    titleMedium = Type.headline,
    bodyLarge = Type.body,
    bodyMedium = Type.subhead,
    bodySmall = Type.footnote,
    labelSmall = Type.caption2,
)

private fun scheme(c: SubTrackColors) = if (c.isDark) {
    darkColorScheme(
        primary = c.accent, onPrimary = Color.White,
        background = c.pageBg, onBackground = c.ink,
        surface = c.glass, onSurface = c.ink,
        secondary = c.inkSecondary, error = c.danger,
    )
} else {
    lightColorScheme(
        primary = c.accent, onPrimary = Color.White,
        background = c.pageBg, onBackground = c.ink,
        surface = Color.White, onSurface = c.ink,
        secondary = c.inkSecondary, error = c.danger,
    )
}

@Composable
fun SubTrackTheme(
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(LocalSubTrackColors provides colors) {
        MaterialTheme(
            colorScheme = scheme(colors),
            typography = SubTrackTypography,
            content = content,
        )
    }
}
