package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus

@Composable
fun PulseHeader(
    connectionStatus: ConnectionStatus,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onReconnect: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Left: /// PULSE Brand Logo
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LogoSlashesCanvas()

            Spacer(modifier = Modifier.width(2.dp))

            Text(
                text = "PULSE",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = themeColors.textPrimary,
                letterSpacing = 1.2.sp
            )
        }

        // 2. Center: Search Field between Logo and Status Badge
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(themeColors.surfaceSecondary)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Ara",
                    tint = themeColors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Varlık ara…",
                            color = themeColors.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = themeColors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(themeColors.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 3. Right: Live Status Badge
        StatusBadge(status = connectionStatus, onReconnect = onReconnect)
    }
}

@Composable
fun LogoSlashesCanvas(
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val colors = listOf(themeColors.primary, themeColors.secondary)

    Canvas(modifier = modifier.size(width = 8.dp, height = 20.dp)) {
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

@Preview(
    name = "[DesignSystem] [10] [PulseHeader] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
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

@Preview(
    name = "[DesignSystem] [10] [PulseHeader] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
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
