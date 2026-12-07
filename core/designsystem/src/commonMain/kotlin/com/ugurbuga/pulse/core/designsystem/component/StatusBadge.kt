package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus

@Composable
fun StatusBadge(
    status: ConnectionStatus,
    onReconnect: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors

    val statusColor = when (status) {
        is ConnectionStatus.Connected -> themeColors.positive
        is ConnectionStatus.Connecting, is ConnectionStatus.Reconnecting -> Color(0xFFFF9800)
        is ConnectionStatus.Error -> themeColors.negative
    }

    val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(themeColors.surfaceSecondary)
            .border(1.dp, themeColors.border, CircleShape)
            .clickable { onReconnect() },
        contentAlignment = Alignment.Center
    ) {
        // Outer Pulsing Glow Ring
        Box(
            modifier = Modifier
                .size((8 * pulseScale).dp)
                .clip(CircleShape)
                .background(statusColor.copy(alpha = pulseAlpha))
        )

        // Inner Solid Core Dot
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(statusColor)
        )
    }
}

@Preview(
    name = "[DesignSystem] [12] [StatusBadge] [Live]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun StatusBadgeLivePreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            StatusBadge(status = ConnectionStatus.Connected)
        }
    }
}

@Preview(
    name = "[DesignSystem] [12] [StatusBadge] [Connecting]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun StatusBadgeConnectingLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            StatusBadge(status = ConnectionStatus.Connecting)
        }
    }
}
