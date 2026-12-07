package com.ugurbuga.pulse.core.designsystem.component

import androidx.compose.foundation.background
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
import com.ugurbuga.pulse.core.designsystem.generated.resources.high_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.low_label
import com.ugurbuga.pulse.core.designsystem.generated.resources.price_range_title
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun HighLowRangeBar(
    currentPrice: Double,
    lowPrice: Double,
    highPrice: Double,
    decimalDigits: Int,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val range = (highPrice - lowPrice).coerceAtLeast(0.00001)
    val fraction = ((currentPrice - lowPrice) / range).toFloat().coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${stringResource(Res.string.low_label)}${
                    formatPrice(
                        lowPrice,
                        decimalDigits
                    )
                }",
                fontSize = 11.sp,
                color = themeColors.negative,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(Res.string.price_range_title),
                fontSize = 11.sp,
                color = themeColors.textSecondary
            )
            Text(
                text = "${stringResource(Res.string.high_label)}${
                    formatPrice(
                        highPrice,
                        decimalDigits
                    )
                }",
                fontSize = 11.sp,
                color = themeColors.positive,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(themeColors.surfaceSecondary)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(themeColors.primary)
            )
        }
    }
}

@Preview(
    name = "[DesignSystem] [5] [HighLowRangeBar] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun HighLowRangeBarDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            HighLowRangeBar(
                currentPrice = 34.85,
                lowPrice = 34.60,
                highPrice = 35.10,
                decimalDigits = 2
            )
        }
    }
}

@Preview(
    name = "[DesignSystem] [5] [HighLowRangeBar] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun HighLowRangeBarLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            HighLowRangeBar(
                currentPrice = 34.85,
                lowPrice = 34.60,
                highPrice = 35.10,
                decimalDigits = 2
            )
        }
    }
}
