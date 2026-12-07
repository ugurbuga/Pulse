package com.ugurbuga.pulse.core.domain.model

enum class MarketTabId {
    HOME,
    CONVERTER,
    FAVORITES,
    NEWS,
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
        MarketTabId.CONVERTER,
        MarketTabId.FAVORITES,
        MarketTabId.NEWS,
        MarketTabId.SETTINGS
    )
)
