package com.ugurbuga.pulse.core.domain.repository

import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import kotlinx.coroutines.flow.StateFlow

interface MarketRepository {
    val ticksStream: StateFlow<Map<String, CurrencyTick>>
    val connectionStatus: StateFlow<ConnectionStatus>
    val priceHistoryStream: StateFlow<Map<String, List<TickHistoryPoint>>>
    fun connect()
    fun updateSubscriptions(symbols: List<String>)
    fun disconnect()
}
