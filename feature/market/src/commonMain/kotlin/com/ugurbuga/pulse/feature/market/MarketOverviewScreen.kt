package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.pulse.core.designsystem.component.PriceCard
import com.ugurbuga.pulse.core.designsystem.component.PromoBannerCard
import com.ugurbuga.pulse.core.designsystem.component.PulseHeader
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
import com.ugurbuga.pulse.feature.market.state.MarketUiState

@Composable
fun MarketOverviewScreen(
    state: MarketUiState,
    onSymbolSelected: (MarketSymbol) -> Unit,
    onSymbolClick: (MarketSymbol) -> Unit = {},
    onDismissDetail: () -> Unit = {},
    onSelectCategory: (String) -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onToggleFavorite: (MarketSymbol) -> Unit = {},
    onSetAlert: (MarketSymbol, Double) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val filteredSymbols = MarketSymbol.defaultList.filter { symbol ->
        val matchesCategory = when (state.selectedCategory) {
            "Tümü" -> true
            "Favoriler" -> state.favoriteSymbols.contains(symbol)
            else -> symbol.category.equals(state.selectedCategory, ignoreCase = true) ||
                    (state.selectedCategory == "Döviz" && symbol.category == "Forex")
        }
        val matchesQuery = state.searchQuery.isBlank() ||
                symbol.displayName.contains(state.searchQuery, ignoreCase = true) ||
                symbol.code.contains(state.searchQuery, ignoreCase = true) ||
                symbol.description.contains(state.searchQuery, ignoreCase = true)

        matchesCategory && matchesQuery
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top Header with /// PULSE Logo & Star Favorites shortcut
            PulseHeader(
                connectionStatus = state.connectionStatus,
                onFavoritesClick = { onSelectCategory("Favoriler") }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Hero Section Title + Category Icon Buttons on the right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildAnnotatedString {
                            append("Anlık döviz ve\npiyasa akışı")
                            withStyle(SpanStyle(color = PulseColors.colors.primary)) {
                                append(" •")
                            }
                        },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = PulseColors.colors.textPrimary,
                        letterSpacing = (-0.5).sp,
                        lineHeight = 30.sp
                    )
                }

                // Circular Category Icon Buttons on Top-Right (Grid, Dollar, Gold, Crypto, Index)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val categoryIcons = listOf(
                        "Tümü" to Icons.Default.Apps,
                        "Döviz" to Icons.Default.AttachMoney,
                        "Emtia" to Icons.Default.Diamond,
                        "Kripto" to Icons.Default.CurrencyBitcoin,
                        "Endeks" to Icons.AutoMirrored.Filled.ShowChart
                    )

                    categoryIcons.forEach { (category, icon) ->
                        val isSelected = category == state.selectedCategory
                        val containerBg = if (isSelected) PulseColors.colors.primary else PulseColors.colors.surfaceSecondary
                        val iconColor = if (isSelected) Color.White else PulseColors.colors.textPrimary

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(containerBg)
                                .clickable { onSelectCategory(category) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = category,
                                tint = iconColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Asset Search Input Bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Sembol, döviz veya varlık ara…", fontSize = 12.sp, color = PulseColors.colors.textSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Ara", tint = PulseColors.colors.primary) },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PulseColors.colors.primary,
                    unfocusedBorderColor = PulseColors.colors.border,
                    focusedContainerColor = PulseColors.colors.surface,
                    unfocusedContainerColor = PulseColors.colors.surface,
                    focusedTextColor = PulseColors.colors.textPrimary,
                    unfocusedTextColor = PulseColors.colors.textPrimary
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Full-Width Horizontal Cards List with Per-Card Favorites Star and Live History Sparklines
            filteredSymbols.forEach { symbol ->
                PriceCard(
                    tick = state.ticks[symbol],
                    symbol = symbol,
                    history = state.priceHistory[symbol] ?: emptyList(),
                    isFavorite = state.favoriteSymbols.contains(symbol),
                    onToggleFavorite = { onToggleFavorite(symbol) },
                    onClick = {
                        onSymbolSelected(symbol)
                        onSymbolClick(symbol)
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Promo Banner Card at the bottom of the list
            PromoBannerCard(
                onClick = { onSelectCategory("Favoriler") }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Full Screen Instrument Detail Screen
        if (state.detailSymbol != null) {
            val symbol = state.detailSymbol
            val tick = state.ticks[symbol]
            val history = state.priceHistory[symbol] ?: emptyList()
            val activeAlert = state.priceAlerts[symbol]
            InstrumentDetailScreen(
                symbol = symbol,
                tick = tick,
                history = history,
                activeAlertPrice = activeAlert,
                onSetAlert = { alertPrice -> onSetAlert(symbol, alertPrice) },
                onBackClick = onDismissDetail
            )
        }
    }
}

@Preview(name = "[Market] [MarketOverviewRoute] [Default] [Dark]", showBackground = true, backgroundColor = 0xFF171A18)
@Composable
fun MarketOverviewRouteDarkPreview() {
    PulseTheme(darkTheme = true) {
        MarketOverviewScreen(
            state = MarketUiState(
                connectionStatus = ConnectionStatus.Connected,
                selectedSymbol = MarketSymbol.USDTRY,
                isDarkTheme = true
            ),
            onSymbolSelected = {}
        )
    }
}

@Preview(name = "[Market] [MarketOverviewRoute] [Default] [Light]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun MarketOverviewRouteLightPreview() {
    PulseTheme(darkTheme = false) {
        MarketOverviewScreen(
            state = MarketUiState(
                connectionStatus = ConnectionStatus.Connected,
                selectedSymbol = MarketSymbol.USDTRY,
                isDarkTheme = false
            ),
            onSymbolSelected = {}
        )
    }
}
