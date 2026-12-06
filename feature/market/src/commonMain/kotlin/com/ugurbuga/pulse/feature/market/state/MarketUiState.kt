package com.ugurbuga.pulse.feature.market.state

import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint

data class MarketUiState(
    val connectionStatus: ConnectionStatus = ConnectionStatus.Connecting,
    val ticks: Map<MarketSymbol, CurrencyTick> = emptyMap(),
    val priceHistory: Map<MarketSymbol, List<TickHistoryPoint>> = emptyMap(),
    val selectedSymbol: MarketSymbol = MarketSymbol.USDTRY,
    val lastUpdatedText: String = "—",
    val detailSymbol: MarketSymbol? = null,
    val selectedCategory: String = "Tümü",
    val favoriteSymbols: Set<MarketSymbol> = emptySet(),
    val priceAlerts: Map<MarketSymbol, Double> = emptyMap(),
    val isDarkTheme: Boolean = true,
    val searchQuery: String = ""
)
