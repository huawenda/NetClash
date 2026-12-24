package com.github.kr328.clash.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.ui.components.FloatingSurface
import com.github.kr328.clash.ui.connections.ConnectionsRoute
import com.github.kr328.clash.ui.home.HomeRoute
import com.github.kr328.clash.ui.profiles.ProfilesRoute
import com.github.kr328.clash.ui.proxy.ProxyRoute
import com.github.kr328.clash.ui.settings.SettingsRoute
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashMotion
import com.github.kr328.clash.ui.theme.NetClashPalette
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
    var connectionsOpen by rememberSaveable { mutableStateOf(false) }
    val reducedMotion = LocalReducedMotion.current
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
            NetClashSpacing.pageBottom + NetClashSpacing.floatingNavHeight + NetClashSpacing.lg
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
                        ScreenHost(
                            current = current,
                            onDarkModeChange = onDarkModeChange,
                            onOpenConnections = { connectionsOpen = true },
                        )
                    }
                    BottomNavigationScrim(
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                    FloatingNavigationBar(
                        destinations = Destination.entries,
                        current = current,
                        labels = navLabels,
                        onSelect = ::select,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(
                                start = NetClashSpacing.md,
                                end = NetClashSpacing.md,
                                bottom = NetClashSpacing.sm,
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
                        ScreenHost(
                            current = current,
                            onDarkModeChange = onDarkModeChange,
                            onOpenConnections = { connectionsOpen = true },
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = connectionsOpen,
                enter = if (reducedMotion) {
                    fadeIn(tween(80))
                } else {
                    slideInHorizontally(
                        animationSpec = tween(
                            NetClashDuration.Medium,
                            easing = NetClashEasing.EmphasizedDecelerate,
                        ),
                        initialOffsetX = { width -> width / 5 },
                    ) + fadeIn(tween(NetClashDuration.Medium, easing = NetClashEasing.Standard))
                },
                exit = if (reducedMotion) {
                    fadeOut(tween(80))
                } else {
                    slideOutHorizontally(
                        animationSpec = tween(
                            NetClashDuration.PressOut,
                            easing = NetClashEasing.EmphasizedAccelerate,
                        ),
                        targetOffsetX = { width -> width / 5 },
                    ) + fadeOut(tween(NetClashDuration.PressOut, easing = NetClashEasing.Standard))
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                ConnectionsRoute(onBack = { connectionsOpen = false })
            }
        }
    }
}

@Composable
private fun BottomNavigationScrim(
    modifier: Modifier = Modifier,
) {
    val canvas = NetClashPalette.current.surfaceCanvas

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to canvas.copy(alpha = 0f),
                        0.5f to canvas.copy(alpha = 0.72f),
                        1f to canvas,
                    ),
                ),
            )
            .navigationBarsPadding()
            .height(
                NetClashSpacing.floatingNavHeight +
                    NetClashSpacing.bottomNavFadeHeight +
                    NetClashSpacing.sm,
            ),
    )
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
    val palette = NetClashPalette.current
    val restingIndicatorColor = palette.surfaceSelected
    val pressedIndicatorColor = palette.accent.copy(
        alpha = if (isDark) 0.26f else 0.18f,
    )
    val indicatorColor by animateColorAsState(
        targetValue = if (pressedDestination == current) {
            pressedIndicatorColor
        } else {
            restingIndicatorColor
        },
        animationSpec = NetClashMotion.fastEffectsSpec(),
        label = "floatingNavIndicatorColor",
    )
    val indicatorScale by animateFloatAsState(
        targetValue = if (pressedDestination == current) 0.92f else 1f,
        animationSpec = NetClashMotion.fastSpatialSpec(),
        label = "floatingNavIndicatorScale",
    )
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall
    val barHeight = NetClashSpacing.floatingNavHeight
    val verticalInset =
        (NetClashSpacing.floatingNavHeight - NetClashSpacing.floatingNavSelectedHeight) / 2
    val verticalPadding = with(density) { verticalInset.toPx() }
    val sidePaddingPx = with(density) { NetClashSpacing.floatingNavSidePadding.toPx() }
    val iconSizePx = with(density) { NetClashSpacing.floatingNavIconSize.toPx() }
    val itemHorizontalPaddingPx = with(density) {
        NetClashSpacing.floatingNavItemHorizontalPadding.toPx()
    }
    val naturalItemWidthsPx = destinations.map { destination ->
        val labelWidthPx = textMeasurer.measure(
            text = AnnotatedString(labels.getValue(destination)),
            style = labelStyle,
            maxLines = 1,
            softWrap = false,
        ).size.width
        maxOf(labelWidthPx.toFloat(), iconSizePx) + itemHorizontalPaddingPx * 2
    }
    var barWidthPx by remember { mutableIntStateOf(0) }
    val innerWidthPx = (barWidthPx - sidePaddingPx * 2).coerceAtLeast(0f)
    val totalNaturalWidthPx = naturalItemWidthsPx.sum()
    val itemWidthsPx: List<Float>
    val itemGapPx: Float
    if (barWidthPx <= 0 || destinations.isEmpty()) {
        itemWidthsPx = naturalItemWidthsPx
        itemGapPx = 0f
    } else if (totalNaturalWidthPx <= innerWidthPx || destinations.size == 1) {
        itemWidthsPx = naturalItemWidthsPx
        itemGapPx = if (destinations.size > 1) {
            (innerWidthPx - totalNaturalWidthPx) / (destinations.size - 1)
        } else {
            0f
        }
    } else {
        val scale = innerWidthPx / totalNaturalWidthPx
        itemWidthsPx = naturalItemWidthsPx.map { it * scale }
        itemGapPx = 0f
    }
    val itemWidthsDp = itemWidthsPx.map { widthPx ->
        with(density) { widthPx.toDp() }
    }
    val itemGapDp = with(density) { itemGapPx.toDp() }
    val fastSpatial = NetClashMotion.fastSpatialSpec<Float>()
    val defaultSpatial = NetClashMotion.defaultSpatialSpec<Float>()
    val indicatorLeft = remember { Animatable(0f) }
    val indicatorRight = remember { Animatable(0f) }
    var indicatorPositioned by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIndex, itemWidthsPx, itemGapPx) {
        if (barWidthPx <= 0 || destinations.isEmpty() || itemWidthsPx.isEmpty()) {
            return@LaunchedEffect
        }
        val targetLeft = sidePaddingPx +
            itemWidthsPx.take(selectedIndex).sum() +
            itemGapPx * selectedIndex
        val targetRight = targetLeft + itemWidthsPx[selectedIndex]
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

    FloatingSurface(
        modifier = modifier
            .widthIn(max = NetClashSpacing.floatingNavMaxWidth)
            .fillMaxWidth()
            .height(barHeight)
            .onSizeChanged { barWidthPx = it.width },
        shape = CircleShape,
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
                        horizontal = NetClashSpacing.floatingNavSidePadding,
                        vertical = verticalInset,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(itemGapDp),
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
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) {
                            palette.accentStrong
                        } else {
                            palette.textPrimary
                        },
                        animationSpec = NetClashMotion.fastEffectsSpec(),
                        label = "floatingNavContentColor",
                    )
                    Column(
                        modifier = Modifier
                            .width(itemWidthsDp[index])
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
                            // 48dp 行高内需容纳 24dp 图标 + 4dp 间距 + 标签行高（labelSmall 16dp）= 44dp；
                            // 只保留左右内边距，垂直不再加 padding，否则 Text 会被压到 12dp 高、裁掉标签底部笔画。
                            .padding(horizontal = NetClashSpacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Crossfade(
                            targetState = selected,
                            animationSpec = tween(
                                NetClashDuration.Micro,
                                easing = NetClashEasing.Standard,
                            ),
                            label = "floatingNavIcon",
                        ) { isSelected ->
                            Icon(
                                painter = painterResource(
                                    if (isSelected) destination.selectedIconRes else destination.iconRes,
                                ),
                                contentDescription = null,
                                modifier = Modifier.size(NetClashSpacing.floatingNavIconSize),
                                tint = contentColor,
                            )
                        }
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

@Composable
private fun ScreenHost(
    current: Destination,
    onDarkModeChange: (DarkMode) -> Unit,
    onOpenConnections: () -> Unit,
) {
    val holder = rememberSaveableStateHolder()
    val reduced = LocalReducedMotion.current

    AnimatedContent(
        targetState = current,
        transitionSpec = {
            if (reduced) {
                fadeIn(tween(80)) togetherWith fadeOut(tween(80))
            } else {
                val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                val enter = slideInHorizontally(
                    animationSpec = tween(
                        NetClashDuration.Medium,
                        easing = NetClashEasing.EmphasizedDecelerate,
                    ),
                    initialOffsetX = { width -> direction * width / 8 },
                ) + fadeIn(tween(NetClashDuration.Medium, easing = NetClashEasing.Standard))
                val exit = slideOutHorizontally(
                    animationSpec = tween(
                        NetClashDuration.PressOut,
                        easing = NetClashEasing.EmphasizedAccelerate,
                    ),
                    targetOffsetX = { width -> -direction * width / 10 },
                ) + fadeOut(tween(NetClashDuration.PressOut, easing = NetClashEasing.Standard))
                enter togetherWith exit
            }
        },
        label = "tabContent",
    ) { destination ->
        holder.SaveableStateProvider(destination.name) {
            ScreenFor(destination, onDarkModeChange, onOpenConnections)
        }
    }
}

@Composable
private fun ScreenFor(
    destination: Destination,
    onDarkModeChange: (DarkMode) -> Unit,
    onOpenConnections: () -> Unit,
) {
    when (destination) {
        Destination.Home -> HomeRoute(onOpenConnections = onOpenConnections)
        Destination.Proxy -> ProxyRoute()
        Destination.Profiles -> ProfilesRoute()
        Destination.Settings -> SettingsRoute(onDarkModeChange = onDarkModeChange)
    }
}
