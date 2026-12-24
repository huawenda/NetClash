package com.github.kr328.clash.ui.logs

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.design.model.LogFile
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.NetClashTopBarAction
import com.github.kr328.clash.ui.components.NetClashConfirmDialog
import com.github.kr328.clash.ui.components.motion.NetClashContentSwap
import com.github.kr328.clash.ui.components.motion.NetClashFadeVisibility
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import com.github.kr328.clash.ui.theme.latencyNormalColor
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LogcatRoute(
    file: LogFile?,
    onBack: () -> Unit,
    onStopRecording: () -> Unit,
    onExport: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LogcatViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(file?.fileName) {
        if (file != null) {
            viewModel.openFile(file)
        } else {
            viewModel.startStreaming()
        }
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    LaunchedEffect(state.deleted) {
        if (state.deleted) onBack()
    }

    LogcatScreen(
        state = state,
        streaming = file == null,
        file = file,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onStopRecording = onStopRecording,
        onExport = { file?.let { onExport(it.fileName) } },
        onDelete = { file?.let(viewModel::deleteFile) },
        onCopyMessage = viewModel::copyMessage,
        modifier = modifier,
    )
}

@Composable
fun LogcatScreen(
    state: LogcatUiState,
    streaming: Boolean,
    file: LogFile?,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onStopRecording: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
    onCopyMessage: (LogMessage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    var followTail by remember(streaming) { mutableStateOf(true) }

    LaunchedEffect(streaming) {
        if (!streaming) return@LaunchedEffect
        var knownTotal = 0
        var lastAtTail = true
        snapshotFlow { listState.layoutInfo }.collect { info ->
            val total = info.totalItemsCount
            if (total == 0) return@collect
            if (total != knownTotal) {
                knownTotal = total
                return@collect
            }
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            val atTail = lastVisible >= total - 2
            if (atTail != lastAtTail) {
                lastAtTail = atTail
                followTail = atTail
            }
        }
    }

    LaunchedEffect(streaming, state.messages.size) {
        if (streaming && followTail && state.messages.isNotEmpty()) {
            listState.scrollToItem(state.messages.lastIndex)
        }
    }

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
                    title = stringResource(
                        if (streaming) {
                            R.string.logcat_title_streaming
                        } else {
                            R.string.logcat_title_file
                        },
                    ),
                    onBack = onBack,
                    actions = {
                        if (streaming) {
                            NetClashTopBarAction(
                                iconRes = R.drawable.ic_stop,
                                contentDescription = stringResource(R.string.logcat_action_stop),
                                onClick = onStopRecording,
                            )
                        } else if (file != null) {
                            NetClashTopBarAction(
                                iconRes = R.drawable.ic_delete,
                                contentDescription = stringResource(R.string.logcat_action_delete),
                                onClick = { showDeleteConfirm = true },
                                enabled = !state.loading,
                            )
                            NetClashTopBarAction(
                                iconRes = R.drawable.ic_export,
                                contentDescription = stringResource(R.string.logcat_action_export),
                                onClick = onExport,
                                enabled = !state.loading && !state.exporting,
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
                val contentKey = when {
                    state.loading -> 0
                    state.messages.isEmpty() -> 1
                    else -> 2
                }
                NetClashContentSwap(
                    targetState = contentKey,
                    modifier = Modifier.fillMaxSize(),
                    enterMillis = 160,
                    exitMillis = 140,
                    label = "logcatContentState",
                ) { key ->
                    when (key) {
                        0 -> LogcatLoadingState()

                        1 -> EmptyLogcatState(
                            modifier = Modifier.padding(top = inner.calculateTopPadding()),
                        )

                        else -> LazyColumn(
                            state = listState,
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
                                items = state.messages,
                                key = { it.id },
                            ) { entry ->
                                LogMessageCard(
                                    message = entry.message,
                                    onCopy = { onCopyMessage(entry.message) },
                                )
                            }
                        }
                    }
                }
            }
        }

        NetClashFadeVisibility(
            visible = state.exporting,
            modifier = Modifier.fillMaxSize(),
            label = "logcatExportOverlay",
        ) {
            ExportProgressOverlay(progress = state.exportProgress)
        }
    }

    if (showDeleteConfirm && file != null) {
        NetClashConfirmDialog(
            title = stringResource(R.string.logcat_delete_confirm_title),
            onDismissRequest = { showDeleteConfirm = false },
            message = stringResource(
                R.string.logcat_delete_confirm_message,
                file.fileName,
            ),
            confirmText = stringResource(R.string.logcat_action_delete),
            destructive = true,
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LogMessageCard(
    message: LogMessage,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val levelColor = when (message.level) {
        LogMessage.Level.Debug -> palette.textSecondary
        LogMessage.Level.Info -> palette.accentText
        LogMessage.Level.Warning -> latencyNormalColor()
        LogMessage.Level.Error -> palette.error
        LogMessage.Level.Silent, LogMessage.Level.Unknown -> palette.textSecondary
    }
    val copyLabel = stringResource(R.string.logcat_copy_action)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(NetClashShapeTokens.card)
            .background(palette.surfaceCard)
            .combinedClickable(
                onClick = {},
                onLongClickLabel = copyLabel,
                onLongClick = onCopy,
            )
            .padding(
                horizontal = NetClashSpacing.rowHorizontal,
                vertical = NetClashSpacing.md,
            ),
        verticalArrangement = Arrangement.spacedBy(NetClashSpacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message.level.name.uppercase(Locale.ROOT),
                style = MaterialTheme.typography.labelSmall,
                color = levelColor,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = timeFormat.format(message.time),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
        }
        Text(
            text = message.message,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
            ),
            color = palette.textPrimary,
        )
    }
}

@Composable
private fun LogcatLoadingState(
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            color = palette.accent,
            strokeWidth = 2.dp,
        )
        Spacer(Modifier.height(NetClashSpacing.md))
        Text(
            text = stringResource(R.string.logcat_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
        )
    }
}

@Composable
private fun EmptyLogcatState(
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
            text = stringResource(R.string.logcat_empty),
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(NetClashSpacing.xs))
        Text(
            text = stringResource(R.string.logcat_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ExportProgressOverlay(
    progress: Float?,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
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
                Text(
                    text = stringResource(R.string.logcat_exporting),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                )
                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .width(180.dp)
                            .clip(NetClashShapeTokens.pill),
                        color = palette.accent,
                        trackColor = palette.divider,
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .width(180.dp)
                            .clip(NetClashShapeTokens.pill),
                        color = palette.accent,
                        trackColor = palette.divider,
                    )
                }
            }
        }
    }
}
