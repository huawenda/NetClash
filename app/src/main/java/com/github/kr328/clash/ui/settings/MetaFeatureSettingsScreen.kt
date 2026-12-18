package com.github.kr328.clash.ui.settings

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.github.kr328.clash.ui.LocalPageBottomContentPadding
import com.github.kr328.clash.ui.LocalPageHorizontalMargin
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingRow
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.icons.AutoMirroredIcon
import com.github.kr328.clash.ui.theme.NetClashSpacing

@Composable
fun MetaFeatureSettingsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MetaFeatureSettingsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showResetDialog by remember { mutableStateOf(false) }
    var pendingGeoKind by remember { mutableStateOf<GeoFileKind?>(null) }

    val geoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        val kind = pendingGeoKind
        pendingGeoKind = null
        if (uri != null && kind != null) {
            viewModel.importGeo(kind, uri)
        }
    }

    fun pickGeo(kind: GeoFileKind) {
        pendingGeoKind = kind
        geoPicker.launch(arrayOf("*/*"))
    }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    BackHandler(onBack = onBack)

    MetaFeatureSettingsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onResetClick = { showResetDialog = true },
        onUnifiedDelay = viewModel::setUnifiedDelay,
        onGeodataMode = viewModel::setGeodataMode,
        onTcpConcurrent = viewModel::setTcpConcurrent,
        onFindProcessMode = viewModel::setFindProcessMode,
        onSnifferEnable = viewModel::setSnifferEnable,
        onForceDnsMapping = viewModel::setForceDnsMapping,
        onParsePureIp = viewModel::setParsePureIp,
        onOverrideDestination = viewModel::setOverrideDestination,
        onForceDomain = viewModel::setForceDomain,
        onSkipDomain = viewModel::setSkipDomain,
        onSkipSrcAddress = viewModel::setSkipSrcAddress,
        onSkipDstAddress = viewModel::setSkipDstAddress,
        onSniffHttpPorts = viewModel::setSniffHttpPorts,
        onSniffTlsPorts = viewModel::setSniffTlsPorts,
        onSniffQuicPorts = viewModel::setSniffQuicPorts,
        onImportGeoIp = { pickGeo(GeoFileKind.GeoIp) },
        onImportGeoSite = { pickGeo(GeoFileKind.GeoSite) },
        onImportCountry = { pickGeo(GeoFileKind.Country) },
        onImportAsn = { pickGeo(GeoFileKind.Asn) },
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
fun MetaFeatureSettingsScreen(
    state: MetaFeatureSettingsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onResetClick: () -> Unit,
    onUnifiedDelay: (Boolean?) -> Unit,
    onGeodataMode: (Boolean?) -> Unit,
    onTcpConcurrent: (Boolean?) -> Unit,
    onFindProcessMode: (ConfigurationOverride.FindProcessMode?) -> Unit,
    onSnifferEnable: (Boolean?) -> Unit,
    onForceDnsMapping: (Boolean?) -> Unit,
    onParsePureIp: (Boolean?) -> Unit,
    onOverrideDestination: (Boolean?) -> Unit,
    onForceDomain: (List<String>?) -> Unit,
    onSkipDomain: (List<String>?) -> Unit,
    onSkipSrcAddress: (List<String>?) -> Unit,
    onSkipDstAddress: (List<String>?) -> Unit,
    onSniffHttpPorts: (List<String>?) -> Unit,
    onSniffTlsPorts: (List<String>?) -> Unit,
    onSniffQuicPorts: (List<String>?) -> Unit,
    onImportGeoIp: () -> Unit,
    onImportGeoSite: () -> Unit,
    onImportCountry: () -> Unit,
    onImportAsn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.settings_meta_features),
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
                    SettingsSection(title = stringResource(R.string.override_section_general)) {
                        BooleanSettingRow(
                            label = stringResource(R.string.meta_unified_delay),
                            value = state.unifiedDelay,
                            onValueChange = onUnifiedDelay,
                        )
                        BooleanSettingRow(
                            label = stringResource(R.string.meta_geodata_mode),
                            value = state.geodataMode,
                            onValueChange = onGeodataMode,
                        )
                        BooleanSettingRow(
                            label = stringResource(R.string.meta_tcp_concurrent),
                            value = state.tcpConcurrent,
                            onValueChange = onTcpConcurrent,
                        )
                        OptionSettingRow(
                            label = stringResource(R.string.meta_find_process_mode),
                            value = state.findProcessMode,
                            options = listOf<Pair<ConfigurationOverride.FindProcessMode?, String>>(
                                null to stringResource(R.string.override_dont_modify),
                                ConfigurationOverride.FindProcessMode.Off to
                                    stringResource(R.string.meta_find_process_off),
                                ConfigurationOverride.FindProcessMode.Strict to
                                    stringResource(R.string.meta_find_process_strict),
                                ConfigurationOverride.FindProcessMode.Always to
                                    stringResource(R.string.meta_find_process_always),
                            ),
                            onValueChange = onFindProcessMode,
                        )
                    }
                }
                item {
                    SettingsSection(title = stringResource(R.string.meta_section_sniffer)) {
                        BooleanSettingRow(
                            label = stringResource(R.string.meta_sniffer_enable),
                            value = state.snifferEnable,
                            onValueChange = onSnifferEnable,
                        )
                        BooleanSettingRow(
                            label = stringResource(R.string.meta_sniffer_force_dns_mapping),
                            value = state.forceDnsMapping,
                            onValueChange = onForceDnsMapping,
                        )
                        BooleanSettingRow(
                            label = stringResource(R.string.meta_sniffer_parse_pure_ip),
                            value = state.parsePureIp,
                            onValueChange = onParsePureIp,
                        )
                        BooleanSettingRow(
                            label = stringResource(R.string.meta_sniffer_override_destination),
                            value = state.overrideDestination,
                            onValueChange = onOverrideDestination,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.meta_sniffer_force_domain),
                            value = state.forceDomain,
                            onValueChange = onForceDomain,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.meta_sniffer_skip_domain),
                            value = state.skipDomain,
                            onValueChange = onSkipDomain,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.meta_sniffer_skip_src_address),
                            value = state.skipSrcAddress,
                            onValueChange = onSkipSrcAddress,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.meta_sniffer_skip_dst_address),
                            value = state.skipDstAddress,
                            onValueChange = onSkipDstAddress,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.meta_sniffer_http_ports),
                            value = state.sniffHttpPorts,
                            onValueChange = onSniffHttpPorts,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.meta_sniffer_tls_ports),
                            value = state.sniffTlsPorts,
                            onValueChange = onSniffTlsPorts,
                        )
                        ListSettingRow(
                            label = stringResource(R.string.meta_sniffer_quic_ports),
                            value = state.sniffQuicPorts,
                            onValueChange = onSniffQuicPorts,
                        )
                    }
                }
                item {
                    SettingsSection(title = stringResource(R.string.meta_section_geo)) {
                        SettingRow(
                            label = stringResource(R.string.meta_import_geoip),
                            value = "",
                            onClick = onImportGeoIp,
                        )
                        SettingRow(
                            label = stringResource(R.string.meta_import_geosite),
                            value = "",
                            onClick = onImportGeoSite,
                        )
                        SettingRow(
                            label = stringResource(R.string.meta_import_country),
                            value = "",
                            onClick = onImportCountry,
                        )
                        SettingRow(
                            label = stringResource(R.string.meta_import_asn),
                            value = "",
                            onClick = onImportAsn,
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
