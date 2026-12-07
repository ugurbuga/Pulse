package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.component.HeaderBackgroundGlow
import com.ugurbuga.pulse.core.designsystem.component.PriceCard
import com.ugurbuga.pulse.core.designsystem.component.PulseHeader
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.feature.market.state.MarketUiState

@Composable
fun MarketOverviewScreen(
    state: MarketUiState,
    onSymbolSelected: (String) -> Unit,
    onSymbolClick: (String) -> Unit = {},
    onDismissDetail: () -> Unit = {},
    onSelectCategory: (String) -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onToggleFavorite: (String) -> Unit = {},
    onSetAlert: (String, Double) -> Unit = { _, _ -> },
    onNavigateToAssets: () -> Unit = {},
    onReconnect: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val verticalScrollState = rememberScrollState()
    val categoryScrollState = rememberScrollState()

    val filteredSymbols = state.favoriteSymbols.filter { symbolCode: String ->
        state.searchQuery.isBlank() || symbolCode.contains(state.searchQuery, ignoreCase = true)
    }

    val categoryItems = listOf(
        "Tümü" to Icons.Default.Apps,
        "Favoriler" to Icons.Default.Star,
        "Döviz" to Icons.Default.AttachMoney,
        "Emtia" to Icons.Default.Diamond,
        "Kripto" to Icons.Default.CurrencyBitcoin,
        "Endeks" to Icons.AutoMirrored.Filled.ShowChart
    )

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
            modifier = Modifier.fillMaxSize()
        ) {
            // FIXED TOP SECTION (Header with search + Category Filters below it)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Top Header with /// PULSE Logo, Search Bar, and LIVE Status Badge
                PulseHeader(
                    connectionStatus = state.connectionStatus,
                    searchQuery = state.searchQuery,
                    onSearchQueryChange = onSearchQueryChange,
                    onReconnect = onReconnect
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Filter Chips Row (Placed below header)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(categoryScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    categoryItems.forEach { (category, icon) ->
                        val isSelected = category == state.selectedCategory
                        val containerBg =
                            if (isSelected) PulseColors.colors.primary else PulseColors.colors.surfaceSecondary
                        val contentColor =
                            if (isSelected) Color.White else PulseColors.colors.textSecondary

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(containerBg)
                                .clickable { onSelectCategory(category) }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = category,
                                tint = contentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = category,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor
                            )
                        }
                    }
                }
            }

            // SCROLLABLE BOTTOM CONTENT SECTION (List of Asset Cards)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(verticalScrollState)
                    .padding(horizontal = 16.dp)
            ) {
                if (state.favoriteSymbols.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Seçili varlığınız bulunmuyor",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PulseColors.colors.textPrimary
                            )
                            Text(
                                text = "Anasayfada takip etmek için varlık ekleyin.",
                                fontSize = 13.sp,
                                color = PulseColors.colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onNavigateToAssets,
                                colors = ButtonDefaults.buttonColors(containerColor = PulseColors.colors.primary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Ekle", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    filteredSymbols.forEach { symbolCode ->
                        PriceCard(
                            tick = state.ticks[symbolCode],
                            symbol = symbolCode,
                            history = state.priceHistory[symbolCode] ?: emptyList(),
                            isFavorite = state.favoriteSymbols.contains(symbolCode),
                            onToggleFavorite = { onToggleFavorite(symbolCode) },
                            onClick = {
                                onSymbolSelected(symbolCode)
                                onSymbolClick(symbolCode)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Full Screen Instrument Detail Screen
        if (state.detailSymbol != null) {
            val symbolCode: String = state.detailSymbol
            val tick = state.ticks[symbolCode]
            val history = state.priceHistory[symbolCode] ?: emptyList()
            InstrumentDetailScreen(
                symbol = symbolCode,
                tick = tick,
                history = history,
                onBackClick = onDismissDetail
            )
        }
    }
}

@Preview(
    name = "[Market] [1] [MarketOverviewScreen] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun MarketOverviewRouteDarkPreview() {
    PulseTheme(darkTheme = true) {
        MarketOverviewScreen(
            state = MarketUiState(
                connectionStatus = ConnectionStatus.Connected,
                selectedSymbol = "USDTRY",
                isDarkTheme = true
            ),
            onSymbolSelected = {}
        )
    }
}

@Preview(
    name = "[Market] [1] [MarketOverviewScreen] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun MarketOverviewRouteLightPreview() {
    PulseTheme(darkTheme = false) {
        MarketOverviewScreen(
            state = MarketUiState(
                connectionStatus = ConnectionStatus.Connected,
                selectedSymbol = "USDTRY",
                isDarkTheme = false
            ),
            onSymbolSelected = {}
        )
    }
}
