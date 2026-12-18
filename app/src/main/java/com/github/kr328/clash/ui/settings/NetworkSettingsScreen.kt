package com.github.kr328.clash.ui.settings

import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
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
import com.github.kr328.clash.R
import com.github.kr328.clash.service.model.AccessControlMode
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingRow
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.components.SwitchRow
import com.github.kr328.clash.ui.icons.AutoMirroredIcon
import com.github.kr328.clash.ui.theme.NetClashSpacing

@Composable
fun NetworkSettingsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NetworkSettingsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showStackDialog by remember { mutableStateOf(false) }
    var showAccessModeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.reload()
    }

    LaunchedEffect(state.message) {
        val messageRes = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(context.getString(messageRes))
        viewModel.consumeMessage()
    }

    BackHandler(onBack = onBack)

    NetworkSettingsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onEnableVpnChange = viewModel::setEnableVpn,
        onBypassPrivateNetworkChange = viewModel::setBypassPrivateNetwork,
        onDnsHijackingChange = viewModel::setDnsHijacking,
        onAllowBypassChange = viewModel::setAllowBypass,
        onAllowIpv6Change = viewModel::setAllowIpv6,
        onSystemProxyChange = viewModel::setSystemProxy,
        onStackClick = { showStackDialog = true },
        onAccessModeClick = { showAccessModeDialog = true },
        onOpenAccessControl = {
            context.startActivity(Intent(context, AccessControlActivity::class.java))
        },
        modifier = modifier,
    )

    if (showStackDialog) {
        OptionDialog(
            title = stringResource(R.string.network_tun_stack),
            options = listOf(
                "system" to stringResource(R.string.network_stack_system),
                "gvisor" to stringResource(R.string.network_stack_gvisor),
                "mixed" to stringResource(R.string.network_stack_mixed),
                "mips" to stringResource(R.string.network_stack_mips),
            ),
            current = state.tunStackMode,
            onDismiss = { showStackDialog = false },
            onSelect = {
                showStackDialog = false
                viewModel.setTunStackMode(it)
            },
        )
    }

    if (showAccessModeDialog) {
        OptionDialog(
            title = stringResource(R.string.network_access_control_mode),
            options = listOf(
                AccessControlMode.AcceptAll to stringResource(R.string.network_access_all),
                AccessControlMode.AcceptSelected to stringResource(R.string.network_access_selected),
                AccessControlMode.DenySelected to stringResource(R.string.network_access_excluded),
            ),
            current = state.accessControlMode,
            onDismiss = { showAccessModeDialog = false },
            onSelect = {
                showAccessModeDialog = false
                viewModel.setAccessControlMode(it)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkSettingsScreen(
    state: NetworkSettingsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onEnableVpnChange: (Boolean) -> Unit,
    onBypassPrivateNetworkChange: (Boolean) -> Unit,
    onDnsHijackingChange: (Boolean) -> Unit,
    onAllowBypassChange: (Boolean) -> Unit,
    onAllowIpv6Change: (Boolean) -> Unit,
    onSystemProxyChange: (Boolean) -> Unit,
    onStackClick: () -> Unit,
    onAccessModeClick: () -> Unit,
    onOpenAccessControl: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.settings_network),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        AutoMirroredIcon(
                            resId = R.drawable.ic_arrow_back,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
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
                    SettingsSection(title = stringResource(R.string.network_section_vpn)) {
                        SwitchRow(
                            label = stringResource(R.string.settings_enable_vpn),
                            checked = state.enableVpn,
                            onCheckedChange = onEnableVpnChange,
                        )
                        SwitchRow(
                            label = stringResource(R.string.network_bypass_private),
                            checked = state.bypassPrivateNetwork,
                            onCheckedChange = onBypassPrivateNetworkChange,
                            enabled = state.enableVpn,
                        )
                        SwitchRow(
                            label = stringResource(R.string.network_dns_hijacking),
                            checked = state.dnsHijacking,
                            onCheckedChange = onDnsHijackingChange,
                            enabled = state.enableVpn,
                        )
                        SwitchRow(
                            label = stringResource(R.string.network_allow_bypass),
                            checked = state.allowBypass,
                            onCheckedChange = onAllowBypassChange,
                            enabled = state.enableVpn,
                        )
                        SwitchRow(
                            label = stringResource(R.string.network_allow_ipv6),
                            checked = state.allowIpv6,
                            onCheckedChange = onAllowIpv6Change,
                            enabled = state.enableVpn,
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            SwitchRow(
                                label = stringResource(R.string.network_system_proxy),
                                checked = state.systemProxy,
                                onCheckedChange = onSystemProxyChange,
                                enabled = state.enableVpn,
                            )
                        }
                    }
                }
                item {
                    SettingsSection(title = stringResource(R.string.network_section_tun)) {
                        SettingRow(
                            label = stringResource(R.string.network_tun_stack),
                            value = stackLabel(state.tunStackMode),
                            onClick = onStackClick,
                        )
                        SettingRow(
                            label = stringResource(R.string.network_access_control_mode),
                            value = accessModeLabel(state.accessControlMode),
                            onClick = onAccessModeClick,
                        )
                        SettingRow(
                            label = stringResource(R.string.settings_access_control),
                            value = "",
                            onClick = onOpenAccessControl,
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
private fun <T> OptionDialog(
    title: String,
    options: List<Pair<T, String>>,
    current: T,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = NetClashSpacing.minTouchTarget)
                            .selectable(
                                selected = current == value,
                                role = Role.RadioButton,
                                onClick = { onSelect(value) },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(NetClashSpacing.sm),
                    ) {
                        RadioButton(
                            selected = current == value,
                            onClick = null,
                        )
                        Text(
                            text = label,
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

@Composable
private fun stackLabel(mode: String): String = stringResource(
    when (mode) {
        "system" -> R.string.network_stack_system
        "gvisor" -> R.string.network_stack_gvisor
        "mixed" -> R.string.network_stack_mixed
        else -> R.string.network_stack_mips
    },
)

@Composable
private fun accessModeLabel(mode: AccessControlMode): String = stringResource(
    when (mode) {
        AccessControlMode.AcceptAll -> R.string.network_access_all
        AccessControlMode.AcceptSelected -> R.string.network_access_selected
        AccessControlMode.DenySelected -> R.string.network_access_excluded
    },
)
