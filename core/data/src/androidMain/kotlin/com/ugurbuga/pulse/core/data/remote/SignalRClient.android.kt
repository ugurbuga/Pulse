package com.ugurbuga.pulse.core.data.remote

import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.ugurbuga.pulse.core.data.dto.TickDto
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray

actual class SignalRClient actual constructor() {
    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private var hubConnection: HubConnection? = null
    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Connecting)
    actual val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus

    private val _tickFlow = MutableSharedFlow<TickDto>(extraBufferCapacity = 64)
    actual val tickFlow: SharedFlow<TickDto> = _tickFlow

    actual fun start(symbols: List<String>) {
        if (hubConnection != null && hubConnection?.connectionState != HubConnectionState.DISCONNECTED) {
            return
        }

        _connectionStatus.value = ConnectionStatus.Connecting

        val connection = HubConnectionBuilder
            .create("https://biquote.io/hubs/tick")
            .build()

        connection.on("ReceiveTick", { payloadAny ->
            try {
                val payloadString = payloadAny.toString()
                val jsonElement = jsonParser.parseToJsonElement(payloadString)
                val ticks = mutableListOf<TickDto>()
                if (jsonElement is JsonArray) {
                    jsonElement.jsonArray.forEach { elem ->
                        try {
                            ticks.add(jsonParser.decodeFromJsonElement(TickDto.serializer(), elem))
                        } catch (_: Exception) {
                        }
                    }
                } else if (jsonElement is JsonObject) {
                    try {
                        ticks.add(
                            jsonParser.decodeFromJsonElement(
                                TickDto.serializer(),
                                jsonElement
                            )
                        )
                    } catch (_: Exception) {
                    }
                }
                ticks.forEach { tick ->
                    _tickFlow.tryEmit(tick)
                }
            } catch (_: Exception) {
            }
        }, Any::class.java)

        connection.onClosed { error ->
            _connectionStatus.value = ConnectionStatus.Error(error?.message ?: "Disconnected")
        }

        hubConnection = connection

        CoroutineScope(Dispatchers.IO).launch {
            try {
                connection.start().blockingAwait()
                _connectionStatus.value = ConnectionStatus.Connected
                connection.invoke("Subscribe", symbols).blockingAwait()
            } catch (e: Exception) {
                _connectionStatus.value = ConnectionStatus.Error(e.message ?: "Connection failed")
            }
        }
    }

    actual fun stop() {
        try {
            hubConnection?.stop()
        } catch (_: Exception) {
        }
        hubConnection = null
        _connectionStatus.value = ConnectionStatus.Connecting
    }
}
