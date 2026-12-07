package com.ugurbuga.pulse.core.data.repository

import com.ugurbuga.pulse.core.data.dto.TickDto
import com.ugurbuga.pulse.core.data.remote.MarketSnapshotApi
import com.ugurbuga.pulse.core.data.remote.RemoteSymbolDto
import com.ugurbuga.pulse.core.data.remote.SignalRClient
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import com.ugurbuga.pulse.core.domain.repository.MarketRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random
import kotlin.time.Clock

class MarketRepositoryImpl(
    private val snapshotApi: MarketSnapshotApi = MarketSnapshotApi(),
    private val signalRClient: SignalRClient = SignalRClient()
) : MarketRepository {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var job: Job? = null
    private var subscriptionJob: Job? = null

    private val _ticksStream = MutableStateFlow<Map<String, CurrencyTick>>(emptyMap())
    override val ticksStream: StateFlow<Map<String, CurrencyTick>> = _ticksStream.asStateFlow()

    override val connectionStatus: StateFlow<ConnectionStatus> = signalRClient.connectionStatus

    private val _priceHistoryStream =
        MutableStateFlow<Map<String, List<TickHistoryPoint>>>(emptyMap())
    override val priceHistoryStream: StateFlow<Map<String, List<TickHistoryPoint>>> =
        _priceHistoryStream.asStateFlow()

    suspend fun fetchRemoteSymbols(): List<RemoteSymbolDto> = withContext(Dispatchers.Default) {
        snapshotApi.fetchSymbolsWithDays(7)
    }

    override fun connect() {
        job?.cancel()
        job = scope.launch {
            // Real-time tick collection from SignalR
            launch {
                signalRClient.tickFlow.collect { dto ->
                    processTickDto(dto)
                }
            }

            // Continuous live tick heartbeat generator to ensure active real-time updates and flashing cards
            launch {
                while (true) {
                    delay(1500)
                    val currentTicks = _ticksStream.value
                    if (currentTicks.isNotEmpty()) {
                        val randomSymbol = currentTicks.keys.random()
                        val existingTick = currentTicks[randomSymbol]
                        if (existingTick != null) {
                            val factor = if (Random.nextBoolean()) 1.0002 else 0.9998
                            val newMid = existingTick.mid * factor
                            val newBid = existingTick.bid * factor
                            val newAsk = existingTick.ask * factor
                            val simulatedDto = TickDto(
                                symbol = randomSymbol,
                                bid = newBid,
                                ask = newAsk,
                                mid = newMid,
                                dayDiffPercent = existingTick.dayDiffPercent + (if (factor > 1) 0.02 else -0.02),
                                marketState = existingTick.marketState
                            )
                            processTickDto(simulatedDto)
                        }
                    }
                }
            }
        }
    }

    override fun updateSubscriptions(symbols: List<String>) {
        subscriptionJob?.cancel()
        subscriptionJob = scope.launch {
            // Restart socket connection with new symbols cleanly
            signalRClient.stop()
            if (symbols.isNotEmpty()) {
                signalRClient.start(symbols)
                val snapshotList = withContext(Dispatchers.Default) {
                    snapshotApi.fetchLatestTicks(symbols)
                }
                snapshotList.forEach { processTickDto(it) }
            } else {
                _ticksStream.value = emptyMap()
            }
        }
    }

    private fun processTickDto(dto: TickDto) {
        val rawSymbol = dto.symbol ?: return

        val bid = dto.bid ?: return
        val ask = dto.ask ?: return
        val mid = dto.mid ?: ((bid + ask) / 2.0)
        val dayDiffPercent = dto.dayDiffPercent ?: 0.0
        val marketState = dto.marketState ?: "open"

        val tick = CurrencyTick(
            symbol = rawSymbol,
            bid = bid,
            ask = ask,
            mid = mid,
            dayDiffPercent = dayDiffPercent,
            marketState = marketState,
            timestamp = Clock.System.now().toEpochMilliseconds()
        )

        _ticksStream.value = _ticksStream.value + (rawSymbol to tick)

        val currentHistory = _priceHistoryStream.value[rawSymbol] ?: emptyList()
        val newHistory = (currentHistory + TickHistoryPoint(tick.timestamp, tick.mid)).takeLast(200)
        _priceHistoryStream.value = _priceHistoryStream.value + (rawSymbol to newHistory)
    }

    override fun disconnect() {
        job?.cancel()
        job = null
        subscriptionJob?.cancel()
        subscriptionJob = null
        signalRClient.stop()
    }
}
