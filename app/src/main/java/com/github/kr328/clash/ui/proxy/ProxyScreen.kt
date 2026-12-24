package com.github.kr328.clash.ui.proxy

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import com.github.kr328.clash.ui.components.NetClashSnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.NetClashTopBarAction
import com.github.kr328.clash.ui.splitLeadingEmoji
import com.github.kr328.clash.ui.components.NetClashDropdownContentInset
import com.github.kr328.clash.ui.components.NetClashDropdownMenu
import com.github.kr328.clash.ui.components.NetClashDropdownMenuItem
import com.github.kr328.clash.ui.components.SectionHeader
import com.github.kr328.clash.ui.components.SettingDivider
import com.github.kr328.clash.ui.components.motion.NetClashContentSwap
import com.github.kr328.clash.ui.components.motion.NetClashFadeVisibility
import com.github.kr328.clash.ui.components.motion.NetClashSegmentedSelector
import com.github.kr328.clash.ui.components.motion.netClashAnimateItem
import com.github.kr328.clash.ui.theme.LATENCY_FAST_MS
import com.github.kr328.clash.ui.theme.LATENCY_SLOW_MS
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import com.github.kr328.clash.ui.theme.latencyFastColor
import com.github.kr328.clash.ui.theme.latencyNormalColor
import com.github.kr328.clash.ui.theme.latencySlowColor

@Composable
fun ProxyRoute(
    modifier: Modifier = Modifier,
    viewModel: ProxyViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    ProxyScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onSelectGroup = viewModel::selectGroup,
        onSelectProxy = viewModel::selectProxy,
        onTestDelay = viewModel::testDelay,
        onSetSort = viewModel::setSort,
        onSetCompactNodes = viewModel::setCompactNodes,
        onSetMode = viewModel::setMode,
        modifier = modifier,
    )
}

@Composable
fun ProxyScreen(
    state: ProxyUiState,
    snackbarHostState: SnackbarHostState,
    onSelectGroup: (String) -> Unit,
    onSelectProxy: (Proxy) -> Unit,
    onTestDelay: () -> Unit,
    onSetSort: (ProxySort) -> Unit,
    onSetCompactNodes: (Boolean) -> Unit,
    onSetMode: (TunnelState.Mode) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var groupMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.nav_proxy),
                actions = {
                    SortMenu(
                        expanded = sortMenuExpanded,
                        current = state.sorting,
                        onDismiss = { sortMenuExpanded = false },
                        onExpand = { sortMenuExpanded = true },
                        onSelect = {
                            sortMenuExpanded = false
                            onSetSort(it)
                        },
                    )
                    NetClashTopBarAction(
                        iconRes = R.drawable.ic_refresh,
                        contentDescription = stringResource(R.string.proxy_action_test),
                        onClick = onTestDelay,
                        enabled = state.selectedGroup != null && !state.testing,
                        loading = state.testing,
                    )
                },
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentAlignment = Alignment.TopCenter,
        ) {
            NetClashFadeVisibility(
                visible = !state.loading,
                modifier = Modifier.fillMaxSize(),
                enterMillis = NetClashDuration.Short,
                label = "proxyContentFade",
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = NetClashSpacing.contentMaxWidth)
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(
                                start = LocalPageHorizontalMargin.current,
                                end = LocalPageHorizontalMargin.current,
                                top = NetClashSpacing.pageTop,
                                bottom = LocalPageBottomContentPadding.current,
                            ),
                        verticalArrangement = Arrangement.spacedBy(NetClashSpacing.sectionGap),
                    ) {
                        if (state.running || state.groups.isNotEmpty()) {
                            ModeCard(
                                mode = state.mode,
                                enabled = !state.refreshing,
                                onSetMode = onSetMode,
                            )
                        }

                        if (state.groups.isEmpty()) {
                            EmptyProxyCard()
                        } else {
                            GroupCard(
                                groups = state.groups,
                                selectedGroup = state.selectedGroup,
                                expanded = groupMenuExpanded,
                                onExpand = { groupMenuExpanded = true },
                                onDismiss = { groupMenuExpanded = false },
                                onSelectGroup = onSelectGroup,
                            )
                            NodeCard(
                                selectedGroup = state.selectedGroup,
                                proxies = state.proxies,
                                now = state.now,
                                selectable = state.groupSelectable,
                                compactNodes = state.compactNodes,
                                onToggleCompact = {
                                    onSetCompactNodes(!state.compactNodes)
                                },
                                onSelectProxy = onSelectProxy,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }
            }

            NetClashSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = LocalPageHorizontalMargin.current,
                        end = LocalPageHorizontalMargin.current,
                        bottom = LocalPageBottomContentPadding.current,
                    ),
            )
        }
    }
}

@Composable
private fun SortMenu(
    expanded: Boolean,
    current: ProxySort,
    onDismiss: () -> Unit,
    onExpand: () -> Unit,
    onSelect: (ProxySort) -> Unit,
) {
    Box {
        NetClashTopBarAction(
            iconRes = R.drawable.ic_sort,
            contentDescription = stringResource(R.string.proxy_sort_default),
            onClick = onExpand,
        )
        NetClashDropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
            listOf(
                ProxySort.Default to R.string.proxy_sort_default,
                ProxySort.Title to R.string.proxy_sort_title,
                ProxySort.Delay to R.string.proxy_sort_delay,
            ).forEach { (sort, labelRes) ->
                NetClashDropdownMenuItem(
                    text = stringResource(labelRes),
                    onClick = { onSelect(sort) },
                    selected = current == sort,
                )
            }
        }
    }
}

@Composable
private fun ModeCard(
    mode: TunnelState.Mode?,
    enabled: Boolean,
    onSetMode: (TunnelState.Mode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val modes = listOf(
        TunnelState.Mode.Rule to R.string.proxy_mode_rule,
        TunnelState.Mode.Global to R.string.proxy_mode_global,
        TunnelState.Mode.Direct to R.string.proxy_mode_direct,
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = NetClashShapeTokens.card,
        colors = CardDefaults.cardColors(
            containerColor = NetClashPalette.current.surfaceCard,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(title = stringResource(R.string.proxy_section_mode))
            ModeSelector(
                modes = modes,
                mode = mode,
                enabled = enabled,
                onSetMode = onSetMode,
                modifier = Modifier.padding(
                    start = NetClashSpacing.cardPadding,
                    end = NetClashSpacing.cardPadding,
                    top = NetClashSpacing.sm,
                    bottom = NetClashSpacing.md,
                ),
            )
        }
    }
}

@Composable
private fun ModeSelector(
    modes: List<Pair<TunnelState.Mode, Int>>,
    mode: TunnelState.Mode?,
    enabled: Boolean,
    onSetMode: (TunnelState.Mode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val labels = modes.map { stringResource(it.second) }
    val selectedIndex = modes.indexOfFirst { it.first == mode }

    NetClashSegmentedSelector(
        options = labels,
        selectedIndex = selectedIndex,
        onSelect = { index -> onSetMode(modes[index].first) },
        modifier = modifier,
        enabled = enabled,
        trackColor = palette.surfaceCanvas,
        indicatorColor = palette.surfaceCard,
        selectedTextColor = palette.accentStrong,
        unselectedTextColor = palette.textSecondary,
    )
}

@Composable
private fun GroupCard(
    groups: List<String>,
    selectedGroup: String?,
    expanded: Boolean,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    onSelectGroup: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(180, easing = NetClashEasing.Standard),
        label = "groupArrowRotation",
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = NetClashShapeTokens.card,
        colors = CardDefaults.cardColors(
            containerColor = palette.surfaceCard,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(title = stringResource(R.string.proxy_section_groups))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NetClashSpacing.cardPadding),
            ) {
                val groupName = selectedGroup
                    ?: stringResource(R.string.proxy_group_none)
                val (groupIcon, groupTitle) = remember(groupName) {
                    splitLeadingEmoji(groupName)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = NetClashSpacing.minTouchTarget)
                        .clickable(
                            role = Role.Button,
                            onClick = onExpand,
                        )
                        .padding(vertical = NetClashSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(NetClashSpacing.iconTileSize),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (groupIcon != null) {
                            Text(
                                text = groupIcon,
                                fontSize = 18.sp,
                                maxLines = 1,
                                softWrap = false,
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(NetClashSpacing.iconTileSize)
                                    .clip(NetClashShapeTokens.iconTile)
                                    .background(palette.surfaceCanvas),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_route_outlined),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = palette.textSecondary,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(NetClashSpacing.md))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = groupTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selectedGroup != null) {
                                palette.accentStrong
                            } else {
                                palette.textSecondary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.proxy_group_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(NetClashSpacing.md))
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(palette.surfaceSelected),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_expand_more),
                            contentDescription = null,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer { rotationZ = arrowRotation },
                            tint = palette.accentStrong,
                        )
                    }
                }
                NetClashDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = onDismiss,
                    offset = DpOffset(
                        x = -NetClashDropdownContentInset,
                        y = 0.dp,
                    ),
                ) {
                    groups.forEach { group ->
                        val selected = group == selectedGroup
                        val (itemIcon, itemTitle) = remember(group) {
                            splitLeadingEmoji(group)
                        }
                        NetClashDropdownMenuItem(
                            text = itemTitle,
                            onClick = {
                                onDismiss()
                                onSelectGroup(group)
                            },
                            selected = selected,
                            leadingSlotSize = NetClashSpacing.iconTileSize,
                            leadingGap = NetClashSpacing.md,
                            leadingSlotAlignment = Alignment.CenterStart,
                            leadingIcon = {
                                if (itemIcon != null) {
                                    Text(
                                        text = itemIcon,
                                        fontSize = 18.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(NetClashSpacing.iconTileSize)
                                            .clip(NetClashShapeTokens.iconTile)
                                            .background(palette.surfaceCanvas),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_route_outlined),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = palette.textSecondary,
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NodeCard(
    selectedGroup: String?,
    proxies: List<Proxy>,
    now: String,
    selectable: Boolean,
    compactNodes: Boolean,
    onToggleCompact: () -> Unit,
    onSelectProxy: (Proxy) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val bottomPadding = NetClashSpacing.sm

    LaunchedEffect(selectedGroup) {
        listState.scrollToItem(0)
        gridState.scrollToItem(0)
    }
    LaunchedEffect(compactNodes) {
        listState.scrollToItem(0)
        gridState.scrollToItem(0)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = NetClashShapeTokens.card,
        colors = CardDefaults.cardColors(
            containerColor = palette.surfaceCard,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(
                title = stringResource(R.string.proxy_section_nodes),
                trailing = {
                    if (proxies.isNotEmpty()) {
                        NodeViewToggle(
                            compactNodes = compactNodes,
                            onToggle = onToggleCompact,
                        )
                    }
                },
            )
            if (proxies.isEmpty()) {
                EmptyCardMessage(
                    text = stringResource(R.string.proxy_empty_nodes),
                )
            } else {
                NetClashContentSwap(
                    targetState = compactNodes,
                    modifier = Modifier.fillMaxWidth(),
                    enterMillis = 180,
                    exitMillis = NetClashDuration.PressOut,
                    label = "nodeViewSwap",
                ) { compact ->
                    if (compact) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 150.dp),
                                modifier = Modifier.fillMaxWidth(),
                                state = gridState,
                                contentPadding = PaddingValues(
                                    start = 10.dp,
                                    end = 10.dp,
                                    top = NetClashSpacing.sm,
                                    bottom = bottomPadding,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                gridItemsIndexed(
                                    items = proxies,
                                    key = { _, proxy -> proxy.name },
                                ) { _, proxy ->
                                    CompactProxyTile(
                                        proxy = proxy,
                                        selected = proxy.name == now,
                                        selectable = selectable,
                                        onClick = { onSelectProxy(proxy) },
                                        modifier = netClashAnimateItem(
                                            placementOnly = true,
                                        ),
                                    )
                                }
                            }
                            ScrollEdgeFades(
                                canScrollForward = gridState.canScrollForward,
                                modifier = Modifier.matchParentSize(),
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                state = listState,
                                contentPadding = PaddingValues(
                                    top = NetClashSpacing.sm,
                                    bottom = bottomPadding,
                                ),
                            ) {
                                itemsIndexed(
                                    items = proxies,
                                    key = { _, proxy -> proxy.name },
                                ) { index, proxy ->
                                    ProxyRow(
                                        proxy = proxy,
                                        selected = proxy.name == now,
                                        selectable = selectable,
                                        showDivider = index > 0,
                                        onClick = { onSelectProxy(proxy) },
                                        modifier = netClashAnimateItem(
                                            placementOnly = true,
                                        ),
                                    )
                                }
                            }
                            ScrollEdgeFades(
                                canScrollForward = listState.canScrollForward,
                                modifier = Modifier.matchParentSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScrollEdgeFades(
    canScrollForward: Boolean,
    modifier: Modifier = Modifier,
) {
    val surface = NetClashPalette.current.surfaceCard
    val fadeAlpha by animateFloatAsState(
        targetValue = if (canScrollForward) 1f else 0f,
        animationSpec = tween(NetClashDuration.Short, easing = NetClashEasing.Standard),
        label = "scrollEdgeFade",
    )

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(16.dp)
                .graphicsLayer { alpha = fadeAlpha }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(surface.copy(alpha = 0f), surface),
                    ),
                ),
        )
    }
}

@Composable
private fun NodeViewToggle(
    compactNodes: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val label = stringResource(
        if (compactNodes) R.string.proxy_view_list else R.string.proxy_view_compact,
    )
    val iconRes = if (compactNodes) {
        R.drawable.ic_list_outlined
    } else {
        R.drawable.ic_grid_view
    }

    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClick = onToggle,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(palette.surfaceSelected),
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(
                targetState = compactNodes,
                animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
                label = "nodeViewToggleIcon",
            ) { compact ->
                Icon(
                    painter = painterResource(
                        if (compact) R.drawable.ic_list_outlined else R.drawable.ic_grid_view,
                    ),
                    contentDescription = stringResource(
                        if (compact) R.string.proxy_view_list else R.string.proxy_view_compact,
                    ),
                    modifier = Modifier.size(16.dp),
                    tint = palette.accentStrong,
                )
            }
        }
    }
}

@Composable
private fun CompactProxyTile(
    proxy: Proxy,
    selected: Boolean,
    selectable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val title = if (proxy.isGroup) proxy.name else proxy.title.ifBlank { proxy.name }
    val subtitle = if (proxy.isGroup) proxy.type else proxy.subtitle.ifBlank { proxy.type }
    val hasDelay = hasAvailableDelay(proxy.delay)
    val containerColor by animateColorAsState(
        targetValue = if (selected) palette.surfaceSelected else palette.surfaceCanvas,
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "proxyTileContainer",
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) palette.accentStrong else palette.textPrimary,
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "proxyTileTitle",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(NetClashShapeTokens.themePreview)
            .background(containerColor)
            .selectable(
                selected = selected,
                enabled = selectable,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(
                horizontal = 10.dp,
                vertical = 8.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                ),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (selected) {
                Spacer(Modifier.width(NetClashSpacing.xs))
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = palette.accentStrong,
                )
            }
            if (hasDelay) {
                Spacer(Modifier.width(NetClashSpacing.xs))
                DelayBadge(
                    delay = proxy.delay,
                    compact = true,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = subtitle,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                ),
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ProxyRow(
    proxy: Proxy,
    selected: Boolean,
    selectable: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val title = if (proxy.isGroup) proxy.name else proxy.title.ifBlank { proxy.name }
    val subtitle = if (proxy.isGroup) proxy.type else proxy.subtitle.ifBlank { proxy.type }
    val hasDelay = hasAvailableDelay(proxy.delay)
    val titleColor by animateColorAsState(
        targetValue = if (selected) palette.accentStrong else palette.textPrimary,
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "proxyRowTitle",
    )
    val rowBackground by animateColorAsState(
        targetValue = if (selected) palette.surfaceSelected.copy(alpha = 0.45f) else Color.Transparent,
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "proxyRowBackground",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBackground)
            .selectable(
                selected = selected,
                enabled = selectable,
                role = Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = NetClashSpacing.rowMinHeightCompact)
                .padding(
                    horizontal = NetClashSpacing.rowHorizontal,
                    vertical = NetClashSpacing.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (hasDelay) {
                Spacer(Modifier.width(NetClashSpacing.md))
                DelayBadge(delay = proxy.delay)
            }
            if (selected) {
                Spacer(Modifier.width(NetClashSpacing.sm))
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = palette.accentStrong,
                )
            }
        }
        if (showDivider) {
            SettingDivider(
                startPadding = NetClashSpacing.rowHorizontal,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun DelayBadge(
    delay: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    if (!hasAvailableDelay(delay)) return

    val palette = NetClashPalette.current
    val color by animateColorAsState(
        targetValue = when {
            delay <= LATENCY_FAST_MS -> latencyFastColor()
            delay <= LATENCY_SLOW_MS -> latencyNormalColor()
            else -> latencySlowColor()
        },
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "delayBadgeColor",
    )
    val container by animateColorAsState(
        targetValue = color.copy(alpha = 0.12f),
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "delayBadgeContainer",
    )

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(container)
            .padding(
                horizontal = if (compact) 6.dp else 10.dp,
                vertical = if (compact) 2.dp else NetClashSpacing.xs,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.proxy_delay_ms, delay),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (compact) 11.sp else 12.sp,
                lineHeight = if (compact) 14.sp else 16.sp,
            ),
            color = color,
            maxLines = 1,
        )
    }
}

private fun hasAvailableDelay(delay: Int): Boolean = delay in 0..Short.MAX_VALUE

@Composable
private fun EmptyProxyCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = NetClashShapeTokens.card,
        colors = CardDefaults.cardColors(
            containerColor = NetClashPalette.current.surfaceCard,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(title = stringResource(R.string.proxy_section_groups))
            EmptyCardMessage(text = stringResource(R.string.proxy_empty))
        }
    }
}

@Composable
private fun EmptyCardMessage(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .padding(
                start = NetClashSpacing.cardPadding,
                end = NetClashSpacing.cardPadding,
                bottom = NetClashSpacing.cardPadding,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = NetClashPalette.current.textSecondary,
        )
    }
}
