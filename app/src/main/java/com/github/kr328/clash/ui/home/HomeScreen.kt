package com.github.kr328.clash.ui.home

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.core.util.trafficTotal
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.LocalScrollToTopTick
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SectionHeader
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing

@Composable
fun HomeRoute(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        viewModel.onVpnPermissionResult(result.resultCode == Activity.RESULT_OK)
    }

    LaunchedEffect(state.vpnRequest) {
        val request = state.vpnRequest ?: return@LaunchedEffect
        vpnPermissionLauncher.launch(request)
        viewModel.onVpnRequestConsumed()
    }

    val message = state.messageRes?.let { stringResource(it) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    HomeScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onToggle = viewModel::toggleConnection,
        modifier = modifier,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val scrollToTopTick = LocalScrollToTopTick.current
    LaunchedEffect(scrollToTopTick) {
        if (scrollToTopTick > 0) {
            scrollState.animateScrollTo(0)
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.application_name),
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = NetClashSpacing.contentMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(
                        start = LocalPageHorizontalMargin.current,
                        end = LocalPageHorizontalMargin.current,
                        top = inner.calculateTopPadding() + NetClashSpacing.pageTop,
                        bottom = LocalPageBottomContentPadding.current,
                    ),
                verticalArrangement = Arrangement.spacedBy(NetClashSpacing.sectionGap),
            ) {
                ConnectionCard(
                    state = state,
                    onToggle = onToggle,
                )
                TrafficCard(state = state)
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
private fun ConnectionCard(
    state: HomeUiState,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val statusHintRes = when {
        state.running -> R.string.home_status_hint_connected
        state.profileName == null -> R.string.home_status_hint_no_profile
        else -> R.string.home_status_hint_ready
    }
    val statusIconContainer = if (state.running) {
        palette.surfaceSelected
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val statusIconTint = if (state.running) {
        palette.accentStrong
    } else {
        palette.textSecondary
    }
    val buttonColors = if (state.running) {
        ButtonDefaults.buttonColors(
            containerColor = palette.surfaceSelected,
            contentColor = palette.accentText,
        )
    } else {
        ButtonDefaults.buttonColors(
            containerColor = palette.accent,
            contentColor = Color.White,
        )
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
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(title = stringResource(R.string.home_section_connection))
            Column(
                modifier = Modifier.padding(
                    start = NetClashSpacing.cardPadding,
                    end = NetClashSpacing.cardPadding,
                    bottom = NetClashSpacing.cardPadding,
                ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(NetClashShapeTokens.themePreview)
                            .background(statusIconContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_vpn_lock),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = statusIconTint,
                        )
                    }
                    Spacer(Modifier.width(NetClashSpacing.lg))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                if (state.running) {
                                    R.string.home_status_connected
                                } else {
                                    R.string.home_status_disconnected
                                },
                            ),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.textPrimary,
                        )
                        Spacer(Modifier.height(NetClashSpacing.xs))
                        Text(
                            text = stringResource(statusHintRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                        )
                    }
                }

                Spacer(Modifier.height(NetClashSpacing.lg))
                Text(
                    text = stringResource(R.string.home_profile_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(NetClashSpacing.xs))
                Text(
                    text = state.profileName
                        ?: stringResource(R.string.home_profile_none),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(NetClashSpacing.lg))
                Button(
                    onClick = onToggle,
                    enabled = !state.busy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = CircleShape,
                    colors = buttonColors,
                ) {
                    Text(
                        text = stringResource(
                            if (state.running) {
                                R.string.home_action_disconnect
                            } else {
                                R.string.home_action_connect
                            },
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrafficCard(
    state: HomeUiState,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = NetClashShapeTokens.card,
        colors = CardDefaults.cardColors(
            containerColor = palette.surfaceCard,
            contentColor = palette.textPrimary,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(title = stringResource(R.string.home_section_traffic))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = NetClashSpacing.cardPadding,
                        end = NetClashSpacing.cardPadding,
                        bottom = NetClashSpacing.cardPadding,
                    ),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_traffic_forwarded),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                    )
                    Spacer(Modifier.height(NetClashSpacing.xs))
                    Text(
                        text = state.forwardedBytes.trafficTotal(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (state.running) {
                            palette.accentText
                        } else {
                            palette.textPrimary
                        },
                    )
                }
                Spacer(Modifier.width(NetClashSpacing.md))
                Text(
                    text = stringResource(
                        if (state.running) {
                            R.string.home_traffic_hint_connected
                        } else {
                            R.string.home_traffic_hint_idle
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }
    }
}
