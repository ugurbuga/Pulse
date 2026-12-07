package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.ugurbuga.pulse.core.data.remote.MarketNewsItemDto
import com.ugurbuga.pulse.core.data.remote.MarketSnapshotApi
import com.ugurbuga.pulse.core.designsystem.component.HeaderBackgroundGlow
import com.ugurbuga.pulse.core.designsystem.component.PulseLoading
import com.ugurbuga.pulse.core.designsystem.component.PulseLoadingVariant
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.market_news_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.news_not_found
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

@Composable
fun NewsScreen(
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    var newsItems by remember { mutableStateOf<List<MarketNewsItemDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedNews by remember { mutableStateOf<MarketNewsItemDto?>(null) }

    val api = remember { MarketSnapshotApi() }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) {
            newsItems = api.fetchMarketNews(language = "tr")
            isLoading = false
        }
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
                text = stringResource(Res.string.market_news_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    PulseLoading(
                        variant = PulseLoadingVariant.FullScreen,
                        message = "Piyasa haberleri yükleniyor…"
                    )
                }
            } else if (newsItems.isEmpty()) {
                Text(
                    text = stringResource(Res.string.news_not_found),
                    fontSize = 13.sp,
                    color = themeColors.textSecondary,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(newsItems) { news ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(themeColors.surface)
                                .border(0.5.dp, themeColors.border, RoundedCornerShape(14.dp))
                                .clickable { selectedNews = news }
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = news.title ?: "",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.textPrimary
                                )
                                val desc = news.description
                                if (!desc.isNullOrBlank()) {
                                    Text(
                                        text = desc,
                                        fontSize = 12.sp,
                                        color = themeColors.textSecondary,
                                        maxLines = 3
                                    )
                                }
                                val pub = news.publisher
                                val pubDate = news.publishedDate
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!pub.isNullOrBlank()) {
                                        Text(
                                            text = pub,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = themeColors.primary
                                        )
                                    }
                                    if (!pubDate.isNullOrBlank()) {
                                        Text(
                                            text = pubDate,
                                            fontSize = 10.sp,
                                            color = themeColors.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedNews != null) {
            val idx = newsItems.indexOf(selectedNews!!).coerceAtLeast(0)
            NewsDetailScreen(
                newsList = newsItems,
                initialIndex = idx,
                onBackClick = { selectedNews = null }
            )
        }
    }
}

@Preview(
    name = "[Market] [6] [NewsScreen] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun NewsScreenDarkPreview() {
    PulseTheme(darkTheme = true) {
        NewsScreen()
    }
}
