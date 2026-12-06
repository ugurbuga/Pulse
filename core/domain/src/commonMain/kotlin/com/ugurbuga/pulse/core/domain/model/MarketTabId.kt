package com.ugurbuga.pulse.core.domain.model

enum class MarketTabId {
    HOME,
    CHARTS,
    CONVERTER,
    FAVORITES,
    SETTINGS
}

enum class ThemeOption {
    SYSTEM,
    LIGHT,
    DARK
}

data class UserSettings(
    val themeOption: ThemeOption = ThemeOption.DARK,
    val initialTab: MarketTabId = MarketTabId.HOME,
    val tabOrder: List<MarketTabId> = listOf(
        MarketTabId.HOME,
        MarketTabId.CHARTS,
        MarketTabId.CONVERTER,
        MarketTabId.FAVORITES,
        MarketTabId.SETTINGS
    )
)
