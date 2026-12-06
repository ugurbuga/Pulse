package com.ugurbuga.pulse.core.data.remote

import com.ugurbuga.pulse.core.data.dto.TickDto
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

class MarketSnapshotApi(
    private val client: HttpClient = HttpClient {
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

    suspend fun fetchLatestTicks(symbols: List<String>): List<TickDto> {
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
                        } catch (_: Exception) {}
                    }
                }
                jsonElement is kotlinx.serialization.json.JsonArray -> {
                    jsonElement.jsonArray.forEach { element ->
                        try {
                            val tick = jsonParser.decodeFromJsonElement(TickDto.serializer(), element)
                            result.add(tick)
                        } catch (_: Exception) {}
                    }
                }
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }
}
