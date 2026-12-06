package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.status_connecting
import com.ugurbuga.pulse.core.designsystem.generated.resources.status_disconnected
import com.ugurbuga.pulse.core.designsystem.generated.resources.status_live
import com.ugurbuga.pulse.core.designsystem.generated.resources.status_reconnecting
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus

@Composable
fun StatusBadge(
    status: ConnectionStatus,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val dotColor = when (status) {
        is ConnectionStatus.Connected -> themeColors.positive
        is ConnectionStatus.Connecting -> themeColors.textSecondary
        is ConnectionStatus.Reconnecting -> themeColors.primary
        is ConnectionStatus.Error -> themeColors.negative
    }

    val text = when (status) {
        is ConnectionStatus.Connected -> stringResource(Res.string.status_live)
        is ConnectionStatus.Connecting -> stringResource(Res.string.status_connecting)
        is ConnectionStatus.Reconnecting -> stringResource(Res.string.status_reconnecting)
        is ConnectionStatus.Error -> status.message.ifBlank { stringResource(Res.string.status_disconnected) }
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(themeColors.surfaceSecondary)
            .border(1.dp, themeColors.border, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = themeColors.textSecondary,
            fontSize = 11.sp
        )
    }
}

@Preview
@Composable
fun StatusBadgeLivePreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            StatusBadge(status = ConnectionStatus.Connected)
        }
    }
}

@Preview(name = "[DesignSystem] [StatusBadgeConnecting] [Default] [Light]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun StatusBadgeConnectingLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            StatusBadge(status = ConnectionStatus.Connecting)
        }
    }
}
