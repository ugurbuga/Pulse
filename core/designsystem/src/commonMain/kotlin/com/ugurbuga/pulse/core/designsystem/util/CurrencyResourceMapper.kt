package com.ugurbuga.pulse.core.designsystem.util

import androidx.compose.runtime.Composable
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.cat_commodity
import com.ugurbuga.pulse.core.designsystem.generated.resources.cat_crypto
import com.ugurbuga.pulse.core.designsystem.generated.resources.cat_forex
import com.ugurbuga.pulse.core.designsystem.generated.resources.cat_index
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_ada
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_aed
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_aud
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_avax
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_bist100
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_bnb
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_brent
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_btc
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_cad
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_chf
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_copper
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_doge
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_dot
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_eth
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_eur
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_gbp
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_ger40
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_jpy
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_link
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_ltc
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_nas100
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_natgas
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_nzd
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_rub
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_sar
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_sol
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_spx500
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_try
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_usd
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_wti
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_xag
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_xau
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_xpd
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_xpt
import com.ugurbuga.pulse.core.designsystem.generated.resources.curr_xrp
import com.ugurbuga.pulse.core.domain.model.CurrencyUnit
import com.ugurbuga.pulse.core.domain.model.MarketCategory
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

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
