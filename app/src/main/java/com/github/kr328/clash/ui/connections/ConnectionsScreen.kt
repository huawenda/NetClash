package com.github.kr328.clash.ui.connections

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.github.kr328.clash.R
import com.github.kr328.clash.common.compat.foreground
import com.github.kr328.clash.core.model.ConnectionInfo
import com.github.kr328.clash.remote.Remote
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.splitLeadingEmoji
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingDivider
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.components.motion.NetClashSegmentedSelector
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import com.github.kr328.clash.util.withClash
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private const val CONNECTIONS_REFRESH_INTERVAL_MS = 1000L
private const val GROUP_KEY_DIRECT = "DIRECT"
private const val GROUP_KEY_REJECT = "REJECT"

private data class ConnectionsLiveState(
    val running: Boolean = false,
    val connections: List<ConnectionInfo> = emptyList(),
    val loaded: Boolean = false,
)

private data class ConnectionGroup(
    val key: String,
    val connections: List<ConnectionInfo>,
    val upload: Long,
    val download: Long,
)

private data class AppDisplayInfo(
    val label: String,
    val icon: androidx.compose.ui.graphics.ImageBitmap?,
)

private object ConnectionAppInfoCache {
    private val cache = ConcurrentHashMap<String, AppDisplayInfo>()

    private fun key(uid: Int, packageName: String): String = "$packageName#$uid"

    fun peek(uid: Int, packageName: String): AppDisplayInfo? = cache[key(uid, packageName)]

    fun resolve(context: Context, uid: Int, packageName: String): AppDisplayInfo {
        val key = key(uid, packageName)
        cache[key]?.let { return it }
        val info = load(context.applicationContext, uid, packageName)
        cache[key] = info
        return info
    }

    fun label(context: Context, uid: Int, packageName: String): String =
        resolve(context, uid, packageName).label

    private fun load(context: Context, uid: Int, packageName: String): AppDisplayInfo {
        val pm = context.packageManager
        val resolvedPackage = packageName.takeIf { it.isNotBlank() }
            ?: uid.takeIf { it >= 0 }?.let { id ->
                runCatching { pm.getPackagesForUid(id)?.firstOrNull() }.getOrNull()
            }
        if (resolvedPackage != null) {
            val resolved = runCatching {
                val appInfo = pm.getApplicationInfo(resolvedPackage, 0)
                val label = pm.getApplicationLabel(appInfo).toString().trim()
                    .takeIf { it.isNotEmpty() } ?: resolvedPackage
                val icon = runCatching {
                    pm.getApplicationIcon(appInfo).foreground()
                        .toBitmap(128, 128)
                        .asImageBitmap()
                }.getOrNull()
                AppDisplayInfo(label = label, icon = icon)
            }.getOrNull()
            if (resolved != null) return resolved
        }
        val fallback = when {
            packageName.isNotBlank() -> packageName
            uid == 0 -> context.getString(R.string.connections_system_app)
            uid > 0 -> "UID $uid"
            else -> context.getString(R.string.connections_unknown_app)
        }
        return AppDisplayInfo(label = fallback, icon = null)
    }
}

@Composable
fun ConnectionsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberConnectionsLiveState()
    var query by rememberSaveable { mutableStateOf("") }
    var categoryFilter by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(onBack = onBack)

    ConnectionsScreen(
        state = state,
        query = query,
        onQueryChange = { query = it },
        categoryFilter = categoryFilter,
        onCategoryFilterChange = { categoryFilter = it },
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
private fun rememberConnectionsLiveState(): ConnectionsLiveState {
    var state by remember { mutableStateOf(ConnectionsLiveState()) }

    LaunchedEffect(Unit) {
        while (isActive) {
            val running = Remote.broadcasts.clashRunning
            if (running) {
                val list = runCatching { withClash { queryConnections() } }.getOrNull()
                state = state.copy(
                    running = true,
                    connections = list ?: state.connections,
                    loaded = true,
                )
            } else {
                state = ConnectionsLiveState(running = false, loaded = true)
            }
            delay(CONNECTIONS_REFRESH_INTERVAL_MS)
        }
    }

    return state
}

@Composable
private fun ConnectionsScreen(
    state: ConnectionsLiveState,
    query: String,
    onQueryChange: (String) -> Unit,
    categoryFilter: Int,
    onCategoryFilterChange: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val context = LocalContext.current

    val now = System.currentTimeMillis()
    val normalizedQuery = query.trim().lowercase(Locale.ROOT)
    val filtered = state.connections.filter { connection ->
        val groupKey = connection.chains.lastOrNull()?.takeIf { it.isNotBlank() } ?: GROUP_KEY_DIRECT
        val categoryMatches = when (categoryFilter) {
            1 -> isDirectGroupKey(groupKey)
            2 -> !isDirectGroupKey(groupKey)
            else -> true
        }
        if (!categoryMatches) return@filter false
        if (normalizedQuery.isEmpty()) return@filter true
        val appLabel = ConnectionAppInfoCache.label(context, connection.uid, connection.packageName)
        val haystacks = listOf(
            connection.host,
            connection.destination,
            connection.port.toString(),
            connection.packageName,
            appLabel,
            connection.network,
            connection.rule,
            connection.rulePayload,
            connection.chains.joinToString(" "),
        )
        haystacks.any { it.contains(normalizedQuery, ignoreCase = true) }
    }
    val groups = filtered
        .groupBy { connection ->
            connection.chains.lastOrNull()?.takeIf { it.isNotBlank() } ?: GROUP_KEY_DIRECT
        }
        .map { (key, items) ->
            // 按开始时间排序而非流量：流量每秒变化会让分组/行不断跳动，影响点击折叠
            val ordered = items.sortedWith(
                compareByDescending<ConnectionInfo> { it.start }
                    .thenBy { it.id },
            )
            ConnectionGroup(
                key = key,
                connections = ordered,
                upload = items.sumOf { it.upload },
                download = items.sumOf { it.download },
            )
        }
        // 组间按组名升序：分组顺序保持稳定，新连接不断产生时卡片不跳动，便于点击折叠
        .sortedBy { it.key.lowercase(Locale.ROOT) }
    val totalUpload = filtered.sumOf { it.upload }
    val totalDownload = filtered.sumOf { it.download }

    Scaffold(
        modifier = modifier,
        containerColor = palette.surfaceCanvas,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.connections_title),
                onBack = onBack,
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = NetClashSpacing.contentMaxWidth)
                    .fillMaxSize()
                    .padding(
                        start = LocalPageHorizontalMargin.current,
                        end = LocalPageHorizontalMargin.current,
                        top = inner.calculateTopPadding(),
                    ),
            ) {
                if (!state.running) {
                    ConnectionsEmptyState(
                        iconRes = R.drawable.ic_vpn_lock,
                        title = stringResource(R.string.connections_empty_disconnected),
                        hint = stringResource(R.string.connections_empty_disconnected_hint),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = NetClashSpacing.emptyStateTop),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = NetClashSpacing.sm),
                    ) {
                        ConnectionsSearchField(
                            query = query,
                            onQueryChange = onQueryChange,
                        )
                        Spacer(Modifier.height(NetClashSpacing.md))
                        CategoryFilterSelector(
                            selectedIndex = categoryFilter,
                            onSelect = onCategoryFilterChange,
                        )
                        Spacer(Modifier.height(NetClashSpacing.sm))
                        Text(
                            text = stringResource(
                                R.string.connections_summary,
                                filtered.size,
                                formatTraffic(totalUpload),
                                formatTraffic(totalDownload),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(horizontal = NetClashSpacing.sm),
                        )
                    }
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clipToBounds(),
                        contentPadding = PaddingValues(
                            top = NetClashSpacing.sm,
                            bottom = NetClashSpacing.pageBottom,
                        ),
                        verticalArrangement = Arrangement.spacedBy(NetClashSpacing.sectionGap),
                    ) {
                        if (groups.isEmpty()) {
                            item(key = "empty") {
                                val hasAnyConnection = state.connections.isNotEmpty()
                                ConnectionsEmptyState(
                                    iconRes = R.drawable.ic_route_outlined,
                                    title = stringResource(
                                        if (hasAnyConnection) {
                                            R.string.connections_empty_filtered
                                        } else {
                                            R.string.connections_empty_none
                                        },
                                    ),
                                    hint = stringResource(
                                        if (hasAnyConnection) {
                                            R.string.connections_empty_filtered_hint
                                        } else {
                                            R.string.connections_empty_none_hint
                                        },
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = NetClashSpacing.xxl * 2),
                                )
                            }
                        } else {
                            // 不使用 key：连接列表每秒变化，key 锚定会导致新分组插到顶部时列表跳动
                            items(groups) { group ->
                                ConnectionGroupSection(
                                    group = group,
                                    nowMillis = now,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionGroupSection(
    group: ConnectionGroup,
    nowMillis: Long,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val normalizedKey = group.key.trim().uppercase(Locale.ROOT)
    val title = when (normalizedKey) {
        GROUP_KEY_DIRECT -> stringResource(R.string.connections_group_direct)
        GROUP_KEY_REJECT, "REJECT-DROP" -> stringResource(R.string.connections_group_reject)
        else -> group.key
    }

    SettingsSection(
        title = title,
        dividers = false,
        modifier = modifier,
        trailing = {
            Text(
                text = stringResource(R.string.connections_group_count, group.connections.size),
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
            )
        },
    ) {
        group.connections.forEachIndexed { index, connection ->
            if (index > 0) {
                SettingDivider(startPadding = CONNECTION_DIVIDER_INSET)
            }
            ConnectionRow(
                connection = connection,
                nowMillis = nowMillis,
            )
        }
    }
}

/** 直连类分组：DIRECT 以及名字为 Direct 的策略组（含 emoji 前缀，如「🎯 Direct」）。 */
private fun isDirectGroupKey(key: String): Boolean {
    val name = splitLeadingEmoji(key.trim()).second.trim()
    return name.equals("direct", ignoreCase = true)
}

@Composable
private fun ConnectionRow(
    connection: ConnectionInfo,
    nowMillis: Long,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val appInfo = rememberAppDisplayInfo(connection.uid, connection.packageName)
    val host = connection.host.trim().takeIf { it.isNotEmpty() }
        ?: connection.destination.takeIf { it.isNotEmpty() }
        ?: stringResource(R.string.home_value_unavailable)
    val target = if (connection.port > 0) "$host:${connection.port}" else host
    val networkLabel = connection.network.uppercase(Locale.ROOT).ifEmpty { "TCP" }
    // 链路顺序为 [出口节点, 内层策略组, ..., 外层策略组]，只展示最终出口节点；
    // DIRECT 出口（含 Direct 策略组）不显示，避免「应用 · TCP · DIRECT」重复
    val exitNode = connection.chains
        .takeIf { it.size > 1 }
        ?.firstOrNull()
        ?.let { splitLeadingEmoji(it).second.ifBlank { it } }
        ?.trim()
        ?.takeIf { !it.equals("DIRECT", ignoreCase = true) }
    val duration = formatDuration((nowMillis - connection.start).coerceAtLeast(0L))
    val subtitle = listOfNotNull(
        appInfo.label.takeIf { it.isNotBlank() },
        networkLabel,
        exitNode?.takeIf { it.isNotBlank() },
    ).joinToString(" · ")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = NetClashSpacing.rowMinHeightHub)
            .padding(
                horizontal = 18.dp,
                vertical = NetClashSpacing.sm,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(NetClashShapeTokens.iconTile)
                .background(palette.surfaceSelected),
            contentAlignment = Alignment.Center,
        ) {
            val icon = appInfo.icon
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_route_outlined),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = palette.accentText,
                )
            }
        }
        Spacer(Modifier.width(NetClashSpacing.md))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NetClashSpacing.sm),
            ) {
                Text(
                    text = target,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = duration,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(NetClashSpacing.md))
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "↑ ${formatTraffic(connection.upload)}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 1,
            )
            Text(
                text = "↓ ${formatTraffic(connection.download)}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.accentText,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun rememberAppDisplayInfo(uid: Int, packageName: String): AppDisplayInfo {
    val context = LocalContext.current
    val initial = remember(uid, packageName) {
        ConnectionAppInfoCache.peek(uid, packageName)
    }
    val info by produceState<AppDisplayInfo?>(
        initialValue = initial,
        key1 = uid,
        key2 = packageName,
    ) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                ConnectionAppInfoCache.resolve(context, uid, packageName)
            }
        }
    }
    return info ?: AppDisplayInfo(label = "", icon = null)
}

@Composable
private fun ConnectionsSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(NetClashSpacing.minTouchTarget)
            .clip(CircleShape)
            .background(palette.surfaceCard)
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
                            text = stringResource(R.string.connections_search_hint),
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
private fun CategoryFilterSelector(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val options = listOf(
        stringResource(R.string.connections_filter_all),
        stringResource(R.string.connections_filter_direct),
        stringResource(R.string.connections_filter_proxy),
    )

    NetClashSegmentedSelector(
        options = options,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        modifier = modifier,
        trackColor = palette.surfaceCard,
        indicatorColor = palette.surfaceSelected,
        selectedTextColor = palette.accentStrong,
        unselectedTextColor = palette.textSecondary,
    )
}

@Composable
private fun ConnectionsEmptyState(
    @DrawableRes iconRes: Int,
    title: String,
    hint: String,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Column(
        modifier = modifier.padding(horizontal = NetClashSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(palette.surfaceCard),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = palette.accentStrong,
            )
        }
        Spacer(Modifier.height(NetClashSpacing.lg))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(NetClashSpacing.sm))
        Text(
            text = hint,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

private val CONNECTION_DIVIDER_INSET = 62.dp

private fun formatTraffic(bytes: Long): String {
    val value = bytes.coerceAtLeast(0L)
    return when {
        value >= 1024L * 1024L * 1024L ->
            String.format(Locale.US, "%.2f GiB", value / (1024.0 * 1024.0 * 1024.0))
        value >= 1024L * 1024L ->
            String.format(Locale.US, "%.2f MiB", value / (1024.0 * 1024.0))
        value >= 1024L ->
            String.format(Locale.US, "%.2f KiB", value / 1024.0)
        else -> "$value Bytes"
    }
}

private fun formatDuration(elapsedMillis: Long): String {
    val seconds = elapsedMillis / 1000L
    return when {
        seconds < 60L -> "${seconds}s"
        seconds < 3600L -> String.format(Locale.US, "%dm %02ds", seconds / 60L, seconds % 60L)
        else -> String.format(Locale.US, "%dh %02dm", seconds / 3600L, (seconds % 3600L) / 60L)
    }
}
