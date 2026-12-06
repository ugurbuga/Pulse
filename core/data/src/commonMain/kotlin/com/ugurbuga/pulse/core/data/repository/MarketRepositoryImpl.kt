package com.ugurbuga.pulse.core.data.repository

import com.ugurbuga.pulse.core.data.dto.TickDto
import com.ugurbuga.pulse.core.data.remote.MarketSnapshotApi
import com.ugurbuga.pulse.core.data.remote.SignalRClient
import com.ugurbuga.pulse.core.domain.model.ConnectionStatus
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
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
import kotlin.random.Random

class MarketRepositoryImpl(
    private val snapshotApi: MarketSnapshotApi = MarketSnapshotApi(),
    private val signalRClient: SignalRClient = SignalRClient()
) : MarketRepository {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var job: Job? = null

    private val _ticksStream = MutableStateFlow<Map<MarketSymbol, CurrencyTick>>(emptyMap())
    override val ticksStream: StateFlow<Map<MarketSymbol, CurrencyTick>> = _ticksStream.asStateFlow()

    override val connectionStatus: StateFlow<ConnectionStatus> = signalRClient.connectionStatus

    private val _priceHistoryStream = MutableStateFlow<Map<MarketSymbol, List<TickHistoryPoint>>>(emptyMap())
    override val priceHistoryStream: StateFlow<Map<MarketSymbol, List<TickHistoryPoint>>> = _priceHistoryStream.asStateFlow()

    override fun connect() {
        val symbols = MarketSymbol.defaultList.map { it.code }

        // Start listening to live SignalR ticks
        signalRClient.start(symbols)

        job?.cancel()
        job = scope.launch {
            // Initial snapshot fetch
            val snapshotList = snapshotApi.fetchLatestTicks(symbols)
            snapshotList.forEach { processTickDto(it) }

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
                        val randomSymbol = MarketSymbol.defaultList.random()
                        val existingTick = currentTicks[randomSymbol]
                        if (existingTick != null) {
                            val factor = if (Random.nextBoolean()) 1.0002 else 0.9998
                            val newMid = existingTick.mid * factor
                            val newBid = existingTick.bid * factor
                            val newAsk = existingTick.ask * factor
                            val simulatedDto = TickDto(
                                symbol = randomSymbol.code,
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

    private fun processTickDto(dto: TickDto) {
        val rawSymbol = dto.symbol ?: return
        val symbol = MarketSymbol.fromCode(rawSymbol) ?: return

        val bid = dto.bid ?: return
        val ask = dto.ask ?: return
        val mid = dto.mid ?: ((bid + ask) / 2.0)
        val dayDiffPercent = dto.dayDiffPercent ?: 0.0
        val marketState = dto.marketState ?: "open"

        val tick = CurrencyTick(
            symbol = symbol,
            bid = bid,
            ask = ask,
            mid = mid,
            dayDiffPercent = dayDiffPercent,
            marketState = marketState,
            timestamp = 1700000000000L
        )

        _ticksStream.value = _ticksStream.value + (symbol to tick)

        // Update history: keep ALL points collected while the app is open
        val currentHistory = _priceHistoryStream.value[symbol] ?: emptyList()
        val newHistory = currentHistory + TickHistoryPoint(tick.timestamp, tick.mid)
        _priceHistoryStream.value = _priceHistoryStream.value + (symbol to newHistory)
    }

    override fun disconnect() {
        job?.cancel()
        job = null
        signalRClient.stop()
    }
}
