package com.github.kr328.clash.ui.profiles

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.NetClashTopBarAction
import com.github.kr328.clash.ui.components.NetClashDropdownMenu
import com.github.kr328.clash.ui.components.NetClashDropdownMenuItem
import com.github.kr328.clash.ui.components.SectionHeader
import com.github.kr328.clash.ui.components.SettingDivider
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import java.util.concurrent.TimeUnit

@Composable
fun ProfilesRoute(
    modifier: Modifier = Modifier,
    viewModel: ProfilesViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showAddMenu by remember { mutableStateOf(false) }
    var showUrlDialog by remember { mutableStateOf(false) }
    var editProfile by remember { mutableStateOf<Profile?>(null) }
    var deleteProfile by remember { mutableStateOf<Profile?>(null) }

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
        onSelect = viewModel::select,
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

    if (state.busy) {
        BusyDialog(text = state.progressText ?: stringResource(R.string.profiles_status_working))
    }
}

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
                    if (state.profiles.isNotEmpty()) {
                        item {
                            ProfilesGroupCard(
                                profiles = state.profiles,
                                enabled = !state.busy,
                                onSelect = onSelect,
                                onUpdate = onUpdate,
                                onEdit = onEdit,
                                onProperties = onProperties,
                                onDelete = onDelete,
                            )
                        }
                    }
                    item {
                        ImportActionsCard(
                            enabled = !state.busy,
                            onAddUrl = onAddUrl,
                            onAddFile = onAddFile,
                        )
                    }
                    if (state.profiles.isEmpty()) {
                        item { EmptyProfilesCard() }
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
private fun ProfilesGroupCard(
    profiles: List<Profile>,
    enabled: Boolean,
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
            SectionHeader(title = stringResource(R.string.profiles_section_profiles))
            profiles.forEachIndexed { index, profile ->
                ProfileRow(
                    profile = profile,
                    enabled = enabled,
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

@Composable
private fun ProfileRow(
    profile: Profile,
    enabled: Boolean,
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
    val active = profile.active

    Box(
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = active,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(
                    start = NetClashSpacing.rowHorizontal,
                    end = NetClashSpacing.sm,
                    top = NetClashSpacing.md,
                    bottom = NetClashSpacing.md,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(NetClashShapeTokens.iconTile)
                    .background(
                        if (active) palette.surfaceSelected else palette.surfaceCanvas,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(profileIconRes(profile.type)),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (active) palette.accentStrong else palette.textSecondary,
                )
            }
            Spacer(Modifier.width(NetClashSpacing.lg))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (active) palette.accentStrong else palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(NetClashSpacing.sm),
                ) {
                    Text(
                        text = stringResource(profileTypeLabelRes(profile.type)),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                    if (active) {
                        StatusBadge(
                            text = stringResource(R.string.profiles_badge_active),
                            container = palette.surfaceSelected,
                            content = palette.accentStrong,
                        )
                    } else if (!profile.imported) {
                        StatusBadge(
                            text = stringResource(R.string.profiles_badge_pending),
                            container = MaterialTheme.colorScheme.surfaceVariant,
                            content = palette.textSecondary,
                        )
                    }
                }
            }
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
                NetClashDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    NetClashDropdownMenuItem(
                        text = stringResource(R.string.profiles_action_update),
                        onClick = {
                            menuExpanded = false
                            onUpdate()
                        },
                        enabled = profile.imported && profile.type != Profile.Type.File,
                    )
                    NetClashDropdownMenuItem(
                        text = stringResource(R.string.profiles_action_edit),
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )
                    NetClashDropdownMenuItem(
                        text = stringResource(R.string.profiles_action_properties),
                        onClick = {
                            menuExpanded = false
                            onProperties()
                        },
                    )
                    NetClashDropdownMenuItem(
                        text = stringResource(R.string.profiles_action_delete),
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
        if (showDivider) {
            SettingDivider(
                startPadding = 64.dp,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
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
            ImportActionRow(
                iconRes = R.drawable.ic_link,
                label = stringResource(R.string.profiles_add_url),
                enabled = enabled,
                onClick = onAddUrl,
            )
            ImportActionRow(
                iconRes = R.drawable.ic_file,
                label = stringResource(R.string.profiles_add_file),
                enabled = enabled,
                onClick = onAddFile,
            )
        }
    }
}

@Composable
private fun ImportActionRow(
    iconRes: Int,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(
                horizontal = NetClashSpacing.rowHorizontal,
                vertical = NetClashSpacing.sm,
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
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = palette.accentStrong,
            )
        }
        Spacer(Modifier.width(NetClashSpacing.lg))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = palette.accentStrong,
            maxLines = 1,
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profiles_add)) },
        text = {
            Column {
                TextButton(onClick = onUrl, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.profiles_add_url))
                }
                TextButton(onClick = onFile, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.profiles_add_file))
                }
                TextButton(onClick = onMore, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.profiles_add_more))
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun UrlProfileDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, url: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    val defaultName = stringResource(R.string.profiles_new_default_name)
    val urlValid = url.isBlank() || isHttpUrl(url)
    val canConfirm = url.isNotBlank() && urlValid

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profiles_dialog_url_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(NetClashSpacing.md)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.profiles_field_url)) },
                    singleLine = true,
                    isError = !urlValid,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.profiles_field_name)) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.trim().ifBlank { defaultName }, url.trim()) },
                enabled = canConfirm,
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profiles_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(NetClashSpacing.md)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.profiles_field_name)) },
                    singleLine = true,
                    isError = !nameValid,
                )
                if (profile.type == Profile.Type.Url) {
                    OutlinedTextField(
                        value = source,
                        onValueChange = { source = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.profiles_field_url)) },
                        singleLine = true,
                        isError = !sourceValid,
                    )
                }
                OutlinedTextField(
                    value = intervalText,
                    onValueChange = { intervalText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.profiles_field_interval)) },
                    singleLine = true,
                    isError = !intervalValid,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        name.trim(),
                        source.trim(),
                        intervalValue ?: 0L,
                    )
                },
                enabled = canConfirm,
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun DeleteProfileDialog(
    profile: Profile,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profiles_delete_title)) },
        text = { Text(stringResource(R.string.profiles_delete_message, profile.name)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.profiles_action_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun BusyDialog(text: String) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                modifier = Modifier.padding(NetClashSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(NetClashSpacing.lg),
            ) {
                CircularProgressIndicator()
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

private fun isHttpUrl(value: String): Boolean {
    val trimmed = value.trim()
    return trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
}

private fun profileTypeLabelRes(type: Profile.Type): Int = when (type) {
    Profile.Type.Url -> R.string.profiles_type_url
    Profile.Type.File -> R.string.profiles_type_file
    Profile.Type.External -> R.string.profiles_type_external
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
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
