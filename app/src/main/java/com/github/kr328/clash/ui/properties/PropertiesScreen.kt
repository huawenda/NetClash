package com.github.kr328.clash.ui.properties

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import com.github.kr328.clash.ui.components.NetClashSnackbarHost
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.FilesActivity
import com.github.kr328.clash.R
import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.common.util.setUUID
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.clash.ui.components.HubRow
import com.github.kr328.clash.ui.components.NetClashConfirmDialog
import com.github.kr328.clash.ui.components.NetClashFormDialog
import com.github.kr328.clash.ui.components.NetClashTextField
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.NetClashTopBarAction
import com.github.kr328.clash.ui.components.motion.NetClashFadeVisibility
import com.github.kr328.clash.ui.components.motion.NetClashMountFade
import com.github.kr328.clash.ui.components.SettingRow
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.components.TipsCard
import com.github.kr328.clash.ui.components.buildStrongText
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import java.util.UUID
import java.util.concurrent.TimeUnit

private enum class PropertyField {
    Name,
    Url,
    AgeKey,
    Interval,
}

@Composable
fun PropertiesRoute(
    uuid: UUID,
    onExit: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PropertiesViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var activeField by remember { mutableStateOf<PropertyField?>(null) }
    var showExitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(uuid) {
        viewModel.initialize(uuid)
    }

    LaunchedEffect(state.finished) {
        if (state.finished) onExit()
    }

    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    val handleBack: () -> Unit = {
        when {
            state.processing -> Unit
            state.dirty -> showExitConfirm = true
            else -> onExit()
        }
    }

    BackHandler(onBack = handleBack)

    PropertiesScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = handleBack,
        onSave = viewModel::save,
        onBrowseFiles = {
            context.startActivity(
                FilesActivity::class.intent.setUUID(uuid),
            )
        },
        onEditName = { activeField = PropertyField.Name },
        onEditUrl = { activeField = PropertyField.Url },
        onEditAgeKey = { activeField = PropertyField.AgeKey },
        onEditInterval = { activeField = PropertyField.Interval },
        modifier = modifier,
    )

    val profile = state.profile
    activeField?.let { field ->
        when (field) {
            PropertyField.Name -> PropertyTextDialog(
                title = stringResource(R.string.properties_field_name),
                initial = profile?.name.orEmpty(),
                placeholder = stringResource(R.string.properties_field_name),
                errorText = stringResource(R.string.properties_error_name_empty),
                validator = { it.isNotBlank() },
                onDismiss = { activeField = null },
                onConfirm = { value ->
                    activeField = null
                    viewModel.updateName(value.trim())
                },
            )

            PropertyField.Url -> PropertyTextDialog(
                title = stringResource(R.string.properties_field_url),
                initial = profile?.source.orEmpty(),
                placeholder = "https://…",
                errorText = stringResource(R.string.properties_error_url_invalid),
                validator = { value ->
                    val trimmed = value.trim()
                    trimmed.startsWith("http://", ignoreCase = true) ||
                        trimmed.startsWith("https://", ignoreCase = true)
                },
                onDismiss = { activeField = null },
                onConfirm = { value ->
                    activeField = null
                    viewModel.updateSource(value.trim())
                },
            )

            PropertyField.AgeKey -> PropertyTextDialog(
                title = stringResource(R.string.properties_field_age_key),
                initial = profile?.ageSecretKey.orEmpty(),
                placeholder = stringResource(R.string.properties_age_key_hint),
                errorText = stringResource(R.string.properties_error_age_key),
                validator = { value ->
                    value.isBlank() || Clash.veritySecretKeys(value.trim())
                },
                onDismiss = { activeField = null },
                onConfirm = { value ->
                    activeField = null
                    viewModel.updateAgeSecretKey(value.trim().ifBlank { null })
                },
            )

            PropertyField.Interval -> PropertyTextDialog(
                title = stringResource(R.string.properties_field_interval),
                initial = profile
                    ?.let { TimeUnit.MILLISECONDS.toMinutes(it.interval) }
                    ?.takeIf { it > 0 }
                    ?.toString()
                    .orEmpty(),
                placeholder = stringResource(R.string.properties_error_interval),
                errorText = stringResource(R.string.properties_error_interval),
                validator = { value ->
                    val trimmed = value.trim()
                    trimmed.isEmpty() || (trimmed.toLongOrNull() ?: -1L) >= 15L
                },
                onDismiss = { activeField = null },
                onConfirm = { value ->
                    activeField = null
                    val minutes = value.trim().toLongOrNull() ?: 0L
                    viewModel.updateInterval(TimeUnit.MINUTES.toMillis(minutes))
                },
            )
        }
    }

    if (showExitConfirm) {
        NetClashConfirmDialog(
            title = stringResource(R.string.properties_exit_title),
            onDismissRequest = { showExitConfirm = false },
            message = stringResource(R.string.properties_exit_message),
            confirmText = stringResource(R.string.action_confirm),
            destructive = true,
            onConfirm = {
                showExitConfirm = false
                onExit()
            },
            onDismiss = { showExitConfirm = false },
        )
    }
}

@Composable
fun PropertiesScreen(
    state: PropertiesUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onBrowseFiles: () -> Unit,
    onEditName: () -> Unit,
    onEditUrl: () -> Unit,
    onEditAgeKey: () -> Unit,
    onEditInterval: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val profile = state.profile
    val rawTips = stringResource(R.string.properties_tips)
    val tips = remember(rawTips) { buildStrongText(rawTips) }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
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
                    title = stringResource(R.string.properties_title),
                    onBack = onBack,
                    actions = {
                        NetClashTopBarAction(
                            iconRes = R.drawable.ic_save,
                            contentDescription = stringResource(R.string.properties_action_save),
                            onClick = onSave,
                            modifier = Modifier.width(NetClashSpacing.topBarActionPillHeight),
                            enabled = profile != null && !state.processing,
                            loading = state.processing,
                        )
                    },
                )
            },
        ) { inner ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (state.loading || profile == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = palette.accent,
                            strokeWidth = 2.dp,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = NetClashSpacing.contentMaxWidth)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = NetClashSpacing.pageHorizontal,
                            end = NetClashSpacing.pageHorizontal,
                            top = inner.calculateTopPadding() + NetClashSpacing.pageTop,
                            bottom = NetClashSpacing.pageBottom,
                        ),
                        verticalArrangement = Arrangement.spacedBy(NetClashSpacing.sectionGap),
                    ) {
                        item {
                            TipsCard(
                                text = tips,
                                iconRes = R.drawable.ic_help,
                            )
                        }
                        item {
                            val intervalLabel = if (profile.interval == 0L) {
                                stringResource(R.string.properties_field_interval_disabled)
                            } else {
                                stringResource(
                                    R.string.properties_field_interval_minutes,
                                    TimeUnit.MILLISECONDS.toMinutes(profile.interval),
                                )
                            }
                            val ageKeyLabel = profile.ageSecretKey
                                ?.takeIf(String::isNotBlank)
                                ?: stringResource(R.string.properties_field_age_key_unset)

                            SettingsSection(
                                title = stringResource(R.string.properties_section_fields),
                            ) {
                                SettingRow(
                                    label = stringResource(R.string.properties_field_name),
                                    value = profile.name,
                                    onClick = onEditName,
                                )
                                SettingRow(
                                    label = stringResource(R.string.properties_field_url),
                                    value = profile.source.ifEmpty { "-" },
                                    onClick = if (profile.type == Profile.Type.Url) {
                                        onEditUrl
                                    } else {
                                        null
                                    },
                                )
                                SettingRow(
                                    label = stringResource(R.string.properties_field_age_key),
                                    value = ageKeyLabel,
                                    onClick = onEditAgeKey,
                                )
                                SettingRow(
                                    label = stringResource(R.string.properties_field_interval),
                                    value = intervalLabel,
                                    onClick = if (profile.type != Profile.Type.File) {
                                        onEditInterval
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                        item {
                            SettingsSection(
                                title = stringResource(R.string.properties_section_files),
                                dividers = false,
                            ) {
                                HubRow(
                                    title = stringResource(R.string.properties_browse_files),
                                    subtitle = stringResource(
                                        R.string.properties_browse_files_subtitle,
                                    ),
                                    iconRes = R.drawable.ic_folder,
                                    iconColor = Color(0xFF229AF0),
                                    onClick = onBrowseFiles,
                                )
                            }
                        }
                    }
                }
            }
        }

        NetClashFadeVisibility(
            visible = state.processing,
            modifier = Modifier.fillMaxSize(),
            label = "processingOverlayVisibility",
        ) {
            ProcessingOverlay(text = state.processingText)
        }
    }
}

@Composable
private fun PropertyTextDialog(
    title: String,
    initial: String,
    placeholder: String,
    errorText: String,
    validator: (String) -> Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var value by remember(initial) { mutableStateOf(initial) }
    val valid = validator(value)

    NetClashFormDialog(
        title = title,
        onDismissRequest = onDismiss,
        onDismiss = onDismiss,
        content = {
            NetClashTextField(
                value = value,
                onValueChange = { value = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = placeholder,
                singleLine = true,
                isError = value.isNotEmpty() && !valid,
                supportingText = if (value.isNotEmpty() && !valid) {
                    errorText
                } else {
                    null
                },
            )
        },
        confirmText = stringResource(R.string.action_confirm),
        onConfirm = { onConfirm(value) },
        confirmEnabled = valid,
    )
}

@Composable
private fun ProcessingOverlay(
    text: String?,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val interactionSource = remember { MutableInteractionSource() }

    NetClashMountFade(
        modifier = modifier.fillMaxSize(),
        label = "processingOverlay",
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {},
                ),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                shape = NetClashShapeTokens.card,
                colors = CardDefaults.cardColors(
                    containerColor = palette.surfaceCard,
                    contentColor = palette.textPrimary,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = NetClashSpacing.xl,
                        vertical = NetClashSpacing.cardPadding,
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(NetClashSpacing.md),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = palette.accent,
                        strokeWidth = 2.dp,
                    )
                    Crossfade(
                        targetState = text ?: stringResource(R.string.properties_processing_init),
                        animationSpec = tween(120),
                        label = "processingOverlayText",
                    ) { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                        )
                    }
                }
            }
        }
    }
}
