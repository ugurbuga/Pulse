package com.ugurbuga.pulse.feature.market.state

import com.ugurbuga.pulse.core.data.remote.RemoteSymbolDto
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint

data class MarketUiState(
    val connectionStatus: ConnectionStatus = ConnectionStatus.Connecting,
    val ticks: Map<String, CurrencyTick> = emptyMap(),
    val priceHistory: Map<String, List<TickHistoryPoint>> = emptyMap(),
    val selectedSymbol: String = "USDTRY",
    val lastUpdatedText: String = "—",
    val detailSymbol: String? = null,
    val selectedCategory: String = "Tümü",
    val favoriteSymbols: Set<String> = emptySet(),
    val priceAlerts: Map<String, Double> = emptyMap(),
    val isDarkTheme: Boolean = true,
    val searchQuery: String = "",
    val remoteSymbols: List<RemoteSymbolDto> = emptyList(),
    val assetsSearchQuery: String = "",
    val assetsCategory: String = "Tümü"
)
