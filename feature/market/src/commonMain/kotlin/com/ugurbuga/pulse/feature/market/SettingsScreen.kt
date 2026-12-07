package com.ugurbuga.pulse.feature.market

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsSystemDaydream
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ugurbuga.pulse.core.designsystem.component.HeaderBackgroundGlow
import com.ugurbuga.pulse.core.designsystem.generated.resources.Res
import com.ugurbuga.pulse.core.designsystem.generated.resources.dev_tools_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.initial_tab
import com.ugurbuga.pulse.core.designsystem.generated.resources.inspecto_subtitle
import com.ugurbuga.pulse.core.designsystem.generated.resources.inspecto_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.open_btn
import com.ugurbuga.pulse.core.designsystem.generated.resources.open_catalog_btn
import com.ugurbuga.pulse.core.designsystem.generated.resources.previo_subtitle
import com.ugurbuga.pulse.core.designsystem.generated.resources.previo_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.reset_defaults
import com.ugurbuga.pulse.core.designsystem.generated.resources.settings_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_converter
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_favorites
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_home
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_news
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_order_title
import com.ugurbuga.pulse.core.designsystem.generated.resources.tab_settings
import com.ugurbuga.pulse.core.designsystem.generated.resources.theme_auto
import com.ugurbuga.pulse.core.designsystem.generated.resources.theme_dark
import com.ugurbuga.pulse.core.designsystem.generated.resources.theme_day
import com.ugurbuga.pulse.core.designsystem.generated.resources.theme_light
import com.ugurbuga.pulse.core.designsystem.generated.resources.theme_night
import com.ugurbuga.pulse.core.designsystem.generated.resources.theme_section
import com.ugurbuga.pulse.core.designsystem.generated.resources.theme_system
import com.ugurbuga.pulse.core.designsystem.theme.PulseColors
import com.ugurbuga.pulse.core.designsystem.theme.PulseTheme
import com.ugurbuga.pulse.core.domain.model.MarketTabId
import com.ugurbuga.pulse.core.domain.model.ThemeOption
import com.ugurbuga.pulse.core.domain.model.UserSettings
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userSettings: UserSettings,
    onThemeSelect: (ThemeOption) -> Unit,
    onInitialTabSelect: (MarketTabId) -> Unit,
    onReorderTabs: (List<MarketTabId>) -> Unit,
    onResetDefaults: () -> Unit,
    onOpenNetworkInspector: () -> Unit = {},
    onOpenPrevioCatalog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    var draggingTabId by remember { mutableStateOf<MarketTabId?>(null) }
    val scrollState = rememberScrollState()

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
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(Res.string.settings_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.textPrimary
                        )
                    },
                    actions = {
                        IconButton(onClick = onResetDefaults) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(Res.string.reset_defaults),
                                tint = themeColors.textPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 1. Theme Selection Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(Res.string.theme_section),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CenteredOptionCard(
                            icon = Icons.Filled.SettingsSystemDaydream,
                            title = stringResource(Res.string.theme_system),
                            subtitle = stringResource(Res.string.theme_auto),
                            isSelected = userSettings.themeOption == ThemeOption.SYSTEM,
                            onClick = { onThemeSelect(ThemeOption.SYSTEM) },
                            modifier = Modifier.weight(1f)
                        )

                        CenteredOptionCard(
                            icon = Icons.Filled.LightMode,
                            title = stringResource(Res.string.theme_light),
                            subtitle = stringResource(Res.string.theme_day),
                            isSelected = userSettings.themeOption == ThemeOption.LIGHT,
                            onClick = { onThemeSelect(ThemeOption.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )

                        CenteredOptionCard(
                            icon = Icons.Filled.DarkMode,
                            title = stringResource(Res.string.theme_dark),
                            subtitle = stringResource(Res.string.theme_night),
                            isSelected = userSettings.themeOption == ThemeOption.DARK,
                            onClick = { onThemeSelect(ThemeOption.DARK) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Tab Order & Initial Tab Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(Res.string.tab_order_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.textPrimary
                        )
                        Text(
                            text = stringResource(Res.string.initial_tab),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.textSecondary
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = themeColors.surface,
                        border = BorderStroke(0.5.dp, themeColors.border),
                        shadowElevation = 1.dp
                    ) {
                        ReorderableTabList(
                            tabOrder = userSettings.tabOrder,
                            initialTab = userSettings.initialTab,
                            draggingTabId = draggingTabId,
                            onDragStart = { tabId -> draggingTabId = tabId },
                            onDragEnd = { draggingTabId = null },
                            onReorderTabs = onReorderTabs,
                            onInitialTabSelect = onInitialTabSelect
                        )
                    }
                }

                // 3. Developer / Previo & Inspecto Tools Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(Res.string.dev_tools_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.textPrimary
                    )

                    // Inspecto Network Inspector Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenNetworkInspector),
                        shape = RoundedCornerShape(8.dp),
                        color = themeColors.surface,
                        border = BorderStroke(0.5.dp, themeColors.border),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = themeColors.primary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.BugReport,
                                            contentDescription = stringResource(Res.string.inspecto_title),
                                            tint = themeColors.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = stringResource(Res.string.inspecto_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColors.textPrimary
                                    )
                                    Text(
                                        text = stringResource(Res.string.inspecto_subtitle),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = themeColors.textSecondary
                                    )
                                }
                            }

                            Button(
                                onClick = onOpenNetworkInspector,
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = themeColors.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.open_btn),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Previo Component Catalog Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenPrevioCatalog),
                        shape = RoundedCornerShape(8.dp),
                        color = themeColors.surface,
                        border = BorderStroke(0.5.dp, themeColors.border),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = themeColors.secondary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.GridView,
                                            contentDescription = stringResource(Res.string.previo_title),
                                            tint = themeColors.secondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = stringResource(Res.string.previo_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColors.textPrimary
                                    )
                                    Text(
                                        text = stringResource(Res.string.previo_subtitle),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = themeColors.textSecondary
                                    )
                                }
                            }

                            Button(
                                onClick = onOpenPrevioCatalog,
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = themeColors.secondary
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.open_catalog_btn),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.background
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CenteredOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val borderColor = if (isSelected) themeColors.primary else themeColors.border
    val contentColor = if (isSelected) themeColors.primary else themeColors.textPrimary

    Surface(
        modifier = modifier
            .height(110.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = themeColors.surface,
        border = BorderStroke(if (isSelected) 2.dp else 0.5.dp, borderColor),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = if (isSelected) themeColors.primary else themeColors.surfaceSecondary,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (isSelected) themeColors.background else themeColors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected",
                        tint = themeColors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ReorderableTabList(
    tabOrder: List<MarketTabId>,
    initialTab: MarketTabId,
    draggingTabId: MarketTabId?,
    onDragStart: (MarketTabId) -> Unit,
    onDragEnd: () -> Unit,
    onReorderTabs: (List<MarketTabId>) -> Unit,
    onInitialTabSelect: (MarketTabId) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var localTabOrder by remember(tabOrder) { mutableStateOf(tabOrder) }
    var dragVisualOffsetY by remember { mutableFloatStateOf(0f) }
    var itemHeightPx by remember { mutableFloatStateOf(with(density) { 56.dp.toPx() }) }
    val spacingPx = with(density) { 8.dp.toPx() }
    val slotHeightPx = itemHeightPx + spacingPx

    val currentTabOrder by rememberUpdatedState(localTabOrder)
    val currentOnReorderTabs by rememberUpdatedState(onReorderTabs)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    LaunchedEffect(tabOrder) {
        if (draggingTabId == null) {
            localTabOrder = tabOrder
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val currentOrder = localTabOrder
        currentOrder.forEachIndexed { index, tabId ->
            key(tabId) {
                val isBeingDragged = draggingTabId == tabId
                val isInitialTab = tabId == initialTab

                ReorderableTabCard(
                    index = index,
                    tabId = tabId,
                    isInitialTab = isInitialTab,
                    isBeingDragged = isBeingDragged,
                    dragOffsetY = if (isBeingDragged) dragVisualOffsetY else 0f,
                    onInitialTabSelect = { onInitialTabSelect(tabId) },
                    onDragStart = {
                        currentOnDragStart(tabId)
                        dragVisualOffsetY = 0f
                    },
                    onDragDelta = { deltaY ->
                        dragVisualOffsetY += deltaY

                        val currentPos = currentTabOrder.indexOf(tabId)
                        if (currentPos != -1 && slotHeightPx > 0) {
                            val threshold = slotHeightPx * 0.5f

                            if (dragVisualOffsetY > threshold && currentPos < currentTabOrder.size - 1) {
                                val targetPos = currentPos + 1
                                val updatedList = currentTabOrder.toMutableList()
                                val item = updatedList.removeAt(currentPos)
                                updatedList.add(targetPos, item)
                                localTabOrder = updatedList
                                dragVisualOffsetY -= slotHeightPx
                                currentOnReorderTabs(updatedList)
                            } else if (dragVisualOffsetY < -threshold && currentPos > 0) {
                                val targetPos = currentPos - 1
                                val updatedList = currentTabOrder.toMutableList()
                                val item = updatedList.removeAt(currentPos)
                                updatedList.add(targetPos, item)
                                localTabOrder = updatedList
                                dragVisualOffsetY += slotHeightPx
                                currentOnReorderTabs(updatedList)
                            }
                        }
                    },
                    onDragEnd = {
                        val finalOrder = currentTabOrder
                        dragVisualOffsetY = 0f
                        currentOnDragEnd()
                        currentOnReorderTabs(finalOrder)
                    },
                    onPositioned = { heightPx ->
                        if (heightPx > 0) {
                            itemHeightPx = heightPx
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ReorderableTabCard(
    index: Int,
    tabId: MarketTabId,
    isInitialTab: Boolean,
    isBeingDragged: Boolean,
    dragOffsetY: Float,
    onInitialTabSelect: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onPositioned: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = PulseColors.colors
    val tabInfo: Pair<ImageVector, String> = when (tabId) {
        MarketTabId.HOME -> Pair(Icons.Filled.Home, stringResource(Res.string.tab_home))
        MarketTabId.CONVERTER -> Pair(
            Icons.Filled.CurrencyExchange,
            stringResource(Res.string.tab_converter)
        )

        MarketTabId.FAVORITES -> Pair(Icons.Filled.Star, stringResource(Res.string.tab_favorites))
        MarketTabId.NEWS -> Pair(Icons.Filled.Newspaper, stringResource(Res.string.tab_news))
        MarketTabId.SETTINGS -> Pair(Icons.Filled.Settings, stringResource(Res.string.tab_settings))
    }
    val icon = tabInfo.first
    val label = tabInfo.second

    val cardColor =
        if (isBeingDragged) themeColors.primary.copy(alpha = 0.2f) else themeColors.surfaceSecondary
    val borderColor =
        if (isBeingDragged) themeColors.primary else if (isInitialTab) themeColors.primary.copy(
            alpha = 0.5f
        ) else themeColors.border

    Surface(
        color = cardColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(if (isBeingDragged || isInitialTab) 1.5.dp else 0.5.dp, borderColor),
        shadowElevation = if (isBeingDragged) 8.dp else 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isBeingDragged) 10f else 0f)
            .graphicsLayer {
                translationY = if (isBeingDragged) dragOffsetY else 0f
            }
            .onGloballyPositioned { coordinates ->
                onPositioned(coordinates.size.height.toFloat())
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .pointerInput(tabId) {
                            detectDragGestures(
                                onDragStart = { _ -> onDragStart() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragDelta(dragAmount.y)
                                },
                                onDragEnd = { onDragEnd() },
                                onDragCancel = { onDragEnd() }
                            )
                        }
                ) {
                    Icon(
                        imageVector = Icons.Filled.DragHandle,
                        contentDescription = "Sırala",
                        tint = themeColors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = themeColors.primary,
                    modifier = Modifier.size(18.dp)
                )

                Text(
                    text = "${index + 1}. $label",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.textPrimary
                )
            }

            Surface(
                onClick = onInitialTabSelect,
                color = if (isInitialTab) themeColors.primary else themeColors.surface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(
                    0.5.dp,
                    if (isInitialTab) themeColors.primary else themeColors.border
                ),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Açılış Sekmesi Yap",
                        tint = if (isInitialTab) themeColors.background else themeColors.textSecondary.copy(
                            alpha = 0.4f
                        ),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Preview(
    name = "[Market] [6] [SettingsScreen] [Dark]",
    showBackground = true,
    backgroundColor = 0xFF171A18
)
@Composable
fun SettingsScreenDarkPreview() {
    PulseTheme(darkTheme = true) {
        SettingsScreen(
            userSettings = UserSettings(),
            onThemeSelect = {},
            onInitialTabSelect = {},
            onReorderTabs = {},
            onResetDefaults = {}
        )
    }
}

@Preview(
    name = "[Market] [6] [SettingsScreen] [Light]",
    showBackground = true,
    backgroundColor = 0xFFF6F7F4
)
@Composable
fun SettingsScreenLightPreview() {
    PulseTheme(darkTheme = false) {
        SettingsScreen(
            userSettings = UserSettings(),
            onThemeSelect = {},
            onInitialTabSelect = {},
            onReorderTabs = {},
            onResetDefaults = {}
        )
    }
}
