package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus

@Composable
fun PulseHeader(
    connectionStatus: ConnectionStatus,
    onFavoritesClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // /// PULSE Brand Logo with 3 Naturally Slanted Slashes
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LogoSlashesCanvas()

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "PULSE",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = themeColors.textPrimary,
                letterSpacing = 1.5.sp
            )
        }

        // Top-Right Actions: Star Favorites shortcut & Status Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(themeColors.surfaceSecondary)
                    .clickable { onFavoritesClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.StarBorder,
                    contentDescription = "Favoriler",
                    tint = themeColors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            StatusBadge(status = connectionStatus)
        }
    }
}

@Composable
fun LogoSlashesCanvas(
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val colors = listOf(themeColors.primary, themeColors.secondary, themeColors.textPrimary)

    Canvas(modifier = modifier.size(width = 24.dp, height = 20.dp)) {
        val barWidth = 4.dp.toPx()
        val gap = 3.dp.toPx()
        val slantOffset = 6.dp.toPx()

        colors.forEachIndexed { index, color ->
            val startX = index * (barWidth + gap)
            val path = Path().apply {
                moveTo(startX + slantOffset, 0f)
                lineTo(startX + barWidth + slantOffset, 0f)
                lineTo(startX + barWidth, size.height)
                lineTo(startX, size.height)
                close()
            }
            drawPath(path = path, color = color)
        }
    }
}

@Preview(name = "[DesignSystem] [Header] [Default] [Dark]", showBackground = true, backgroundColor = 0xFF171A18)
@Composable
fun HeaderDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(PulseColors.colors.background)
                .padding(16.dp)
        ) {
            PulseHeader(connectionStatus = ConnectionStatus.Connected)
        }
    }
}

@Preview(name = "[DesignSystem] [Header] [Default] [Light]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun HeaderLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .background(PulseColors.colors.background)
                .padding(16.dp)
        ) {
            PulseHeader(connectionStatus = ConnectionStatus.Connected)
        }
    }
}
