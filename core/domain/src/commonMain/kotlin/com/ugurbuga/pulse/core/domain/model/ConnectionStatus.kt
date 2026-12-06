package com.ugurbuga.pulse.core.domain.model

sealed interface ConnectionStatus {
    data object Connecting : ConnectionStatus
    data object Connected : ConnectionStatus
    data class Reconnecting(val attempt: Int = 1) : ConnectionStatus
    data class Error(val message: String) : ConnectionStatus
}
