package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.data.remote.CalendarEventDto
import com.ugurbuga.pulse.core.data.remote.MarketNewsItemDto
import com.ugurbuga.pulse.core.data.remote.MarketSnapshotApi
import com.ugurbuga.pulse.core.designsystem.component.HeaderBackgroundGlow
import com.ugurbuga.pulse.core.designsystem.component.HighLowRangeBar
import com.ugurbuga.pulse.core.designsystem.component.HistoricalChartCanvas
import com.ugurbuga.pulse.core.designsystem.component.formatChartTime
import com.ugurbuga.pulse.core.designsystem.component.formatPercent
import com.ugurbuga.pulse.core.designsystem.component.formatPrice
import com.ugurbuga.pulse.core.designsystem.component.parseFormattedNumber
import com.ugurbuga.pulse.core.designsystem.component.sanitizeNumberInput
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.ask_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.back
import com.ugurbuga.pulse.core.designsystem.generated.resources.bid_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.code_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.data_source
import com.ugurbuga.pulse.core.designsystem.generated.resources.data_source_value
import com.ugurbuga.pulse.core.designsystem.generated.resources.depth_spread
import com.ugurbuga.pulse.core.designsystem.generated.resources.economic_calendar
import com.ugurbuga.pulse.core.designsystem.generated.resources.last_updated
import com.ugurbuga.pulse.core.designsystem.generated.resources.live_calculator
import com.ugurbuga.pulse.core.designsystem.generated.resources.live_price
import com.ugurbuga.pulse.core.designsystem.generated.resources.market_status
import com.ugurbuga.pulse.core.designsystem.generated.resources.open_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.precision_format
import com.ugurbuga.pulse.core.designsystem.generated.resources.precision_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.spread_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.symbol_details
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

@Composable
fun InstrumentDetailScreen(
    symbol: String,
    tick: CurrencyTick?,
    history: List<TickHistoryPoint>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBackClick()
    }

    val themeColors = PulseColors.colors
    val scrollState = rememberScrollState()

    var newsList by remember { mutableStateOf<List<MarketNewsItemDto>>(emptyList()) }
    var calendarList by remember { mutableStateOf<List<CalendarEventDto>>(emptyList()) }
    var selectedNews by remember { mutableStateOf<MarketNewsItemDto?>(null) }
    val snapshotApi = remember { MarketSnapshotApi() }

    LaunchedEffect(symbol) {
        withContext(Dispatchers.Default) {
            newsList = snapshotApi.fetchMarketNews(symbol)
            calendarList = snapshotApi.fetchCalendarEvents()
        }
    }

    val currentMid = tick?.mid ?: 1.0
    val dayDiff = tick?.dayDiffPercent ?: 0.0
    val isPositive = dayDiff >= 0
    val changeColor = if (isPositive) themeColors.positive else themeColors.negative
    val arrowPrefix = if (isPositive) "▲ " else "▼ "
    val decimals =
        if (symbol.contains("JPY") || symbol.contains("XAU") || symbol.contains("BTC") || symbol.contains(
                "ETH"
            )
        ) 2 else 4

    val prices = history.map { it.price }
    val lowPrice = prices.minOrNull() ?: (currentMid * 0.99)
    val highPrice = prices.maxOrNull() ?: (currentMid * 1.01)

    val bid = tick?.bid ?: (currentMid * 0.9995)
    val ask = tick?.ask ?: (currentMid * 1.0005)
    val spread = ask - bid

    val historyPrices = history.map { it.price }
    val sma20 =
        if (historyPrices.size >= 5) historyPrices.takeLast(20.coerceAtMost(historyPrices.size))
            .average() else null
    val sma50 =
        if (historyPrices.size >= 10) historyPrices.takeLast(50.coerceAtMost(historyPrices.size))
            .average() else null
    val rsi14 = if (historyPrices.size >= 3) {
        val changes = historyPrices.takeLast(15.coerceAtMost(historyPrices.size))
            .zipWithNext { a, b -> b - a }
        val gains =
            changes.filter { it > 0 }.map { it }.average().let { if (it.isNaN()) 0.0 else it }
        val losses =
            changes.filter { it < 0 }.map { -it }.average().let { if (it.isNaN()) 0.0001 else it }
        val rs = gains / losses.coerceAtLeast(0.00001)
        (100.0 - (100.0 / (1.0 + rs))).coerceIn(0.0, 100.0)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
            .statusBarsPadding()
    ) {
        HeaderBackgroundGlow(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(themeColors.surfaceSecondary)
                        .clickable { onBackClick() }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.back),
                        tint = themeColors.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = symbol.replace("/", " / "),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )
                    Text(
                        text = symbol,
                        fontSize = 11.sp,
                        color = themeColors.textSecondary
                    )
                }

                Spacer(modifier = Modifier.width(36.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Price Card Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(themeColors.surface)
                    .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formatPrice(tick?.mid, decimals),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.textPrimary,
                            letterSpacing = (-1.0).sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(changeColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "$arrowPrefix${formatPercent(tick?.dayDiffPercent)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = changeColor
                            )
                        }
                        Text(
                            text = stringResource(Res.string.live_price),
                            fontSize = 11.sp,
                            color = themeColors.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 24h High / Low Range Bar
                    HighLowRangeBar(
                        currentPrice = currentMid,
                        lowPrice = lowPrice,
                        highPrice = highPrice,
                        decimalDigits = decimals
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Historical Chart with Timeframe Switcher & Candlestick Support
            HistoricalChartCanvas(
                symbol = symbol,
                currentPrice = currentMid,
                liveHistory = history,
                dayDiffPercent = tick?.dayDiffPercent
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Live Bid/Ask Spread Depth Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(themeColors.surface)
                    .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(Res.string.depth_spread),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                stringResource(Res.string.bid_label),
                                fontSize = 11.sp,
                                color = themeColors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatPrice(tick?.bid, decimals),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.positive
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                stringResource(Res.string.spread_label),
                                fontSize = 10.sp,
                                color = themeColors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatPrice(spread, decimals),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.primary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                stringResource(Res.string.ask_label),
                                fontSize = 11.sp,
                                color = themeColors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatPrice(tick?.ask, decimals),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.negative
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Technical Analysis Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(themeColors.surface)
                    .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Teknik Analiz (İndikatörler)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.textPrimary
                        )
                        val trendSignal = if (currentMid > (sma20
                                ?: currentMid)
                        ) "Yükseliş (Bullish)" else "Düşüş (Bearish)"
                        val trendColor = if (currentMid > (sma20
                                ?: currentMid)
                        ) themeColors.positive else themeColors.negative
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(trendColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = trendSignal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = trendColor
                            )
                        }
                    }
                    HorizontalDivider(color = themeColors.border)

                    DetailStatRow("SMA 20 (Hareketli Ort.)", formatPrice(sma20, decimals))
                    DetailStatRow("SMA 50 (Hareketli Ort.)", formatPrice(sma50, decimals))
                    DetailStatRow(
                        "RSI 14 (Momentum)",
                        if (rsi14 != null) formatPrice(rsi14, 2) else "—"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Live Currency Converter Card with Dual Simultaneous Calculations
            LiveCurrencyConverterCard(
                symbol = symbol,
                currentPrice = currentMid
            )

            // Market News Section
            if (newsList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(themeColors.surface)
                        .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Piyasa Haberleri",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.textPrimary
                        )
                        HorizontalDivider(color = themeColors.border)
                        newsList.take(3).forEach { newsItem ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedNews = newsItem }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = newsItem.title ?: "",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = themeColors.textPrimary
                                )
                                val pub = newsItem.publisher
                                if (!pub.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = pub,
                                        fontSize = 11.sp,
                                        color = themeColors.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Economic Calendar Section
            if (calendarList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(themeColors.surface)
                        .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(Res.string.economic_calendar),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.textPrimary
                        )
                        HorizontalDivider(color = themeColors.border)
                        calendarList.take(3).forEach { event ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = event.name ?: "",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = themeColors.textPrimary
                                    )
                                    val curr = event.currency
                                    if (!curr.isNullOrBlank()) {
                                        Text(
                                            text = curr,
                                            fontSize = 11.sp,
                                            color = themeColors.textSecondary
                                        )
                                    }
                                }
                                val evTime = event.time
                                if (!evTime.isNullOrBlank()) {
                                    Text(
                                        text = evTime,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColors.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Detailed Symbol Statistics Card (Positioned at bottom)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(themeColors.surface)
                    .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(Res.string.symbol_details),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )
                    HorizontalDivider(color = themeColors.border)

                    DetailStatRow(stringResource(Res.string.code_label), symbol)
                    DetailStatRow(
                        stringResource(Res.string.precision_label),
                        stringResource(Res.string.precision_format, decimals)
                    )
                    DetailStatRow(
                        stringResource(Res.string.market_status),
                        tick?.marketState ?: stringResource(Res.string.open_label)
                    )
                    DetailStatRow(
                        stringResource(Res.string.data_source),
                        stringResource(Res.string.data_source_value)
                    )
                    DetailStatRow(
                        stringResource(Res.string.last_updated),
                        tick?.let { formatChartTime(it.timestamp) } ?: "—"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Data Source & Freshness Footer
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Data provided by BiQuote · MT5 Feed",
                    fontSize = 11.sp,
                    color = themeColors.textSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Source: ScoreCM.com · Last update: ${tick?.let { formatChartTime(it.timestamp) } ?: "—"}",
                    fontSize = 10.sp,
                    color = themeColors.textSecondary.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (selectedNews != null) {
            val idx = newsList.indexOf(selectedNews!!).coerceAtLeast(0)
            NewsDetailScreen(
                newsList = newsList,
                initialIndex = idx,
                onBackClick = { selectedNews = null }
            )
        }
    }
}

@Composable
fun DetailStatRow(
    label: String,
    value: String
) {
    val themeColors = PulseColors.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = themeColors.textSecondary)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = themeColors.textPrimary
        )
    }
}

@Composable
fun LiveCurrencyConverterCard(
    symbol: String,
    currentPrice: Double
) {
    val themeColors = PulseColors.colors
    var inputAmountText by remember { mutableStateOf("1") }

    val baseCurrency = if (symbol.length == 6) symbol.take(3) else symbol
    val quoteCurrency = if (symbol.length == 6) symbol.drop(3) else "TRY"

    val inputAmount = parseFormattedNumber(inputAmountText) ?: 0.0
    val directConverted = inputAmount * currentPrice
    val inverseConverted = if (currentPrice > 0) inputAmount / currentPrice else 0.0

    val decimalsBase = if (baseCurrency in listOf("JPY", "XAU", "XAG", "BTC", "ETH")) 2 else 4
    val decimalsQuote = if (quoteCurrency in listOf("JPY", "XAU", "XAG", "BTC", "ETH")) 2 else 4

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(themeColors.surface)
            .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = stringResource(Res.string.live_calculator),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Amount Input Field
            OutlinedTextField(
                value = inputAmountText,
                onValueChange = { inputAmountText = sanitizeNumberInput(it) },
                label = { Text("Hesaplanacak Miktar") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = themeColors.primary,
                    unfocusedBorderColor = themeColors.border,
                    focusedTextColor = themeColors.textPrimary,
                    unfocusedTextColor = themeColors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Dual Conversion Results (Both directions computed simultaneously)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Direction 1: Base -> Quote (e.g. 1 EUR = 34.85 TRY)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(themeColors.surfaceSecondary)
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "$inputAmountText $baseCurrency ➔ $quoteCurrency",
                            fontSize = 11.sp,
                            color = themeColors.textSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${formatPrice(directConverted, decimalsQuote)} $quoteCurrency",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.positive
                        )
                    }
                }

                // Direction 2: Quote -> Base (e.g. 1 TRY = 0.0286 EUR)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(themeColors.surfaceSecondary)
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "$inputAmountText $quoteCurrency ➔ $baseCurrency",
                            fontSize = 11.sp,
                            color = themeColors.textSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${formatPrice(inverseConverted, decimalsBase)} $baseCurrency",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.primary
                        )
                    }
                }
            }
        }
    }
}

@Preview(
    name = "[Market] [5] [InstrumentDetailScreen] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun InstrumentDetailScreenDarkPreview() {
    PulseTheme(darkTheme = true) {
        InstrumentDetailScreen(
            symbol = "USDTRY",
            tick = CurrencyTick(
                symbol = "USDTRY",
                bid = 34.8210,
                ask = 34.8830,
                mid = 34.8520,
                dayDiffPercent = 0.12
            ),
            history = emptyList(),
            onBackClick = {}
        )
    }
}

@Preview(
    name = "[Market] [5] [InstrumentDetailScreen] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun InstrumentDetailScreenLightPreview() {
    PulseTheme(darkTheme = false) {
        InstrumentDetailScreen(
            symbol = "USDTRY",
            tick = CurrencyTick(
                symbol = "USDTRY",
                bid = 34.8210,
                ask = 34.8830,
                mid = 34.8520,
                dayDiffPercent = 0.12
            ),
            history = emptyList(),
            onBackClick = {}
        )
    }
}
