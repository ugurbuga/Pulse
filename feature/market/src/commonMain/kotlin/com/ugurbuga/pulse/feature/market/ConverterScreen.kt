package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.amount_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.converter_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.source_unit
import org.jetbrains.compose.resources.stringResource
import com.ugurbuga.pulse.core.designsystem.component.formatPrice
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.MarketSymbol

@Composable
fun ConverterScreen(
    ticks: Map<MarketSymbol, CurrencyTick>,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    var amountText by remember { mutableStateOf("1") }

    val allUnits = listOf("USD", "TRY", "EUR", "GBP", "JPY", "CHF", "AUD", "CAD", "NZD", "XAU", "XAG", "BTC", "ETH", "SOL")
    var sourceUnit by remember { mutableStateOf("USD") }

    val amount = amountText.toDoubleOrNull() ?: 0.0

    val conversions = remember(sourceUnit, amount, ticks) {
        allUnits.filter { it != sourceUnit }.mapNotNull { targetUnit ->
            val rate = calculateConversionRate(sourceUnit, targetUnit, ticks)
            if (rate != null) {
                targetUnit to (amount * rate) to rate
            } else {
                null
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(Res.string.converter_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )

            // Input & Source Unit Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = themeColors.surface,
                border = BorderStroke(0.5.dp, themeColors.border),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text(stringResource(Res.string.amount_label), fontSize = 12.sp, color = themeColors.textSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it },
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

                    Column {
                        Text(stringResource(Res.string.source_unit), fontSize = 12.sp, color = themeColors.textSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            allUnits.forEach { unit ->
                                val isSelected = unit == sourceUnit
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { sourceUnit = unit },
                                    label = { Text(unit, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = themeColors.primary,
                                        selectedLabelColor = Color.White,
                                        containerColor = themeColors.surfaceSecondary,
                                        labelColor = themeColors.textPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Consolidated 2-Column Grid of Target Units
            Text(
                text = "Tüm Birimler İçin Karşılıklar ($sourceUnit)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            val rows = conversions.chunked(2)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { (pair, rate) ->
                        val (targetUnit, convertedValue) = pair
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = themeColors.surface,
                            border = BorderStroke(0.5.dp, themeColors.border),
                            shadowElevation = 0.5.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = targetUnit,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.textPrimary
                                )
                                Text(
                                    text = formatPrice(convertedValue, 4),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.positive
                                )
                                Text(
                                    text = "1 = ${formatPrice(rate, 4)}",
                                    fontSize = 10.sp,
                                    color = themeColors.textSecondary
                                )
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

fun calculateConversionRate(sourceUnit: String, targetUnit: String, ticks: Map<MarketSymbol, CurrencyTick>): Double? {
    if (sourceUnit == targetUnit) return 1.0

    // Direct match e.g. USDTRY
    val directCode = "$sourceUnit$targetUnit"
    MarketSymbol.fromCode(directCode)?.let { symbol ->
        ticks[symbol]?.mid?.let { if (it > 0) return it }
    }

    // Reverse match e.g. TRYUSD -> 1 / USDTRY
    val reverseCode = "$targetUnit$sourceUnit"
    MarketSymbol.fromCode(reverseCode)?.let { symbol ->
        ticks[symbol]?.mid?.let { if (it > 0) return 1.0 / it }
    }

    // Cross rate via TRY (e.g. EUR -> TRY -> USD)
    val sourceToTry = if (sourceUnit == "TRY") 1.0 else {
        MarketSymbol.fromCode("${sourceUnit}TRY")?.let { ticks[it]?.mid }
            ?: MarketSymbol.fromCode("TRY$sourceUnit")?.let { ticks[it]?.mid?.let { m -> if (m > 0) 1.0 / m else null } }
    }

    val targetToTry = if (targetUnit == "TRY") 1.0 else {
        MarketSymbol.fromCode("${targetUnit}TRY")?.let { ticks[it]?.mid }
            ?: MarketSymbol.fromCode("TRY$targetUnit")?.let { ticks[it]?.mid?.let { m -> if (m > 0) 1.0 / m else null } }
    }

    if (sourceToTry != null && targetToTry != null && targetToTry > 0.0) {
        return sourceToTry / targetToTry
    }

    // Cross rate via USD
    val sourceToUsd = if (sourceUnit == "USD") 1.0 else {
        MarketSymbol.fromCode("${sourceUnit}USD")?.let { ticks[it]?.mid }
            ?: MarketSymbol.fromCode("USD$sourceUnit")?.let { ticks[it]?.mid?.let { m -> if (m > 0) 1.0 / m else null } }
    }

    val targetToUsd = if (targetUnit == "USD") 1.0 else {
        MarketSymbol.fromCode("${targetUnit}USD")?.let { ticks[it]?.mid }
            ?: MarketSymbol.fromCode("USD$targetUnit")?.let { ticks[it]?.mid?.let { m -> if (m > 0) 1.0 / m else null } }
    }

    if (sourceToUsd != null && targetToUsd != null && targetToUsd > 0.0) {
        return sourceToUsd / targetToUsd
    }

    return null
}

val sampleConverterTicks = mapOf(
    MarketSymbol.USDTRY to CurrencyTick(MarketSymbol.USDTRY, 34.82, 34.88, 34.85, 0.12),
    MarketSymbol.EURTRY to CurrencyTick(MarketSymbol.EURTRY, 36.45, 36.55, 36.50, 0.25),
    MarketSymbol.GBPTRY to CurrencyTick(MarketSymbol.GBPTRY, 43.80, 44.10, 43.95, -0.05),
    MarketSymbol.EURUSD to CurrencyTick(MarketSymbol.EURUSD, 1.045, 1.055, 1.050, 0.10),
    MarketSymbol.XAUUSD to CurrencyTick(MarketSymbol.XAUUSD, 2650.0, 2655.0, 2652.5, 0.45)
)

@Preview(name = "[Market] [ConverterScreen] [Default] [Dark]", showBackground = true, backgroundColor = 0xFF171A18)
@Composable
fun ConverterScreenDarkPreview() {
    PulseTheme(darkTheme = true) {
        ConverterScreen(ticks = sampleConverterTicks)
    }
}

@Preview(name = "[Market] [ConverterScreen] [Default] [Light]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun ConverterScreenLightPreview() {
    PulseTheme(darkTheme = false) {
        ConverterScreen(ticks = sampleConverterTicks)
    }
}
