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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.component.HeaderBackgroundGlow
import com.ugurbuga.pulse.core.designsystem.component.formatPrice
import com.ugurbuga.pulse.core.designsystem.component.parseFormattedNumber
import com.ugurbuga.pulse.core.designsystem.component.sanitizeNumberInput
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.add_assets_btn
import com.ugurbuga.pulse.core.designsystem.generated.resources.amount_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.converter_banner_note
import com.ugurbuga.pulse.core.designsystem.generated.resources.converter_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.source_unit
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun ConverterScreen(
    ticks: Map<String, CurrencyTick>,
    onNavigateToAssets: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    var amountText by remember { mutableStateOf("1") }

    val allUnits = remember(ticks) {
        val extracted = mutableSetOf<String>()
        extracted.add("TRY")
        extracted.add("USD")
        ticks.keys.forEach { code ->
            if (code.length == 6) {
                extracted.add(code.take(3))
                extracted.add(code.drop(3))
            } else if (code.isNotBlank()) {
                extracted.add(code)
            }
        }
        extracted.toList()
    }

    var sourceUnit by remember(allUnits) { mutableStateOf(allUnits.firstOrNull() ?: "USD") }
    val amount = parseFormattedNumber(amountText) ?: 0.0

    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
    ) {
        HeaderBackgroundGlow(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(Res.string.converter_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Info Banner Note Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(themeColors.surfaceSecondary)
                    .border(
                        0.5.dp,
                        themeColors.primary.copy(alpha = 0.5f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(Res.string.converter_banner_note),
                        fontSize = 12.sp,
                        color = themeColors.textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(themeColors.primary)
                            .clickable { onNavigateToAssets() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.add_assets_btn),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Source Input Card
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
                        text = stringResource(Res.string.source_unit),
                        fontSize = 12.sp,
                        color = themeColors.textSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = sanitizeNumberInput(it) },
                            label = { Text(stringResource(Res.string.amount_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = themeColors.primary,
                                unfocusedBorderColor = themeColors.border,
                                focusedTextColor = themeColors.textPrimary,
                                unfocusedTextColor = themeColors.textPrimary
                            ),
                            modifier = Modifier.weight(1.2f)
                        )

                        // Dynamic Unit Selector Chips (LazyRow centered on click)
                        Box(
                            modifier = Modifier
                                .weight(1.8f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(themeColors.surfaceSecondary)
                                .padding(8.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Kaynak: $sourceUnit",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.primary
                                )
                                LazyRow(
                                    state = lazyListState,
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    itemsIndexed(allUnits) { index, unit ->
                                        val isSel = unit == sourceUnit
                                        val bg =
                                            if (isSel) themeColors.primary else Color.Transparent
                                        val fg =
                                            if (isSel) themeColors.background else themeColors.textSecondary
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(bg)
                                                .clickable {
                                                    sourceUnit = unit
                                                    coroutineScope.launch {
                                                        val targetIdx = (index - 2).coerceAtLeast(0)
                                                        lazyListState.animateScrollToItem(targetIdx)
                                                    }
                                                }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = unit,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = fg
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Çevrilen Kurlar (2 Sütunlu Matris)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Compact 2-Column Grid of Target Conversions
            val targetUnits = allUnits.filter { it != sourceUnit }
            val chunkedTargets = targetUnits.chunked(2)

            if (chunkedTargets.isEmpty()) {
                Text(
                    text = "Çevrilecek başka birim bulunamadı. Varlık ekleyin.",
                    fontSize = 12.sp,
                    color = themeColors.textSecondary,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                chunkedTargets.forEach { rowUnits ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowUnits.forEach { targetUnit ->
                            val rate = calculateConversionRate(sourceUnit, targetUnit, ticks)
                            val converted = if (rate != null) amount * rate else 0.0
                            val decimals = if (targetUnit in listOf(
                                    "JPY",
                                    "XAU",
                                    "XAG",
                                    "BTC",
                                    "ETH"
                                )
                            ) 2 else 4

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(themeColors.surface)
                                    .border(0.5.dp, themeColors.border, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = targetUnit,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColors.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatPrice(converted, decimals),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColors.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "1 $sourceUnit = ${
                                            formatPrice(
                                                rate,
                                                decimals
                                            )
                                        } $targetUnit",
                                        fontSize = 9.sp,
                                        color = themeColors.textSecondary
                                    )
                                    val inverseRate =
                                        if (rate != null && rate > 0) 1.0 / rate else null
                                    Text(
                                        text = "1 $targetUnit = ${
                                            formatPrice(
                                                inverseRate,
                                                decimals
                                            )
                                        } $sourceUnit",
                                        fontSize = 9.sp,
                                        color = themeColors.textSecondary
                                    )
                                }
                            }
                        }
                        if (rowUnits.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

fun calculateConversionRate(
    sourceUnit: String,
    targetUnit: String,
    ticks: Map<String, CurrencyTick>
): Double? {
    if (sourceUnit == targetUnit) return 1.0

    val directCode = "$sourceUnit$targetUnit"
    ticks[directCode]?.mid?.let { if (it > 0) return it }

    val reverseCode = "$targetUnit$sourceUnit"
    ticks[reverseCode]?.mid?.let { if (it > 0) return 1.0 / it }

    val sourceToTry = if (sourceUnit == "TRY") 1.0 else {
        ticks["${sourceUnit}TRY"]?.mid
            ?: ticks["TRY$sourceUnit"]?.mid?.let { m -> if (m > 0) 1.0 / m else null }
    }

    val targetToTry = if (targetUnit == "TRY") 1.0 else {
        ticks["${targetUnit}TRY"]?.mid
            ?: ticks["TRY$targetUnit"]?.mid?.let { m -> if (m > 0) 1.0 / m else null }
    }

    if (sourceToTry != null && targetToTry != null && targetToTry > 0.0) {
        return sourceToTry / targetToTry
    }

    val sourceToUsd = if (sourceUnit == "USD") 1.0 else {
        ticks["${sourceUnit}USD"]?.mid
            ?: ticks["USD$sourceUnit"]?.mid?.let { m -> if (m > 0) 1.0 / m else null }
    }

    val targetToUsd = if (targetUnit == "USD") 1.0 else {
        ticks["${targetUnit}USD"]?.mid
            ?: ticks["USD$targetUnit"]?.mid?.let { m -> if (m > 0) 1.0 / m else null }
    }

    if (sourceToUsd != null && targetToUsd != null && targetToUsd > 0.0) {
        return sourceToUsd / targetToUsd
    }

    return null
}

val sampleConverterTicks = mapOf(
    "USDTRY" to CurrencyTick("USDTRY", 34.82, 34.88, 34.85, 0.12),
    "EURTRY" to CurrencyTick("EURTRY", 36.45, 36.55, 36.50, 0.25),
    "GBPTRY" to CurrencyTick("GBPTRY", 43.80, 44.10, 43.95, -0.05),
    "EURUSD" to CurrencyTick("EURUSD", 1.045, 1.055, 1.050, 0.10),
    "XAUUSD" to CurrencyTick("XAUUSD", 2650.0, 2655.0, 2652.5, 0.45)
)

@Preview(
    name = "[Market] [3] [ConverterScreen] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun ConverterScreenDarkPreview() {
    PulseTheme(darkTheme = true) {
        ConverterScreen(ticks = sampleConverterTicks)
    }
}

@Preview(
    name = "[Market] [3] [ConverterScreen] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun ConverterScreenLightPreview() {
    PulseTheme(darkTheme = false) {
        ConverterScreen(ticks = sampleConverterTicks)
    }
}
