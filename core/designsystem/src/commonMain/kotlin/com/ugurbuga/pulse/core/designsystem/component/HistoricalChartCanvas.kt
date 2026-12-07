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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.ugurbuga.pulse.core.data.remote.MarketSnapshotApi
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class ChartTimeframe(val pointCount: Int, val interval: String, val label: String) {
    LIVE(50, "1m", "Canlı"),
    DAY_1(48, "30m", "1G"),
    WEEK_1(42, "1h", "1H"),
    MONTH_1(30, "4h", "1A"),
    YEAR_1(365, "1d", "1Y")
}

@Composable
fun ChartTimeframe.rememberLabel(): String {
    return this.label
}

enum class ChartType {
    LINE,
    CANDLESTICK
}

@Composable
fun HistoricalChartCanvas(
    symbol: String,
    currentPrice: Double?,
    liveHistory: List<TickHistoryPoint>,
    dayDiffPercent: Double? = null,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    var selectedTimeframe by remember { mutableStateOf(ChartTimeframe.LIVE) }
    var selectedChartType by remember { mutableStateOf(ChartType.LINE) }

    var ohlcHistory by remember { mutableStateOf<List<TickHistoryPoint>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var touchedIndex by remember { mutableStateOf<Int?>(null) }
    val snapshotApi = remember { MarketSnapshotApi() }

    LaunchedEffect(symbol, selectedTimeframe) {
        touchedIndex = null
        isLoading = true
        withContext(Dispatchers.Default) {
            val interval =
                if (selectedTimeframe == ChartTimeframe.LIVE) "1m" else selectedTimeframe.interval
            val fetched = snapshotApi.fetchOhlcData(
                symbol,
                interval = interval,
                limit = selectedTimeframe.pointCount
            )
            if (fetched.isNotEmpty()) {
                ohlcHistory = fetched.mapNotNull { candle ->
                    val price = listOfNotNull(
                        candle.close,
                        candle.open,
                        candle.high,
                        candle.low
                    ).firstOrNull { it > 0.0 }
                    val timeStr = candle.openTime ?: ""
                    val time = runCatching {
                        if (timeStr.isBlank()) {
                            kotlin.time.Clock.System.now().toEpochMilliseconds()
                        } else {
                            val num = timeStr.toLongOrNull()
                            if (num != null && num > 0L) {
                                if (num < 100000000000L) num * 1000L else num
                            } else {
                                Instant.parse(timeStr).toEpochMilliseconds()
                            }
                        }
                    }.getOrElse { kotlin.time.Clock.System.now().toEpochMilliseconds() }

                    if (price != null && price > 0) {
                        TickHistoryPoint(time, price)
                    } else null
                }.sortedBy { it.timestamp }
            } else {
                ohlcHistory = emptyList()
            }
            isLoading = false
        }
    }

    val decimals =
        if (symbol.contains("JPY") || symbol.contains("XAU") || symbol.contains("XAG") || symbol.contains(
                "BTC"
            ) || symbol.contains("ETH")
        ) 2 else 4

    val history = remember(liveHistory, ohlcHistory, selectedTimeframe) {
        val raw = if (selectedTimeframe == ChartTimeframe.LIVE) {
            if (liveHistory.isNotEmpty()) {
                liveHistory.takeLast(selectedTimeframe.pointCount)
            } else if (ohlcHistory.isNotEmpty()) {
                ohlcHistory
            } else emptyList()
        } else {
            if (ohlcHistory.isNotEmpty()) {
                ohlcHistory
            } else emptyList()
        }

        val sorted = raw.sortedBy { it.timestamp }

        if (sorted.size >= 2) {
            sorted
        } else if (sorted.size == 1) {
            val p = sorted.first()
            listOf(
                TickHistoryPoint(p.timestamp - 60000L, p.price),
                p
            )
        } else {
            val price = currentPrice ?: 0.0
            if (price > 0.0) {
                val now = kotlin.time.Clock.System.now().toEpochMilliseconds()
                listOf(
                    TickHistoryPoint(now - 60000L, price),
                    TickHistoryPoint(now, price)
                )
            } else emptyList()
        }
    }

    val prices = history.map { it.price }
    val minPrice = prices.minOrNull() ?: 0.0
    val maxPrice = prices.maxOrNull() ?: 1.0
    val midPrice = (minPrice + maxPrice) / 2.0
    val priceRange = (maxPrice - minPrice).coerceAtLeast(0.00001)

    val latestPrice = currentPrice ?: prices.lastOrNull() ?: 0.0
    val firstPrice = prices.firstOrNull() ?: latestPrice

    // Color & percent logic: LIVE uses market daily dayDiffPercent change, historical uses first vs last price in timeframe
    val displayPercent = if (selectedTimeframe == ChartTimeframe.LIVE) {
        dayDiffPercent ?: 0.0
    } else {
        val lastP = prices.lastOrNull() ?: 0.0
        val firstP = prices.firstOrNull() ?: 0.0
        if (firstP > 0.0) ((lastP - firstP) / firstP) * 100.0 else 0.0
    }

    val isPositive = displayPercent >= 0.0
    val lineColor = if (isPositive) themeColors.positive else themeColors.negative

    val startTime = history.firstOrNull()?.timestamp?.let { formatExactTimestamp(it) } ?: "—"
    val midTime =
        history.getOrNull(history.size / 2)?.timestamp?.let { formatExactTimestamp(it) } ?: "—"
    val endTime = history.lastOrNull()?.timestamp?.let { formatExactTimestamp(it) } ?: "—"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(themeColors.surface)
            .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = symbol.replace("/", " / "),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatPrice(latestPrice, decimals),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = themeColors.textPrimary
                        )
                        Text(
                            text = formatPercent(displayPercent),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = lineColor
                        )
                    }
                }

                // Line / Candlestick Toggle
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(themeColors.surfaceSecondary)
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ChartType.entries.forEach { type ->
                        val isSelected = selectedChartType == type
                        val bg = if (isSelected) themeColors.primary else Color.Transparent
                        val fg =
                            if (isSelected) themeColors.background else themeColors.textSecondary
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(bg)
                                .clickable { selectedChartType = type }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (type == ChartType.LINE) "Line" else "Candle",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = fg
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tooltip banner (always present in layout with alpha(0f) when not touched to prevent chart jumping)
            val isTouched = touchedIndex != null && touchedIndex!! < history.size
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isTouched) themeColors.surfaceSecondary else Color.Transparent)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                val pt = if (isTouched) history[touchedIndex!!] else TickHistoryPoint(0L, 0.0)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isTouched) 1f else 0f),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tarih: ${formatExactTimestamp(pt.timestamp)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )
                    Text(
                        text = "Kur: ${formatPrice(pt.price, decimals)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Chart Layout with Left Y-Axis Price Column
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Y-Axis Price Column
                Column(
                    modifier = Modifier.height(170.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = formatPrice(maxPrice, decimals),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textSecondary
                    )
                    Text(
                        text = formatPrice(midPrice, decimals),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textSecondary
                    )
                    Text(
                        text = formatPrice(minPrice, decimals),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textSecondary
                    )
                }

                // Chart Canvas Container with Touch Interaction
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(170.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(prices) {
                                detectTapGestures { offset ->
                                    val width = size.width
                                    val stepX =
                                        if (prices.size > 1) width / (prices.size - 1) else width
                                    if (stepX > 0) {
                                        val idx = (offset.x / stepX).roundToInt()
                                            .coerceIn(0, prices.size - 1)
                                        touchedIndex = idx
                                    }
                                }
                            }
                    ) {
                        val width = size.width
                        val height = size.height
                        val stepX = if (prices.size > 1) width / (prices.size - 1) else width

                        val points = prices.mapIndexed { index, price ->
                            val normalizedY = ((price - minPrice) / priceRange).toFloat()
                            Offset(
                                index * stepX,
                                height - (normalizedY * (height - 16.dp.toPx()) + 8.dp.toPx())
                            )
                        }

                        if (selectedChartType == ChartType.LINE) {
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
                                    colors = listOf(
                                        lineColor.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                            drawPath(
                                path = path,
                                color = lineColor,
                                style = Stroke(width = 2.5.dp.toPx())
                            )

                            // Draw point markers for every single data point
                            points.forEach { pt ->
                                drawCircle(
                                    color = lineColor,
                                    radius = 2.5.dp.toPx(),
                                    center = pt
                                )
                            }
                        } else {
                            // Candlestick rendering
                            val candleWidth = max(2.5f, stepX * 0.6f)
                            points.forEachIndexed { i, p ->
                                val price = prices[i]
                                val open = if (i > 0) prices[i - 1] else price
                                val close = price
                                val high = max(open, close) + (priceRange * 0.02)
                                val low = min(open, close) - (priceRange * 0.02)

                                val highY =
                                    height - (((high - minPrice) / priceRange).toFloat() * (height - 16.dp.toPx()) + 8.dp.toPx())
                                val lowY =
                                    height - (((low - minPrice) / priceRange).toFloat() * (height - 16.dp.toPx()) + 8.dp.toPx())
                                val openY =
                                    height - (((open - minPrice) / priceRange).toFloat() * (height - 16.dp.toPx()) + 8.dp.toPx())
                                val closeY =
                                    height - (((close - minPrice) / priceRange).toFloat() * (height - 16.dp.toPx()) + 8.dp.toPx())

                                val candleColor =
                                    if (close >= open) themeColors.positive else themeColors.negative

                                drawLine(
                                    color = candleColor,
                                    start = Offset(p.x, highY),
                                    end = Offset(p.x, lowY),
                                    strokeWidth = 1.5.dp.toPx()
                                )

                                val topBody = min(openY, closeY)
                                val bottomBody = max(openY, closeY)
                                val bodyHeight = max(2f, abs(bottomBody - topBody))

                                drawRect(
                                    color = candleColor,
                                    topLeft = Offset(p.x - candleWidth / 2f, topBody),
                                    size = androidx.compose.ui.geometry.Size(
                                        candleWidth,
                                        bodyHeight
                                    )
                                )
                            }
                        }

                        // Draw Crosshair on Tapped Point
                        if (touchedIndex != null && touchedIndex!! < points.size) {
                            val selectedPt = points[touchedIndex!!]
                            drawLine(
                                color = themeColors.primary,
                                start = Offset(selectedPt.x, 0f),
                                end = Offset(selectedPt.x, height),
                                strokeWidth = 1.5.dp.toPx()
                            )
                            drawCircle(
                                color = themeColors.primary,
                                radius = 4.dp.toPx(),
                                center = selectedPt
                            )
                        }
                    }

                    // Currency Pulse Animated Loading Overlay
                    if (isLoading) {
                        PulseLoading(
                            variant = PulseLoadingVariant.Inline
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Bottom X-Axis Time Labels Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 45.dp), // Offset by left Y-axis width
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = startTime, fontSize = 9.sp, color = themeColors.textSecondary)
                Text(text = midTime, fontSize = 9.sp, color = themeColors.textSecondary)
                Text(text = endTime, fontSize = 9.sp, color = themeColors.textSecondary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Timeframe Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartTimeframe.entries.forEach { timeframe ->
                    val isSelected = selectedTimeframe == timeframe
                    val chipBg =
                        if (isSelected) themeColors.primary else themeColors.surfaceSecondary
                    val chipText =
                        if (isSelected) themeColors.background else themeColors.textSecondary

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(chipBg)
                            .clickable { selectedTimeframe = timeframe }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = timeframe.rememberLabel(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = chipText
                        )
                    }
                }
            }
        }
    }
}

fun formatExactTimestamp(timestamp: Long): String {
    return runCatching {
        val instant = Instant.fromEpochMilliseconds(timestamp)
        val dateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        val day = dateTime.day.toString().padStart(2, '0')
        val month = dateTime.monthNumber.toString().padStart(2, '0')
        val year = dateTime.year
        val hour = dateTime.hour.toString().padStart(2, '0')
        val minute = dateTime.minute.toString().padStart(2, '0')
        val second = dateTime.second.toString().padStart(2, '0')
        "$day.$month.$year $hour:$minute:$second"
    }.getOrDefault("—")
}

@Preview(
    name = "[DesignSystem] [6] [HistoricalChartCanvas] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun HistoricalChartCanvasDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            HistoricalChartCanvas(
                symbol = "USDTRY",
                currentPrice = 34.85,
                liveHistory = emptyList()
            )
        }
    }
}
