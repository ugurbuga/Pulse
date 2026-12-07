package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.data.remote.RemoteSymbolDto
import com.ugurbuga.pulse.core.designsystem.component.HeaderBackgroundGlow
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.assets_not_found
import com.ugurbuga.pulse.core.designsystem.generated.resources.assets_search_placeholder
import com.ugurbuga.pulse.core.designsystem.generated.resources.assets_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.cat_all
import com.ugurbuga.pulse.core.designsystem.generated.resources.cat_commodity
import com.ugurbuga.pulse.core.designsystem.generated.resources.cat_crypto
import com.ugurbuga.pulse.core.designsystem.generated.resources.cat_forex
import com.ugurbuga.pulse.core.designsystem.generated.resources.cat_index
import com.ugurbuga.pulse.core.designsystem.generated.resources.search_icon_desc
import com.ugurbuga.pulse.core.designsystem.generated.resources.select_icon_desc
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.MarketCategory
import com.ugurbuga.pulse.feature.market.state.MarketUiState
import org.jetbrains.compose.resources.stringResource

@Composable
fun AssetsScreen(
    state: MarketUiState,
    onToggleFavorite: (String) -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onCategoryChange: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val categoryScrollState = rememberScrollState()

    val catAll = stringResource(Res.string.cat_all)
    val catForex = stringResource(Res.string.cat_forex)
    val catCommodity = stringResource(Res.string.cat_commodity)
    val catCrypto = stringResource(Res.string.cat_crypto)
    val catIndex = stringResource(Res.string.cat_index)

    val categoryItems = listOf(
        catAll to Icons.Default.Apps,
        catForex to Icons.Default.AttachMoney,
        catCommodity to Icons.Default.Diamond,
        catCrypto to Icons.Default.CurrencyBitcoin,
        catIndex to Icons.AutoMirrored.Filled.ShowChart
    )

    val filteredRemoteSymbols = state.remoteSymbols.filter { dto ->
        val marketCat = when (dto.type?.lowercase()) {
            "crypto" -> MarketCategory.CRYPTO
            "commodity" -> MarketCategory.COMMODITY
            "index" -> MarketCategory.INDEX
            else -> MarketCategory.FOREX
        }
        val matchesCategory = when (state.assetsCategory) {
            catAll -> true
            catForex -> marketCat == MarketCategory.FOREX
            catCommodity -> marketCat == MarketCategory.COMMODITY
            catCrypto -> marketCat == MarketCategory.CRYPTO
            catIndex -> marketCat == MarketCategory.INDEX
            else -> true
        }
        val matchesQuery = state.assetsSearchQuery.isBlank() ||
                dto.name.contains(state.assetsSearchQuery, ignoreCase = true) ||
                (dto.description?.contains(state.assetsSearchQuery, ignoreCase = true) == true)

        matchesCategory && matchesQuery
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
    ) {
        HeaderBackgroundGlow(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(Res.string.assets_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar for Assets
            OutlinedTextField(
                value = state.assetsSearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        stringResource(Res.string.assets_search_placeholder),
                        fontSize = 12.sp,
                        color = themeColors.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = stringResource(Res.string.search_icon_desc),
                        tint = themeColors.primary
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = themeColors.primary,
                    unfocusedBorderColor = themeColors.border,
                    focusedContainerColor = themeColors.surface,
                    unfocusedContainerColor = themeColors.surface,
                    focusedTextColor = themeColors.textPrimary,
                    unfocusedTextColor = themeColors.textPrimary
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(categoryScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                categoryItems.forEach { (category, icon) ->
                    val isSelected = category == state.assetsCategory
                    val containerBg =
                        if (isSelected) themeColors.primary else themeColors.surfaceSecondary
                    val contentColor = if (isSelected) Color.White else themeColors.textSecondary

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(containerBg)
                            .clickable { onCategoryChange(category) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = category,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = category,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // High Performance LazyColumn for Symbols List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (filteredRemoteSymbols.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(Res.string.assets_not_found),
                            fontSize = 13.sp,
                            color = themeColors.textSecondary,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                } else {
                    items(filteredRemoteSymbols, key = { it.name }) { dto ->
                        val isSelected = state.favoriteSymbols.contains(dto.name)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(themeColors.surface)
                                .clickable { onToggleFavorite(dto.name) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dto.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = themeColors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = dto.description ?: dto.name,
                                    fontSize = 12.sp,
                                    color = themeColors.textSecondary,
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = stringResource(Res.string.select_icon_desc),
                                tint = if (isSelected) themeColors.primary else themeColors.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(
    name = "[Market] [4] [AssetsScreen] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun AssetsScreenDarkPreview() {
    PulseTheme(darkTheme = true) {
        AssetsScreen(
            state = MarketUiState(
                remoteSymbols = listOf(
                    RemoteSymbolDto(
                        "USDTRY",
                        "US Dollar vs Turkish Lira",
                        "Forex",
                        "FOREX",
                        "TRY",
                        4,
                        true
                    ),
                    RemoteSymbolDto(
                        "EURTRY",
                        "Euro vs Turkish Lira",
                        "Forex",
                        "FOREX",
                        "TRY",
                        4,
                        true
                    )
                )
            )
        )
    }
}
