package com.ugurbuga.pulse.core.domain.model

enum class MarketSymbol(
    val base: CurrencyUnit,
    val quote: CurrencyUnit,
    val marketCategory: MarketCategory,
    val decimalDigits: Int
) {
    USDTRY(CurrencyUnit.USD, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    EURTRY(CurrencyUnit.EUR, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    GBPTRY(CurrencyUnit.GBP, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    CHFTRY(CurrencyUnit.CHF, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    CADTRY(CurrencyUnit.CAD, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    JPYTRY(CurrencyUnit.JPY, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    AUDTRY(CurrencyUnit.AUD, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    SARTRY(CurrencyUnit.SAR, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    AEDTRY(CurrencyUnit.AED, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    RUBTRY(CurrencyUnit.RUB, CurrencyUnit.TRY, MarketCategory.FOREX, 4),
    EURUSD(CurrencyUnit.EUR, CurrencyUnit.USD, MarketCategory.FOREX, 5),
    GBPUSD(CurrencyUnit.GBP, CurrencyUnit.USD, MarketCategory.FOREX, 5),
    USDJPY(CurrencyUnit.USD, CurrencyUnit.JPY, MarketCategory.FOREX, 3),
    USDCHF(CurrencyUnit.USD, CurrencyUnit.CHF, MarketCategory.FOREX, 4),
    AUDUSD(CurrencyUnit.AUD, CurrencyUnit.USD, MarketCategory.FOREX, 4),
    USDCAD(CurrencyUnit.USD, CurrencyUnit.CAD, MarketCategory.FOREX, 4),
    NZDUSD(CurrencyUnit.NZD, CurrencyUnit.USD, MarketCategory.FOREX, 4),

    XAUUSD(CurrencyUnit.XAU, CurrencyUnit.USD, MarketCategory.COMMODITY, 2),
    XAGUSD(CurrencyUnit.XAG, CurrencyUnit.USD, MarketCategory.COMMODITY, 3),
    XPTUSD(CurrencyUnit.XPT, CurrencyUnit.USD, MarketCategory.COMMODITY, 2),
    XPDUSD(CurrencyUnit.XPD, CurrencyUnit.USD, MarketCategory.COMMODITY, 2),
    BRENT(CurrencyUnit.BRENT, CurrencyUnit.USD, MarketCategory.COMMODITY, 2),
    WTI(CurrencyUnit.WTI, CurrencyUnit.USD, MarketCategory.COMMODITY, 2),
    NATGAS(CurrencyUnit.NATGAS, CurrencyUnit.USD, MarketCategory.COMMODITY, 3),
    COPPER(CurrencyUnit.COPPER, CurrencyUnit.USD, MarketCategory.COMMODITY, 3),

    BTCUSD(CurrencyUnit.BTC, CurrencyUnit.USD, MarketCategory.CRYPTO, 2),
    ETHUSD(CurrencyUnit.ETH, CurrencyUnit.USD, MarketCategory.CRYPTO, 2),
    SOLUSD(CurrencyUnit.SOL, CurrencyUnit.USD, MarketCategory.CRYPTO, 2),
    XRPUSD(CurrencyUnit.XRP, CurrencyUnit.USD, MarketCategory.CRYPTO, 4),
    ADAUSD(CurrencyUnit.ADA, CurrencyUnit.USD, MarketCategory.CRYPTO, 4),
    DOGEUSD(CurrencyUnit.DOGE, CurrencyUnit.USD, MarketCategory.CRYPTO, 4),
    AVAXUSD(CurrencyUnit.AVAX, CurrencyUnit.USD, MarketCategory.CRYPTO, 2),
    BNBUSD(CurrencyUnit.BNB, CurrencyUnit.USD, MarketCategory.CRYPTO, 2),
    DOTUSD(CurrencyUnit.DOT, CurrencyUnit.USD, MarketCategory.CRYPTO, 2),
    LINKUSD(CurrencyUnit.LINK, CurrencyUnit.USD, MarketCategory.CRYPTO, 2),
    LTCUSD(CurrencyUnit.LTC, CurrencyUnit.USD, MarketCategory.CRYPTO, 2),

    BIST100(CurrencyUnit.BIST100, CurrencyUnit.TRY, MarketCategory.INDEX, 2),
    SPX500(CurrencyUnit.SPX500, CurrencyUnit.USD, MarketCategory.INDEX, 2),
    NAS100(CurrencyUnit.NAS100, CurrencyUnit.USD, MarketCategory.INDEX, 2),
    GER40(CurrencyUnit.GER40, CurrencyUnit.EUR, MarketCategory.INDEX, 2);

    val code: String = "${base.code}${quote.code}"
    val displayName: String = "${base.code} / ${quote.code}"
    val description: String = "${base.code} / ${quote.code}"
    val category: String = marketCategory.code

    companion object {
        fun fromCode(code: String): MarketSymbol? {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
        }

        val defaultList = entries.toList()
    }
}
