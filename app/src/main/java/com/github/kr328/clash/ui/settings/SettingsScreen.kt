package com.github.kr328.clash.ui.settings

import android.content.Intent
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.AccessControlActivity
import com.github.kr328.clash.LogsActivity
import com.github.kr328.clash.R
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingRow
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.components.SwitchRow
import com.github.kr328.clash.ui.theme.NetClashSpacing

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
    var showNetworkSettings by rememberSaveable { mutableStateOf(false) }
    var showOverrideSettings by rememberSaveable { mutableStateOf(false) }
    var showMetaFeatureSettings by rememberSaveable { mutableStateOf(false) }

    if (showNetworkSettings) {
        NetworkSettingsRoute(
            onBack = { showNetworkSettings = false },
            modifier = modifier,
        )
        return
    }
    if (showOverrideSettings) {
        OverrideSettingsRoute(
            onBack = { showOverrideSettings = false },
            modifier = modifier,
        )
        return
    }
    if (showMetaFeatureSettings) {
        MetaFeatureSettingsRoute(
            onBack = { showMetaFeatureSettings = false },
            modifier = modifier,
        )
        return
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    SettingsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onThemeClick = { showThemeDialog = true },
        onVpnChange = viewModel::setEnableVpn,
        onOpenNetwork = { showNetworkSettings = true },
        onOpenOverride = { showOverrideSettings = true },
        onOpenMetaFeatures = { showMetaFeatureSettings = true },
        onOpenAccessControl = {
            context.startActivity(Intent(context, AccessControlActivity::class.java))
        },
        onOpenLogs = {
            context.startActivity(Intent(context, LogsActivity::class.java))
        },
        modifier = modifier,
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
                .fillMaxSize()
                .padding(inner),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = NetClashSpacing.contentMaxWidth)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = LocalPageHorizontalMargin.current,
                    end = LocalPageHorizontalMargin.current,
                    top = NetClashSpacing.pageTop,
                    bottom = LocalPageBottomContentPadding.current,
                ),
                verticalArrangement = Arrangement.spacedBy(NetClashSpacing.sectionGap),
            ) {
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_appearance),
                        dividers = false,
                    ) {
                        SettingRow(
                            label = stringResource(R.string.settings_theme),
                            value = stringResource(themeLabelRes(state.darkMode)),
                            onClick = onThemeClick,
                        )
                    }
                }
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_connection),
                        dividers = false,
                    ) {
                        SwitchRow(
                            label = stringResource(R.string.settings_enable_vpn),
                            checked = state.enableVpn,
                            onCheckedChange = onVpnChange,
                        )
                    }
                }
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_advanced),
                        dividers = false,
                    ) {
                        SettingRow(
                            label = stringResource(R.string.settings_network),
                            value = "",
                            onClick = onOpenNetwork,
                        )
                        SettingRow(
                            label = stringResource(R.string.settings_override),
                            value = "",
                            onClick = onOpenOverride,
                        )
                        SettingRow(
                            label = stringResource(R.string.settings_meta_features),
                            value = "",
                            onClick = onOpenMetaFeatures,
                        )
                        SettingRow(
                            label = stringResource(R.string.settings_access_control),
                            value = "",
                            onClick = onOpenAccessControl,
                        )
                        SettingRow(
                            label = stringResource(R.string.settings_logs),
                            value = "",
                            onClick = onOpenLogs,
                        )
                    }
                }
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_section_about),
                        dividers = false,
                    ) {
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_theme)) },
        text = {
            Column {
                options.forEach { (mode, labelRes) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = NetClashSpacing.minTouchTarget)
                            .selectable(
                                selected = current == mode,
                                role = Role.RadioButton,
                                onClick = { onSelect(mode) },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(NetClashSpacing.sm),
                    ) {
                        RadioButton(
                            selected = current == mode,
                            onClick = null,
                        )
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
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

private fun themeLabelRes(mode: DarkMode): Int = when (mode) {
    DarkMode.Auto -> R.string.settings_theme_auto
    DarkMode.ForceLight -> R.string.settings_theme_light
    DarkMode.ForceDark -> R.string.settings_theme_dark
}
