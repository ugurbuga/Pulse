package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.ugurbuga.pulse.core.designsystem.component.BottomNavigationBar
import com.ugurbuga.pulse.core.designsystem.component.HeaderBackgroundGlow
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.MarketTabId
import com.ugurbuga.pulse.core.domain.model.ThemeOption
import com.ugurbuga.pulse.core.domain.model.UserSettings

@Composable
fun MarketOverviewRoute(
    viewModel: MarketOverviewViewModel = androidx.lifecycle.viewmodel.compose.viewModel { MarketOverviewViewModel() },
    onOpenNetworkInspector: () -> Unit = {},
    onOpenPrevioCatalog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    PulseApp(
        viewModel = viewModel,
        onOpenNetworkInspector = onOpenNetworkInspector,
        onOpenPrevioCatalog = onOpenPrevioCatalog,
        modifier = modifier
    )
}

@Composable
fun PulseApp(
    viewModel: MarketOverviewViewModel = androidx.lifecycle.viewmodel.compose.viewModel { MarketOverviewViewModel() },
    onOpenNetworkInspector: () -> Unit = {},
    onOpenPrevioCatalog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var userSettings by remember { mutableStateOf(UserSettings()) }
    var selectedTab by remember { mutableStateOf(userSettings.initialTab) }
    val focusManager = LocalFocusManager.current

    PulseTheme(darkTheme = uiState.isDarkTheme) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PulseColors.colors.background)
                .statusBarsPadding()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                    })
                }
        ) {
            // Core Global Header Background Glow (Behind all tabs)
            HeaderBackgroundGlow(
                modifier = Modifier.align(Alignment.TopCenter)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 64.dp)
            ) {
                when (selectedTab) {
                    MarketTabId.HOME -> {
                        MarketOverviewScreen(
                            state = uiState,
                            onSymbolSelected = { symbol -> viewModel.selectSymbol(symbol) },
                            onSymbolClick = { symbol -> viewModel.showDetail(symbol) },
                            onDismissDetail = { viewModel.hideDetail() },
                            onSelectCategory = { cat -> viewModel.selectCategory(cat) },
                            onSearchQueryChange = { query -> viewModel.setSearchQuery(query) },
                            onToggleFavorite = { sym -> viewModel.toggleFavorite(sym) },
                            onSetAlert = { sym, price -> viewModel.setPriceAlert(sym, price) }
                        )
                    }
                    MarketTabId.CHARTS -> {
                        ChartsScreen()
                    }
                    MarketTabId.CONVERTER -> {
                        ConverterScreen(ticks = uiState.ticks)
                    }
                    MarketTabId.FAVORITES -> {
                        FavoritesScreen(
                            ticks = uiState.ticks,
                            favoriteSymbols = uiState.favoriteSymbols,
                            priceHistory = uiState.priceHistory,
                            onToggleFavorite = { sym -> viewModel.toggleFavorite(sym) },
                            onSymbolSelected = { symbol ->
                                viewModel.selectSymbol(symbol)
                                viewModel.showDetail(symbol)
                            }
                        )
                    }
                    MarketTabId.SETTINGS -> {
                        SettingsScreen(
                            userSettings = userSettings,
                            onThemeSelect = { option ->
                                userSettings = userSettings.copy(themeOption = option)
                                if (option == ThemeOption.LIGHT && uiState.isDarkTheme) viewModel.toggleTheme()
                                else if (option == ThemeOption.DARK && !uiState.isDarkTheme) viewModel.toggleTheme()
                            },
                            onInitialTabSelect = { tab ->
                                userSettings = userSettings.copy(initialTab = tab)
                            },
                            onReorderTabs = { newOrder ->
                                userSettings = userSettings.copy(tabOrder = newOrder)
                            },
                            onResetDefaults = {
                                userSettings = UserSettings()
                            },
                            onOpenNetworkInspector = onOpenNetworkInspector,
                            onOpenPrevioCatalog = onOpenPrevioCatalog
                        )
                    }
                }
            }

            // Bottom Navigation Bar with Reordered Tabs
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                BottomNavigationBar(
                    selectedTab = selectedTab,
                    tabOrder = userSettings.tabOrder,
                    onTabSelected = { tab -> selectedTab = tab }
                )
            }
        }
    }
}
