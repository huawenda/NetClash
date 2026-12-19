package com.github.kr328.clash.ui.home

import android.app.Activity
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SectionHeader
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import kotlin.math.cos
import kotlin.math.sin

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
    val isDark = LocalIsDarkTheme.current
    val running = state.running
    val statusText = stringResource(
        if (running) R.string.home_status_connected else R.string.home_status_disconnected,
    )
    val statusHintRes = when {
        running -> R.string.home_status_hint_connected
        state.profileName == null -> R.string.home_status_hint_no_profile
        else -> R.string.home_status_hint_ready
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
    val context = LocalContext.current
    val animationsEnabled = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) > 0f
        }.getOrDefault(true)
    }
    val orbitRotation: State<Float>? = if (running && animationsEnabled) {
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(NetClashShapeTokens.hero)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 30.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(statusHintRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryOnCard,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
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
