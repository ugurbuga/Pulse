package com.ugurbuga.pulse.core.data.remote

import com.ugurbuga.pulse.core.data.dto.TickDto
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

actual class SignalRClient actual constructor() {
    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Connecting)
    actual val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus

    private val _tickFlow = MutableSharedFlow<TickDto>()
    actual val tickFlow: SharedFlow<TickDto> = _tickFlow

    actual fun start(symbols: List<String>) {
        _connectionStatus.value = ConnectionStatus.Connected
    }

    actual fun stop() {}
}
