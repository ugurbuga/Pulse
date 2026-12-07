package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.designsystem.util.noRippleClickable
import com.ugurbuga.pulse.core.domain.model.CurrencyTick
import com.ugurbuga.pulse.core.domain.model.TickHistoryPoint
import kotlinx.coroutines.delay

@Composable
fun PriceCard(
    tick: CurrencyTick?,
    symbol: String,
    history: List<TickHistoryPoint> = emptyList(),
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = PulseColors.colors
    var previousPrice by remember { mutableStateOf<Double?>(null) }
    var flashColor by remember { mutableStateOf(Color.Transparent) }

    val animatedFlashColor by animateColorAsState(
        targetValue = flashColor,
        animationSpec = tween(durationMillis = 400)
    )

    LaunchedEffect(tick?.mid) {
        val newMid = tick?.mid
        if (newMid != null && previousPrice != null && newMid != previousPrice) {
            flashColor = if (newMid > previousPrice!!) colors.positive.copy(alpha = 0.25f)
            else colors.negative.copy(alpha = 0.25f)
            delay(400)
            flashColor = Color.Transparent
        }
        if (newMid != null) {
            previousPrice = newMid
        }
    }

    val dayDiff = tick?.dayDiffPercent ?: 0.0
    val changeColor =
        if (dayDiff > 0) colors.positive else if (dayDiff < 0) colors.negative else colors.textSecondary
    val arrowPrefix = if (dayDiff > 0) "▲ " else if (dayDiff < 0) "▼ " else ""

    val flagEmoji = getFlagEmoji(symbol)
    val formattedPair = if (symbol.length == 6) "${symbol.take(3)} / ${symbol.drop(3)}" else symbol
    val categoryText =
        if (symbol.contains("USD") || symbol.contains("TRY") || symbol.contains("EUR")) "Forex" else "Market"
    val decimals =
        if (symbol.contains("JPY") || symbol.contains("XAU") || symbol.contains("BTC") || symbol.contains(
                "ETH"
            )
        ) 2 else 4

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .background(animatedFlashColor)
            .border(0.5.dp, colors.border.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
            .noRippleClickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Left: Asset Flag / Icon + Name & Category
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1.2f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = flagEmoji,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = formattedPair,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        letterSpacing = (-0.3).sp,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = categoryText,
                        fontSize = 11.sp,
                        color = colors.textSecondary,
                        maxLines = 1
                    )
                }
            }

            // 2. Center: Real-Time Dynamic Live Sparkline Chart
            Box(
                modifier = Modifier.weight(0.8f),
                contentAlignment = Alignment.Center
            ) {
                MiniSparklineCanvas(
                    history = history,
                    lineColor = changeColor,
                    modifier = Modifier.size(width = 54.dp, height = 24.dp)
                )
            }

            // 3. Right: Rate + Change Badge + Favorite Star
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.weight(1.2f)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatPrice(tick?.mid, decimals),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(changeColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$arrowPrefix${formatPercent(tick?.dayDiffPercent)}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = changeColor
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Per-Card Star Favorite Button
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (isFavorite) colors.primary.copy(alpha = 0.15f) else colors.surfaceSecondary)
                        .noRippleClickable { onToggleFavorite() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = "Favori",
                        tint = if (isFavorite) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MiniSparklineCanvas(
    history: List<TickHistoryPoint>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    if (history.size < 2) return

    val pointsData = remember(history) {
        val prices = history.map { it.price }
        val minP = prices.minOrNull() ?: 0.0
        val maxP = prices.maxOrNull() ?: 1.0
        val range = (maxP - minP).coerceAtLeast(0.00001)
        prices.map { ((it - minP) / range).toFloat() }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val stepX = width / (pointsData.size - 1)

        val points = pointsData.mapIndexed { index, v ->
            Offset(index * stepX, height - (v * (height - 4.dp.toPx()) + 2.dp.toPx()))
        }

        val path = Path().apply {
            points.forEachIndexed { i, p ->
                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
        }

        val fillPath = Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.3f), Color.Transparent)
            )
        )
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

fun getFlagEmoji(symbol: String): String {
    return when (symbol.uppercase()) {
        "USDTRY" -> "🇺🇸"
        "EURTRY" -> "🇪🇺"
        "GBPTRY" -> "🇬🇧"
        "CHFTRY" -> "🇨🇭"
        "CADTRY" -> "🇨🇦"
        "JPYTRY" -> "🇯🇵"
        "AUDTRY" -> "🇦🇺"
        "EURUSD" -> "🇪🇺"
        "GBPUSD" -> "🇬🇧"
        "USDJPY" -> "🇯🇵"
        "USDCHF" -> "🇨🇭"
        "AUDUSD" -> "🇦🇺"
        "USDCAD" -> "🇨🇦"
        "NZDUSD" -> "🇳🇿"
        "XAUUSD" -> "🥇"
        "XAGUSD" -> "🥈"
        "BRENT" -> "🛢️"
        "WTI" -> "⛽"
        "BTCUSD" -> "₿"
        "ETHUSD" -> "Ξ"
        "SOLUSD" -> "◎"
        "XRPUSD" -> "✕"
        "BIST100" -> "🇹🇷"
        else -> "🌐"
    }
}

fun formatPrice(value: Double?, decimals: Int = 2, isTurkish: Boolean = true): String {
    if (value == null || value.isNaN() || value.isInfinite()) return "—"

    val thousandSep = if (isTurkish) '.' else ','
    val decimalSep = if (isTurkish) ',' else '.'

    val absVal = kotlin.math.abs(value)
    val factor = when (decimals) {
        0 -> 1.0
        1 -> 10.0
        2 -> 100.0
        3 -> 1000.0
        4 -> 10000.0
        5 -> 100000.0
        else -> 100.0
    }

    val rounded = (absVal * factor + 0.5).toLong()
    val integerPart = rounded / factor.toLong()
    val fractionalPart = rounded % factor.toLong()

    val intStr = integerPart.toString()
    val sb = StringBuilder()
    val len = intStr.length
    for (i in 0 until len) {
        if (i > 0 && (len - i) % 3 == 0) {
            sb.append(thousandSep)
        }
        sb.append(intStr[i])
    }

    val sign = if (value < 0) "-" else ""

    if (decimals == 0) {
        return "$sign$sb"
    }

    val fracStr = fractionalPart.toString().padStart(decimals, '0')
    return "$sign$sb$decimalSep$fracStr"
}

fun formatPercent(value: Double?): String {
    if (value == null || value.isNaN() || value.isInfinite()) return "—"
    val prefix = if (value > 0) "+" else ""
    val formattedVal = formatPrice(value, decimals = 2, isTurkish = true)
    return "$prefix$formattedVal%"
}

fun sanitizeNumberInput(input: String): String {
    val sb = StringBuilder()
    var hasDecimalSep = false
    for (ch in input) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if ((ch == '.' || ch == ',') && !hasDecimalSep) {
            sb.append(ch)
            hasDecimalSep = true
        }
    }
    return sb.toString()
}

fun parseFormattedNumber(input: String): Double? {
    if (input.isBlank()) return null
    val normalized = input.replace(',', '.')
    return normalized.toDoubleOrNull()
}

@Preview(
    name = "[DesignSystem] [8] [PriceCard] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun PriceCardDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            PriceCard(
                tick = CurrencyTick(
                    symbol = "USDTRY",
                    bid = 50.90,
                    ask = 50.98,
                    mid = 50.9485,
                    dayDiffPercent = 0.12
                ),
                symbol = "USDTRY",
                history = listOf(
                    TickHistoryPoint(1000L, 50.80),
                    TickHistoryPoint(2000L, 50.88),
                    TickHistoryPoint(3000L, 50.9485)
                ),
                isFavorite = true
            )
        }
    }
}

@Preview(
    name = "[DesignSystem] [8] [PriceCard] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun PriceCardLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            PriceCard(
                tick = CurrencyTick(
                    symbol = "EURTRY",
                    bid = 55.10,
                    ask = 55.25,
                    mid = 55.1859,
                    dayDiffPercent = -0.25
                ),
                symbol = "EURTRY",
                history = listOf(
                    TickHistoryPoint(1000L, 55.30),
                    TickHistoryPoint(2000L, 55.20),
                    TickHistoryPoint(3000L, 55.1859)
                ),
                isFavorite = false
            )
        }
    }
}
