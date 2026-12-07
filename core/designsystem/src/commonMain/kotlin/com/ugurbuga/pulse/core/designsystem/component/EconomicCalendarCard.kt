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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.economic_calendar
import com.ugurbuga.pulse.core.designsystem.generated.resources.today
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import org.jetbrains.compose.resources.stringResource

data class EconomicEvent(
    val time: String,
    val country: String,
    val title: String,
    val impact: String,
    val forecast: String
)

@Composable
fun EconomicCalendarCard(
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors

    val sampleEvents = listOf(
        EconomicEvent("15:30", "🇺🇸", "ABD Üretici Fiyat Endeksi (ÜFE)", "High", "%0.3"),
        EconomicEvent("16:00", "🇪🇺", "Euro Bölgesi Tüketici Güven Endeksi", "Medium", "-14.2"),
        EconomicEvent("18:00", "🇬🇧", "İngiltere Merkez Bankası Konuşması", "High", "—")
    )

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
                    text = stringResource(Res.string.economic_calendar),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.textPrimary
                )
                Text(
                    text = stringResource(Res.string.today),
                    fontSize = 11.sp,
                    color = themeColors.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            sampleEvents.forEach { event ->
                val impactBg = when (event.impact) {
                    "High" -> themeColors.negative.copy(alpha = 0.15f)
                    "Medium" -> themeColors.accent.copy(alpha = 0.15f)
                    else -> themeColors.surfaceSecondary
                }
                val impactColor = when (event.impact) {
                    "High" -> themeColors.negative
                    "Medium" -> themeColors.accent
                    else -> themeColors.textSecondary
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = event.time,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.primary
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(
                            text = event.country,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(
                            text = event.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = themeColors.textPrimary,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(impactBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = event.impact.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = impactColor
                        )
                    }
                }
            }
        }
    }
}

@Preview(
    name = "[DesignSystem] [3] [EconomicCalendarCard] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun EconomicCalendarCardDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            EconomicCalendarCard()
        }
    }
}

@Preview(
    name = "[DesignSystem] [3] [EconomicCalendarCard] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun EconomicCalendarCardLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            EconomicCalendarCard()
        }
    }
}
