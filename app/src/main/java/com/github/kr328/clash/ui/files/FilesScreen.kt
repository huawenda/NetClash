package com.github.kr328.clash.ui.files

import android.content.Intent
import android.provider.DocumentsContract
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import com.github.kr328.clash.ui.components.NetClashSnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.common.constants.Authorities
import com.github.kr328.clash.common.util.grantPermissions
import com.github.kr328.clash.design.model.File
import com.github.kr328.clash.design.util.elapsedIntervalString
import com.github.kr328.clash.design.util.toBytesString
import com.github.kr328.clash.ui.components.NetClashDropdownMenu
import com.github.kr328.clash.ui.components.NetClashDropdownMenuItem
import com.github.kr328.clash.ui.components.NetClashConfirmDialog
import com.github.kr328.clash.ui.components.NetClashFormDialog
import com.github.kr328.clash.ui.components.NetClashTextField
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.NetClashTopBarAction
import com.github.kr328.clash.ui.components.motion.NetClashContentSwap
import com.github.kr328.clash.ui.components.motion.NetClashFadeVisibility
import com.github.kr328.clash.ui.components.motion.netClashAnimateItem
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import java.util.UUID

private sealed interface ImportRequest {
    data class Replace(val file: File) : ImportRequest
    data object New : ImportRequest
}

@Composable
fun FilesRoute(
    uuid: UUID,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FilesViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var pendingImport by remember { mutableStateOf<ImportRequest?>(null) }
    var pendingExport by remember { mutableStateOf<File?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        val request = pendingImport
        pendingImport = null
        if (uri == null || request == null) return@rememberLauncherForActivityResult

        when (request) {
            is ImportRequest.Replace -> viewModel.importInto(request.file, uri)
            ImportRequest.New -> viewModel.requestNewImport(uri)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        val target = pendingExport
        pendingExport = null
        if (uri != null && target != null) {
            viewModel.export(target, uri)
        }
    }

    LaunchedEffect(uuid) {
        viewModel.initialize(uuid)
    }

    LaunchedEffect(state.finished) {
        if (state.finished) onExit()
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val handleBack: () -> Unit = {
        if (!viewModel.popDirectory()) onExit()
    }

    BackHandler(onBack = handleBack)

    FilesScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = handleBack,
        onOpen = { file ->
            if (file.isDirectory) {
                viewModel.openDirectory(file)
            } else {
                val uri = DocumentsContract.buildDocumentUri(
                    Authorities.FILES_PROVIDER,
                    file.id,
                )
                val intent = Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, "text/plain")
                    .grantPermissions()
                runCatching { context.startActivity(intent) }.onFailure {
                    viewModel.reportOperationFailed()
                }
            }
        },
        onNewImport = {
            pendingImport = ImportRequest.New
            importLauncher.launch("*/*")
        },
        onImportInto = { file ->
            pendingImport = ImportRequest.Replace(file)
            importLauncher.launch("*/*")
        },
        onExport = { file ->
            pendingExport = file
            exportLauncher.launch(file.name)
        },
        onRename = viewModel::requestRename,
        onDelete = viewModel::delete,
        onConfirmName = viewModel::confirmName,
        onDismissNameDialog = viewModel::dismissNameDialog,
        modifier = modifier,
    )
}

private data class FileDirKey(
    val depth: Int,
    val path: String,
)

@Composable
fun FilesScreen(
    state: FilesUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpen: (File) -> Unit,
    onNewImport: () -> Unit,
    onImportInto: (File) -> Unit,
    onExport: (File) -> Unit,
    onRename: (File) -> Unit,
    onDelete: (File) -> Unit,
    onConfirmName: (String) -> Unit,
    onDismissNameDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    var deleteTarget by remember { mutableStateOf<File?>(null) }
    val atBaseDir = state.stack.isEmpty()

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
                title = state.stack.lastOrNull()?.name
                    ?: stringResource(R.string.files_title),
                onBack = onBack,
                actions = if (atBaseDir) {
                    null
                } else {
                    {
                        NetClashTopBarAction(
                            iconRes = R.drawable.ic_add,
                            contentDescription = stringResource(R.string.files_action_new),
                            onClick = onNewImport,
                            modifier = Modifier.width(NetClashSpacing.topBarActionPillHeight),
                            enabled = !state.busy,
                        )
                    }
                },
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val dirKey = FileDirKey(
                depth = state.stack.size,
                path = state.stack.lastOrNull()?.id ?: "root",
            )
            NetClashContentSwap(
                targetState = dirKey,
                modifier = Modifier.fillMaxSize(),
                enterMillis = 200,
                exitMillis = 140,
                label = "fileDirSwap",
                directionProvider = { initial, target ->
                    target.depth.compareTo(initial.depth)
                },
            ) { key ->
                when {
                    state.loading && state.files.isEmpty() -> FilesLoadingState()

                    state.files.isEmpty() -> EmptyFilesState(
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
                            items = state.files,
                            key = { it.id },
                        ) { file ->
                            FileRowCard(
                                file = file,
                                now = state.now,
                                atBaseDir = atBaseDir,
                                configurationEditable = state.configurationEditable,
                                enabled = !state.busy,
                                onOpen = { onOpen(file) },
                                onImport = { onImportInto(file) },
                                onExport = { onExport(file) },
                                onRename = { onRename(file) },
                                onDelete = { deleteTarget = file },
                                modifier = netClashAnimateItem(),
                            )
                        }
                    }
                }
            }

            NetClashFadeVisibility(
                visible = state.busy && !state.loading,
                modifier = Modifier.align(Alignment.TopCenter),
                label = "filesBusyBar",
            ) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .padding(top = inner.calculateTopPadding())
                        .fillMaxWidth(),
                    color = palette.accent,
                    trackColor = Color.Transparent,
                )
            }
        }
    }

    state.nameDialog?.let { dialog ->
        var name by remember(dialog) { mutableStateOf(dialog.initialName) }
        val trimmed = name.trim()
        val valid = isValidFileName(trimmed)

        NetClashFormDialog(
            title = stringResource(R.string.files_name_dialog_title),
            onDismissRequest = onDismissNameDialog,
            content = {
                NetClashTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    isError = name.isNotEmpty() && !valid,
                    supportingText = if (name.isNotEmpty() && !valid) {
                        stringResource(R.string.files_name_invalid)
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmText = stringResource(R.string.action_confirm),
            onConfirm = { onConfirmName(trimmed) },
            confirmEnabled = valid,
            onDismiss = onDismissNameDialog,
        )
    }

    deleteTarget?.let { target ->
        NetClashConfirmDialog(
            title = stringResource(R.string.files_delete_title),
            onDismissRequest = { deleteTarget = null },
            message = stringResource(R.string.files_delete_message, target.name),
            confirmText = stringResource(R.string.files_action_delete),
            destructive = true,
            onConfirm = {
                deleteTarget = null
                onDelete(target)
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun FileRowCard(
    file: File,
    now: Long,
    atBaseDir: Boolean,
    configurationEditable: Boolean,
    enabled: Boolean,
    onOpen: () -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }

    val canImport = !file.isDirectory && (!atBaseDir || configurationEditable)
    val canExport = !file.isDirectory && file.size > 0
    val canRename = !atBaseDir
    val canDelete = !atBaseDir
    val hasMenu = canImport || canExport || canRename || canDelete
    val subtitle = if (file.isDirectory) {
        stringResource(R.string.files_folder)
    } else {
        val size = file.size.toBytesString()
        val elapsed = (now - file.lastModified)
            .coerceAtLeast(0L)
            .elapsedIntervalString(context)
        stringResource(R.string.files_subtitle_format, size, elapsed)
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
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onOpen,
                )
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
                    painter = painterResource(
                        if (file.isDirectory) R.drawable.ic_folder else R.drawable.ic_file,
                    ),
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
                    text = file.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (hasMenu) {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        enabled = enabled,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_more_vert),
                            contentDescription = stringResource(R.string.files_more_actions),
                            modifier = Modifier.size(20.dp),
                            tint = palette.textSecondary,
                        )
                    }
                    NetClashDropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        if (canImport) {
                            NetClashDropdownMenuItem(
                                text = stringResource(R.string.files_action_import),
                                leadingIcon = {
                                    DropdownMenuIcon(R.drawable.ic_import)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onImport()
                                },
                            )
                        }
                        if (canExport) {
                            NetClashDropdownMenuItem(
                                text = stringResource(R.string.files_action_export),
                                leadingIcon = {
                                    DropdownMenuIcon(R.drawable.ic_upload)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onExport()
                                },
                            )
                        }
                        if (canRename) {
                            NetClashDropdownMenuItem(
                                text = stringResource(R.string.files_action_rename),
                                leadingIcon = {
                                    DropdownMenuIcon(R.drawable.ic_edit)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onRename()
                                },
                            )
                        }
                        if (canDelete) {
                            NetClashDropdownMenuItem(
                                text = stringResource(R.string.files_action_delete),
                                leadingIcon = {
                                    DropdownMenuIcon(R.drawable.ic_delete)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                },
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
private fun DropdownMenuIcon(
    resId: Int,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Icon(
        painter = painterResource(resId),
        contentDescription = null,
        modifier = modifier.size(20.dp),
        tint = palette.textSecondary,
    )
}

@Composable
private fun FilesLoadingState(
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
private fun EmptyFilesState(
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
            text = stringResource(R.string.files_empty),
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(NetClashSpacing.xs))
        Text(
            text = stringResource(R.string.files_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}
