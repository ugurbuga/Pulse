package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme

enum class PulseLoadingVariant {
    FullScreen,
    Inline,
    Compact
}

@Composable
fun PulseLoading(
    modifier: Modifier = Modifier,
    variant: PulseLoadingVariant = PulseLoadingVariant.FullScreen,
    message: String? = null,
    isVisible: Boolean = true
) {
    if (!isVisible) return

    val themeColors = PulseColors.colors
    val infiniteTransition = rememberInfiniteTransition(label = "market_pulse_loading")

    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_progress"
    )

    val primaryWave = themeColors.primary
    val secondaryWave = Color(0xFFD0FF3F) // Neon Lime
    val inactiveWave = themeColors.border

    val (widthDp, heightDp) = when (variant) {
        PulseLoadingVariant.FullScreen -> 160.dp to 56.dp
        PulseLoadingVariant.Inline -> 90.dp to 32.dp
        PulseLoadingVariant.Compact -> 24.dp to 24.dp
    }

    Box(
        modifier = modifier
            .then(
                if (variant != PulseLoadingVariant.Compact) {
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(themeColors.surface.copy(alpha = 0.95f))
                        .border(1.dp, themeColors.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(
                modifier = Modifier
                    .width(widthDp)
                    .height(heightDp)
            ) {
                val w = size.width
                val h = size.height
                val midY = h / 2f

                // Static irregular volatile chart path with increased density of peaks and drops
                val wavePath = Path().apply {
                    moveTo(0f, midY)
                    val points = listOf(
                        0.00f to 0.0f,
                        0.08f to -0.3f,
                        0.16f to 0.4f,
                        0.24f to -0.2f,
                        0.32f to 0.5f,
                        0.40f to -0.4f,
                        0.48f to 0.3f,
                        0.56f to -0.5f,
                        0.64f to 0.2f,
                        0.72f to -0.3f,
                        0.80f to 0.4f,
                        0.88f to -0.2f,
                        0.96f to 0.3f,
                        1.00f to 0.0f
                    )
                    points.forEach { (xRatio, yRatio) ->
                        lineTo(w * xRatio, midY + h * yRatio)
                    }
                }

                // Draw inactive base waveform line
                drawPath(
                    path = wavePath,
                    color = inactiveWave,
                    style = Stroke(width = (if (variant == PulseLoadingVariant.Compact) 1.5.dp else 2.dp).toPx())
                )

                // Draw smooth traveling active highlight wave
                if (variant != PulseLoadingVariant.Compact) {
                    val activeWidth = w * 0.45f
                    val activeLeft = (w + activeWidth) * progress - activeWidth
                    val activeRight = activeLeft + activeWidth

                    drawPath(
                        path = wavePath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                primaryWave,
                                secondaryWave,
                                Color.Transparent
                            ),
                            startX = activeLeft,
                            endX = activeRight
                        ),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }

            if (!message.isNullOrBlank() && variant == PulseLoadingVariant.FullScreen) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = themeColors.textSecondary
                )
            }
        }
    }
}

@Preview(
    name = "[DesignSystem] [14] [PulseLoading] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun PulseLoadingFullScreenPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(24.dp)) {
            PulseLoading(
                variant = PulseLoadingVariant.FullScreen,
                message = "Yükleniyor..."
            )
        }
    }
}

@Preview(
    name = "[DesignSystem] [14] [PulseLoading] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun PulseLoadingLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(24.dp)) {
            PulseLoading(
                variant = PulseLoadingVariant.FullScreen,
                message = "Yükleniyor..."
            )
        }
    }
}
