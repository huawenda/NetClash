package com.github.kr328.clash.ui.logs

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.design.model.LogFile
import com.github.kr328.clash.ui.components.HubRow
import com.github.kr328.clash.ui.components.NetClashConfirmDialog
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SectionHeader
import com.github.kr328.clash.ui.components.SettingDivider
import com.github.kr328.clash.ui.components.motion.NetClashContentSwap
import com.github.kr328.clash.ui.icons.AutoMirroredIcon
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogsRoute(
    onBack: () -> Unit,
    onOpenFile: (LogFile) -> Unit,
    onStartLogcat: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LogsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDeleteAll by remember { mutableStateOf(false) }
    val palette = NetClashPalette.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.reload()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LogsScreen(
        state = state,
        onBack = onBack,
        onOpenFile = onOpenFile,
        onStartLogcat = onStartLogcat,
        onDeleteAll = { showDeleteAll = true },
        modifier = modifier,
    )

    if (showDeleteAll) {
        NetClashConfirmDialog(
            title = stringResource(R.string.logs_delete_confirm_title),
            onDismissRequest = { showDeleteAll = false },
            message = stringResource(R.string.logs_delete_confirm_message),
            confirmText = stringResource(R.string.logs_action_delete),
            destructive = true,
            onConfirm = {
                showDeleteAll = false
                viewModel.deleteAll()
            },
            onDismiss = { showDeleteAll = false },
        )
    }
}

@Composable
fun LogsScreen(
    state: LogsUiState,
    onBack: () -> Unit,
    onOpenFile: (LogFile) -> Unit,
    onStartLogcat: () -> Unit,
    onDeleteAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Scaffold(
        modifier = modifier,
        containerColor = palette.surfaceCanvas,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.settings_logs),
                onBack = onBack,
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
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
                    LogActionsCard(
                        hasFiles = state.files.isNotEmpty(),
                        onStartLogcat = onStartLogcat,
                        onDeleteAll = onDeleteAll,
                    )
                }
                item {
                    LogHistoryCard(
                        state = state,
                        onOpenFile = onOpenFile,
                    )
                }
            }
        }
    }
}

@Composable
private fun LogActionsCard(
    hasFiles: Boolean,
    onStartLogcat: () -> Unit,
    onDeleteAll: () -> Unit,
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
            SectionHeader(title = stringResource(R.string.logs_section_actions))
            HubRow(
                title = stringResource(R.string.logs_start_realtime),
                subtitle = stringResource(R.string.logs_start_realtime_subtitle),
                iconRes = R.drawable.ic_list_outlined,
                iconColor = Color(0xFF229AF0),
                onClick = onStartLogcat,
            )
            HubRow(
                title = stringResource(R.string.logs_delete_all),
                subtitle = stringResource(R.string.logs_delete_all_subtitle),
                iconRes = R.drawable.ic_delete,
                iconColor = palette.error,
                titleColor = if (hasFiles) palette.error else null,
                enabled = hasFiles,
                onClick = onDeleteAll,
            )
        }
    }
}

@Composable
private fun LogHistoryCard(
    state: LogsUiState,
    onOpenFile: (LogFile) -> Unit,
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
                title = stringResource(R.string.logs_section_history),
                trailing = {
                    if (state.files.isNotEmpty()) {
                        Text(
                            text = state.files.size.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                    }
                },
            )
            val historyKey = when {
                state.loading -> 0
                state.files.isEmpty() -> 1
                else -> 2
            }
            NetClashContentSwap(
                targetState = historyKey,
                modifier = Modifier.fillMaxWidth(),
                enterMillis = 160,
                exitMillis = 140,
                label = "logsHistoryState",
            ) { key ->
                when (key) {
                    0 -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 96.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = palette.accent,
                                strokeWidth = 2.dp,
                            )
                        }
                    }

                    1 -> EmptyLogsState()

                    else -> {
                        Column {
                            state.files.forEachIndexed { index, file ->
                                LogFileRow(
                                    file = file,
                                    onClick = { onOpenFile(file) },
                                )
                                if (index < state.files.lastIndex) {
                                    SettingDivider(startPadding = 64.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogFileRow(
    file: LogFile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val dateFormat = remember {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(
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
                painter = painterResource(R.drawable.ic_file),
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
                text = file.fileName,
                style = MaterialTheme.typography.titleSmall,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = dateFormat.format(file.date),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
            )
        }
        Spacer(Modifier.width(NetClashSpacing.sm))
        AutoMirroredIcon(
            resId = R.drawable.ic_chevron_right,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = palette.textSecondary,
        )
    }
}

@Composable
private fun EmptyLogsState(
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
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
                text = stringResource(R.string.logs_empty),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
            )
            Text(
                text = stringResource(R.string.logs_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )
        }
    }
}
