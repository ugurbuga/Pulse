package com.ugurbuga.pulse.feature.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.pulse.core.data.local.LocalSettingsStorage
import com.ugurbuga.pulse.core.data.remote.RemoteSymbolDto
import com.ugurbuga.pulse.core.data.repository.MarketRepositoryImpl
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.ThemeOption
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import com.ugurbuga.pulse.core.domain.repository.MarketRepository
import com.ugurbuga.pulse.feature.market.state.MarketUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MarketOverviewViewModel(
    private val repository: MarketRepository = MarketRepositoryImpl()
) : ViewModel() {

    private val selectedSymbolState = MutableStateFlow("USDTRY")
    private val detailSymbolState = MutableStateFlow<String?>(null)
    private val selectedCategoryState = MutableStateFlow("Tümü")
    private val favoriteSymbolsState = MutableStateFlow<Set<String>>(emptySet())
    private val priceAlertsState = MutableStateFlow<Map<String, Double>>(emptyMap())
    private val isDarkThemeState = MutableStateFlow(true)
    private val searchQueryState = MutableStateFlow("")

    private val remoteSymbolsState = MutableStateFlow<List<RemoteSymbolDto>>(emptyList())
    private val assetsSearchQueryState = MutableStateFlow("")
    private val assetsCategoryState = MutableStateFlow("Tümü")

    val uiState: StateFlow<MarketUiState> = combine(
        repository.connectionStatus,
        repository.ticksStream,
        repository.priceHistoryStream,
        selectedSymbolState,
        detailSymbolState,
        selectedCategoryState,
        searchQueryState,
        remoteSymbolsState,
        assetsSearchQueryState,
        assetsCategoryState
    ) { args ->
        val status = args[0] as ConnectionStatus

        @Suppress("UNCHECKED_CAST")
        val ticks = args[1] as Map<String, CurrencyTick>

        @Suppress("UNCHECKED_CAST")
        val history = args[2] as Map<String, List<TickHistoryPoint>>
        val selected = args[3] as String
        val detail = args[4] as String?
        val category = args[5] as String
        val query = args[6] as String

        @Suppress("UNCHECKED_CAST")
        val remoteSyms = args[7] as List<RemoteSymbolDto>
        val assetsQuery = args[8] as String
        val assetsCat = args[9] as String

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
            searchQuery = query,
            remoteSymbols = remoteSyms,
            assetsSearchQuery = assetsQuery,
            assetsCategory = assetsCat
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MarketUiState()
    )

    init {
        // Load persisted tracked symbols
        val savedFavsString = LocalSettingsStorage.getString("favorite_symbols", "")
        val savedFavs = if (savedFavsString.isNotBlank()) {
            savedFavsString.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        } else {
            emptySet()
        }
        favoriteSymbolsState.value = savedFavs

        val themeOptionStr = LocalSettingsStorage.getString("theme_option", ThemeOption.DARK.name)
        val themeOption =
            runCatching { ThemeOption.valueOf(themeOptionStr) }.getOrDefault(ThemeOption.DARK)
        if (themeOption == ThemeOption.LIGHT) {
            isDarkThemeState.value = false
        } else if (themeOption == ThemeOption.DARK) {
            isDarkThemeState.value = true
        }

        repository.connect()
        if (savedFavs.isNotEmpty()) {
            repository.updateSubscriptions(savedFavs.toList())
        }

        fetchRemoteSymbolsInBackground()
    }

    private fun fetchRemoteSymbolsInBackground() {
        viewModelScope.launch(Dispatchers.Default) {
            if (repository is MarketRepositoryImpl) {
                val symbols = repository.fetchRemoteSymbols()
                remoteSymbolsState.value = symbols
            }
        }
    }

    fun selectSymbol(symbol: String) {
        selectedSymbolState.value = symbol
    }

    fun showDetail(symbol: String) {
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

    fun setAssetsSearchQuery(query: String) {
        assetsSearchQueryState.value = query
    }

    fun setAssetsCategory(category: String) {
        assetsCategoryState.value = category
    }

    fun toggleFavorite(symbol: String) {
        val current = favoriteSymbolsState.value
        val newFavorites = if (current.contains(symbol)) {
            current - symbol
        } else {
            current + symbol
        }
        favoriteSymbolsState.value = newFavorites
        LocalSettingsStorage.putString("favorite_symbols", newFavorites.joinToString(","))
        repository.updateSubscriptions(newFavorites.toList())
    }

    fun setPriceAlert(symbol: String, alertPrice: Double) {
        priceAlertsState.value = priceAlertsState.value + (symbol to alertPrice)
    }

    fun removePriceAlert(symbol: String) {
        priceAlertsState.value = priceAlertsState.value - symbol
    }

    fun toggleTheme() {
        isDarkThemeState.value = !isDarkThemeState.value
    }

    fun setDarkTheme(isDark: Boolean) {
        isDarkThemeState.value = isDark
    }

    fun reconnect() {
        repository.connect()
        val currentFavs = favoriteSymbolsState.value
        if (currentFavs.isNotEmpty()) {
            repository.updateSubscriptions(currentFavs.toList())
        }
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
