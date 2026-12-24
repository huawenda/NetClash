package com.github.kr328.clash.ui.providers

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import com.github.kr328.clash.ui.components.NetClashSnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.core.model.Provider
import com.github.kr328.clash.design.util.elapsedIntervalString
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.NetClashTopBarAction
import com.github.kr328.clash.ui.components.motion.NetClashContentSwap
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing

@Composable
fun ProvidersRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProvidersViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    DisposableEffect(lifecycleOwner) {
        var firstResume = true
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (firstResume) {
                    firstResume = false
                } else {
                    viewModel.refresh()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler(onBack = onBack)

    ProvidersScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onUpdate = viewModel::update,
        onUpdateAll = viewModel::updateAll,
        modifier = modifier,
    )
}

@Composable
fun ProvidersScreen(
    state: ProvidersUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onUpdate: (Provider) -> Unit,
    onUpdateAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val hasUpdatable = state.items.any {
        it.provider.vehicleType != Provider.VehicleType.Inline
    }
    val canUpdateAll = state.items.any {
        it.provider.vehicleType != Provider.VehicleType.Inline && !it.updating
    }

    Scaffold(
        modifier = modifier,
        containerColor = palette.surfaceCanvas,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = {
            NetClashSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(
                        horizontal = NetClashSpacing.pageHorizontal,
                        vertical = NetClashSpacing.pageBottom,
                    ),
            )
        },
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.providers_title),
                onBack = onBack,
                actions = if (hasUpdatable) {
                    {
                        NetClashTopBarAction(
                            iconRes = R.drawable.ic_refresh,
                            contentDescription = stringResource(R.string.providers_update_all),
                            onClick = onUpdateAll,
                            modifier = Modifier.width(NetClashSpacing.topBarActionPillHeight),
                            enabled = canUpdateAll,
                        )
                    }
                } else {
                    null
                },
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val contentKey = when {
                state.loading && state.items.isEmpty() -> 0
                state.items.isEmpty() -> 1
                else -> 2
            }
            NetClashContentSwap(
                targetState = contentKey,
                modifier = Modifier.fillMaxSize(),
                enterMillis = 160,
                exitMillis = 140,
                label = "providersContentState",
            ) { key ->
                when (key) {
                    0 -> ProvidersLoadingState()

                    1 -> EmptyProvidersState(
                        modifier = Modifier.padding(top = inner.calculateTopPadding()),
                    )

                    else -> LazyColumn(
                        modifier = Modifier
                            .widthIn(max = NetClashSpacing.contentMaxWidth)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = NetClashSpacing.pageHorizontal,
                            end = NetClashSpacing.pageHorizontal,
                            top = inner.calculateTopPadding() + NetClashSpacing.pageTop,
                            bottom = NetClashSpacing.pageBottom,
                        ),
                        verticalArrangement = Arrangement.spacedBy(NetClashSpacing.sm),
                    ) {
                        items(
                            items = state.items,
                            key = { "${it.provider.type}:${it.provider.name}" },
                        ) { item ->
                            ProviderCard(
                                item = item,
                                now = state.now,
                                onUpdate = { onUpdate(item.provider) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderCard(
    item: ProviderItem,
    now: Long,
    onUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val context = LocalContext.current
    val isInline = item.provider.vehicleType == Provider.VehicleType.Inline
    val typeText = providerTypeText(item.provider)
    val elapsed = if (isInline) {
        null
    } else {
        (now - item.updatedAt)
            .coerceAtLeast(0L)
            .elapsedIntervalString(context)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = NetClashShapeTokens.card,
        colors = CardDefaults.cardColors(
            containerColor = palette.surfaceCard,
            contentColor = palette.textPrimary,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = NetClashSpacing.rowMinHeightRich)
                .padding(
                    start = NetClashSpacing.rowHorizontal,
                    end = NetClashSpacing.xs,
                    top = NetClashSpacing.sm,
                    bottom = NetClashSpacing.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(NetClashSpacing.iconTileSize)
                    .clip(NetClashShapeTokens.iconTile)
                    .background(palette.surfaceSelected),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_swap_vert),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = palette.accentStrong,
                )
            }
            Spacer(Modifier.width(NetClashSpacing.lg))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.provider.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = typeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!isInline) {
                if (elapsed != null) {
                    Text(
                        text = elapsed,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(NetClashSpacing.xs))
                }
                Crossfade(
                    targetState = item.updating,
                    animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
                    label = "providerUpdateState",
                ) { updating ->
                    if (updating) {
                        Box(
                            modifier = Modifier.size(NetClashSpacing.minTouchTarget),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = palette.accent,
                                strokeWidth = 2.dp,
                            )
                        }
                    } else {
                        IconButton(onClick = onUpdate) {
                            Icon(
                                painter = painterResource(R.drawable.ic_refresh),
                                contentDescription = stringResource(R.string.providers_update_action),
                                modifier = Modifier.size(20.dp),
                                tint = palette.accentStrong,
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.width(NetClashSpacing.sm))
            }
        }
    }
}

@Composable
private fun providerTypeText(provider: Provider): String {
    val type = stringResource(
        when (provider.type) {
            Provider.Type.Proxy -> R.string.providers_type_proxy
            Provider.Type.Rule -> R.string.providers_type_rule
        },
    )
    val vehicle = stringResource(
        when (provider.vehicleType) {
            Provider.VehicleType.HTTP -> R.string.providers_vehicle_http
            Provider.VehicleType.File -> R.string.providers_vehicle_file
            Provider.VehicleType.Inline -> R.string.providers_vehicle_inline
            Provider.VehicleType.Compatible -> R.string.providers_vehicle_compatible
        },
    )
    return stringResource(R.string.providers_type_format, type, vehicle)
}

@Composable
private fun ProvidersLoadingState(
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            color = palette.accent,
            strokeWidth = 2.dp,
        )
    }
}

@Composable
private fun EmptyProvidersState(
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = NetClashSpacing.pageHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.providers_empty),
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(NetClashSpacing.xs))
        Text(
            text = stringResource(R.string.providers_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}
