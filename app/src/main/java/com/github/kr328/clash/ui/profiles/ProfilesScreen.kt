package com.github.kr328.clash.ui.profiles

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import com.github.kr328.clash.ui.components.NetClashSnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.PropertiesActivity
import com.github.kr328.clash.NewProfileActivity
import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.common.util.setUUID
import com.github.kr328.clash.design.util.elapsedIntervalString
import com.github.kr328.clash.design.util.toBytesString
import com.github.kr328.clash.design.util.toDateStr
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.components.motion.NetClashContentSwap
import com.github.kr328.clash.ui.rememberHaptics
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.NetClashTopBarAction
import com.github.kr328.clash.ui.components.NetClashActionDialog
import com.github.kr328.clash.ui.components.NetClashBusyDialog
import com.github.kr328.clash.ui.components.NetClashConfirmDialog
import com.github.kr328.clash.ui.components.NetClashDialogAction
import com.github.kr328.clash.ui.components.NetClashFormDialog
import com.github.kr328.clash.ui.components.NetClashTextField
import com.github.kr328.clash.ui.components.NetClashDropdownMenu
import com.github.kr328.clash.ui.components.NetClashDropdownMenuItem
import com.github.kr328.clash.ui.components.SectionHeader
import com.github.kr328.clash.ui.components.SettingDivider
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun ProfilesRoute(
    modifier: Modifier = Modifier,
    viewModel: ProfilesViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val haptics = rememberHaptics()

    var showAddMenu by remember { mutableStateOf(false) }
    var showUrlDialog by remember { mutableStateOf(false) }
    var editProfile by remember { mutableStateOf<Profile?>(null) }
    var deleteProfile by remember { mutableStateOf<Profile?>(null) }
    var showBusyDialog by remember { mutableStateOf(false) }

    // 切换当前配置等快速操作不弹出遮罩忙碌弹窗，避免一闪而过；耗时操作才显示
    LaunchedEffect(state.busy) {
        if (state.busy) {
            delay(BUSY_DIALOG_SHOW_DELAY_MS)
            showBusyDialog = true
        } else {
            showBusyDialog = false
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val displayName = queryDisplayName(context, uri)
                ?: context.getString(R.string.profiles_new_default_name)
            viewModel.addFile(displayName, uri)
        }
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    ProfilesScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAddClick = { showAddMenu = true },
        onAddUrl = { showUrlDialog = true },
        onAddFile = { filePicker.launch(arrayOf("*/*")) },
        onUpdateAll = viewModel::updateAll,
        onSelect = { profile ->
            haptics.tick()
            viewModel.select(profile)
        },
        onUpdate = viewModel::update,
        onEdit = { editProfile = it },
        onProperties = { profile ->
            context.startActivity(
                PropertiesActivity::class.intent.setUUID(profile.uuid),
            )
        },
        onDelete = { deleteProfile = it },
        modifier = modifier,
    )

    if (showAddMenu) {
        AddProfileDialog(
            onDismiss = { showAddMenu = false },
            onUrl = {
                showAddMenu = false
                showUrlDialog = true
            },
            onFile = {
                showAddMenu = false
                filePicker.launch(arrayOf("*/*"))
            },
            onMore = {
                showAddMenu = false
                context.startActivity(Intent(context, NewProfileActivity::class.java))
            },
        )
    }

    if (showUrlDialog) {
        UrlProfileDialog(
            onDismiss = { showUrlDialog = false },
            onConfirm = { name, url ->
                showUrlDialog = false
                viewModel.addUrl(name, url)
            },
        )
    }

    editProfile?.let { profile ->
        EditProfileDialog(
            profile = profile,
            onDismiss = { editProfile = null },
            onConfirm = { name, source, intervalMinutes ->
                editProfile = null
                viewModel.edit(profile, name, source, intervalMinutes)
            },
        )
    }

    deleteProfile?.let { profile ->
        DeleteProfileDialog(
            profile = profile,
            onDismiss = { deleteProfile = null },
            onConfirm = {
                deleteProfile = null
                viewModel.delete(profile)
            },
        )
    }

    if (showBusyDialog && state.busy) {
        NetClashBusyDialog(text = state.progressText ?: stringResource(R.string.profiles_status_working))
    }
}

private const val BUSY_DIALOG_SHOW_DELAY_MS = 250L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilesScreen(
    state: ProfilesUiState,
    snackbarHostState: SnackbarHostState,
    onAddClick: () -> Unit,
    onAddUrl: () -> Unit,
    onAddFile: () -> Unit,
    onUpdateAll: () -> Unit,
    onSelect: (Profile) -> Unit,
    onUpdate: (Profile) -> Unit,
    onEdit: (Profile) -> Unit,
    onProperties: (Profile) -> Unit,
    onDelete: (Profile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val updatable = state.profiles.any { it.imported && it.type != Profile.Type.File }
    val activeProfile = state.profiles.firstOrNull { it.active }
    val otherProfiles = if (activeProfile != null) {
        state.profiles.filterNot { it.active }
    } else {
        state.profiles
    }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            now = System.currentTimeMillis()
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.nav_profiles),
                actions = {
                    if (updatable) {
                        NetClashTopBarAction(
                            iconRes = R.drawable.ic_refresh,
                            contentDescription = stringResource(R.string.profiles_action_update),
                            onClick = onUpdateAll,
                            enabled = !state.busy,
                        )
                    }
                    NetClashTopBarAction(
                        iconRes = R.drawable.ic_add,
                        contentDescription = stringResource(R.string.profiles_add),
                        onClick = onAddClick,
                        modifier = if (updatable) {
                            Modifier
                        } else {
                            Modifier.width(NetClashSpacing.topBarActionPillHeight)
                        },
                        enabled = !state.busy,
                    )
                },
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (!state.loading) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = NetClashSpacing.contentMaxWidth)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = LocalPageHorizontalMargin.current,
                        end = LocalPageHorizontalMargin.current,
                        top = inner.calculateTopPadding() + NetClashSpacing.pageTop,
                        bottom = LocalPageBottomContentPadding.current,
                    ),
                    verticalArrangement = Arrangement.spacedBy(NetClashSpacing.sectionGap),
                ) {
                    if (activeProfile != null) {
                        item(key = "active") {
                            ActiveProfileSwap(
                                profile = activeProfile,
                                enabled = !state.busy,
                                now = now,
                                onUpdate = { onUpdate(activeProfile) },
                                onEdit = { onEdit(activeProfile) },
                                onProperties = { onProperties(activeProfile) },
                                onDelete = { onDelete(activeProfile) },
                            )
                        }
                    }
                    if (otherProfiles.isNotEmpty()) {
                        item(key = "others") {
                            ProfilesGroupCard(
                                profiles = otherProfiles,
                                title = stringResource(
                                    if (activeProfile != null) {
                                        R.string.profiles_section_others
                                    } else {
                                        R.string.profiles_section_profiles
                                    },
                                ),
                                hint = stringResource(
                                    if (activeProfile != null) {
                                        R.string.profiles_switch_hint
                                    } else {
                                        R.string.profiles_enable_hint
                                    },
                                ),
                                enabled = !state.busy,
                                now = now,
                                onSelect = onSelect,
                                onUpdate = onUpdate,
                                onEdit = onEdit,
                                onProperties = onProperties,
                                onDelete = onDelete,
                            )
                        }
                    }
                    if (state.profiles.isEmpty()) {
                        item(key = "empty") { EmptyProfilesCard() }
                    }
                    item(key = "import") {
                        ImportActionsCard(
                            enabled = !state.busy,
                            onAddUrl = onAddUrl,
                            onAddFile = onAddFile,
                        )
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
private fun ProfilesGroupCard(
    profiles: List<Profile>,
    title: String,
    hint: String,
    enabled: Boolean,
    now: Long,
    onSelect: (Profile) -> Unit,
    onUpdate: (Profile) -> Unit,
    onEdit: (Profile) -> Unit,
    onProperties: (Profile) -> Unit,
    onDelete: (Profile) -> Unit,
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
            SectionHeader(
                title = title,
                trailing = {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                    )
                },
            )
            NetClashContentSwap(
                targetState = profiles,
                contentKey = { list -> list.map { it.uuid } },
                label = "profilesGroupSwap",
            ) { list ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    list.forEachIndexed { index, profile ->
                        ProfileRow(
                            profile = profile,
                            enabled = enabled,
                            now = now,
                            showDivider = index > 0,
                            onClick = { onSelect(profile) },
                            onUpdate = { onUpdate(profile) },
                            onEdit = { onEdit(profile) },
                            onProperties = { onProperties(profile) },
                            onDelete = { onDelete(profile) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileRow(
    profile: Profile,
    enabled: Boolean,
    now: Long,
    showDivider: Boolean,
    onClick: () -> Unit,
    onUpdate: () -> Unit,
    onEdit: () -> Unit,
    onProperties: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val palette = NetClashPalette.current
    val context = LocalContext.current
    val meta = profileMetaText(profile)
    val urlType = profile.type == Profile.Type.Url
    val updatedLabel = remember(profile.type, profile.updatedAt, now, context) {
        if (profile.type != Profile.Type.File && profile.updatedAt > 0L) {
            (now - profile.updatedAt).coerceAtLeast(0L).elapsedIntervalString(context)
        } else {
            null
        }
    }
    val usedBytes = profile.upload + profile.download
    val hasUsage = profile.download > 1L
    val hasTotal = profile.total > 1L
    val usageText = if (hasTotal) {
        "${usedBytes.toBytesString()} / ${profile.total.toBytesString()}"
    } else {
        usedBytes.toBytesString()
    }
    val usageProgress = if (hasTotal) {
        (usedBytes.toDouble() / profile.total.toDouble()).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val expireDate = remember(profile.expire) {
        profile.expire.takeIf { it > 0L }?.toDateStr()
    }
    val expireLabel = expireDate?.let {
        stringResource(R.string.profiles_meta_expire, it)
    }
    val expired = profile.expire > 0L && profile.expire < now

    Box(
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = false,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = NetClashSpacing.rowMinHeightCompact)
                .padding(
                    start = NetClashSpacing.lg,
                    end = 4.dp,
                    top = NetClashSpacing.sm,
                    bottom = NetClashSpacing.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (urlType) palette.surfaceSelected else palette.surfaceCanvas,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(profileIconRes(profile.type)),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = if (urlType) palette.accentStrong else palette.textSecondary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = profile.name,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!profile.imported) {
                        Spacer(Modifier.width(6.dp))
                        StatusBadge(
                            text = stringResource(R.string.profiles_badge_pending),
                            container = MaterialTheme.colorScheme.surfaceVariant,
                            content = palette.textSecondary,
                        )
                    }
                    if (updatedLabel != null) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = updatedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (hasUsage) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = usageText,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (hasTotal) {
                    Spacer(Modifier.height(6.dp))
                    ProfileUsageBar(
                        progress = usageProgress,
                        trackColor = palette.surfaceCanvas,
                        fillColor = palette.accent,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (expireLabel != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = expireLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (expired) palette.error else palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    enabled = enabled,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_vert),
                        contentDescription = null,
                        tint = palette.textSecondary,
                    )
                }
                ProfileMenu(
                    expanded = menuExpanded,
                    profile = profile,
                    onDismiss = { menuExpanded = false },
                    onUpdate = onUpdate,
                    onEdit = onEdit,
                    onProperties = onProperties,
                    onDelete = onDelete,
                )
            }
        }
        if (showDivider) {
            SettingDivider(
                startPadding = 70.dp,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun ProfileUsageBar(
    progress: Float,
    trackColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(240, easing = NetClashEasing.Standard),
        label = "profileUsageProgress",
    )
    Canvas(modifier = modifier.height(5.dp)) {
        val radius = size.height / 2f
        drawRoundRect(
            color = trackColor,
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(radius, radius),
        )
        val fillWidth = size.width * animatedProgress
        if (fillWidth > 0f) {
            drawRoundRect(
                color = fillColor,
                size = Size(fillWidth, size.height),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
    }
}

@Composable
private fun ActiveProfileSwap(
    profile: Profile,
    enabled: Boolean,
    now: Long,
    onUpdate: () -> Unit,
    onEdit: () -> Unit,
    onProperties: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    val shiftPx = with(LocalDensity.current) { 8.dp.roundToPx() }

    // 切换当前配置时，主卡内容轻微上移淡入，旧内容淡出，让交互可感知
    AnimatedContent(
        targetState = profile,
        modifier = modifier,
        contentKey = { it.uuid },
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(80)) togetherWith fadeOut(tween(80))
            } else {
                val enter = fadeIn(
                    tween(NetClashDuration.Medium, easing = NetClashEasing.Standard),
                ) + slideInVertically(
                    animationSpec = tween(
                        NetClashDuration.Medium,
                        easing = NetClashEasing.EmphasizedDecelerate,
                    ),
                    initialOffsetY = { shiftPx },
                )
                val exit = fadeOut(
                    tween(NetClashDuration.PressOut, easing = NetClashEasing.Standard),
                )
                enter togetherWith exit
            }
        },
        label = "activeProfileSwap",
    ) { current ->
        ActiveProfileCard(
            profile = current,
            enabled = enabled,
            now = now,
            onUpdate = onUpdate,
            onEdit = onEdit,
            onProperties = onProperties,
            onDelete = onDelete,
        )
    }
}

@Composable
private fun ActiveProfileCard(
    profile: Profile,
    enabled: Boolean,
    now: Long,
    onUpdate: () -> Unit,
    onEdit: () -> Unit,
    onProperties: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBrush = if (isDark) {
        Brush.linearGradient(
            listOf(Color(0xFF2C82D8), Color(0xFF1A5CA9), Color(0xFF0F3D77)),
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFF43B0F9), Color(0xFF1D8BEE), Color(0xFF0C60C4)),
        )
    }
    var menuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val meta = profileMetaText(profile)
    val updatedLabel = remember(profile.type, profile.updatedAt, now, context) {
        if (profile.type != Profile.Type.File && profile.updatedAt > 0L) {
            (now - profile.updatedAt).coerceAtLeast(0L).elapsedIntervalString(context)
        } else {
            null
        }
    }
    val usedBytes = profile.upload + profile.download
    val hasUsage = profile.download > 1L
    val hasTotal = profile.total > 1L
    val usageText = if (hasTotal) {
        "${usedBytes.toBytesString()} / ${profile.total.toBytesString()}"
    } else {
        usedBytes.toBytesString()
    }
    val usageProgress = if (hasTotal) {
        (usedBytes.toDouble() / profile.total.toDouble()).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val expireDate = remember(profile.expire) {
        profile.expire.takeIf { it > 0L }?.toDateStr()
    }
    val expireLabel = expireDate?.let {
        stringResource(R.string.profiles_meta_expire, it)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .squircleClip(cornerRadius = 20.dp)
            .drawBehind {
                drawRect(brush = cardBrush)
                val glowRadius = size.width * 0.95f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset.Zero,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = Offset.Zero,
                )
                val arcCenter = Offset(size.width * 1.02f, 0f)
                val arcStroke = 1.2.dp.toPx()
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = size.width * 0.36f,
                    center = arcCenter,
                    style = Stroke(width = arcStroke),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.09f),
                    radius = size.width * 0.56f,
                    center = arcCenter,
                    style = Stroke(width = arcStroke),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = Color(0xFF1275D6),
                    )
                }
                Text(
                    text = stringResource(R.string.profiles_section_active),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.94f),
                )
                if (updatedLabel != null) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = updatedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(profileIconRes(profile.type)),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = Color.White,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(
                                enabled = enabled,
                                role = Role.Button,
                                onClick = { menuExpanded = true },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_more_vert),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = Color.White,
                            )
                        }
                    }
                    ProfileMenu(
                        expanded = menuExpanded,
                        profile = profile,
                        onDismiss = { menuExpanded = false },
                        onUpdate = onUpdate,
                        onEdit = onEdit,
                        onProperties = onProperties,
                        onDelete = onDelete,
                    )
                }
            }
            if (hasUsage || hasTotal || expireLabel != null) {
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (hasUsage) {
                        Text(
                            text = usageText,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.90f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (hasTotal) {
                        ProfileUsageBar(
                            progress = usageProgress,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            fillColor = Color.White,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (expireLabel != null) {
                        Text(
                            text = expireLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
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
private fun ProfileMenu(
    expanded: Boolean,
    profile: Profile,
    onDismiss: () -> Unit,
    onUpdate: () -> Unit,
    onEdit: () -> Unit,
    onProperties: () -> Unit,
    onDelete: () -> Unit,
) {
    NetClashDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        NetClashDropdownMenuItem(
            text = stringResource(R.string.profiles_action_update),
            onClick = {
                onDismiss()
                onUpdate()
            },
            enabled = profile.imported && profile.type != Profile.Type.File,
        )
        NetClashDropdownMenuItem(
            text = stringResource(R.string.profiles_action_edit),
            onClick = {
                onDismiss()
                onEdit()
            },
        )
        NetClashDropdownMenuItem(
            text = stringResource(R.string.profiles_action_properties),
            onClick = {
                onDismiss()
                onProperties()
            },
        )
        NetClashDropdownMenuItem(
            text = stringResource(R.string.profiles_action_delete),
            onClick = {
                onDismiss()
                onDelete()
            },
        )
    }
}

@Composable
private fun ImportActionsCard(
    enabled: Boolean,
    onAddUrl: () -> Unit,
    onAddFile: () -> Unit,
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
            SectionHeader(title = stringResource(R.string.profiles_section_import))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(
                        start = NetClashSpacing.lg,
                        end = NetClashSpacing.lg,
                        top = NetClashSpacing.sm,
                        bottom = NetClashSpacing.md,
                    ),
                horizontalArrangement = Arrangement.spacedBy(NetClashSpacing.md),
            ) {
                ImportActionTile(
                    iconRes = R.drawable.ic_link,
                    title = stringResource(R.string.profiles_add_url),
                    enabled = enabled,
                    onClick = onAddUrl,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                ImportActionTile(
                    iconRes = R.drawable.ic_file,
                    title = stringResource(R.string.profiles_add_file),
                    enabled = enabled,
                    onClick = onAddFile,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun ImportActionTile(
    iconRes: Int,
    title: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val iconBrush = Brush.linearGradient(
        listOf(
            lerp(palette.accent, Color.White, 0.16f),
            lerp(palette.accent, Color.Black, 0.20f),
        ),
    )
    val enabledAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.38f,
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "importTileEnabledAlpha",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surfaceCanvas)
            .alpha(enabledAlpha)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(NetClashSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBrush),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.White,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EmptyProfilesCard(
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
            SectionHeader(title = stringResource(R.string.profiles_section_profiles))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp)
                    .padding(
                        start = NetClashSpacing.cardPadding,
                        end = NetClashSpacing.cardPadding,
                        bottom = NetClashSpacing.cardPadding,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(NetClashSpacing.xs),
                ) {
                    Text(
                        text = stringResource(R.string.profiles_empty),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.profiles_empty_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                    )
                }
            }
        }
    }
}

private fun profileIconRes(type: Profile.Type): Int = when (type) {
    Profile.Type.Url -> R.drawable.ic_link
    Profile.Type.File -> R.drawable.ic_file
    Profile.Type.External -> R.drawable.ic_route_outlined
}

@Composable
private fun StatusBadge(
    text: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = container,
        contentColor = content,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = NetClashSpacing.sm),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
        )
    }
}

@Composable
private fun AddProfileDialog(
    onDismiss: () -> Unit,
    onUrl: () -> Unit,
    onFile: () -> Unit,
    onMore: () -> Unit,
) {
    NetClashActionDialog(
        title = stringResource(R.string.profiles_add),
        onDismissRequest = onDismiss,
        actions = listOf(
            NetClashDialogAction(
                label = stringResource(R.string.profiles_add_url),
                onClick = onUrl,
            ),
            NetClashDialogAction(
                label = stringResource(R.string.profiles_add_file),
                onClick = onFile,
            ),
            NetClashDialogAction(
                label = stringResource(R.string.profiles_add_more),
                onClick = onMore,
            ),
        ),
    )
}

@Composable
internal fun UrlProfileDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, url: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    val defaultName = stringResource(R.string.profiles_new_default_name)
    val urlValid = url.isBlank() || isHttpUrl(url)
    val canConfirm = url.isNotBlank() && urlValid

    NetClashFormDialog(
        title = stringResource(R.string.profiles_dialog_url_title),
        onDismissRequest = onDismiss,
        onDismiss = onDismiss,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(NetClashSpacing.md)) {
                NetClashTextField(
                    value = url,
                    onValueChange = { url = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.profiles_field_url),
                    singleLine = true,
                    isError = !urlValid,
                )
                NetClashTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.profiles_field_name),
                    singleLine = true,
                )
            }
        },
        confirmText = stringResource(R.string.action_confirm),
        onConfirm = { onConfirm(name.trim().ifBlank { defaultName }, url.trim()) },
        confirmEnabled = canConfirm,
    )
}

@Composable
private fun EditProfileDialog(
    profile: Profile,
    onDismiss: () -> Unit,
    onConfirm: (name: String, source: String, intervalMinutes: Long) -> Unit,
) {
    var name by remember(profile.uuid) { mutableStateOf(profile.name) }
    var source by remember(profile.uuid) { mutableStateOf(profile.source) }
    var intervalText by remember(profile.uuid) {
        mutableStateOf(
            TimeUnit.MILLISECONDS.toMinutes(profile.interval)
                .takeIf { it > 0 }
                ?.toString()
                .orEmpty(),
        )
    }
    val nameValid = name.isNotBlank()
    val sourceValid = profile.type != Profile.Type.Url || isHttpUrl(source)
    val intervalValue = intervalText.trim().toLongOrNull()
    val intervalValid = intervalText.isBlank() || (intervalValue != null && intervalValue >= 15L)
    val canConfirm = nameValid && sourceValid && intervalValid

    NetClashFormDialog(
        title = stringResource(R.string.profiles_edit_title),
        onDismissRequest = onDismiss,
        onDismiss = onDismiss,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(NetClashSpacing.md)) {
                NetClashTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.profiles_field_name),
                    singleLine = true,
                    isError = !nameValid,
                )
                if (profile.type == Profile.Type.Url) {
                    NetClashTextField(
                        value = source,
                        onValueChange = { source = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = stringResource(R.string.profiles_field_url),
                        singleLine = true,
                        isError = !sourceValid,
                    )
                }
                NetClashTextField(
                    value = intervalText,
                    onValueChange = { intervalText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.profiles_field_interval),
                    singleLine = true,
                    isError = !intervalValid,
                )
            }
        },
        confirmText = stringResource(R.string.action_confirm),
        onConfirm = {
            onConfirm(
                name.trim(),
                source.trim(),
                intervalValue ?: 0L,
            )
        },
        confirmEnabled = canConfirm,
    )
}

@Composable
private fun DeleteProfileDialog(
    profile: Profile,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    NetClashConfirmDialog(
        title = stringResource(R.string.profiles_delete_title),
        onDismissRequest = onDismiss,
        message = stringResource(R.string.profiles_delete_message, profile.name),
        confirmText = stringResource(R.string.profiles_action_delete),
        destructive = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

private fun isHttpUrl(value: String): Boolean {
    val trimmed = value.trim()
    return trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
}

@Composable
private fun profileMetaText(profile: Profile): String =
    stringResource(profileTypeLabelRes(profile.type))

private fun profileTypeLabelRes(type: Profile.Type): Int = when (type) {
    Profile.Type.Url -> R.string.profiles_type_url
    Profile.Type.File -> R.string.profiles_type_file
    Profile.Type.External -> R.string.profiles_type_external
}

internal fun queryDisplayName(context: Context, uri: Uri): String? {
    val name = runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull() ?: return null

    return name.substringBeforeLast('.', name).takeIf { it.isNotBlank() }
}
