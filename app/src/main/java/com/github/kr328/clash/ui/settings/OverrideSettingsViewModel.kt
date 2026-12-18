package com.github.kr328.clash.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.util.withClash
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OverrideSettingsUiState(
    val loaded: Boolean = false,
    val httpPort: Int? = null,
    val socksPort: Int? = null,
    val mixedPort: Int? = null,
    val redirectPort: Int? = null,
    val tproxyPort: Int? = null,
    val allowLan: Boolean? = null,
    val ipv6: Boolean? = null,
    val bindAddress: String? = null,
    val externalController: String? = null,
    val externalControllerTLS: String? = null,
    val secret: String? = null,
    val mode: TunnelState.Mode? = null,
    val logLevel: LogMessage.Level? = null,
    val dnsEnable: Boolean? = null,
    val dnsEnhancedMode: ConfigurationOverride.DnsEnhancedMode? = null,
    val dnsListen: String? = null,
    val dnsIpv6: Boolean? = null,
    val dnsUseHosts: Boolean? = null,
    val nameserver: List<String>? = null,
    val defaultNameserver: List<String>? = null,
    val fallback: List<String>? = null,
    val appendSystemDns: Boolean? = null,
    val message: String? = null,
)

class OverrideSettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val app: Application
        get() = getApplication()

    private var config: ConfigurationOverride? = null

    private val _state = MutableStateFlow(OverrideSettingsUiState())
    val state: StateFlow<OverrideSettingsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val loaded = runCatching {
                withClash { queryOverride(Clash.OverrideSlot.Persist) }
            }.getOrNull() ?: ConfigurationOverride()
            config = loaded
            _state.update { snapshot(loaded).copy(message = it.message) }
        }
    }

    fun setHttpPort(value: Int?) = mutate { it.httpPort = value }
    fun setSocksPort(value: Int?) = mutate { it.socksPort = value }
    fun setMixedPort(value: Int?) = mutate { it.mixedPort = value }
    fun setRedirectPort(value: Int?) = mutate { it.redirectPort = value }
    fun setTproxyPort(value: Int?) = mutate { it.tproxyPort = value }
    fun setAllowLan(value: Boolean?) = mutate { it.allowLan = value }
    fun setIpv6(value: Boolean?) = mutate { it.ipv6 = value }
    fun setBindAddress(value: String?) = mutate { it.bindAddress = value }
    fun setExternalController(value: String?) = mutate { it.externalController = value }
    fun setExternalControllerTLS(value: String?) = mutate { it.externalControllerTLS = value }
    fun setSecret(value: String?) = mutate { it.secret = value }
    fun setMode(value: TunnelState.Mode?) = mutate { it.mode = value }
    fun setLogLevel(value: LogMessage.Level?) = mutate { it.logLevel = value }
    fun setDnsEnable(value: Boolean?) = mutate { it.dns.enable = value }
    fun setDnsEnhancedMode(value: ConfigurationOverride.DnsEnhancedMode?) =
        mutate { it.dns.enhancedMode = value }
    fun setDnsListen(value: String?) = mutate { it.dns.listen = value }
    fun setDnsIpv6(value: Boolean?) = mutate { it.dns.ipv6 = value }
    fun setDnsUseHosts(value: Boolean?) = mutate { it.dns.useHosts = value }
    fun setNameserver(value: List<String>?) = mutate { it.dns.nameServer = value }
    fun setDefaultNameserver(value: List<String>?) = mutate { it.dns.defaultServer = value }
    fun setFallback(value: List<String>?) = mutate { it.dns.fallback = value }
    fun setAppendSystemDns(value: Boolean?) = mutate { it.app.appendSystemDns = value }

    fun reset() {
        viewModelScope.launch {
            runCatching { withClash { clearOverride(Clash.OverrideSlot.Persist) } }
            val fresh = ConfigurationOverride()
            config = fresh
            _state.update {
                snapshot(fresh).copy(message = app.getString(R.string.override_reset_done))
            }
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun mutate(block: (ConfigurationOverride) -> Unit) {
        val current = config ?: return
        val next = current.deepCopy()
        block(next)
        config = next
        _state.update { snapshot(next).copy(message = it.message) }
        viewModelScope.launch {
            runCatching {
                withClash { patchOverride(Clash.OverrideSlot.Persist, next) }
            }.onFailure { e ->
                _state.update { it.copy(message = e.message ?: app.getString(R.string.profiles_operation_failed)) }
            }
        }
    }

    private fun snapshot(c: ConfigurationOverride): OverrideSettingsUiState =
        OverrideSettingsUiState(
            loaded = true,
            httpPort = c.httpPort,
            socksPort = c.socksPort,
            mixedPort = c.mixedPort,
            redirectPort = c.redirectPort,
            tproxyPort = c.tproxyPort,
            allowLan = c.allowLan,
            ipv6 = c.ipv6,
            bindAddress = c.bindAddress,
            externalController = c.externalController,
            externalControllerTLS = c.externalControllerTLS,
            secret = c.secret,
            mode = c.mode,
            logLevel = c.logLevel,
            dnsEnable = c.dns.enable,
            dnsEnhancedMode = c.dns.enhancedMode,
            dnsListen = c.dns.listen,
            dnsIpv6 = c.dns.ipv6,
            dnsUseHosts = c.dns.useHosts,
            nameserver = c.dns.nameServer,
            defaultNameserver = c.dns.defaultServer,
            fallback = c.dns.fallback,
            appendSystemDns = c.app.appendSystemDns,
        )
}

internal fun ConfigurationOverride.deepCopy(): ConfigurationOverride = copy(
    authentication = authentication?.toList(),
    hosts = hosts?.toMap(),
    externalControllerCors = externalControllerCors.copy(
        allowOrigins = externalControllerCors.allowOrigins?.toList(),
    ),
    dns = dns.copy(
        nameServer = dns.nameServer?.toList(),
        fallback = dns.fallback?.toList(),
        defaultServer = dns.defaultServer?.toList(),
        fakeIpFilter = dns.fakeIpFilter?.toList(),
        nameserverPolicy = dns.nameserverPolicy?.toMap(),
        fallbackFilter = dns.fallbackFilter.copy(
            ipcidr = dns.fallbackFilter.ipcidr?.toList(),
            domain = dns.fallbackFilter.domain?.toList(),
        ),
    ),
    app = app.copy(),
    sniffer = sniffer.copy(
        sniff = sniffer.sniff.copy(
            http = sniffer.sniff.http.copy(ports = sniffer.sniff.http.ports?.toList()),
            tls = sniffer.sniff.tls.copy(ports = sniffer.sniff.tls.ports?.toList()),
            quic = sniffer.sniff.quic.copy(ports = sniffer.sniff.quic.ports?.toList()),
        ),
        forceDomain = sniffer.forceDomain?.toList(),
        skipDomain = sniffer.skipDomain?.toList(),
        skipSrcAddress = sniffer.skipSrcAddress?.toList(),
        skipDstAddress = sniffer.skipDstAddress?.toList(),
    ),
    geoxurl = geoxurl.copy(),
)
