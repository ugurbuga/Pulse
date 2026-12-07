package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.gainers
import com.ugurbuga.pulse.core.designsystem.generated.resources.losers
import com.ugurbuga.pulse.core.designsystem.generated.resources.market_movement
import com.ugurbuga.pulse.core.designsystem.generated.resources.waiting_data
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import org.jetbrains.compose.resources.stringResource

@Composable
fun MarketGainersLosersCard(
    ticks: Map<String, CurrencyTick>,
    onSymbolClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    var selectedTab by remember { mutableStateOf("Gainers") }

    val sortedGainers = remember(ticks) {
        ticks.values.sortedByDescending { it.dayDiffPercent }.take(3)
    }

    val sortedLosers = remember(ticks) {
        ticks.values.sortedBy { it.dayDiffPercent }.take(3)
    }

    val activeList = if (selectedTab == "Gainers") sortedGainers else sortedLosers

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(themeColors.surface)
            .border(0.5.dp, themeColors.border, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.market_movement),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.textPrimary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Gainers" to stringResource(Res.string.gainers),
                        "Losers" to stringResource(Res.string.losers)
                    ).forEach { (tabKey, tabLabel) ->
                        val isSelected = tabKey == selectedTab
                        val tabBg =
                            if (isSelected) themeColors.primary else themeColors.surfaceSecondary
                        val tabTextColor =
                            if (isSelected) themeColors.background else themeColors.textSecondary

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(tabBg)
                                .clickable { selectedTab = tabKey }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tabLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = tabTextColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (activeList.isEmpty()) {
                Text(
                    text = stringResource(Res.string.waiting_data),
                    fontSize = 12.sp,
                    color = themeColors.textSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                activeList.forEach { tick ->
                    val isPositive = tick.dayDiffPercent >= 0
                    val changeColor = if (isPositive) themeColors.positive else themeColors.negative
                    val decimals =
                        if (tick.symbol.contains("JPY") || tick.symbol.contains("XAU") || tick.symbol.contains(
                                "BTC"
                            ) || tick.symbol.contains("ETH")
                        ) 2 else 4

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSymbolClick(tick.symbol) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = getFlagEmoji(tick.symbol),
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Column {
                                Text(
                                    text = tick.symbol,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.textPrimary
                                )
                                Text(
                                    text = tick.symbol,
                                    fontSize = 10.sp,
                                    color = themeColors.textSecondary
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatPrice(tick.mid, decimals),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.textPrimary
                            )
                            Text(
                                text = formatPercent(tick.dayDiffPercent),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = changeColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(
    name = "[DesignSystem] [7] [MarketGainersLosersCard] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun MarketGainersLosersCardDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            MarketGainersLosersCard(ticks = emptyMap())
        }
    }
}

@Preview(
    name = "[DesignSystem] [7] [MarketGainersLosersCard] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun MarketGainersLosersCardLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            MarketGainersLosersCard(ticks = emptyMap())
        }
    }
}
