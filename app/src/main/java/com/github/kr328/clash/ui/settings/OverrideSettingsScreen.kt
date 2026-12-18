package com.github.kr328.clash.ui.settings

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingRow
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.icons.AutoMirroredIcon
import com.github.kr328.clash.ui.theme.NetClashSpacing

@Composable
fun OverrideSettingsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OverrideSettingsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    BackHandler(onBack = onBack)

    OverrideSettingsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onResetClick = { showResetDialog = true },
        onHttpPort = viewModel::setHttpPort,
        onSocksPort = viewModel::setSocksPort,
        onMixedPort = viewModel::setMixedPort,
        onRedirectPort = viewModel::setRedirectPort,
        onTproxyPort = viewModel::setTproxyPort,
        onAllowLan = viewModel::setAllowLan,
        onIpv6 = viewModel::setIpv6,
        onBindAddress = viewModel::setBindAddress,
        onExternalController = viewModel::setExternalController,
        onExternalControllerTLS = viewModel::setExternalControllerTLS,
        onSecret = viewModel::setSecret,
        onMode = viewModel::setMode,
        onLogLevel = viewModel::setLogLevel,
        onDnsEnable = viewModel::setDnsEnable,
        onDnsEnhancedMode = viewModel::setDnsEnhancedMode,
        onDnsListen = viewModel::setDnsListen,
        onDnsIpv6 = viewModel::setDnsIpv6,
        onDnsUseHosts = viewModel::setDnsUseHosts,
        onNameserver = viewModel::setNameserver,
        onDefaultNameserver = viewModel::setDefaultNameserver,
        onFallback = viewModel::setFallback,
        onAppendSystemDns = viewModel::setAppendSystemDns,
        modifier = modifier,
    )

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.override_reset)) },
            text = { Text(stringResource(R.string.override_reset_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        viewModel.reset()
                    },
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverrideSettingsScreen(
    state: OverrideSettingsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onResetClick: () -> Unit,
    onHttpPort: (Int?) -> Unit,
    onSocksPort: (Int?) -> Unit,
    onMixedPort: (Int?) -> Unit,
    onRedirectPort: (Int?) -> Unit,
    onTproxyPort: (Int?) -> Unit,
    onAllowLan: (Boolean?) -> Unit,
    onIpv6: (Boolean?) -> Unit,
    onBindAddress: (String?) -> Unit,
    onExternalController: (String?) -> Unit,
    onExternalControllerTLS: (String?) -> Unit,
    onSecret: (String?) -> Unit,
    onMode: (TunnelState.Mode?) -> Unit,
    onLogLevel: (LogMessage.Level?) -> Unit,
    onDnsEnable: (Boolean?) -> Unit,
    onDnsEnhancedMode: (ConfigurationOverride.DnsEnhancedMode?) -> Unit,
    onDnsListen: (String?) -> Unit,
    onDnsIpv6: (Boolean?) -> Unit,
    onDnsUseHosts: (Boolean?) -> Unit,
    onNameserver: (List<String>?) -> Unit,
    onDefaultNameserver: (List<String>?) -> Unit,
    onFallback: (List<String>?) -> Unit,
    onAppendSystemDns: (Boolean?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.settings_override),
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
                    SettingsSection(title = stringResource(R.string.override_section_ports)) {
                        PortSettingRow(stringResource(R.string.override_http_port), state.httpPort, onHttpPort)
                        PortSettingRow(stringResource(R.string.override_socks_port), state.socksPort, onSocksPort)
                        PortSettingRow(stringResource(R.string.override_mixed_port), state.mixedPort, onMixedPort)
                        PortSettingRow(stringResource(R.string.override_redirect_port), state.redirectPort, onRedirectPort)
                        PortSettingRow(stringResource(R.string.override_tproxy_port), state.tproxyPort, onTproxyPort)
                    }
                }
                item {
                    SettingsSection(title = stringResource(R.string.override_section_general)) {
                        BooleanSettingRow(
                            label = stringResource(R.string.override_allow_lan),
                            value = state.allowLan,
                            onValueChange = onAllowLan,
                        )
                        BooleanSettingRow(
                            label = stringResource(R.string.override_ipv6),
                            value = state.ipv6,
                            onValueChange = onIpv6,
                        )
                        OptionSettingRow(
                            label = stringResource(R.string.override_mode),
                            value = state.mode,
                            options = listOf<Pair<TunnelState.Mode?, String>>(
                                null to stringResource(R.string.override_dont_modify),
                                TunnelState.Mode.Direct to stringResource(R.string.override_mode_direct),
                                TunnelState.Mode.Global to stringResource(R.string.override_mode_global),
                                TunnelState.Mode.Rule to stringResource(R.string.override_mode_rule),
                            ),
                            onValueChange = onMode,
                        )
                        OptionSettingRow(
                            label = stringResource(R.string.override_log_level),
                            value = state.logLevel,
                            options = listOf<Pair<LogMessage.Level?, String>>(
                                null to stringResource(R.string.override_dont_modify),
                                LogMessage.Level.Info to stringResource(R.string.override_level_info),
                                LogMessage.Level.Warning to stringResource(R.string.override_level_warning),
                                LogMessage.Level.Error to stringResource(R.string.override_level_error),
                                LogMessage.Level.Debug to stringResource(R.string.override_level_debug),
                                LogMessage.Level.Silent to stringResource(R.string.override_level_silent),
                            ),
                            onValueChange = onLogLevel,
                        )
                        StringSettingRow(
                            label = stringResource(R.string.override_bind_address),
                            value = state.bindAddress,
                            onValueChange = onBindAddress,
                        )
                        StringSettingRow(
                            label = stringResource(R.string.override_external_controller),
                            value = state.externalController,
                            onValueChange = onExternalController,
                        )
                        StringSettingRow(
                            label = stringResource(R.string.override_external_controller_tls),
                            value = state.externalControllerTLS,
                            onValueChange = onExternalControllerTLS,
                        )
                        StringSettingRow(
                            label = stringResource(R.string.override_secret),
                            value = state.secret,
                            onValueChange = onSecret,
                        )
                    }
                }
                item {
                    SettingsSection(title = stringResource(R.string.override_section_dns)) {
                        BooleanSettingRow(
                            label = stringResource(R.string.override_dns_enable),
                            value = state.dnsEnable,
                            onValueChange = onDnsEnable,
                            trueLabelRes = R.string.override_force_enable,
                            falseLabelRes = R.string.override_use_built_in,
                        )
                        OptionSettingRow(
                            label = stringResource(R.string.override_dns_enhanced_mode),
                            value = state.dnsEnhancedMode,
                            options = listOf<Pair<ConfigurationOverride.DnsEnhancedMode?, String>>(
                                null to stringResource(R.string.override_dont_modify),
                                ConfigurationOverride.DnsEnhancedMode.None to
                                    stringResource(R.string.override_dns_enhanced_disabled),
                                ConfigurationOverride.DnsEnhancedMode.FakeIp to
                                    stringResource(R.string.override_dns_enhanced_fake_ip),
                                ConfigurationOverride.DnsEnhancedMode.Mapping to
                                    stringResource(R.string.override_dns_enhanced_mapping),
                            ),
                            onValueChange = onDnsEnhancedMode,
                        )
                        StringSettingRow(
                            label = stringResource(R.string.override_dns_listen),
                            value = state.dnsListen,
                            onValueChange = onDnsListen,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.override_dns_nameserver),
                            value = state.nameserver,
                            onValueChange = onNameserver,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.override_dns_default_nameserver),
                            value = state.defaultNameserver,
                            onValueChange = onDefaultNameserver,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.override_dns_fallback),
                            value = state.fallback,
                            onValueChange = onFallback,
                        )
                        BooleanSettingRow(
                            label = stringResource(R.string.override_dns_ipv6),
                            value = state.dnsIpv6,
                            onValueChange = onDnsIpv6,
                        )
                        BooleanSettingRow(
                            label = stringResource(R.string.override_dns_use_hosts),
                            value = state.dnsUseHosts,
                            onValueChange = onDnsUseHosts,
                        )
                        BooleanSettingRow(
                            label = stringResource(R.string.override_dns_append_system),
                            value = state.appendSystemDns,
                            onValueChange = onAppendSystemDns,
                        )
                    }
                }
                item {
                    SettingsSection(title = stringResource(R.string.override_section_reset)) {
                        SettingRow(
                            label = stringResource(R.string.override_reset),
                            value = "",
                            onClick = onResetClick,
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
