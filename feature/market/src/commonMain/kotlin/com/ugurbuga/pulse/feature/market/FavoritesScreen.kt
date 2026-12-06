package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.favorites_empty
import com.ugurbuga.pulse.core.designsystem.generated.resources.favorites_title
import org.jetbrains.compose.resources.stringResource
import com.ugurbuga.pulse.core.designsystem.component.PriceCard
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint

@Composable
fun FavoritesScreen(
    ticks: Map<MarketSymbol, CurrencyTick>,
    favoriteSymbols: Set<MarketSymbol> = emptySet(),
    priceHistory: Map<MarketSymbol, List<TickHistoryPoint>> = emptyMap(),
    onToggleFavorite: (MarketSymbol) -> Unit = {},
    onSymbolSelected: (MarketSymbol) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val scrollState = rememberScrollState()

    val favList = MarketSymbol.defaultList.filter { favoriteSymbols.contains(it) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Text(
                text = stringResource(Res.string.favorites_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (favList.isEmpty()) {
                Text(
                    text = stringResource(Res.string.favorites_empty),
                    fontSize = 13.sp,
                    color = themeColors.textSecondary,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                favList.forEach { symbol ->
                    PriceCard(
                        tick = ticks[symbol],
                        symbol = symbol,
                        history = priceHistory[symbol] ?: emptyList(),
                        isFavorite = true,
                        onToggleFavorite = { onToggleFavorite(symbol) },
                        onClick = { onSymbolSelected(symbol) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Preview(name = "[Market] [FavoritesScreen] [Default] [Dark]", showBackground = true, backgroundColor = 0xFF171A18)
@Composable
fun FavoritesScreenDarkPreview() {
    PulseTheme(darkTheme = true) {
        FavoritesScreen(
            ticks = mapOf(
                MarketSymbol.USDTRY to CurrencyTick(MarketSymbol.USDTRY, 50.90, 50.98, 50.9485, 0.12)
            ),
            favoriteSymbols = setOf(MarketSymbol.USDTRY),
            onSymbolSelected = {}
        )
    }
}

@Preview(name = "[Market] [FavoritesScreen] [Default] [Light]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun FavoritesScreenLightPreview() {
    PulseTheme(darkTheme = false) {
        FavoritesScreen(
            ticks = mapOf(
                MarketSymbol.USDTRY to CurrencyTick(MarketSymbol.USDTRY, 50.90, 50.98, 50.9485, 0.12)
            ),
            favoriteSymbols = setOf(MarketSymbol.USDTRY),
            onSymbolSelected = {}
        )
    }
}
