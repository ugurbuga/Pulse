package com.ugurbuga.pulse.core.domain.repository

import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import kotlinx.coroutines.flow.StateFlow

interface MarketRepository {
    val ticksStream: StateFlow<Map<MarketSymbol, CurrencyTick>>
    val connectionStatus: StateFlow<ConnectionStatus>
    val priceHistoryStream: StateFlow<Map<MarketSymbol, List<TickHistoryPoint>>>
    fun connect()
    fun disconnect()
}
