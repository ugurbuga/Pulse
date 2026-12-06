package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.cross_rate_subtitle
import com.ugurbuga.pulse.core.designsystem.generated.resources.cross_rate_title
import org.jetbrains.compose.resources.stringResource
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.MarketSymbol
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun CrossRateMatrix(
    ticks: Map<MarketSymbol, CurrencyTick>,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val usdTry = ticks[MarketSymbol.USDTRY]?.mid ?: 34.85
    val eurTry = ticks[MarketSymbol.EURTRY]?.mid ?: 38.20
    val gbpTry = ticks[MarketSymbol.GBPTRY]?.mid ?: 45.10
    val eurUsd = ticks[MarketSymbol.EURUSD]?.mid ?: 1.0850

    val matrixPairs = listOf(
        Pair("EUR/USD", formatPrice(eurUsd, 4)),
        Pair("EUR/TRY", formatPrice(eurTry, 4)),
        Pair("USD/TRY", formatPrice(usdTry, 4)),
        Pair("GBP/TRY", formatPrice(gbpTry, 4))
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(themeColors.surface)
            .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.cross_rate_title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.textPrimary
                )
                Text(
                    text = stringResource(Res.string.cross_rate_subtitle),
                    fontSize = 11.sp,
                    color = themeColors.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val chunked = matrixPairs.chunked(2)
            chunked.forEach { pairRow ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pairRow.forEach { (pairName, pairRate) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(themeColors.surfaceSecondary)
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = pairName,
                                    fontSize = 11.sp,
                                    color = themeColors.textSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = pairRate,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.textPrimary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Preview(name = "[DesignSystem] [CrossRateMatrix] [Default] [Dark]", showBackground = true, backgroundColor = 0xFF171A18)
@Composable
fun CrossRateMatrixDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            CrossRateMatrix(ticks = emptyMap())
        }
    }
}

@Preview(name = "[DesignSystem] [CrossRateMatrix] [Default] [Light]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun CrossRateMatrixLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            CrossRateMatrix(ticks = emptyMap())
        }
    }
}
