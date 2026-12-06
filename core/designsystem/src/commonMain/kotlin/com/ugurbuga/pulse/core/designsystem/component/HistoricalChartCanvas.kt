package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.chart_type_candle
import com.ugurbuga.pulse.core.designsystem.generated.resources.chart_type_line
import com.ugurbuga.pulse.core.designsystem.generated.resources.selected_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.status_live
import org.jetbrains.compose.resources.stringResource
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import androidx.compose.ui.tooling.preview.Preview
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class ChartTimeframe(val pointCount: Int) {
    LIVE(50),
    DAY_1(24),
    WEEK_1(28),
    MONTH_1(30),
    YEAR_1(52)
}

@Composable
fun ChartTimeframe.rememberLabel(): String {
    return when (this) {
        ChartTimeframe.LIVE -> stringResource(Res.string.status_live)
        ChartTimeframe.DAY_1 -> "1D"
        ChartTimeframe.WEEK_1 -> "1W"
        ChartTimeframe.MONTH_1 -> "1M"
        ChartTimeframe.YEAR_1 -> "1Y"
    }
}

enum class ChartType {
    LINE,
    CANDLESTICK
}

@Composable
fun HistoricalChartCanvas(
    symbol: MarketSymbol,
    currentPrice: Double?,
    liveHistory: List<TickHistoryPoint>,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    var selectedTimeframe by remember { mutableStateOf(ChartTimeframe.LIVE) }
    var selectedChartType by remember { mutableStateOf(ChartType.LINE) }
    var selectedPointIndex by remember { mutableStateOf<Int?>(null) }

    val basePrice = currentPrice ?: 34.85
    val chartDataPoints = remember(liveHistory, selectedTimeframe, basePrice) {
        val rawPoints = if (liveHistory.isNotEmpty()) {
            liveHistory.map { it.price }
        } else {
            val count = selectedTimeframe.pointCount
            val step = basePrice * 0.002
            List(count) { i ->
                basePrice + (kotlin.math.sin(i * 0.3) * step * 2) + ((i - count / 2) * step * 0.1)
            }
        }
        rawPoints.mapIndexed { index, price ->
            val timestamp = 1700000000000L + (index * 60000L)
            TickHistoryPoint(timestamp, price)
        }
    }

    val prices = chartDataPoints.map { it.price }
    val minPrice = prices.minOrNull() ?: (basePrice * 0.99)
    val maxPrice = prices.maxOrNull() ?: (basePrice * 1.01)
    val priceRange = (maxPrice - minPrice).coerceAtLeast(0.00001)

    val isUp = prices.size < 2 || prices.last() >= prices.first()
    val trendColor = if (isUp) themeColors.positive else themeColors.negative

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(themeColors.surface)
            .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            // Top Controls: Timeframe & Chart Type Selectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Timeframe Chips
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ChartTimeframe.entries.forEach { tf ->
                        val isSelected = tf == selectedTimeframe
                        val tfLabel = tf.rememberLabel()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) themeColors.primary else themeColors.surfaceSecondary)
                                .clickable {
                                    selectedTimeframe = tf
                                    selectedPointIndex = null
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tfLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else themeColors.textSecondary
                            )
                        }
                    }
                }

                // Chart Type Switcher
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val lineText = stringResource(Res.string.chart_type_line)
                    val candleText = stringResource(Res.string.chart_type_candle)
                    val types = listOf(ChartType.LINE to lineText, ChartType.CANDLESTICK to candleText)
                    types.forEach { (type, label) ->
                        val isSelected = type == selectedChartType
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) themeColors.secondary else themeColors.surfaceSecondary)
                                .clickable { selectedChartType = type }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) themeColors.background else themeColors.textSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selected point readout overlay
            val inspectPoint = selectedPointIndex?.let { idx -> chartDataPoints.getOrNull(idx) }
            val selectedLabelStr = stringResource(Res.string.selected_label)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (inspectPoint != null) "$selectedLabelStr${formatPrice(inspectPoint.price, symbol.decimalDigits)}"
                    else "Anlık Fiyat: ${formatPrice(basePrice, symbol.decimalDigits)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (inspectPoint != null) themeColors.primary else themeColors.textPrimary
                )
                Text(
                    text = if (inspectPoint != null) formatChartTime(inspectPoint.timestamp)
                    else "Aralık: ${formatPrice(minPrice, symbol.decimalDigits)} - ${formatPrice(maxPrice, symbol.decimalDigits)}",
                    fontSize = 11.sp,
                    color = themeColors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .pointerInput(chartDataPoints) {
                            detectTapGestures { offset ->
                                if (chartDataPoints.isNotEmpty() && size.width > 0) {
                                    val idx = ((offset.x / size.width) * (chartDataPoints.size - 1))
                                        .roundToInt()
                                        .coerceIn(0, chartDataPoints.size - 1)
                                    selectedPointIndex = idx
                                }
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height

                    if (chartDataPoints.isNotEmpty()) {
                        val stepX = width / max(1, chartDataPoints.size - 1)

                        if (selectedChartType == ChartType.LINE) {
                            val points = chartDataPoints.mapIndexed { index, point ->
                                val normY = ((point.price - minPrice) / priceRange).toFloat()
                                Offset(index * stepX, height - (normY * (height - 12.dp.toPx()) + 6.dp.toPx()))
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
                                    colors = listOf(trendColor.copy(alpha = 0.35f), Color.Transparent)
                                )
                            )
                            drawPath(
                                path = path,
                                color = trendColor,
                                style = Stroke(width = 3.dp.toPx())
                            )

                            // Highlight selected point
                            selectedPointIndex?.let { idx ->
                                points.getOrNull(idx)?.let { p ->
                                    drawCircle(color = themeColors.textPrimary, radius = 6.dp.toPx(), center = p)
                                    drawCircle(color = trendColor, radius = 3.5.dp.toPx(), center = p)
                                }
                            }
                        } else {
                            // Candlestick rendering simulation
                            val candleWidth = (stepX * 0.6f).coerceAtLeast(3.dp.toPx())
                            chartDataPoints.forEachIndexed { index, point ->
                                val open = point.price * (1.0 + (index % 3 - 1) * 0.001)
                                val close = point.price
                                val high = max(open, close) * 1.002
                                val low = min(open, close) * 0.998

                                val x = index * stepX + (stepX / 2f)
                                val yHigh = height - (((high - minPrice) / priceRange).toFloat() * (height - 12.dp.toPx()) + 6.dp.toPx())
                                val yLow = height - (((low - minPrice) / priceRange).toFloat() * (height - 12.dp.toPx()) + 6.dp.toPx())
                                val yOpen = height - (((open - minPrice) / priceRange).toFloat() * (height - 12.dp.toPx()) + 6.dp.toPx())
                                val yClose = height - (((close - minPrice) / priceRange).toFloat() * (height - 12.dp.toPx()) + 6.dp.toPx())

                                val candleColor = if (close >= open) themeColors.positive else themeColors.negative

                                // Wick
                                drawLine(
                                    color = candleColor,
                                    start = Offset(x, yHigh),
                                    end = Offset(x, yLow),
                                    strokeWidth = 1.5.dp.toPx()
                                )

                                // Body
                                val topBody = min(yOpen, yClose)
                                val bottomBody = max(yOpen, yClose)
                                val bodyHeight = (bottomBody - topBody).coerceAtLeast(2.dp.toPx())
                                drawRect(
                                    color = candleColor,
                                    topLeft = Offset(x - candleWidth / 2f, topBody),
                                    size = Size(candleWidth, bodyHeight)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "[DesignSystem] [HistoricalChartCanvas] [Default] [Dark]", showBackground = true, backgroundColor = 0xFF171A18)
@Composable
fun HistoricalChartCanvasDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            HistoricalChartCanvas(
                symbol = MarketSymbol.USDTRY,
                currentPrice = 34.85,
                liveHistory = emptyList()
            )
        }
    }
}

@Preview(name = "[DesignSystem] [HistoricalChartCanvas] [Default] [Light]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun HistoricalChartCanvasLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            HistoricalChartCanvas(
                symbol = MarketSymbol.USDTRY,
                currentPrice = 34.85,
                liveHistory = emptyList()
            )
        }
    }
}
