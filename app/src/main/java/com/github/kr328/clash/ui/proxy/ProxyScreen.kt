package com.github.kr328.clash.ui.proxy

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.theme.LATENCY_FAST_MS
import com.github.kr328.clash.ui.theme.LATENCY_SLOW_MS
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
        onSetMode = viewModel::setMode,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProxyScreen(
    state: ProxyUiState,
    snackbarHostState: SnackbarHostState,
    onSelectGroup: (String) -> Unit,
    onSelectProxy: (Proxy) -> Unit,
    onTestDelay: () -> Unit,
    onSetSort: (ProxySort) -> Unit,
    onSetMode: (TunnelState.Mode) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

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
                    IconButton(
                        onClick = onTestDelay,
                        enabled = state.selectedGroup != null && !state.testing,
                    ) {
                        if (state.testing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_refresh),
                                contentDescription = stringResource(R.string.proxy_action_test),
                            )
                        }
                    }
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
            if (!state.loading) {
                Column(
                    modifier = Modifier
                        .widthIn(max = NetClashSpacing.contentMaxWidth)
                        .fillMaxWidth()
                        .fillMaxHeight(),
                ) {
                    if (state.running || state.groups.isNotEmpty()) {
                        ModeRow(
                            mode = state.mode,
                            enabled = !state.refreshing,
                            onSetMode = onSetMode,
                            modifier = Modifier.padding(
                                start = LocalPageHorizontalMargin.current,
                                end = LocalPageHorizontalMargin.current,
                                top = NetClashSpacing.pageTop,
                                bottom = NetClashSpacing.sm,
                            ),
                        )
                    }

                    if (state.groups.isEmpty()) {
                        EmptyProxyCard(
                            modifier = Modifier.padding(
                                start = LocalPageHorizontalMargin.current,
                                end = LocalPageHorizontalMargin.current,
                                top = if (state.running) NetClashSpacing.sm else NetClashSpacing.pageTop,
                            ),
                        )
                    } else {
                        GroupChipsRow(
                            groups = state.groups,
                            selectedGroup = state.selectedGroup,
                            onSelectGroup = onSelectGroup,
                        )
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(
                                start = LocalPageHorizontalMargin.current,
                                end = LocalPageHorizontalMargin.current,
                                top = NetClashSpacing.sm,
                                bottom = LocalPageBottomContentPadding.current,
                            ),
                            verticalArrangement = Arrangement.spacedBy(NetClashSpacing.xs),
                        ) {
                            items(state.proxies, key = { it.name }) { proxy ->
                                ProxyRow(
                                    proxy = proxy,
                                    selected = proxy.name == state.now,
                                    selectable = state.groupSelectable,
                                    onClick = { onSelectProxy(proxy) },
                                )
                            }
                        }
                    }
                }
            }
            SnackbarHost(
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
        IconButton(onClick = onExpand) {
            Icon(
                painter = painterResource(R.drawable.ic_sort),
                contentDescription = stringResource(R.string.proxy_sort_default),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
            listOf(
                ProxySort.Default to R.string.proxy_sort_default,
                ProxySort.Title to R.string.proxy_sort_title,
                ProxySort.Delay to R.string.proxy_sort_delay,
            ).forEach { (sort, labelRes) ->
                DropdownMenuItem(
                    text = { Text(stringResource(labelRes)) },
                    onClick = { onSelect(sort) },
                    leadingIcon = {
                        if (current == sort) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                            )
                        } else {
                            Spacer(Modifier.size(24.dp))
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ModeRow(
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
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(NetClashSpacing.sm),
    ) {
        modes.forEach { (item, labelRes) ->
            FilterChip(
                selected = mode == item,
                onClick = { onSetMode(item) },
                enabled = enabled,
                label = { Text(stringResource(labelRes)) },
            )
        }
    }
}

@Composable
private fun GroupChipsRow(
    groups: List<String>,
    selectedGroup: String?,
    onSelectGroup: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = LocalPageHorizontalMargin.current),
        horizontalArrangement = Arrangement.spacedBy(NetClashSpacing.sm),
    ) {
        items(groups, key = { it }) { group ->
            FilterChip(
                selected = group == selectedGroup,
                onClick = { onSelectGroup(group) },
                label = {
                    Text(
                        text = group,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

@Composable
private fun ProxyRow(
    proxy: Proxy,
    selected: Boolean,
    selectable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }
    val content = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val meta = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val title = if (proxy.isGroup) proxy.name else proxy.title.ifBlank { proxy.name }
    val subtitle = if (proxy.isGroup) proxy.type else proxy.subtitle.ifBlank { proxy.type }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(container)
            .selectable(
                selected = selected,
                enabled = selectable,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .heightIn(min = NetClashSpacing.minTouchTarget)
            .padding(
                horizontal = NetClashSpacing.cardPadding,
                vertical = NetClashSpacing.sm,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(NetClashSpacing.xs),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = meta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(NetClashSpacing.sm))
        DelayText(delay = proxy.delay)
        if (selected) {
            Spacer(Modifier.width(NetClashSpacing.xs))
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = content,
            )
        }
    }
}

@Composable
private fun DelayText(
    delay: Int,
    modifier: Modifier = Modifier,
) {
    val available = delay in 0..Short.MAX_VALUE
    val color = when {
        !available -> MaterialTheme.colorScheme.onSurfaceVariant
        delay <= LATENCY_FAST_MS -> latencyFastColor()
        delay <= LATENCY_SLOW_MS -> latencyNormalColor()
        else -> latencySlowColor()
    }
    Text(
        text = if (available) {
            stringResource(R.string.proxy_delay_ms, delay)
        } else {
            stringResource(R.string.proxy_delay_unavailable)
        },
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        maxLines = 1,
    )
}

@Composable
private fun EmptyProxyCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NetClashSpacing.cardPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.proxy_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
