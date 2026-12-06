package com.ugurbuga.pulse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.feature.market.MarketOverviewRoute
import com.ugurbuga.inspecto.Inspecto
import com.ugurbuga.inspecto.InspectoOverlay
import com.ugurbuga.previo.runtime.Previo
import com.ugurbuga.previo.runtime.PrevioConfig
import com.ugurbuga.previo.runtime.PrevioOverlay
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ugurbuga.pulse.core.designsystem.component.BottomNavigationBar
import com.ugurbuga.pulse.core.domain.model.MarketTabId

@Composable
fun App() {
    PulseTheme {
        val colorScheme = MaterialTheme.colorScheme
        val typography = MaterialTheme.typography
        val isDark = PulseColors.colors.isDark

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
                isDarkTheme = isDark
            )
        ) {}
    }
}

@Preview(name = "[Test] [Test] [Test] [Test]", showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
fun Test() {
    Text("Test")
}
