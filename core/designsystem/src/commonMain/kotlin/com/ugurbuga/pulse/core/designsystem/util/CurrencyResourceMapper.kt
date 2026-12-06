package com.ugurbuga.pulse.core.designsystem.util

import androidx.compose.runtime.Composable
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.ugurbuga.pulse.core.domain.model.CurrencyUnit
import com.ugurbuga.pulse.core.domain.model.MarketCategory
import com.ugurbuga.pulse.core.domain.model.MarketSymbol

fun CurrencyUnit.toNameResource(): StringResource {
    return when (this) {
        CurrencyUnit.USD -> Res.string.curr_usd
        CurrencyUnit.TRY -> Res.string.curr_try
        CurrencyUnit.EUR -> Res.string.curr_eur
        CurrencyUnit.GBP -> Res.string.curr_gbp
        CurrencyUnit.CHF -> Res.string.curr_chf
        CurrencyUnit.CAD -> Res.string.curr_cad
        CurrencyUnit.JPY -> Res.string.curr_jpy
        CurrencyUnit.AUD -> Res.string.curr_aud
        CurrencyUnit.SAR -> Res.string.curr_sar
        CurrencyUnit.AED -> Res.string.curr_aed
        CurrencyUnit.RUB -> Res.string.curr_rub
        CurrencyUnit.NZD -> Res.string.curr_nzd
        CurrencyUnit.XAU -> Res.string.curr_xau
        CurrencyUnit.XAG -> Res.string.curr_xag
        CurrencyUnit.XPT -> Res.string.curr_xpt
        CurrencyUnit.XPD -> Res.string.curr_xpd
        CurrencyUnit.BRENT -> Res.string.curr_brent
        CurrencyUnit.WTI -> Res.string.curr_wti
        CurrencyUnit.NATGAS -> Res.string.curr_natgas
        CurrencyUnit.COPPER -> Res.string.curr_copper
        CurrencyUnit.BTC -> Res.string.curr_btc
        CurrencyUnit.ETH -> Res.string.curr_eth
        CurrencyUnit.SOL -> Res.string.curr_sol
        CurrencyUnit.XRP -> Res.string.curr_xrp
        CurrencyUnit.ADA -> Res.string.curr_ada
        CurrencyUnit.DOGE -> Res.string.curr_doge
        CurrencyUnit.AVAX -> Res.string.curr_avax
        CurrencyUnit.BNB -> Res.string.curr_bnb
        CurrencyUnit.DOT -> Res.string.curr_dot
        CurrencyUnit.LINK -> Res.string.curr_link
        CurrencyUnit.LTC -> Res.string.curr_ltc
        CurrencyUnit.BIST100 -> Res.string.curr_bist100
        CurrencyUnit.SPX500 -> Res.string.curr_spx500
        CurrencyUnit.NAS100 -> Res.string.curr_nas100
        CurrencyUnit.GER40 -> Res.string.curr_ger40
    }
}

fun MarketCategory.toTitleResource(): StringResource {
    return when (this) {
        MarketCategory.FOREX -> Res.string.cat_forex
        MarketCategory.COMMODITY -> Res.string.cat_commodity
        MarketCategory.CRYPTO -> Res.string.cat_crypto
        MarketCategory.INDEX -> Res.string.cat_index
    }
}

@Composable
fun CurrencyUnit.rememberLocalizedName(): String {
    return stringResource(this.toNameResource())
}

@Composable
fun MarketCategory.rememberLocalizedTitle(): String {
    return stringResource(this.toTitleResource())
}

@Composable
fun MarketSymbol.rememberDisplayName(): String {
    return stringResource(Res.string.display_format, base.code, quote.code)
}

@Composable
fun MarketSymbol.rememberDescription(): String {
    val baseName = stringResource(base.toNameResource())
    val quoteName = stringResource(quote.toNameResource())
    return stringResource(Res.string.description_format, baseName, quoteName)
}
