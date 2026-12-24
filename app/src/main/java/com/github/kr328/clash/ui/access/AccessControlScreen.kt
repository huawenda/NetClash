package com.github.kr328.clash.ui.access

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import com.github.kr328.clash.ui.components.NetClashSnackbarHost
import com.github.kr328.clash.ui.components.motion.NetClashExpandVisibility
import com.github.kr328.clash.ui.components.motion.netClashAnimateItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.common.compat.foreground
import com.github.kr328.clash.design.model.AppInfo
import com.github.kr328.clash.design.model.AppInfoSort
import com.github.kr328.clash.ui.components.NetClashDropdownMenu
import com.github.kr328.clash.ui.components.NetClashDropdownMenuItem
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.NetClashTopBarAction
import com.github.kr328.clash.ui.components.SectionHeader
import com.github.kr328.clash.ui.components.SettingDivider
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

@Composable
fun AccessControlRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccessControlViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    AccessControlScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onToggleSearch = viewModel::toggleSearch,
        onQueryChange = viewModel::setQuery,
        onToggleApp = viewModel::toggleApp,
        onSelectAll = viewModel::selectAll,
        onSelectNone = viewModel::selectNone,
        onSelectInvert = viewModel::selectInvert,
        onSetIncludeSystemApps = viewModel::setIncludeSystemApps,
        onSetSort = viewModel::setSort,
        onSetReverse = viewModel::setReverse,
        onImportClipboard = viewModel::importFromClipboard,
        onExportClipboard = viewModel::exportToClipboard,
        modifier = modifier,
    )
}

@Composable
fun AccessControlScreen(
    state: AccessControlUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onToggleSearch: () -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleApp: (String) -> Unit,
    onSelectAll: () -> Unit,
    onSelectNone: () -> Unit,
    onSelectInvert: () -> Unit,
    onSetIncludeSystemApps: (Boolean) -> Unit,
    onSetSort: (AppInfoSort) -> Unit,
    onSetReverse: (Boolean) -> Unit,
    onImportClipboard: () -> Unit,
    onExportClipboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    var menuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = palette.surfaceCanvas,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.settings_access_control),
                onBack = onBack,
                actions = {
                    NetClashTopBarAction(
                        iconRes = if (state.searchActive) {
                            R.drawable.ic_close
                        } else {
                            R.drawable.ic_search
                        },
                        contentDescription = stringResource(R.string.access_search_action),
                        onClick = onToggleSearch,
                    )
                    Box {
                        NetClashTopBarAction(
                            iconRes = R.drawable.ic_more_vert,
                            contentDescription = stringResource(R.string.access_more_action),
                            onClick = { menuExpanded = true },
                        )
                        AccessControlMenu(
                            expanded = menuExpanded,
                            state = state,
                            onDismiss = { menuExpanded = false },
                            onSelectAll = onSelectAll,
                            onSelectNone = onSelectNone,
                            onSelectInvert = onSelectInvert,
                            onSetIncludeSystemApps = onSetIncludeSystemApps,
                            onSetSort = onSetSort,
                            onSetReverse = onSetReverse,
                            onImportClipboard = onImportClipboard,
                            onExportClipboard = onExportClipboard,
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
            Column(
                modifier = Modifier
                    .widthIn(max = NetClashSpacing.contentMaxWidth)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(
                        start = NetClashSpacing.pageHorizontal,
                        end = NetClashSpacing.pageHorizontal,
                        top = inner.calculateTopPadding() + NetClashSpacing.pageTop,
                        bottom = NetClashSpacing.pageBottom,
                    ),
                verticalArrangement = Arrangement.spacedBy(NetClashSpacing.sectionGap),
            ) {
                NetClashExpandVisibility(
                    visible = state.searchActive,
                    label = "accessSearchBar",
                ) {
                    AccessSearchField(
                        query = state.query,
                        onQueryChange = onQueryChange,
                    )
                }
                SelectionSummaryCard(selectedCount = state.selected.size)
                AppsCard(
                    state = state,
                    onToggleApp = onToggleApp,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }

            NetClashSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = NetClashSpacing.pageHorizontal,
                        end = NetClashSpacing.pageHorizontal,
                        bottom = NetClashSpacing.pageBottom,
                    ),
            )
        }
    }
}

@Composable
private fun AccessSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .background(palette.surfaceCanvas)
            .padding(horizontal = NetClashSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_search),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = palette.textSecondary,
        )
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(
                color = palette.textPrimary,
            ),
            cursorBrush = SolidColor(palette.accent),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.access_search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

@Composable
private fun SelectionSummaryCard(
    selectedCount: Int,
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
            SectionHeader(title = stringResource(R.string.access_section_summary))
            Column(
                modifier = Modifier.padding(
                    start = NetClashSpacing.cardPadding,
                    end = NetClashSpacing.cardPadding,
                    top = NetClashSpacing.sm,
                    bottom = NetClashSpacing.lg,
                ),
            ) {
                Text(
                    text = stringResource(R.string.access_selected_count, selectedCount),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(NetClashSpacing.xs))
                Text(
                    text = stringResource(R.string.access_apply_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun AppsCard(
    state: AccessControlUiState,
    onToggleApp: (String) -> Unit,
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
                title = stringResource(R.string.access_section_apps),
                trailing = {
                    if (state.apps.isNotEmpty()) {
                        Text(
                            text = state.apps.size.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                    }
                },
            )
            when {
                state.loading -> {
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

                state.apps.isEmpty() -> {
                    EmptyAppsState()
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(
                            top = NetClashSpacing.sm,
                            bottom = NetClashSpacing.sm,
                        ),
                    ) {
                        itemsIndexed(
                            items = state.apps,
                            key = { _, app -> app.packageName },
                        ) { index, app ->
                            AppRow(
                                app = app,
                                selected = app.packageName in state.selected,
                                showDivider = index > 0,
                                onClick = { onToggleApp(app.packageName) },
                                modifier = netClashAnimateItem(
                                    placementOnly = true,
                                    enabled = state.query.isBlank(),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

private object AppIconCache {
    private val icons = ConcurrentHashMap<String, ImageBitmap>()

    fun get(key: String): ImageBitmap? = icons[key]

    suspend fun load(
        context: android.content.Context,
        packageName: String,
        key: String,
    ): ImageBitmap? {
        return withContext(Dispatchers.IO) {
            runCatching {
                context.packageManager
                    .getApplicationIcon(packageName)
                    .foreground()
                    .toBitmap(128, 128)
                    .asImageBitmap()
            }.getOrNull()?.also { icons[key] = it }
        }
    }
}

@Composable
private fun AppRow(
    app: AppInfo,
    selected: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val context = LocalContext.current
    val iconKey = "${app.packageName}:${app.updateDate}"
    val icon by produceState<ImageBitmap?>(
        initialValue = AppIconCache.get(iconKey),
        key1 = iconKey,
    ) {
        if (value == null) {
            value = AppIconCache.load(context, app.packageName, iconKey)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.Checkbox,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(
                    horizontal = NetClashSpacing.rowHorizontal,
                    vertical = NetClashSpacing.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(NetClashShapeTokens.themePreview)
                    .background(palette.surfaceCanvas),
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(
                    targetState = icon,
                    animationSpec = tween(140, easing = NetClashEasing.Standard),
                    label = "accessAppIcon",
                ) { bitmap ->
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(NetClashSpacing.md))
            SelectionIndicator(selected = selected)
        }
        if (showDivider) {
            SettingDivider(
                startPadding = 74.dp,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun SelectionIndicator(
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val shape = CircleShape

    Box(
        modifier = modifier
            .size(24.dp)
            .clip(shape)
            .background(if (selected) palette.accent else Color.Transparent)
            .border(
                width = 2.dp,
                color = if (selected) palette.accent else palette.controlOff,
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun EmptyAppsState(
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
                text = stringResource(R.string.access_empty_apps),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
            )
            Text(
                text = stringResource(R.string.access_empty_apps_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )
        }
    }
}

@Composable
private fun AccessControlMenu(
    expanded: Boolean,
    state: AccessControlUiState,
    onDismiss: () -> Unit,
    onSelectAll: () -> Unit,
    onSelectNone: () -> Unit,
    onSelectInvert: () -> Unit,
    onSetIncludeSystemApps: (Boolean) -> Unit,
    onSetSort: (AppInfoSort) -> Unit,
    onSetReverse: (Boolean) -> Unit,
    onImportClipboard: () -> Unit,
    onExportClipboard: () -> Unit,
) {
    val palette = NetClashPalette.current

    fun invoke(action: () -> Unit) {
        onDismiss()
        action()
    }

    NetClashDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        AccessMenuItem(
            text = stringResource(R.string.access_select_all),
            onClick = { invoke(onSelectAll) },
        )
        AccessMenuItem(
            text = stringResource(R.string.access_select_none),
            onClick = { invoke(onSelectNone) },
        )
        AccessMenuItem(
            text = stringResource(R.string.access_select_invert),
            onClick = { invoke(onSelectInvert) },
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = NetClashSpacing.xs),
            color = palette.divider,
        )
        AccessMenuItem(
            text = stringResource(R.string.access_system_apps),
            checked = state.includeSystemApps,
            onClick = {
                invoke {
                    onSetIncludeSystemApps(!state.includeSystemApps)
                }
            },
        )
        AccessMenuItem(
            text = stringResource(R.string.access_reverse),
            checked = state.reverse,
            onClick = { invoke { onSetReverse(!state.reverse) } },
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = NetClashSpacing.xs),
            color = palette.divider,
        )
        AccessMenuItem(
            text = stringResource(R.string.access_sort_label),
            checked = state.sort == AppInfoSort.Label,
            onClick = { invoke { onSetSort(AppInfoSort.Label) } },
        )
        AccessMenuItem(
            text = stringResource(R.string.access_sort_package),
            checked = state.sort == AppInfoSort.PackageName,
            onClick = { invoke { onSetSort(AppInfoSort.PackageName) } },
        )
        AccessMenuItem(
            text = stringResource(R.string.access_sort_install),
            checked = state.sort == AppInfoSort.InstallTime,
            onClick = { invoke { onSetSort(AppInfoSort.InstallTime) } },
        )
        AccessMenuItem(
            text = stringResource(R.string.access_sort_update),
            checked = state.sort == AppInfoSort.UpdateTime,
            onClick = { invoke { onSetSort(AppInfoSort.UpdateTime) } },
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = NetClashSpacing.xs),
            color = palette.divider,
        )
        AccessMenuItem(
            text = stringResource(R.string.access_import_clipboard),
            onClick = { invoke(onImportClipboard) },
        )
        AccessMenuItem(
            text = stringResource(R.string.access_export_clipboard),
            onClick = { invoke(onExportClipboard) },
        )
    }
}

@Composable
private fun AccessMenuItem(
    text: String,
    onClick: () -> Unit,
    checked: Boolean? = null,
) {
    NetClashDropdownMenuItem(
        text = text,
        onClick = onClick,
        selected = checked == true,
    )
}
