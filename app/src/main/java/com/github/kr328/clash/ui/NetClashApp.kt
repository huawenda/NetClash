package com.github.kr328.clash.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.ui.home.HomeRoute
import com.github.kr328.clash.ui.profiles.ProfilesRoute
import com.github.kr328.clash.ui.proxy.ProxyRoute
import com.github.kr328.clash.ui.settings.SettingsRoute
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.NetClashMotion
import com.github.kr328.clash.ui.theme.NetClashSpacing
import kotlinx.coroutines.launch

/**
 * 应用外壳：根据窗口宽度切导航形态。
 *
 * - Compact（< 600dp）：悬浮胶囊底部导航栏（Surface + Row，无玻璃模糊）
 * - ≥ 600dp：WideNavigationRail，≥ 840dp 展开
 */
@Composable
fun NetClashApp(onDarkModeChange: (DarkMode) -> Unit = {}) {
    var current by rememberSaveable { mutableStateOf(Destination.Home) }
    var scrollToTopTick by remember { mutableIntStateOf(0) }
    val haptics = rememberHaptics()
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val compact = !windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
    )
    val expanded = windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
    )
    val pageHorizontalMargin = if (compact) NetClashSpacing.lg else NetClashSpacing.xl
    val navLabels = Destination.entries.associateWith { stringResource(it.labelRes) }

    fun select(destination: Destination) {
        if (destination == current) {
            scrollToTopTick += 1
        } else {
            haptics.tick()
            current = destination
            scrollToTopTick = 0
        }
    }

    CompositionLocalProvider(
        LocalPageHorizontalMargin provides pageHorizontalMargin,
        LocalPageBottomContentPadding provides if (compact) {
            NetClashSpacing.pageBottom + NetClashSpacing.floatingNavHeight + NetClashSpacing.md
        } else {
            NetClashSpacing.pageBottom
        },
        LocalScrollToTopTick provides scrollToTopTick,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            if (compact) {
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                    ) {
                        ScreenFor(current, onDarkModeChange)
                    }
                    FloatingNavigationBar(
                        destinations = Destination.entries,
                        current = current,
                        labels = navLabels,
                        onSelect = ::select,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(
                                start = LocalPageHorizontalMargin.current,
                                end = LocalPageHorizontalMargin.current,
                                bottom = NetClashSpacing.md,
                            ),
                    )
                }
            } else {
                val railState = rememberWideNavigationRailState()
                LaunchedEffect(expanded) {
                    if (expanded != (railState.currentValue == WideNavigationRailValue.Expanded)) {
                        railState.toggle()
                    }
                }

                Row(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface),
                ) {
                    WideNavigationRail(
                        state = railState,
                        modifier = Modifier.widthIn(max = 220.dp),
                        colors = WideNavigationRailDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        arrangement = Arrangement.Center,
                    ) {
                        Destination.entries.forEach { destination ->
                            val selected = current == destination
                            WideNavigationRailItem(
                                selected = selected,
                                onClick = { select(destination) },
                                icon = {
                                    Icon(
                                        painter = painterResource(
                                            if (selected) destination.selectedIconRes
                                            else destination.iconRes,
                                        ),
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(navLabels.getValue(destination)) },
                                railExpanded = railState.currentValue ==
                                    WideNavigationRailValue.Expanded,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    VerticalDivider(
                        modifier = Modifier.fillMaxHeight(),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .navigationBarsPadding(),
                    ) {
                        ScreenFor(current, onDarkModeChange)
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingNavigationBar(
    destinations: List<Destination>,
    current: Destination,
    labels: Map<Destination, String>,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = destinations.indexOf(current).coerceAtLeast(0)
    val interactions = remember(destinations.size) {
        List(destinations.size) { MutableInteractionSource() }
    }
    var pressedDestination by remember { mutableStateOf<Destination?>(null) }
    val isDark = LocalIsDarkTheme.current
    val restingIndicatorColor = MaterialTheme.colorScheme.onSurface.copy(
        alpha = if (isDark) 0.12f else 0.06f,
    )
    val pressedIndicatorColor = MaterialTheme.colorScheme.onSurface.copy(
        alpha = if (isDark) 0.26f else 0.16f,
    )
    val indicatorColor by animateColorAsState(
        targetValue = if (pressedDestination != null) {
            pressedIndicatorColor
        } else {
            restingIndicatorColor
        },
        animationSpec = NetClashMotion.fastEffectsSpec(),
        label = "floatingNavIndicatorColor",
    )
    val indicatorScale by animateFloatAsState(
        targetValue = if (pressedDestination != null) 0.92f else 1f,
        animationSpec = NetClashMotion.fastSpatialSpec(),
        label = "floatingNavIndicatorScale",
    )
    val density = LocalDensity.current
    val contentStart = with(density) { NetClashSpacing.sm.toPx() }
    val spacing = with(density) { NetClashSpacing.xs.toPx() }
    val overhang = with(density) { NetClashSpacing.xs.toPx() }
    val verticalPadding = with(density) { NetClashSpacing.xs.toPx() }
    val barHeight = NetClashSpacing.floatingNavHeight
    val fastSpatial = NetClashMotion.fastSpatialSpec<Float>()
    val defaultSpatial = NetClashMotion.defaultSpatialSpec<Float>()
    var barWidthPx by remember { mutableIntStateOf(0) }
    val indicatorLeft = remember { Animatable(0f) }
    val indicatorRight = remember { Animatable(0f) }
    var indicatorPositioned by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIndex, barWidthPx, destinations.size) {
        if (barWidthPx <= 0 || destinations.isEmpty()) return@LaunchedEffect
        val itemWidth = (
            (barWidthPx - contentStart * 2 - spacing * (destinations.size - 1)) /
                destinations.size
            ).coerceAtLeast(0f)
        val targetLeft = contentStart + selectedIndex * (itemWidth + spacing) - overhang
        val targetRight = targetLeft + itemWidth + overhang * 2
        if (!indicatorPositioned) {
            indicatorLeft.snapTo(targetLeft)
            indicatorRight.snapTo(targetRight)
            indicatorPositioned = true
        } else {
            val currentCenter = (indicatorLeft.value + indicatorRight.value) / 2f
            val targetCenter = (targetLeft + targetRight) / 2f
            val movingRight = targetCenter > currentCenter
            launch {
                indicatorLeft.animateTo(
                    targetValue = targetLeft,
                    animationSpec = if (movingRight) defaultSpatial else fastSpatial,
                )
            }
            launch {
                indicatorRight.animateTo(
                    targetValue = targetRight,
                    animationSpec = if (movingRight) fastSpatial else defaultSpatial,
                )
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .onSizeChanged { barWidthPx = it.width }
            .glassRim(
                rimColor = MaterialTheme.colorScheme.surfaceBright,
                isDark = isDark,
            ),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawBehind {
                        if (!indicatorPositioned) return@drawBehind
                        val left = indicatorLeft.value
                        val right = indicatorRight.value
                        if (right <= left) return@drawBehind
                        val centerX = (left + right) / 2f
                        val centerY = size.height / 2f
                        val halfWidth = (right - left) * indicatorScale / 2f
                        val halfHeight = (size.height / 2f - verticalPadding) * indicatorScale
                        drawRoundRect(
                            color = indicatorColor,
                            topLeft = Offset(centerX - halfWidth, centerY - halfHeight),
                            size = Size(halfWidth * 2f, halfHeight * 2f),
                            cornerRadius = CornerRadius(halfHeight, halfHeight),
                        )
                    },
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = NetClashSpacing.sm,
                        vertical = NetClashSpacing.xs,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NetClashSpacing.xs),
            ) {
                destinations.forEachIndexed { index, destination ->
                    val selected = destination == current
                    val interactionSource = interactions[index]
                    val pressed by interactionSource.collectIsPressedAsState()
                    LaunchedEffect(pressed) {
                        if (pressed) {
                            pressedDestination = destination
                        } else if (pressedDestination == destination) {
                            pressedDestination = null
                        }
                    }
                    val pressAlpha by animateFloatAsState(
                        targetValue = if (pressed) 0.6f else 1f,
                        animationSpec = NetClashMotion.fastEffectsSpec(),
                        label = "floatingNavPressAlpha",
                    )
                    val contentColor = MaterialTheme.colorScheme.onSurface
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer { alpha = pressAlpha }
                            .clip(CircleShape)
                            .selectable(
                                selected = selected,
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelect(destination) },
                            )
                            .padding(
                                horizontal = NetClashSpacing.sm,
                                vertical = NetClashSpacing.xs,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = painterResource(
                                if (selected) destination.selectedIconRes else destination.iconRes,
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = contentColor,
                        )
                        Spacer(Modifier.height(NetClashSpacing.xs))
                        Text(
                            text = labels.getValue(destination),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/** 胶囊 rim：底描边 + 左上到右下的高光渐变描边。 */
private fun Modifier.glassRim(
    rimColor: Color,
    isDark: Boolean,
): Modifier = drawWithContent {
    drawContent()
    val strokeWidth = 1.dp.toPx()
    val inset = strokeWidth / 2f
    val cornerRadius = CornerRadius(
        x = ((size.height - strokeWidth) / 2f).coerceAtLeast(0f),
        y = ((size.height - strokeWidth) / 2f).coerceAtLeast(0f),
    )
    val bounds = Size(
        width = (size.width - strokeWidth).coerceAtLeast(0f),
        height = (size.height - strokeWidth).coerceAtLeast(0f),
    )
    drawRoundRect(
        color = rimColor.copy(alpha = if (isDark) 0.14f else 0.35f),
        topLeft = Offset(inset, inset),
        size = bounds,
        cornerRadius = cornerRadius,
        style = Stroke(width = strokeWidth),
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                rimColor.copy(alpha = if (isDark) 0.55f else 0.95f),
                rimColor.copy(alpha = if (isDark) 0.18f else 0.4f),
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
        ),
        topLeft = Offset(inset, inset),
        size = bounds,
        cornerRadius = cornerRadius,
        style = Stroke(width = strokeWidth),
    )
}

@Composable
private fun ScreenFor(destination: Destination, onDarkModeChange: (DarkMode) -> Unit) {
    when (destination) {
        Destination.Home -> HomeRoute()
        Destination.Proxy -> ProxyRoute()
        Destination.Profiles -> ProfilesRoute()
        Destination.Settings -> SettingsRoute(onDarkModeChange = onDarkModeChange)
    }
}
