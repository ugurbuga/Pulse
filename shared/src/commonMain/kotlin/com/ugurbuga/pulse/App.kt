package com.ugurbuga.pulse

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.inspecto.Inspecto
import com.ugurbuga.inspecto.InspectoOverlay
import com.ugurbuga.previo.runtime.Previo
import com.ugurbuga.previo.runtime.PrevioColors
import com.ugurbuga.previo.runtime.PrevioConfig
import com.ugurbuga.previo.runtime.PrevioOverlay
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.feature.market.MarketOverviewRoute

@Composable
fun App() {
    PulseTheme {
        val colorScheme = MaterialTheme.colorScheme
        val typography = MaterialTheme.typography
        val pulseColors = PulseColors.colors

        SetStatusBarColor(isDarkTheme = pulseColors.isDark)

        MarketOverviewRoute(
            onOpenNetworkInspector = { Inspecto.launch() },
            onOpenPrevioCatalog = { Previo.launch() }
        )

        InspectoOverlay {}
        PrevioOverlay(
            config = PrevioConfig(
                title = "Previo Component Catalog",
                typography = typography,
                colorScheme = colorScheme,
                isDarkTheme = pulseColors.isDark,
                colors = PrevioColors(
                    screenBackground = pulseColors.background,
                    cardBackground = pulseColors.surface,
                    primaryText = pulseColors.textPrimary,
                    secondaryText = pulseColors.textSecondary,
                    dividerOrBorder = pulseColors.border,
                    chipSelectedBackground = pulseColors.primary,
                    chipSelectedText = Color.White,
                    iconTint = pulseColors.textPrimary,
                    badgeBackground = pulseColors.surfaceSecondary,
                    badgeText = pulseColors.textPrimary
                )
            )
        ) {}
    }
}

@Preview(name = "[Test] [Test] [Test] [Test]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun Test() {
    Text("Test")
}
