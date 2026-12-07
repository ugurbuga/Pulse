package com.ugurbuga.pulse.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.outfit
import org.jetbrains.compose.resources.Font

@Composable
fun PulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val pulseColors = if (darkTheme) DarkPulseColors else LightPulseColors

    val materialColorScheme = if (darkTheme) {
        darkColorScheme(
            primary = pulseColors.primary,
            secondary = pulseColors.secondary,
            background = pulseColors.background,
            surface = pulseColors.surface,
            surfaceVariant = pulseColors.surfaceSecondary,
            onPrimary = pulseColors.background,
            onBackground = pulseColors.textPrimary,
            onSurface = pulseColors.textPrimary,
            onSurfaceVariant = pulseColors.textSecondary,
            outline = pulseColors.border
        )
    } else {
        lightColorScheme(
            primary = pulseColors.primary,
            secondary = pulseColors.secondary,
            background = pulseColors.background,
            surface = pulseColors.surface,
            surfaceVariant = pulseColors.surfaceSecondary,
            onPrimary = pulseColors.background,
            onBackground = pulseColors.textPrimary,
            onSurface = pulseColors.textPrimary,
            onSurfaceVariant = pulseColors.textSecondary,
            outline = pulseColors.border
        )
    }

    val outfitFontFamily = FontFamily(
        Font(Res.font.outfit, FontWeight.Normal),
        Font(Res.font.outfit, FontWeight.Medium),
        Font(Res.font.outfit, FontWeight.SemiBold),
        Font(Res.font.outfit, FontWeight.Bold)
    )

    val pulseTypography = Typography(
        displayLarge = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp
        ),
        displayMedium = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp
        ),
        displaySmall = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        ),
        titleLarge = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp
        ),
        titleMedium = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        ),
        titleSmall = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp
        ),
        bodySmall = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp
        ),
        labelLarge = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        ),
        labelMedium = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp
        ),
        labelSmall = TextStyle(
            fontFamily = outfitFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp
        )
    )

    CompositionLocalProvider(
        LocalPulseColors provides pulseColors
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = pulseTypography,
            content = content
        )
    }
}
