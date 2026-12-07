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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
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
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.promo_title_1
import com.ugurbuga.pulse.core.designsystem.generated.resources.promo_title_2
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun PromoBannerCard(
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = PulseColors.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(0.5.dp, colors.border, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.promo_title_1),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = stringResource(Res.string.promo_title_2),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Orange Arrow Circle Button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Fırsatları İncele",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Preview(
    name = "[DesignSystem] [9] [PromoBannerCard] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun PromoBannerCardDarkPreview() {
    PulseTheme(darkTheme = true) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            PromoBannerCard()
        }
    }
}

@Preview(
    name = "[DesignSystem] [9] [PromoBannerCard] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun PromoBannerCardLightPreview() {
    PulseTheme(darkTheme = false) {
        Box(modifier = Modifier.background(PulseColors.colors.background).padding(16.dp)) {
            PromoBannerCard()
        }
    }
}
