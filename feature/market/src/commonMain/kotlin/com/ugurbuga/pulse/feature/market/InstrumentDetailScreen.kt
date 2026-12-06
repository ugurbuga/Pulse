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
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.alert_desc
import com.ugurbuga.pulse.core.designsystem.generated.resources.ask_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.back
import com.ugurbuga.pulse.core.designsystem.generated.resources.bid_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.cancel
import com.ugurbuga.pulse.core.designsystem.generated.resources.code_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.data_source
import com.ugurbuga.pulse.core.designsystem.generated.resources.data_source_value
import com.ugurbuga.pulse.core.designsystem.generated.resources.depth_spread
import com.ugurbuga.pulse.core.designsystem.generated.resources.last_updated
import com.ugurbuga.pulse.core.designsystem.generated.resources.live_calculator
import com.ugurbuga.pulse.core.designsystem.generated.resources.live_price
import com.ugurbuga.pulse.core.designsystem.generated.resources.market_status
import com.ugurbuga.pulse.core.designsystem.generated.resources.open_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.precision_format
import com.ugurbuga.pulse.core.designsystem.generated.resources.precision_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.save_alert
import com.ugurbuga.pulse.core.designsystem.generated.resources.set_alert
import com.ugurbuga.pulse.core.designsystem.generated.resources.spread_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.symbol_details
import com.ugurbuga.pulse.core.designsystem.generated.resources.target_price
import org.jetbrains.compose.resources.stringResource
import com.ugurbuga.pulse.core.designsystem.component.HighLowRangeBar
import com.ugurbuga.pulse.core.designsystem.component.HistoricalChartCanvas
import com.ugurbuga.pulse.core.designsystem.component.formatPrice
import com.ugurbuga.pulse.core.designsystem.component.formatPercent
import com.ugurbuga.pulse.core.designsystem.component.formatChartTime
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.designsystem.util.rememberDescription
import com.ugurbuga.pulse.core.designsystem.util.rememberDisplayName
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun InstrumentDetailScreen(
    symbol: MarketSymbol,
    tick: CurrencyTick?,
    history: List<TickHistoryPoint>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSetAlert: (Double) -> Unit = {},
    activeAlertPrice: Double? = null
) {
    BackHandler {
        onBackClick()
    }

    val themeColors = PulseColors.colors
    val scrollState = rememberScrollState()
    var showAlertDialog by remember { mutableStateOf(false) }

    val currentMid = tick?.mid ?: 1.0
    val dayDiff = tick?.dayDiffPercent ?: 0.0
    val isUp = dayDiff >= 0
    val changeColor = if (isUp) themeColors.positive else themeColors.negative

    val lowPrice = currentMid * 0.985
    val highPrice = currentMid * 1.015

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Top Navigation Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(themeColors.surface)
                        .border(1.dp, themeColors.border, RoundedCornerShape(12.dp))
                        .clickable { onBackClick() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.back),
                        tint = themeColors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(Res.string.back),
                        color = themeColors.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = symbol.rememberDisplayName(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )
                    Text(
                        text = symbol.rememberDescription(),
                        fontSize = 11.sp,
                        color = themeColors.textSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(themeColors.surfaceSecondary)
                        .clickable { showAlertDialog = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = stringResource(Res.string.set_alert),
                        tint = themeColors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    val alertText = if (activeAlertPrice != null) formatPrice(activeAlertPrice, symbol.decimalDigits) else stringResource(Res.string.set_alert)
                    Text(
                        text = alertText,
                        fontSize = 11.sp,
                        color = themeColors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Hero Price Header Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(themeColors.surface)
                    .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(Res.string.live_price),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textSecondary,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formatPrice(tick?.mid, symbol.decimalDigits),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.textPrimary,
                            letterSpacing = (-1.0).sp
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(changeColor.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = formatPercent(tick?.dayDiffPercent),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = changeColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 24h High/Low Price Range Bar
                    HighLowRangeBar(
                        currentPrice = currentMid,
                        lowPrice = lowPrice,
                        highPrice = highPrice,
                        decimalDigits = symbol.decimalDigits
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Historical Chart with Timeframe Switcher & Candlestick Support
            HistoricalChartCanvas(
                symbol = symbol,
                currentPrice = tick?.mid,
                liveHistory = history
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Order Book & Spread Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(themeColors.surface)
                    .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(Res.string.depth_spread),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val spread = if (tick != null) tick.ask - tick.bid else 0.0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(stringResource(Res.string.bid_label), fontSize = 11.sp, color = themeColors.textSecondary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatPrice(tick?.bid, symbol.decimalDigits),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.positive
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(Res.string.spread_label), fontSize = 10.sp, color = themeColors.textSecondary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatPrice(spread, symbol.decimalDigits),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.primary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(stringResource(Res.string.ask_label), fontSize = 11.sp, color = themeColors.textSecondary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatPrice(tick?.ask, symbol.decimalDigits),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.negative
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Live Currency Converter Calculator
            LiveCurrencyConverterCard(
                symbol = symbol,
                currentPrice = currentMid
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Detailed Instrument Statistics Grid
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(themeColors.surface)
                    .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(Res.string.symbol_details),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )
                    HorizontalDivider(color = themeColors.border)

                    DetailStatRow(stringResource(Res.string.code_label), symbol.code)
                    DetailStatRow(stringResource(Res.string.precision_label), stringResource(Res.string.precision_format, symbol.decimalDigits))
                    DetailStatRow(stringResource(Res.string.market_status), tick?.marketState ?: stringResource(Res.string.open_label))
                    DetailStatRow(stringResource(Res.string.data_source), stringResource(Res.string.data_source_value))
                    DetailStatRow(
                        stringResource(Res.string.last_updated),
                        tick?.let { formatChartTime(it.timestamp) } ?: "—"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Price Alert Dialog
        if (showAlertDialog) {
            SetPriceAlertDialog(
                symbol = symbol,
                currentPrice = currentMid,
                onConfirm = { price ->
                    onSetAlert(price)
                    showAlertDialog = false
                },
                onDismiss = { showAlertDialog = false }
            )
        }
    }
}

@Composable
fun SetPriceAlertDialog(
    symbol: MarketSymbol,
    currentPrice: Double,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val themeColors = PulseColors.colors
    var priceText by remember { mutableStateOf(formatPrice(currentPrice, symbol.decimalDigits)) }
    val displayName = symbol.rememberDisplayName()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = themeColors.surface,
        titleContentColor = themeColors.textPrimary,
        textContentColor = themeColors.textPrimary,
        title = {
            Text(
                text = "$displayName - ${stringResource(Res.string.set_alert)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(Res.string.alert_desc),
                    fontSize = 12.sp,
                    color = themeColors.textSecondary
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text(stringResource(Res.string.target_price)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColors.primary,
                        unfocusedBorderColor = themeColors.border,
                        focusedTextColor = themeColors.textPrimary,
                        unfocusedTextColor = themeColors.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = priceText.toDoubleOrNull()
                    if (parsed != null) onConfirm(parsed)
                }
            ) {
                Text(stringResource(Res.string.save_alert), color = themeColors.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel), color = themeColors.textSecondary)
            }
        }
    )
}

@Composable
fun LiveCurrencyConverterCard(
    symbol: MarketSymbol,
    currentPrice: Double
) {
    val themeColors = PulseColors.colors
    var inputAmountText by remember { mutableStateOf("100") }
    val inputAmount = inputAmountText.toDoubleOrNull() ?: 0.0
    val convertedAmount = inputAmount * currentPrice

    val baseCurrency = symbol.base.code
    val quoteCurrency = symbol.quote.code

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(themeColors.surface)
            .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
            .padding(18.dp)
    ) {
        Column {
            Text(
                text = stringResource(Res.string.live_calculator),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = inputAmountText,
                    onValueChange = { inputAmountText = it },
                    label = { Text(baseCurrency, color = themeColors.textSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColors.primary,
                        unfocusedBorderColor = themeColors.border,
                        focusedTextColor = themeColors.textPrimary,
                        unfocusedTextColor = themeColors.textPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "=",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.primary
                )

                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(themeColors.surfaceSecondary)
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = quoteCurrency,
                            fontSize = 11.sp,
                            color = themeColors.textSecondary
                        )
                        Text(
                            text = formatPrice(convertedAmount, symbol.decimalDigits),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.positive
                        )
                    }
                }
            }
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
        Text(
            text = label,
            fontSize = 13.sp,
            color = themeColors.textSecondary
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = themeColors.textPrimary
        )
    }
}

@Preview(name = "[Market] [InstrumentDetailScreen] [Default] [Dark]", showBackground = true, backgroundColor = 0xFF171A18)
@Composable
fun InstrumentDetailScreenDarkPreview() {
    PulseTheme(darkTheme = true) {
        InstrumentDetailScreen(
            symbol = MarketSymbol.USDTRY,
            tick = CurrencyTick(
                symbol = MarketSymbol.USDTRY,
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

@Preview(name = "[Market] [InstrumentDetailScreen] [Default] [Light]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun InstrumentDetailScreenLightPreview() {
    PulseTheme(darkTheme = false) {
        InstrumentDetailScreen(
            symbol = MarketSymbol.USDTRY,
            tick = CurrencyTick(
                symbol = MarketSymbol.USDTRY,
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
