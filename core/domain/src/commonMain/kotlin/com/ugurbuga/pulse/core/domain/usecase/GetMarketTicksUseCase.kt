package com.ugurbuga.pulse.core.domain.usecase

import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
import com.ugurbuga.pulse.core.domain.repository.MarketRepository
import kotlinx.coroutines.flow.StateFlow

class GetMarketTicksUseCase(
    private val repository: MarketRepository
) {
    operator fun invoke(): StateFlow<Map<MarketSymbol, CurrencyTick>> {
        return repository.ticksStream
    }
}
