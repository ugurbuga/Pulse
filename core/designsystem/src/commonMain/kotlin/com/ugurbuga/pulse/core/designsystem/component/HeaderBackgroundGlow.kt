package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme

@Composable
fun HeaderBackgroundGlow(
    modifier: Modifier = Modifier
) {
    val primaryColor = Color(0xFF8A61)
    val secondaryColor = Color(0xC7E98A)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(600.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(600.dp)
        ) {
            val width = size.width
            val height = size.height

            // Rotate and draw diagonal stripes with equal width (42dp) and full off-screen extension (height * 12f)
            rotate(degrees = 40f, pivot = Offset(width * 0.85f, 0f)) {
                // Stripe 1: Secondary (Neon Lime #D0FF3F) - fully extended off screen
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            secondaryColor.copy(alpha = 1f),
                            secondaryColor.copy(alpha = 1f),
                            secondaryColor.copy(alpha = 0.75f),
                            secondaryColor.copy(alpha = 0.5f),
                            secondaryColor.copy(alpha = 0.25f),
                            secondaryColor.copy(alpha = 0.0f)
                        ),
                        startY = 0f,
                        endY = height * 0.9f
                    ),
                    topLeft = Offset(width * 0.72f, -180f),
                    size = Size(42.dp.toPx(), height * 12f)
                )

                // Stripe 2: Primary (Electric Orange #FF642D) - fully extended off screen
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 1f),
                            primaryColor.copy(alpha = 1f),
                            primaryColor.copy(alpha = 0.75f),
                            primaryColor.copy(alpha = 0.5f),
                            primaryColor.copy(alpha = 0.25f),
                            primaryColor.copy(alpha = 0.0f)
                        ),
                        startY = 0f,
                        endY = height * 0.9f
                    ),
                    topLeft = Offset(width * 0.52f, -180f),
                    size = Size(42.dp.toPx(), height * 12f)
                )
            }
        }
    }
}

@Preview(
    name = "[DesignSystem] [4] [HeaderBackgroundGlow] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun HeaderBackgroundGlowDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(PulseColors.colors.background)
                .height(600.dp)
        ) {
            HeaderBackgroundGlow()
        }
    }
}

@Preview(
    name = "[DesignSystem] [4] [HeaderBackgroundGlow] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun HeaderBackgroundGlowLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .background(PulseColors.colors.background)
                .height(600.dp)
        ) {
            HeaderBackgroundGlow()
        }
    }
}
