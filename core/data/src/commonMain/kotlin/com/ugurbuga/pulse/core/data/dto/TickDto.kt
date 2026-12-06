package com.ugurbuga.pulse.core.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class TickDto(
    val symbol: String? = null,
    val bid: Double? = null,
    val ask: Double? = null,
    val mid: Double? = null,
    val dayDiffPercent: Double? = null,
    val marketState: String? = "open"
)
