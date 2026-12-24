package com.github.kr328.clash.ui.home

import android.app.Activity
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import com.github.kr328.clash.ui.components.NetClashSnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.core.util.trafficTotal
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.LocalScrollToTopTick
import com.github.kr328.clash.ui.splitLeadingEmoji
import com.github.kr328.clash.ui.components.HubRow
import com.github.kr328.clash.ui.components.LocalSettingsSectionDividers
import com.github.kr328.clash.ui.components.NetClashBottomSheet
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingRow
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.theme.LATENCY_FAST_MS
import com.github.kr328.clash.ui.theme.LATENCY_SLOW_MS
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import com.github.kr328.clash.ui.theme.latencyFastColor
import com.github.kr328.clash.ui.theme.latencyNormalColor
import com.github.kr328.clash.ui.theme.latencySlowColor
import kotlin.math.cos
import kotlin.math.sin
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun HomeRoute(
    modifier: Modifier = Modifier,
    onOpenConnections: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPublicEgress by remember { mutableStateOf(false) }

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
        onOpenPublicEgress = { showPublicEgress = true },
        onOpenConnections = onOpenConnections,
        onRefresh = viewModel::refreshFromPull,
        modifier = modifier,
    )

    if (showPublicEgress) {
        PublicEgressSheet(
            state = state,
            onDismiss = { showPublicEgress = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onToggle: () -> Unit,
    onOpenPublicEgress: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenConnections: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val scrollToTopTick = LocalScrollToTopTick.current
    LaunchedEffect(scrollToTopTick) {
        if (scrollToTopTick > 0) {
            scrollState.animateScrollTo(
                0,
                animationSpec = tween(
                    NetClashDuration.ScrollToTop,
                    easing = NetClashEasing.Standard,
                ),
            )
        }
    }
    val palette = NetClashPalette.current
    val pullState = rememberPullToRefreshState()

    Scaffold(
        modifier = modifier.pullToRefresh(
            state = pullState,
            isRefreshing = state.refreshing,
            onRefresh = onRefresh,
        ),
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
                    onOpenPublicEgress = onOpenPublicEgress,
                )
                LatencyCard(state = state)
                ConnectionsEntryCard(onClick = onOpenConnections)
            }

            PullToRefreshDefaults.Indicator(
                state = pullState,
                isRefreshing = state.refreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = inner.calculateTopPadding() + NetClashSpacing.sm),
                containerColor = palette.surfaceFloating,
                color = palette.accentStrong,
            )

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
private fun rememberConnectionOrbitRotation(running: Boolean): State<Float>? {
    val reducedMotion = LocalReducedMotion.current
    return if (running && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "connectionOrbit")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 5000,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "connectionOrbitAngle",
        )
    } else {
        null
    }
}

@Composable
private fun ConnectionsEntryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    SettingsSection(
        title = stringResource(R.string.home_section_connections),
        dividers = false,
        modifier = modifier,
    ) {
        HubRow(
            title = stringResource(R.string.home_connections_entry_title),
            subtitle = stringResource(R.string.home_connections_entry_summary),
            iconRes = R.drawable.ic_route_filled,
            iconColor = palette.accent,
            onClick = onClick,
            trailing = {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = palette.textSecondary,
                )
            },
        )
    }
}

@Composable
private fun NetworkChip(
    transport: NetworkTransport,
    background: Color,
    borderColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(
        when (transport) {
            NetworkTransport.WIFI -> R.string.home_network_wifi
            NetworkTransport.MOBILE -> R.string.home_network_mobile
        },
    )
    val iconRes = when (transport) {
        NetworkTransport.WIFI -> R.drawable.ic_wifi
        NetworkTransport.MOBILE -> R.drawable.ic_signal_cellular_alt
    }
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = contentColor,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}

@Composable
private fun ConnectionCard(
    state: HomeUiState,
    onToggle: () -> Unit,
    onOpenPublicEgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current
    val running = state.running
    val statusText = stringResource(
        if (running) R.string.home_status_connected else R.string.home_status_disconnected,
    )
    val unavailableText = stringResource(R.string.home_value_unavailable)
    val nodeText = when {
        !running -> statusText
        state.currentNode != null -> splitLeadingEmoji(state.currentNode).second
        else -> unavailableText
    }
    val ipText = when {
        state.exitIp != null -> state.exitIp
        state.publicInfoLoading -> stringResource(R.string.home_exit_ip_loading)
        else -> unavailableText
    }
    val actionText = stringResource(
        if (running) R.string.home_action_disconnect else R.string.home_action_connect,
    )
    val cardBrush = when {
        running && isDark -> Brush.linearGradient(
            listOf(Color(0xFF2C82D8), Color(0xFF1A5CA9), Color(0xFF0F3D77)),
        )
        running -> Brush.linearGradient(
            listOf(Color(0xFF43B0F9), Color(0xFF1D8BEE), Color(0xFF0C60C4)),
        )
        isDark -> Brush.linearGradient(
            listOf(Color(0xFF213149), Color(0xFF172131)),
        )
        else -> Brush.linearGradient(
            listOf(Color(0xFFFAFCFF), Color(0xFFE7F1FD)),
        )
    }
    val glowColor = if (running) Color.White else palette.accent
    val glowAlpha = when {
        running -> 0.16f
        isDark -> 0.16f
        else -> 0.12f
    }
    val decorColor = if (running) Color.White else palette.accent
    val decorOuterAlpha = when {
        running -> 0.16f
        isDark -> 0.14f
        else -> 0.10f
    }
    val decorInnerAlpha = decorOuterAlpha * 0.55f
    val statusChipBackground = when {
        running -> Color.White.copy(alpha = 0.18f)
        isDark -> Color.White.copy(alpha = 0.10f)
        else -> Color.White.copy(alpha = 0.85f)
    }
    val statusChipTextColor = if (running) Color.White else palette.textSecondary
    val statusChipBorder = if (running) {
        Color.White.copy(alpha = 0.20f)
    } else if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        palette.divider
    }
    val statusDotColor = if (running) Color(0xFF86F6B6) else palette.controlOff
    val titleColor = if (running) Color.White else palette.textPrimary
    val secondaryOnCard = if (running) Color.White.copy(alpha = 0.84f) else palette.textSecondary
    val ringColor = if (running) Color.White else palette.textSecondary
    val ringOuterAlpha = if (running) 0.40f else 0.28f
    val ringInnerAlpha = if (running) 0.22f else 0.14f
    val orbitDotAlpha = if (running) 0.95f else 0.45f
    val emblemBackground = if (running) {
        Color.White
    } else {
        Color.White.copy(alpha = if (isDark) 0.12f else 0.92f)
    }
    val emblemBorderColor = if (running) {
        Color.Transparent
    } else if (isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        palette.divider
    }
    val emblemIconTint = if (running) Color(0xFF1275D6) else palette.textSecondary
    val accentBrush = Brush.linearGradient(
        listOf(
            lerp(palette.accent, Color.White, 0.16f),
            lerp(palette.accent, Color.Black, 0.20f),
        ),
    )
    val profileBackground = if (running) {
        Color.White.copy(alpha = 0.15f)
    } else {
        Color.White.copy(alpha = if (isDark) 0.08f else 0.80f)
    }
    val profileBorder = if (running) {
        Color.White.copy(alpha = 0.20f)
    } else if (isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        palette.divider.copy(alpha = 0.85f)
    }
    val profileTileBackground = if (running) {
        Color.White.copy(alpha = 0.22f)
    } else {
        palette.surfaceSelected
    }
    val profileTileIcon = if (running) Color.White else palette.accentText
    val profileLabelColor = if (running) Color.White.copy(alpha = 0.76f) else palette.textSecondary
    val profileNameColor = when {
        running -> Color.White
        state.profileName != null -> palette.textPrimary
        else -> palette.textSecondary
    }
    val actionBackground: Brush = if (running) SolidColor(Color.White) else accentBrush
    val actionContentColor = if (running) Color(0xFF1275D6) else Color.White
    val orbitRotation = rememberConnectionOrbitRotation(running)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .squircleClip(cornerRadius = 20.dp)
            .drawBehind {
                drawRect(brush = cardBrush)
                val glowCenter = if (running) Offset(0f, 0f) else Offset(size.width, 0f)
                val glowRadius = size.width * 0.95f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = glowAlpha),
                            Color.Transparent,
                        ),
                        center = glowCenter,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = glowCenter,
                )
                val arcCenter = Offset(size.width * 1.02f, size.height * 0.02f)
                val arcStroke = 1.2.dp.toPx()
                drawCircle(
                    color = decorColor.copy(alpha = decorOuterAlpha),
                    radius = size.width * 0.38f,
                    center = arcCenter,
                    style = Stroke(width = arcStroke),
                )
                drawCircle(
                    color = decorColor.copy(alpha = decorInnerAlpha),
                    radius = size.width * 0.58f,
                    center = arcCenter,
                    style = Stroke(width = arcStroke),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(statusChipBackground)
                        .border(1.dp, statusChipBorder, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusDotColor),
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusChipTextColor,
                    )
                }
                state.networkTransport?.let { transport ->
                    NetworkChip(
                        transport = transport,
                        background = statusChipBackground,
                        borderColor = statusChipBorder,
                        contentColor = statusChipTextColor,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .drawBehind {
                            val strokeWidth = 1.25.dp.toPx()
                            val outerRadius = size.minDimension / 2f - strokeWidth / 2f
                            val innerRadius = size.minDimension / 2f - 9.dp.toPx()
                            drawCircle(
                                color = ringColor.copy(alpha = ringOuterAlpha),
                                radius = outerRadius,
                                style = Stroke(width = strokeWidth),
                            )
                            drawCircle(
                                color = ringColor.copy(alpha = ringInnerAlpha),
                                radius = innerRadius,
                                style = Stroke(width = strokeWidth),
                            )
                            val isOrbiting = orbitRotation != null
                            val angleDegrees = -52.0 + (orbitRotation?.value ?: 0f)
                            fun pointOnOrbit(degrees: Double): Offset {
                                val radians = Math.toRadians(degrees)
                                return Offset(
                                    x = center.x + cos(radians).toFloat() * outerRadius,
                                    y = center.y + sin(radians).toFloat() * outerRadius,
                                )
                            }
                            val dotCenter = pointOnOrbit(angleDegrees)
                            if (isOrbiting) {
                                val trailSteps = 6
                                for (index in 0 until trailSteps) {
                                    val progress = index / (trailSteps - 1f)
                                    val trailDegrees = angleDegrees - (4.0 + index * 4.2)
                                    val trailRadius = (2.3f - progress * 1.2f).dp.toPx()
                                    val trailAlpha = orbitDotAlpha * (0.30f - progress * 0.27f)
                                    drawCircle(
                                        color = ringColor.copy(alpha = trailAlpha),
                                        radius = trailRadius,
                                        center = pointOnOrbit(trailDegrees),
                                    )
                                }
                                val haloRadius = 8.dp.toPx()
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            ringColor.copy(alpha = orbitDotAlpha * 0.34f),
                                            Color.Transparent,
                                        ),
                                        center = dotCenter,
                                        radius = haloRadius,
                                    ),
                                    radius = haloRadius,
                                    center = dotCenter,
                                )
                            }
                            drawCircle(
                                color = ringColor.copy(alpha = orbitDotAlpha),
                                radius = 2.6.dp.toPx(),
                                center = dotCenter,
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(emblemBackground)
                            .border(1.dp, emblemBorderColor, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_toggle_on),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp),
                            tint = emblemIconTint,
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            role = Role.Button,
                            onClick = onOpenPublicEgress,
                        ),
                ) {
                    Text(
                        text = nodeText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (running) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = ipText,
                            style = MaterialTheme.typography.titleSmall,
                            color = secondaryOnCard,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(profileBackground)
                    .border(1.dp, profileBorder, RoundedCornerShape(14.dp))
                    .padding(start = 10.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(NetClashShapeTokens.iconTile)
                        .background(profileTileBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_file),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = profileTileIcon,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_profile_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = profileLabelColor,
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = state.profileName ?: stringResource(R.string.home_profile_none),
                        style = MaterialTheme.typography.titleSmall,
                        color = profileNameColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(NetClashSpacing.md))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.home_traffic_forwarded),
                        style = MaterialTheme.typography.labelSmall,
                        color = profileLabelColor,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = state.forwardedBytes.trafficTotal(),
                        style = MaterialTheme.typography.titleSmall,
                        color = titleColor,
                        maxLines = 1,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(CircleShape)
                    .background(actionBackground)
                    .clickable(
                        enabled = !state.busy,
                        role = Role.Button,
                        onClick = onToggle,
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = actionContentColor,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_toggle_on),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = actionContentColor,
                        )
                    }
                    Text(
                        text = actionText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = actionContentColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun LatencyCard(
    state: HomeUiState,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    SettingsSection(
        title = stringResource(R.string.home_section_latency),
        dividers = false,
        modifier = modifier,
    ) {
        LatencyTarget.entries.forEach { target ->
            val result = state.latencyResults[target]
            val valueText = when {
                state.latencyTesting -> "…"
                result == null -> stringResource(R.string.home_value_unavailable)
                result.failure == LatencyFailure.TIMEOUT ->
                    stringResource(R.string.home_latency_timeout)
                result.failure == LatencyFailure.UNREACHABLE ->
                    stringResource(R.string.home_latency_unreachable)
                result.failure == LatencyFailure.FAILED ->
                    stringResource(R.string.home_latency_failed)
                result.latencyMs != null -> "${result.latencyMs} ms"
                else -> stringResource(R.string.home_value_unavailable)
            }
            val valueColor by animateColorAsState(
                targetValue = when {
                    state.latencyTesting || result == null ->
                        palette.textSecondary
                    result.failure != null -> latencySlowColor()
                    result.latencyMs != null && result.latencyMs <= LATENCY_FAST_MS ->
                        latencyFastColor()
                    result.latencyMs != null && result.latencyMs <= LATENCY_SLOW_MS ->
                        latencyNormalColor()
                    else -> latencySlowColor()
                },
                animationSpec = tween(150, easing = NetClashEasing.Standard),
                label = "latencyValueColor",
            )
            val (iconRes, iconColor) = latencyTargetStyle(target)
            HubRow(
                title = stringResource(target.labelRes),
                subtitle = target.host,
                iconRes = iconRes,
                iconColor = iconColor,
                trailing = {
                    Crossfade(
                        targetState = state.latencyTesting,
                        animationSpec = tween(120, easing = NetClashEasing.Standard),
                        label = "latencyRowTrailing",
                    ) { testing ->
                        if (testing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = palette.accent,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = valueText,
                                style = MaterialTheme.typography.titleSmall,
                                color = valueColor,
                                maxLines = 1,
                            )
                        }
                    }
                },
            )
        }
    }
}

private fun latencyTargetStyle(target: LatencyTarget): Pair<Int, Color> = when (target) {
    LatencyTarget.BAIDU -> R.drawable.ic_brand_baidu to Color(0xFF2932E1)
    LatencyTarget.TENCENT -> R.drawable.ic_brand_qq to Color(0xFF12B7F5)
    LatencyTarget.GITHUB -> R.drawable.ic_brand_github to Color(0xFF24292F)
    LatencyTarget.GOOGLE -> R.drawable.ic_brand_google to Color(0xFF4285F4)
}

@Composable
private fun PublicEgressSheet(
    state: HomeUiState,
    onDismiss: () -> Unit,
) {
    val unavailable = stringResource(R.string.home_value_unavailable)
    val palette = NetClashPalette.current
    val rows = listOf(
        stringResource(R.string.home_egress_ipv4) to (state.exitIp ?: unavailable),
        stringResource(R.string.home_egress_ipv6) to (state.publicIpv6 ?: unavailable),
        stringResource(R.string.home_egress_isp) to (state.publicIsp ?: unavailable),
        stringResource(R.string.home_egress_asn) to (state.publicAsn ?: unavailable),
        stringResource(R.string.home_egress_location) to (state.publicLocation ?: unavailable),
    )

    NetClashBottomSheet(
        title = stringResource(R.string.home_section_public_egress),
        onDismissRequest = onDismiss,
    ) {
        CompositionLocalProvider(LocalSettingsSectionDividers provides false) {
            Column(modifier = Modifier.fillMaxWidth()) {
                rows.forEachIndexed { index, (label, value) ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(
                                horizontal = NetClashSpacing.rowHorizontal,
                            ),
                            thickness = 1.dp,
                            color = palette.divider,
                        )
                    }
                    SettingRow(
                        label = label,
                        value = value,
                    )
                }
            }
        }
    }
}

