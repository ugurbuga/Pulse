package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.col_ask
import com.ugurbuga.pulse.core.designsystem.generated.resources.col_bid
import com.ugurbuga.pulse.core.designsystem.generated.resources.col_daily
import com.ugurbuga.pulse.core.designsystem.generated.resources.col_instrument
import com.ugurbuga.pulse.core.designsystem.generated.resources.col_mid
import com.ugurbuga.pulse.core.designsystem.generated.resources.waiting_live_data
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import org.jetbrains.compose.resources.stringResource

@Composable
fun WatchlistTable(
    ticks: Map<String, CurrencyTick>,
    onSymbolSelected: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(themeColors.surface)
            .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
    ) {
        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(themeColors.surfaceSecondary)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.col_instrument).uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textSecondary,
                modifier = Modifier.weight(1.5f)
            )
            Text(
                text = stringResource(Res.string.col_bid).uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textSecondary,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(Res.string.col_ask).uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textSecondary,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(Res.string.col_mid).uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textSecondary,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(Res.string.col_daily).uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textSecondary,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(color = themeColors.border)

        val availableTicks = ticks.values.toList()

        if (availableTicks.isEmpty()) {
            BoxTextRow(text = stringResource(Res.string.waiting_live_data))
        } else {
            availableTicks.forEachIndexed { index, tick ->
                val decimals =
                    if (tick.symbol.contains("JPY") || tick.symbol.contains("XAU") || tick.symbol.contains(
                            "BTC"
                        ) || tick.symbol.contains("ETH")
                    ) 2 else 4
                WatchlistRow(
                    tick = tick,
                    symbol = tick.symbol,
                    decimals = decimals,
                    onClick = { onSymbolSelected(tick.symbol) }
                )
                if (index < availableTicks.size - 1) {
                    HorizontalDivider(color = themeColors.border.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun WatchlistRow(
    tick: CurrencyTick,
    symbol: String,
    decimals: Int,
    onClick: () -> Unit
) {
    val themeColors = PulseColors.colors
    val dayDiff = tick.dayDiffPercent
    val diffColor =
        if (dayDiff > 0) themeColors.positive else if (dayDiff < 0) themeColors.negative else themeColors.textSecondary
    val arrowPrefix = if (dayDiff > 0) "▲ " else if (dayDiff < 0) "▼ " else ""

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.5f)) {
            Text(
                text = symbol.replace("/", " / "),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
            Text(
                text = symbol,
                fontSize = 11.sp,
                color = themeColors.textSecondary
            )
        }
        Text(
            text = formatPrice(tick.bid, decimals),
            fontSize = 12.sp,
            color = themeColors.textPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = formatPrice(tick.ask, decimals),
            fontSize = 12.sp,
            color = themeColors.textPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = formatPrice(tick.mid, decimals),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = themeColors.textPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$arrowPrefix${formatPercent(tick.dayDiffPercent)}",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = diffColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BoxTextRow(text: String) {
    val themeColors = PulseColors.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = themeColors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(
    name = "[DesignSystem] [13] [WatchlistTable] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun WatchlistTableDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            WatchlistTable(
                ticks = mapOf(
                    "USDTRY" to CurrencyTick("USDTRY", 34.82, 34.88, 34.85, 0.08),
                    "EURTRY" to CurrencyTick("EURTRY", 38.15, 38.25, 38.20, -0.20)
                )
            )
        }
    }
}

@Preview(
    name = "[DesignSystem] [13] [WatchlistTable] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun WatchlistTableLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            WatchlistTable(
                ticks = mapOf(
                    "USDTRY" to CurrencyTick("USDTRY", 34.82, 34.88, 34.85, 0.08),
                    "EURTRY" to CurrencyTick("EURTRY", 38.15, 38.25, 38.20, -0.20)
                )
            )
        }
    }
}
