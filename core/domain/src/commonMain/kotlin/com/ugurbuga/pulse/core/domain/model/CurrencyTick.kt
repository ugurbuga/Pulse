package com.ugurbuga.pulse.core.domain.model

data class CurrencyTick(
    val symbol: MarketSymbol,
    val bid: Double,
    val ask: Double,
    val mid: Double = (bid + ask) / 2.0,
    val dayDiffPercent: Double = 0.0,
    val marketState: String = "open",
    val timestamp: Long = 0L
)
