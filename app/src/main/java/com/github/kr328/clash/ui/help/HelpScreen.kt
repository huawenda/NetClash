package com.github.kr328.clash.ui.help

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import com.github.kr328.clash.ui.components.NetClashSnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingDivider
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.components.TipsCard
import com.github.kr328.clash.ui.components.buildStrongText
import com.github.kr328.clash.ui.icons.AutoMirroredIcon
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import kotlinx.coroutines.launch

private data class HelpLink(
    val title: String,
    val url: String,
)

@Composable
fun HelpRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val openFailedMessage = stringResource(R.string.help_open_failed)

    BackHandler(onBack = onBack)

    HelpScreen(
        onBack = onBack,
        snackbarHostState = snackbarHostState,
        onOpenLink = { url ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            runCatching { context.startActivity(intent) }.onFailure {
                scope.launch {
                    snackbarHostState.showSnackbar(openFailedMessage)
                }
            }
        },
        modifier = modifier,
    )
}

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val rawTips = stringResource(R.string.help_tips)
    val tips = remember(rawTips) { buildStrongText(rawTips) }
    val docs = listOf(
        HelpLink(
            title = stringResource(R.string.help_clash_wiki),
            url = stringResource(R.string.help_url_clash_wiki),
        ),
        HelpLink(
            title = stringResource(R.string.help_clash_meta_wiki),
            url = stringResource(R.string.help_url_clash_meta_wiki),
        ),
    )
    val sources = listOf(
        HelpLink(
            title = stringResource(R.string.help_clash_meta_core),
            url = stringResource(R.string.help_url_clash_meta_core),
        ),
        HelpLink(
            title = stringResource(R.string.help_clash_meta_for_android),
            url = stringResource(R.string.help_url_clash_meta_for_android),
        ),
    )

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
                title = stringResource(R.string.help_title),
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
                    TipsCard(
                        text = tips,
                        iconRes = R.drawable.ic_help,
                    )
                }
                item {
                    LinkSection(
                        title = stringResource(R.string.help_section_docs),
                        links = docs,
                        onOpenLink = onOpenLink,
                    )
                }
                item {
                    LinkSection(
                        title = stringResource(R.string.help_section_sources),
                        links = sources,
                        onOpenLink = onOpenLink,
                    )
                }
            }
        }
    }
}

@Composable
private fun LinkSection(
    title: String,
    links: List<HelpLink>,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsSection(
        title = title,
        modifier = modifier,
    ) {
        links.forEachIndexed { index, link ->
            HelpLinkRow(
                title = link.title,
                url = link.url,
                onClick = { onOpenLink(link.url) },
            )
            if (index < links.lastIndex) {
                SettingDivider(startPadding = NetClashSpacing.rowHorizontal)
            }
        }
    }
}

@Composable
private fun HelpLinkRow(
    title: String,
    url: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = NetClashSpacing.rowMinHeightRich)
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
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = url,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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

