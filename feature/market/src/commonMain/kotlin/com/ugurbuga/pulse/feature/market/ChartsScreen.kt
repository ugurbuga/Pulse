package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.charts_title
import org.jetbrains.compose.resources.stringResource
import com.ugurbuga.pulse.core.designsystem.component.HistoricalChartCanvas
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.MarketSymbol

@Composable
fun ChartsScreen(
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = stringResource(Res.string.charts_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.textPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            HistoricalChartCanvas(
                symbol = MarketSymbol.USDTRY,
                currentPrice = 34.8520,
                liveHistory = emptyList()
            )
        }
    }
}

@Preview(name = "[Market] [ChartsScreen] [Default] [Dark]", showBackground = true, backgroundColor = 0xFF171A18)
@Composable
fun ChartsScreenDarkPreview() {
    PulseTheme(darkTheme = true) {
        ChartsScreen()
    }
}

@Preview(name = "[Market] [ChartsScreen] [Default] [Light]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun ChartsScreenLightPreview() {
    PulseTheme(darkTheme = false) {
        ChartsScreen()
    }
}
