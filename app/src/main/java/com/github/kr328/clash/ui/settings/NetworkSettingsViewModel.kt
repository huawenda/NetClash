package com.github.kr328.clash.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.github.kr328.clash.R
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.service.model.AccessControlMode
import com.github.kr328.clash.service.store.ServiceStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NetworkSettingsUiState(
    val enableVpn: Boolean = true,
    val bypassPrivateNetwork: Boolean = true,
    val dnsHijacking: Boolean = true,
    val allowBypass: Boolean = true,
    val allowIpv6: Boolean = false,
    val systemProxy: Boolean = true,
    val tunStackMode: String = "mips",
    val accessControlMode: AccessControlMode = AccessControlMode.AcceptAll,
    val message: Int? = null,
)

class NetworkSettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val uiStore = UiStore(application)
    private val serviceStore = ServiceStore(application)

    private val _state = MutableStateFlow(NetworkSettingsUiState())
    val state: StateFlow<NetworkSettingsUiState> = _state.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        _state.update {
            it.copy(
                enableVpn = uiStore.enableVpn,
                bypassPrivateNetwork = serviceStore.bypassPrivateNetwork,
                dnsHijacking = serviceStore.dnsHijacking,
                allowBypass = serviceStore.allowBypass,
                allowIpv6 = serviceStore.allowIpv6,
                systemProxy = serviceStore.systemProxy,
                tunStackMode = serviceStore.tunStackMode,
                accessControlMode = serviceStore.accessControlMode,
            )
        }
    }

    fun setEnableVpn(enabled: Boolean) {
        uiStore.enableVpn = enabled
        notifyChanged { it.copy(enableVpn = enabled) }
    }

    fun setBypassPrivateNetwork(enabled: Boolean) {
        serviceStore.bypassPrivateNetwork = enabled
        notifyChanged { it.copy(bypassPrivateNetwork = enabled) }
    }

    fun setDnsHijacking(enabled: Boolean) {
        serviceStore.dnsHijacking = enabled
        notifyChanged { it.copy(dnsHijacking = enabled) }
    }

    fun setAllowBypass(enabled: Boolean) {
        serviceStore.allowBypass = enabled
        notifyChanged { it.copy(allowBypass = enabled) }
    }

    fun setAllowIpv6(enabled: Boolean) {
        serviceStore.allowIpv6 = enabled
        notifyChanged { it.copy(allowIpv6 = enabled) }
    }

    fun setSystemProxy(enabled: Boolean) {
        serviceStore.systemProxy = enabled
        notifyChanged { it.copy(systemProxy = enabled) }
    }

    fun setTunStackMode(mode: String) {
        serviceStore.tunStackMode = mode
        notifyChanged { it.copy(tunStackMode = mode) }
    }

    fun setAccessControlMode(mode: AccessControlMode) {
        serviceStore.accessControlMode = mode
        notifyChanged { it.copy(accessControlMode = mode) }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun notifyChanged(transform: (NetworkSettingsUiState) -> NetworkSettingsUiState) {
        _state.update { transform(it).copy(message = R.string.settings_enable_vpn_tip) }
    }
}
