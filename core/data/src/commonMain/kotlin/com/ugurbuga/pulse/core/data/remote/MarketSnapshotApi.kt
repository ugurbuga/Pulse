package com.ugurbuga.pulse.core.data.remote

import com.ugurbuga.inspecto.InspectoKtorLogging
import com.ugurbuga.pulse.core.data.dto.TickDto
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class RemoteSymbolDto(
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("exchange") val exchange: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("digits") val digits: Int? = 4,
    @SerialName("isActive") val isActive: Boolean? = true
)

@Serializable
data class OhlcCandleDto(
    @SerialName("openTime") val openTime: String? = null,
    @SerialName("open") val open: Double? = 0.0,
    @SerialName("high") val high: Double? = 0.0,
    @SerialName("low") val low: Double? = 0.0,
    @SerialName("close") val close: Double? = 0.0,
    @SerialName("volume") val volume: Double? = 0.0,
    @SerialName("isOpen") val isOpen: Boolean? = false
)

@Serializable
data class MarketNewsItemDto(
    @SerialName("title") val title: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("publisher") val publisher: String? = null,
    @SerialName("publishedDate") val publishedDate: String? = null
)

@Serializable
data class CalendarEventDto(
    @SerialName("name") val name: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("time") val time: String? = null,
    @SerialName("importance") val importance: String? = null,
    @SerialName("actual") val actual: String? = null,
    @SerialName("forecast") val forecast: String? = null,
    @SerialName("previous") val previous: String? = null
)

class MarketSnapshotApi(
    private val client: HttpClient = HttpClient {
        install(InspectoKtorLogging)
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }
) {
    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun fetchSymbolsWithDays(quotedWithinDays: Int = 7): List<RemoteSymbolDto> {
        return try {
            val responseText = client.get("https://biquote.io/api/symbols") {
                parameter("quotedWithinDays", quotedWithinDays)
                header("Accept-Language", "tr")
            }.bodyAsText()

            val jsonElement = jsonParser.parseToJsonElement(responseText)
            val result = mutableListOf<RemoteSymbolDto>()
            if (jsonElement is kotlinx.serialization.json.JsonArray) {
                jsonElement.jsonArray.forEach { element ->
                    try {
                        val dto =
                            jsonParser.decodeFromJsonElement(RemoteSymbolDto.serializer(), element)
                        if (dto.isActive == true && dto.name.isNotBlank()) {
                            result.add(dto)
                        }
                    } catch (_: Exception) {
                    }
                }
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchAvailableSymbols(): List<String> {
        return try {
            val responseText = client.get("https://biquote.io/api/symbols") {
                header("Accept-Language", "tr")
            }.bodyAsText()
            val jsonElement = jsonParser.parseToJsonElement(responseText)
            val symbols = mutableListOf<String>()
            if (jsonElement is kotlinx.serialization.json.JsonArray) {
                jsonElement.jsonArray.forEach { element ->
                    try {
                        val obj = element.jsonObject
                        val name = obj["name"]?.toString()?.trim('"')
                        val isActive = obj["isActive"]?.toString()?.lowercase() == "true"
                        if (!name.isNullOrBlank() && isActive) {
                            symbols.add(name)
                        }
                    } catch (_: Exception) {
                    }
                }
            }
            symbols
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchLatestTicks(symbols: List<String>): List<TickDto> {
        if (symbols.isEmpty()) return emptyList()
        return try {
            val responseText = client.get("https://biquote.io/api/latest") {
                symbols.forEach { symbol ->
                    parameter("symbols", symbol)
                }
            }.bodyAsText()

            val jsonElement = jsonParser.parseToJsonElement(responseText)
            val result = mutableListOf<TickDto>()

            when {
                jsonElement is JsonObject -> {
                    jsonElement.forEach { (_, value) ->
                        try {
                            val tick = jsonParser.decodeFromJsonElement(TickDto.serializer(), value)
                            result.add(tick)
                        } catch (_: Exception) {
                        }
                    }
                }

                jsonElement is kotlinx.serialization.json.JsonArray -> {
                    jsonElement.jsonArray.forEach { element ->
                        try {
                            val tick =
                                jsonParser.decodeFromJsonElement(TickDto.serializer(), element)
                            result.add(tick)
                        } catch (_: Exception) {
                        }
                    }
                }
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchOhlcData(
        symbol: String,
        interval: String = "1h",
        limit: Int = 100
    ): List<OhlcCandleDto> {
        return try {
            val cleanSymbol = symbol.replace("/", "").replace(" ", "").trim()
            val responseText = client.get("https://biquote.io/api/$cleanSymbol/ohlc") {
                parameter("interval", interval)
                parameter("limit", limit)
            }.bodyAsText()

            val jsonElement = jsonParser.parseToJsonElement(responseText)
            val result = mutableListOf<OhlcCandleDto>()

            val barsArray = when {
                jsonElement is JsonObject -> jsonElement["bars"] as? kotlinx.serialization.json.JsonArray
                    ?: jsonElement["data"] as? kotlinx.serialization.json.JsonArray
                    ?: jsonElement["candles"] as? kotlinx.serialization.json.JsonArray

                jsonElement is kotlinx.serialization.json.JsonArray -> jsonElement
                else -> null
            }

            barsArray?.forEach { element ->
                try {
                    val candle =
                        jsonParser.decodeFromJsonElement(OhlcCandleDto.serializer(), element)
                    result.add(candle)
                } catch (_: Exception) {
                    try {
                        val obj = element.jsonObject
                        val openTimeStr = obj["openTime"]?.jsonPrimitive?.contentOrNull
                            ?: obj["time"]?.jsonPrimitive?.contentOrNull
                            ?: obj["t"]?.jsonPrimitive?.contentOrNull
                        val open = obj["open"]?.jsonPrimitive?.doubleOrNull
                            ?: obj["o"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                        val high = obj["high"]?.jsonPrimitive?.doubleOrNull
                            ?: obj["h"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                        val low = obj["low"]?.jsonPrimitive?.doubleOrNull
                            ?: obj["l"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                        val close = obj["close"]?.jsonPrimitive?.doubleOrNull
                            ?: obj["c"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                        val volume = obj["volume"]?.jsonPrimitive?.doubleOrNull
                            ?: obj["v"]?.jsonPrimitive?.doubleOrNull ?: 0.0

                        if (close > 0 || open > 0) {
                            result.add(OhlcCandleDto(openTimeStr, open, high, low, close, volume))
                        }
                    } catch (_: Exception) {
                    }
                }
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchMarketNews(
        symbol: String = "",
        language: String = "tr"
    ): List<MarketNewsItemDto> {
        return try {
            val responseText = client.get("https://biquote.io/api/news/market") {
                if (symbol.isNotBlank()) parameter("symbol", symbol)
                parameter("language", language)
                parameter("country", "TR")
                parameter("maxResults", 10)
            }.bodyAsText()

            val jsonElement = jsonParser.parseToJsonElement(responseText)
            val result = mutableListOf<MarketNewsItemDto>()
            if (jsonElement is kotlinx.serialization.json.JsonArray) {
                jsonElement.jsonArray.forEach { element ->
                    try {
                        val item = jsonParser.decodeFromJsonElement(
                            MarketNewsItemDto.serializer(),
                            element
                        )
                        if (!item.title.isNullOrBlank()) {
                            result.add(item)
                        }
                    } catch (_: Exception) {
                    }
                }
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchCalendarEvents(): List<CalendarEventDto> {
        return try {
            val responseText = client.get("https://biquote.io/api/calendar").bodyAsText()
            val jsonElement = jsonParser.parseToJsonElement(responseText)
            val result = mutableListOf<CalendarEventDto>()
            if (jsonElement is kotlinx.serialization.json.JsonArray) {
                jsonElement.jsonArray.forEach { element ->
                    try {
                        val event =
                            jsonParser.decodeFromJsonElement(CalendarEventDto.serializer(), element)
                        if (!event.name.isNullOrBlank()) {
                            result.add(event)
                        }
                    } catch (_: Exception) {
                    }
                }
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }
}
