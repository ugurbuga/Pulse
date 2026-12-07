package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.chart_session_desc
import com.ugurbuga.pulse.core.designsystem.generated.resources.close_btn
import com.ugurbuga.pulse.core.designsystem.generated.resources.highest_price_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.lowest_price_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.point_detail_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.points_live_format
import com.ugurbuga.pulse.core.designsystem.generated.resources.price_mid_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.session_data_desc
import com.ugurbuga.pulse.core.designsystem.generated.resources.tap_for_detail
import com.ugurbuga.pulse.core.designsystem.generated.resources.timestamp_label
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import org.jetbrains.compose.resources.stringResource

@Composable
fun SparklineChartCanvas(
    symbol: String,
    currentPrice: Double?,
    liveHistory: List<TickHistoryPoint>,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    var selectedPoint by remember { mutableStateOf<TickHistoryPoint?>(null) }
    val decimals =
        if (symbol.contains("JPY") || symbol.contains("XAU") || symbol.contains("BTC") || symbol.contains(
                "ETH"
            )
        ) 2 else 4

    val historyPoints = remember(liveHistory, currentPrice) {
        if (liveHistory.isNotEmpty()) {
            liveHistory
        } else if (currentPrice != null) {
            val now = 1700000000000L
            listOf(
                TickHistoryPoint(now - 60000L, currentPrice * 0.995),
                TickHistoryPoint(now - 40000L, currentPrice * 0.998),
                TickHistoryPoint(now - 20000L, currentPrice * 1.002),
                TickHistoryPoint(now, currentPrice)
            )
        } else {
            emptyList()
        }
    }

    val prices = historyPoints.map { it.price }
    val min = prices.minOrNull() ?: currentPrice ?: 0.0
    val max = prices.maxOrNull() ?: currentPrice ?: 1.0
    val range = (max - min).coerceAtLeast(0.00001)

    val isUp = prices.size < 2 || prices.last() >= prices.first()
    val lineColor = if (isUp) themeColors.positive else themeColors.negative

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(themeColors.surfaceSecondary)
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = symbol.replace("/", " / "),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.textPrimary
                )
                Text(
                    text = stringResource(Res.string.points_live_format, historyPoints.size),
                    fontSize = 11.sp,
                    color = themeColors.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Interactive Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .pointerInput(historyPoints) {
                        detectTapGestures { tapOffset ->
                            if (historyPoints.size >= 2) {
                                val width = size.width
                                val stepX = width / (historyPoints.size - 1)
                                val index = (tapOffset.x / stepX)
                                    .toInt()
                                    .coerceIn(0, historyPoints.size - 1)
                                selectedPoint = historyPoints[index]
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    if (historyPoints.size >= 2) {
                        val stepX = width / (historyPoints.size - 1)
                        val points = historyPoints.mapIndexed { index, point ->
                            val normY = ((point.price - min) / range).toFloat()
                            Offset(
                                index * stepX,
                                height - (normY * (height - 8.dp.toPx()) + 4.dp.toPx())
                            )
                        }

                        val path = Path().apply {
                            points.forEachIndexed { i, p ->
                                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(path)
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(lineColor.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 2.5.dp.toPx())
                        )

                        // Highlight selected point if tapped
                        selectedPoint?.let { sel ->
                            val selIndex = historyPoints.indexOf(sel)
                            if (selIndex != -1) {
                                val p = points[selIndex]
                                drawCircle(
                                    color = themeColors.textPrimary,
                                    radius = 5.dp.toPx(),
                                    center = p
                                )
                                drawCircle(color = lineColor, radius = 3.dp.toPx(), center = p)
                            }
                        }
                    }
                }
            }

            // Bottom Min/Max Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${stringResource(Res.string.lowest_price_label)}${
                            formatPrice(
                                min,
                                decimals
                            )
                        }",
                        fontSize = 11.sp,
                        color = themeColors.textSecondary
                    )
                    Text(
                        text = stringResource(Res.string.chart_session_desc),
                        fontSize = 10.sp,
                        color = themeColors.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${stringResource(Res.string.highest_price_label)}${
                            formatPrice(
                                max,
                                decimals
                            )
                        }",
                        fontSize = 11.sp,
                        color = themeColors.textSecondary
                    )
                    Text(
                        text = stringResource(Res.string.tap_for_detail),
                        fontSize = 10.sp,
                        color = themeColors.textSecondary
                    )
                }
            }
        }
    }

    // Chart Point Detail Dialog
    if (selectedPoint != null) {
        ChartPointDetailDialog(
            symbol = symbol,
            point = selectedPoint!!,
            decimals = decimals,
            onDismiss = { selectedPoint = null }
        )
    }
}

@Composable
fun ChartPointDetailDialog(
    symbol: String,
    point: TickHistoryPoint,
    decimals: Int,
    onDismiss: () -> Unit
) {
    val themeColors = PulseColors.colors
    val displayName = symbol.replace("/", " / ")
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = themeColors.surface,
        titleContentColor = themeColors.textPrimary,
        textContentColor = themeColors.textPrimary,
        title = {
            Text(
                text = stringResource(Res.string.point_detail_title, displayName),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = themeColors.border)
                ChartDetailRow(
                    label = stringResource(Res.string.price_mid_label),
                    value = formatPrice(point.price, decimals)
                )
                ChartDetailRow(
                    label = stringResource(Res.string.timestamp_label),
                    value = formatChartTime(point.timestamp)
                )
                HorizontalDivider(color = themeColors.border)
                Text(
                    text = stringResource(Res.string.session_data_desc),
                    fontSize = 11.sp,
                    color = themeColors.textSecondary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.close_btn),
                    color = themeColors.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
fun ChartDetailRow(
    label: String,
    value: String,
    valueColor: Color = PulseColors.colors.textPrimary
) {
    val themeColors = PulseColors.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = themeColors.textSecondary)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

fun formatChartTime(timestamp: Long): String {
    val seconds = (timestamp / 1000) % 86400
    val hours = (seconds / 3600 + 3) % 24
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    val h = hours.toString().padStart(2, '0')
    val m = mins.toString().padStart(2, '0')
    val s = secs.toString().padStart(2, '0')
    return "$h:$m:$s"
}

@Preview(
    name = "[DesignSystem] [11] [SparklineChartCanvas] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun SparklineChartCanvasDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            SparklineChartCanvas(
                symbol = "USDTRY",
                currentPrice = 34.85,
                liveHistory = emptyList()
            )
        }
    }
}

@Preview(
    name = "[DesignSystem] [11] [SparklineChartCanvas] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun SparklineChartCanvasLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            SparklineChartCanvas(
                symbol = "USDTRY",
                currentPrice = 34.85,
                liveHistory = emptyList()
            )
        }
    }
}
