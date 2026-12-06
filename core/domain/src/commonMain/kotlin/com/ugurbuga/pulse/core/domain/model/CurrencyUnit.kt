package com.ugurbuga.pulse.core.domain.model

enum class CurrencyUnit(val code: String) {
    USD("USD"),
    TRY("TRY"),
    EUR("EUR"),
    GBP("GBP"),
    CHF("CHF"),
    CAD("CAD"),
    JPY("JPY"),
    AUD("AUD"),
    SAR("SAR"),
    AED("AED"),
    RUB("RUB"),
    NZD("NZD"),
    XAU("XAU"),
    XAG("XAG"),
    XPT("XPT"),
    XPD("XPD"),
    BRENT("BRENT"),
    WTI("WTI"),
    NATGAS("NATGAS"),
    COPPER("COPPER"),
    BTC("BTC"),
    ETH("ETH"),
    SOL("SOL"),
    XRP("XRP"),
    ADA("ADA"),
    DOGE("DOGE"),
    AVAX("AVAX"),
    BNB("BNB"),
    DOT("DOT"),
    LINK("LINK"),
    LTC("LTC"),
    BIST100("BIST100"),
    SPX500("SPX500"),
    NAS100("NAS100"),
    GER40("GER40");

    companion object {
        fun fromCode(code: String): CurrencyUnit? {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
        }
    }
}
