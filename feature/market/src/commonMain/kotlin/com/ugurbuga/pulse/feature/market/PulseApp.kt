package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.ugurbuga.pulse.core.data.local.LocalSettingsStorage
import com.ugurbuga.pulse.core.designsystem.component.BottomNavigationBar
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.MarketTabId
import com.ugurbuga.pulse.core.domain.model.ThemeOption
import com.ugurbuga.pulse.core.domain.model.UserSettings

fun loadUserSettings(): UserSettings {
    val initialTabStr = LocalSettingsStorage.getString("initial_tab", MarketTabId.HOME.name)
    val initialTab =
        runCatching { MarketTabId.valueOf(initialTabStr) }.getOrDefault(MarketTabId.HOME)

    val allTabs = MarketTabId.entries.toList()
    val tabOrderStr = LocalSettingsStorage.getString("tab_order", "")
    val tabOrder = if (tabOrderStr.isNotBlank()) {
        val parsed = tabOrderStr.split(",")
            .mapNotNull { runCatching { MarketTabId.valueOf(it.trim()) }.getOrNull() }
        if (parsed.size == allTabs.size && parsed.containsAll(allTabs)) {
            parsed
        } else {
            UserSettings().tabOrder
        }
    } else {
        UserSettings().tabOrder
    }

    val themeOptionStr = LocalSettingsStorage.getString("theme_option", ThemeOption.DARK.name)
    val themeOption =
        runCatching { ThemeOption.valueOf(themeOptionStr) }.getOrDefault(ThemeOption.DARK)

    return UserSettings(
        themeOption = themeOption,
        initialTab = if (allTabs.contains(initialTab)) initialTab else MarketTabId.HOME,
        tabOrder = tabOrder
    )
}

fun saveUserSettings(settings: UserSettings) {
    LocalSettingsStorage.putString("initial_tab", settings.initialTab.name)
    LocalSettingsStorage.putString("tab_order", settings.tabOrder.joinToString(",") { it.name })
    LocalSettingsStorage.putString("theme_option", settings.themeOption.name)
}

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
    var userSettings by remember { mutableStateOf(loadUserSettings()) }
    var selectedTab by remember { mutableStateOf(userSettings.initialTab) }
    val focusManager = LocalFocusManager.current

    val systemDark = isSystemInDarkTheme()
    val currentIsDark = when (userSettings.themeOption) {
        ThemeOption.DARK -> true
        ThemeOption.LIGHT -> false
        ThemeOption.SYSTEM -> systemDark
    }
    LaunchedEffect(userSettings.themeOption, systemDark) {
        viewModel.setDarkTheme(currentIsDark)
    }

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
                            onNavigateToAssets = { selectedTab = MarketTabId.FAVORITES },
                            onReconnect = { viewModel.reconnect() }
                        )
                    }

                    MarketTabId.CONVERTER -> {
                        ConverterScreen(
                            ticks = uiState.ticks,
                            onNavigateToAssets = { selectedTab = MarketTabId.FAVORITES }
                        )
                    }

                    MarketTabId.FAVORITES -> {
                        AssetsScreen(
                            state = uiState,
                            onToggleFavorite = { sym -> viewModel.toggleFavorite(sym) },
                            onSearchQueryChange = { query -> viewModel.setAssetsSearchQuery(query) },
                            onCategoryChange = { cat -> viewModel.setAssetsCategory(cat) }
                        )
                    }

                    MarketTabId.NEWS -> {
                        NewsScreen()
                    }

                    MarketTabId.SETTINGS -> {
                        SettingsScreen(
                            userSettings = userSettings,
                            onThemeSelect = { option ->
                                val updated = userSettings.copy(themeOption = option)
                                userSettings = updated
                                saveUserSettings(updated)
                                val newIsDark = when (option) {
                                    ThemeOption.DARK -> true
                                    ThemeOption.LIGHT -> false
                                    ThemeOption.SYSTEM -> systemDark
                                }
                                viewModel.setDarkTheme(newIsDark)
                            },
                            onInitialTabSelect = { tab ->
                                val updated = userSettings.copy(initialTab = tab)
                                userSettings = updated
                                saveUserSettings(updated)
                            },
                            onReorderTabs = { newOrder ->
                                val updated = userSettings.copy(tabOrder = newOrder)
                                userSettings = updated
                                saveUserSettings(updated)
                            },
                            onResetDefaults = {
                                val updated = UserSettings()
                                userSettings = updated
                                saveUserSettings(updated)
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
