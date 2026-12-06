package com.ugurbuga.pulse.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class PulseColorScheme(
    val isDark: Boolean,
    val background: Color,
    val backgroundSecondary: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val surfaceTertiary: Color,
    val surfaceSelected: Color,
    val surfaceAccent: Color,
    val primary: Color,
    val secondary: Color,
    val positive: Color,
    val negative: Color,
    val accent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val divider: Color,
    val tagBg: Color,
    val tagText: Color
)

val DarkPulseColors = PulseColorScheme(
    isDark = true,
    background = Color(0xFF171A18),
    backgroundSecondary = Color(0xFF1D211E),
    surface = Color(0xFF222723),
    surfaceSecondary = Color(0xFF292F2A),
    surfaceTertiary = Color(0xFF323932),
    surfaceSelected = Color(0xFF39271F),
    surfaceAccent = Color(0xFF303B1E),
    primary = Color(0xFFFF7040),
    secondary = Color(0xFFD0FF3F),
    positive = Color(0xFF48D99D),
    negative = Color(0xFFFF7474),
    accent = Color(0xFFFFAA58),
    textPrimary = Color(0xFFF5F7F2),
    textSecondary = Color(0xFFA7AEA4),
    border = Color(0xFF343B34),
    divider = Color(0xFF2C332D),
    tagBg = Color(0xFF303B1E),
    tagText = Color(0xFFD0FF3F)
)

val LightPulseColors = PulseColorScheme(
    isDark = false,
    background = Color(0xFFF6F7F4),
    backgroundSecondary = Color(0xFFEEF0EC),
    surface = Color(0xFFFFFFFF),
    surfaceSecondary = Color(0xFFF0F2EE),
    surfaceTertiary = Color(0xFFE8EBE5),
    surfaceSelected = Color(0xFFFFF0E9),
    surfaceAccent = Color(0xFFEDFFC0),
    primary = Color(0xFFFF642D),
    secondary = Color(0xFFD0FF3F),
    positive = Color(0xFF138B60),
    negative = Color(0xFFD94A4A),
    accent = Color(0xFFF28B32),
    textPrimary = Color(0xFF20231F),
    textSecondary = Color(0xFF73786F),
    border = Color(0xFFE1E5DD),
    divider = Color(0xFFEAEDE7),
    tagBg = Color(0xFFEDFFC0),
    tagText = Color(0xFF138B60)
)

val LocalPulseColors = staticCompositionLocalOf { DarkPulseColors }

object PulseColors {
    val colors: PulseColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalPulseColors.current

    val Background: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.background
    val SurfacePanel: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.surface
    val SurfacePanel2: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.surfaceSecondary
    val BorderLine: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.border
    val TextPrimary: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.textPrimary
    val TextMuted: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.textSecondary
    val AccentBlue: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.primary
    val PositiveGreen: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.positive
    val NegativeRed: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.negative
    val StatusBg: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.surfaceSecondary
    val StatusDotDefault: Color @Composable @ReadOnlyComposable get() = LocalPulseColors.current.textSecondary
}
