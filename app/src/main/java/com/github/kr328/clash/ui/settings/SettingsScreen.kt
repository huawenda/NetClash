package com.github.kr328.clash.ui.settings

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.AccessControlActivity
import com.github.kr328.clash.AppSettingsActivity
import com.github.kr328.clash.HelpActivity
import com.github.kr328.clash.LogsActivity
import com.github.kr328.clash.ProvidersActivity
import com.github.kr328.clash.R
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.HubRow
import com.github.kr328.clash.ui.components.NetClashOptionDialog
import com.github.kr328.clash.ui.components.NetClashSwitch
import com.github.kr328.clash.ui.components.SettingRow
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashSpacing

private enum class SettingsSubpage {
    Root,
    Network,
    Override,
    MetaFeatures,
}

@Composable
fun SettingsRoute(
    onDarkModeChange: (DarkMode) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showThemeDialog by remember { mutableStateOf(false) }
    var subpage by rememberSaveable { mutableStateOf(SettingsSubpage.Root) }
    val holder = rememberSaveableStateHolder()
    val reduced = LocalReducedMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    AnimatedContent(
        targetState = subpage,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            if (reduced) {
                fadeIn(tween(80)) togetherWith fadeOut(tween(80))
            } else if (targetState.ordinal > initialState.ordinal) {
                val sign = if (rtl) -1 else 1
                val enter = slideInHorizontally(
                    animationSpec = tween(
                        NetClashDuration.Long,
                        easing = NetClashEasing.EmphasizedDecelerate,
                    ),
                    initialOffsetX = { width -> sign * width / 5 },
                ) + fadeIn(tween(NetClashDuration.Medium, easing = NetClashEasing.Standard))
                val exit = slideOutHorizontally(
                    animationSpec = tween(
                        NetClashDuration.Short,
                        easing = NetClashEasing.EmphasizedAccelerate,
                    ),
                    targetOffsetX = { width -> -sign * width / 10 },
                ) + fadeOut(tween(NetClashDuration.Short, easing = NetClashEasing.Standard))
                enter togetherWith exit
            } else {
                val sign = if (rtl) -1 else 1
                val enter = slideInHorizontally(
                    animationSpec = tween(
                        NetClashDuration.Long,
                        easing = NetClashEasing.EmphasizedDecelerate,
                    ),
                    initialOffsetX = { width -> -sign * width / 8 },
                ) + fadeIn(tween(NetClashDuration.Medium, easing = NetClashEasing.Standard))
                val exit = slideOutHorizontally(
                    animationSpec = tween(
                        NetClashDuration.Short,
                        easing = NetClashEasing.EmphasizedAccelerate,
                    ),
                    targetOffsetX = { width -> sign * width / 5 },
                ) + fadeOut(tween(NetClashDuration.Short, easing = NetClashEasing.Standard))
                enter togetherWith exit
            }
        },
        label = "settingsSubpage",
    ) { page ->
        holder.SaveableStateProvider(page.name) {
            when (page) {
                SettingsSubpage.Root -> {
                    SettingsScreen(
                        state = state,
                        snackbarHostState = snackbarHostState,
                        onThemeClick = { showThemeDialog = true },
                        onVpnChange = viewModel::setEnableVpn,
                        onOpenNetwork = { subpage = SettingsSubpage.Network },
                        onOpenOverride = { subpage = SettingsSubpage.Override },
                        onOpenMetaFeatures = { subpage = SettingsSubpage.MetaFeatures },
                        onOpenAccessControl = {
                            context.startActivity(Intent(context, AccessControlActivity::class.java))
                        },
                        onOpenLogs = {
                            context.startActivity(Intent(context, LogsActivity::class.java))
                        },
                        onOpenHelp = {
                            context.startActivity(Intent(context, HelpActivity::class.java))
                        },
                        onOpenProviders = {
                            context.startActivity(Intent(context, ProvidersActivity::class.java))
                        },
                        onOpenAppSettings = {
                            context.startActivity(Intent(context, AppSettingsActivity::class.java))
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (showThemeDialog) {
                        ThemeDialog(
                            current = state.darkMode,
                            onDismiss = { showThemeDialog = false },
                            onSelect = { mode ->
                                showThemeDialog = false
                                viewModel.setDarkMode(mode)
                                onDarkModeChange(mode)
                            },
                        )
                    }
                }

                SettingsSubpage.Network -> NetworkSettingsRoute(
                    onBack = { subpage = SettingsSubpage.Root },
                    modifier = Modifier.fillMaxSize(),
                )

                SettingsSubpage.Override -> OverrideSettingsRoute(
                    onBack = { subpage = SettingsSubpage.Root },
                    modifier = Modifier.fillMaxSize(),
                )

                SettingsSubpage.MetaFeatures -> MetaFeatureSettingsRoute(
                    onBack = { subpage = SettingsSubpage.Root },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    snackbarHostState: SnackbarHostState,
    onThemeClick: () -> Unit,
    onVpnChange: (Boolean) -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenOverride: () -> Unit,
    onOpenMetaFeatures: () -> Unit,
    onOpenAccessControl: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenProviders: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(title = stringResource(R.string.nav_settings))
        },
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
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
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_appearance),
                        dividers = false,
                    ) {
                        HubRow(
                            title = stringResource(R.string.settings_theme),
                            subtitle = stringResource(themeLabelRes(state.darkMode)),
                            iconRes = R.drawable.ic_palette,
                            iconColor = Color(0xFFB46CE8),
                            onClick = onThemeClick,
                        )
                    }
                }
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_connection),
                        dividers = false,
                    ) {
                        HubRow(
                            title = stringResource(R.string.settings_enable_vpn),
                            subtitle = stringResource(R.string.settings_enable_vpn_tip),
                            iconRes = R.drawable.ic_vpn_lock,
                            iconColor = Color(0xFF229AF0),
                            checked = state.enableVpn,
                            onCheckedChange = onVpnChange,
                            trailing = {
                                NetClashSwitch(checked = state.enableVpn)
                            },
                        )
                    }
                }
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_advanced),
                        dividers = false,
                    ) {
                        HubRow(
                            title = stringResource(R.string.settings_network),
                            subtitle = stringResource(R.string.settings_network_subtitle),
                            iconRes = R.drawable.ic_route_outlined,
                            iconColor = Color(0xFF2FBBCD),
                            onClick = onOpenNetwork,
                        )
                        HubRow(
                            title = stringResource(R.string.settings_override),
                            subtitle = stringResource(R.string.settings_override_subtitle),
                            iconRes = R.drawable.ic_sort,
                            iconColor = Color(0xFFED9B19),
                            onClick = onOpenOverride,
                        )
                        HubRow(
                            title = stringResource(R.string.settings_meta_features),
                            subtitle = stringResource(R.string.settings_meta_features_subtitle),
                            iconRes = R.drawable.ic_settings_outlined,
                            iconColor = Color(0xFF3E72ED),
                            onClick = onOpenMetaFeatures,
                        )
                        HubRow(
                            title = stringResource(R.string.settings_providers),
                            subtitle = stringResource(R.string.settings_providers_subtitle),
                            iconRes = R.drawable.ic_swap_vert,
                            iconColor = Color(0xFF376AE9),
                            onClick = onOpenProviders,
                        )
                        HubRow(
                            title = stringResource(R.string.settings_access_control),
                            subtitle = stringResource(R.string.settings_access_control_subtitle),
                            iconRes = R.drawable.ic_grid_view,
                            iconColor = Color(0xFF49C442),
                            onClick = onOpenAccessControl,
                        )
                        HubRow(
                            title = stringResource(R.string.settings_logs),
                            subtitle = stringResource(R.string.settings_logs_subtitle),
                            iconRes = R.drawable.ic_file,
                            iconColor = Color(0xFFEC7D27),
                            onClick = onOpenLogs,
                        )
                        HubRow(
                            title = stringResource(R.string.settings_app_settings),
                            subtitle = stringResource(R.string.settings_app_settings_subtitle),
                            iconRes = R.drawable.ic_settings_filled,
                            iconColor = Color(0xFFAD5FE7),
                            onClick = onOpenAppSettings,
                        )
                    }
                }
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_about),
                        dividers = false,
                    ) {
                        HubRow(
                            title = stringResource(R.string.settings_help),
                            subtitle = stringResource(R.string.settings_help_subtitle),
                            iconRes = R.drawable.ic_help,
                            iconColor = Color(0xFF229AF0),
                            onClick = onOpenHelp,
                        )
                        SettingRow(
                            label = stringResource(R.string.settings_app_version),
                            value = state.appVersion.ifEmpty { "-" },
                        )
                        SettingRow(
                            label = stringResource(R.string.settings_core_version),
                            value = state.coreVersion.ifEmpty { "-" },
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
private fun ThemeDialog(
    current: DarkMode,
    onDismiss: () -> Unit,
    onSelect: (DarkMode) -> Unit,
) {
    val options = listOf(
        DarkMode.Auto to R.string.settings_theme_auto,
        DarkMode.ForceLight to R.string.settings_theme_light,
        DarkMode.ForceDark to R.string.settings_theme_dark,
    )
    NetClashOptionDialog(
        title = stringResource(R.string.settings_theme),
        options = options.map { (mode, labelRes) -> mode to stringResource(labelRes) },
        selected = current,
        onDismissRequest = onDismiss,
        onSelect = onSelect,
    )
}

private fun themeLabelRes(mode: DarkMode): Int = when (mode) {
    DarkMode.Auto -> R.string.settings_theme_auto
    DarkMode.ForceLight -> R.string.settings_theme_light
    DarkMode.ForceDark -> R.string.settings_theme_dark
}
