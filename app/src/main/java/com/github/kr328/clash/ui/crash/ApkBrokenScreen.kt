package com.github.kr328.clash.ui.crash

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.components.HubRow
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.components.TipsCard
import com.github.kr328.clash.ui.components.buildStrongText
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashSpacing

@Composable
fun ApkBrokenRoute(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val releasesUrl = stringResource(R.string.apk_broken_url_releases)

    BackHandler(onBack = onExit)

    ApkBrokenScreen(
        onBack = onExit,
        onOpenReleases = {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(releasesUrl)),
                )
            }
        },
        modifier = modifier,
    )
}

@Composable
fun ApkBrokenScreen(
    onBack: () -> Unit,
    onOpenReleases: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val rawTips = stringResource(R.string.apk_broken_tips)
    val tips = remember(rawTips) { buildStrongText(rawTips) }
    val releasesUrl = stringResource(R.string.apk_broken_url_releases)

    Scaffold(
        modifier = modifier,
        containerColor = palette.surfaceCanvas,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.apk_broken_title),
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
                    SettingsSection(
                        title = stringResource(R.string.apk_broken_section_reinstall),
                        dividers = false,
                    ) {
                        HubRow(
                            title = stringResource(R.string.apk_broken_github_releases),
                            subtitle = releasesUrl,
                            iconRes = R.drawable.ic_link,
                            iconColor = Color(0xFF229AF0),
                            onClick = onOpenReleases,
                        )
                    }
                }
            }
        }
    }
}
