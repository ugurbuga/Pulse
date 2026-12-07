package com.ugurbuga.pulse.core.domain.model

enum class MarketCategory(val code: String) {
    FOREX("FOREX"),
    COMMODITY("COMMODITY"),
    CRYPTO("CRYPTO"),
    INDEX("INDEX");

    companion object {
        fun fromCode(code: String): MarketCategory? {
            return entries.firstOrNull {
                it.code.equals(code, ignoreCase = true) || it.name.equals(
                    code,
                    ignoreCase = true
                )
            }
        }
    }
}
