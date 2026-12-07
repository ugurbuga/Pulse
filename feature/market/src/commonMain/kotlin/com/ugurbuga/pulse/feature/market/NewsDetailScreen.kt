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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.data.remote.MarketNewsItemDto
import com.ugurbuga.pulse.core.designsystem.component.HeaderBackgroundGlow
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.back
import com.ugurbuga.pulse.core.designsystem.generated.resources.go_to_source
import com.ugurbuga.pulse.core.designsystem.generated.resources.news_detail_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.next_news
import com.ugurbuga.pulse.core.designsystem.generated.resources.prev_news
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import org.jetbrains.compose.resources.stringResource

@Composable
fun NewsDetailScreen(
    newsList: List<MarketNewsItemDto>,
    initialIndex: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val uriHandler = LocalUriHandler.current
    var currentIndex by remember { mutableStateOf(initialIndex) }
    val currentNews = newsList.getOrNull(currentIndex) ?: newsList.firstOrNull() ?: return

    val newsUrl = currentNews.url

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
            .statusBarsPadding()
    ) {
        HeaderBackgroundGlow(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(themeColors.surfaceSecondary)
                        .clickable { onBackClick() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.back),
                        tint = themeColors.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(Res.string.back),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )
                }

                Text(
                    text = "${stringResource(Res.string.news_detail_title)} (${currentIndex + 1}/${newsList.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.textPrimary
                )

                Spacer(modifier = Modifier.size(36.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // News Content Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(themeColors.surface)
                    .border(1.dp, themeColors.border, RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = currentNews.title ?: stringResource(Res.string.news_detail_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary,
                        lineHeight = 24.sp
                    )

                    val pub = currentNews.publisher
                    val pubDate = currentNews.publishedDate
                    if (!pub.isNullOrBlank() || !pubDate.isNullOrBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!pub.isNullOrBlank()) {
                                Text(
                                    text = pub,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.primary
                                )
                            }
                            if (!pubDate.isNullOrBlank()) {
                                Text(
                                    text = pubDate,
                                    fontSize = 11.sp,
                                    color = themeColors.textSecondary
                                )
                            }
                        }
                        HorizontalDivider(color = themeColors.border)
                    }

                    val desc = currentNews.description
                    if (!desc.isNullOrBlank()) {
                        Text(
                            text = desc,
                            fontSize = 14.sp,
                            color = themeColors.textSecondary,
                            lineHeight = 22.sp
                        )
                    }

                    if (!newsUrl.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(themeColors.primary)
                                .clickable {
                                    runCatching {
                                        uriHandler.openUri(newsUrl)
                                    }
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = stringResource(Res.string.go_to_source),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(Res.string.go_to_source),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Previous / Next Pagination Buttons at the Bottom
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (currentIndex > 0) themeColors.surfaceSecondary else themeColors.surfaceSecondary.copy(
                                alpha = 0.4f
                            )
                        )
                        .clickable(enabled = currentIndex > 0) {
                            if (currentIndex > 0) currentIndex--
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.prev_news),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentIndex > 0) themeColors.textPrimary else themeColors.textSecondary.copy(
                            alpha = 0.5f
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (currentIndex < newsList.size - 1) themeColors.surfaceSecondary else themeColors.surfaceSecondary.copy(
                                alpha = 0.4f
                            )
                        )
                        .clickable(enabled = currentIndex < newsList.size - 1) {
                            if (currentIndex < newsList.size - 1) currentIndex++
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.next_news),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentIndex < newsList.size - 1) themeColors.textPrimary else themeColors.textSecondary.copy(
                            alpha = 0.5f
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
