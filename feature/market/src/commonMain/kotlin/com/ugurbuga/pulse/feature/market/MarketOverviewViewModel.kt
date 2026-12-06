package com.ugurbuga.pulse.feature.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.pulse.core.data.repository.MarketRepositoryImpl
import com.ugurbuga.pulse.core.domain.repository.MarketRepository
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import com.ugurbuga.pulse.feature.market.state.MarketUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MarketOverviewViewModel(
    private val repository: MarketRepository = MarketRepositoryImpl()
) : ViewModel() {

    private val selectedSymbolState = MutableStateFlow(MarketSymbol.USDTRY)
    private val detailSymbolState = MutableStateFlow<MarketSymbol?>(null)
    private val selectedCategoryState = MutableStateFlow("Tümü")
    private val favoriteSymbolsState = MutableStateFlow<Set<MarketSymbol>>(emptySet())
    private val priceAlertsState = MutableStateFlow<Map<MarketSymbol, Double>>(emptyMap())
    private val isDarkThemeState = MutableStateFlow(true)
    private val searchQueryState = MutableStateFlow("")

    val uiState: StateFlow<MarketUiState> = combine(
        repository.connectionStatus,
        repository.ticksStream,
        repository.priceHistoryStream,
        selectedSymbolState,
        detailSymbolState,
        selectedCategoryState,
        searchQueryState
    ) { args ->
        val status = args[0] as ConnectionStatus
        @Suppress("UNCHECKED_CAST")
        val ticks = args[1] as Map<MarketSymbol, CurrencyTick>
        @Suppress("UNCHECKED_CAST")
        val history = args[2] as Map<MarketSymbol, List<TickHistoryPoint>>
        val selected = args[3] as MarketSymbol
        val detail = args[4] as MarketSymbol?
        val category = args[5] as String
        val query = args[6] as String

        val lastUpdate = ticks.values.maxOfOrNull { it.timestamp }?.let { formatTime(it) } ?: "—"
        MarketUiState(
            connectionStatus = status,
            ticks = ticks,
            priceHistory = history,
            selectedSymbol = selected,
            lastUpdatedText = lastUpdate,
            detailSymbol = detail,
            selectedCategory = category,
            favoriteSymbols = favoriteSymbolsState.value,
            priceAlerts = priceAlertsState.value,
            isDarkTheme = isDarkThemeState.value,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MarketUiState()
    )

    init {
        repository.connect()
    }

    fun selectSymbol(symbol: MarketSymbol) {
        selectedSymbolState.value = symbol
    }

    fun showDetail(symbol: MarketSymbol) {
        detailSymbolState.value = symbol
    }

    fun hideDetail() {
        detailSymbolState.value = null
    }

    fun selectCategory(category: String) {
        selectedCategoryState.value = category
    }

    fun setSearchQuery(query: String) {
        searchQueryState.value = query
    }

    fun toggleFavorite(symbol: MarketSymbol) {
        val current = favoriteSymbolsState.value
        if (current.contains(symbol)) {
            favoriteSymbolsState.value = current - symbol
        } else {
            favoriteSymbolsState.value = current + symbol
        }
    }

    fun setPriceAlert(symbol: MarketSymbol, alertPrice: Double) {
        priceAlertsState.value = priceAlertsState.value + (symbol to alertPrice)
    }

    fun removePriceAlert(symbol: MarketSymbol) {
        priceAlertsState.value = priceAlertsState.value - symbol
    }

    fun toggleTheme() {
        isDarkThemeState.value = !isDarkThemeState.value
    }

    override fun onCleared() {
        super.onCleared()
        repository.disconnect()
    }
}

fun formatTime(timestamp: Long): String {
    val seconds = (timestamp / 1000) % 86400
    val hours = (seconds / 3600 + 3) % 24
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    val h = hours.toString().padStart(2, '0')
    val m = mins.toString().padStart(2, '0')
    val s = secs.toString().padStart(2, '0')
    return "$h:$m:$s"
}
