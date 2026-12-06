package com.ugurbuga.pulse.core.data.remote

import com.ugurbuga.pulse.core.data.dto.TickDto
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

expect class SignalRClient() {
    val connectionStatus: StateFlow<ConnectionStatus>
    val tickFlow: SharedFlow<TickDto>
    fun start(symbols: List<String>)
    fun stop()
}
