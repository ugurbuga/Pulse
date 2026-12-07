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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_converter
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_favorites
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_home
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_news
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_settings
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.MarketTabId
import org.jetbrains.compose.resources.stringResource

@Composable
fun BottomNavigationBar(
    selectedTab: MarketTabId,
    tabOrder: List<MarketTabId>,
    onTabSelected: (MarketTabId) -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(themeColors.surface, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .border(
                0.5.dp,
                themeColors.border,
                RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            )
            .padding(vertical = 12.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabOrder.forEach { tabId ->
            val isSelected = tabId == selectedTab
            val tintColor = if (isSelected) themeColors.primary else themeColors.textSecondary
            val tabInfo: Pair<ImageVector, String> = when (tabId) {
                MarketTabId.HOME -> Pair(Icons.Filled.Home, stringResource(Res.string.tab_home))
                MarketTabId.CONVERTER -> Pair(
                    Icons.Filled.CurrencyExchange,
                    stringResource(Res.string.tab_converter)
                )

                MarketTabId.FAVORITES -> Pair(
                    Icons.Filled.Star,
                    stringResource(Res.string.tab_favorites)
                )

                MarketTabId.NEWS -> Pair(
                    Icons.Filled.Newspaper,
                    stringResource(Res.string.tab_news)
                )

                MarketTabId.SETTINGS -> Pair(
                    Icons.Filled.Settings,
                    stringResource(Res.string.tab_settings)
                )
            }
            val icon = tabInfo.first
            val label = tabInfo.second

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onTabSelected(tabId) }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tintColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = tintColor
                )
                Spacer(modifier = Modifier.height(3.dp))
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(width = 16.dp, height = 3.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(themeColors.primary)
                    )
                } else {
                    Spacer(modifier = Modifier.height(3.dp))
                }
            }
        }
    }
}

@Preview(
    name = "[DesignSystem] [1] [BottomNavigationBar] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun BottomNavigationBarDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            BottomNavigationBar(
                selectedTab = MarketTabId.HOME,
                tabOrder = listOf(
                    MarketTabId.HOME,
                    MarketTabId.CONVERTER,
                    MarketTabId.FAVORITES,
                    MarketTabId.NEWS,
                    MarketTabId.SETTINGS
                ),
                onTabSelected = {}
            )
        }
    }
}

@Preview(
    name = "[DesignSystem] [1] [BottomNavigationBar] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun BottomNavigationBarLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            BottomNavigationBar(
                selectedTab = MarketTabId.HOME,
                tabOrder = listOf(
                    MarketTabId.HOME,
                    MarketTabId.CONVERTER,
                    MarketTabId.FAVORITES,
                    MarketTabId.NEWS,
                    MarketTabId.SETTINGS
                ),
                onTabSelected = {}
            )
        }
    }
}
