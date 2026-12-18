package com.github.kr328.clash.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.core.bridge.Bridge
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.remote.Broadcasts
import com.github.kr328.clash.remote.Remote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class SettingsUiState(
    val darkMode: DarkMode = DarkMode.Auto,
    val enableVpn: Boolean = true,
    val running: Boolean = false,
    val appVersion: String = "",
    val coreVersion: String = "",
    val message: String? = null,
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val uiStore = UiStore(application)

    private val _state = MutableStateFlow(
        SettingsUiState(
            darkMode = uiStore.darkMode,
            enableVpn = uiStore.enableVpn,
        ),
    )
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private val app: Application
        get() = getApplication()

    private val observer = object : Broadcasts.Observer {
        override fun onServiceRecreated() = refreshRunning()
        override fun onStarted() = refreshRunning()
        override fun onStopped(cause: String?) = refreshRunning()
        override fun onProfileChanged() = Unit
        override fun onProfileUpdateCompleted(uuid: UUID?) = Unit
        override fun onProfileUpdateFailed(uuid: UUID?, reason: String?) = Unit
        override fun onProfileLoaded() = Unit
    }

    init {
        Remote.broadcasts.addObserver(observer)
        viewModelScope.launch {
            val appVersion = withContext(Dispatchers.IO) {
                runCatching {
                    app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty()
                }.getOrDefault("")
            }
            val coreVersion = withContext(Dispatchers.IO) {
                runCatching { Bridge.nativeCoreVersion().replace("_", "-") }.getOrDefault("")
            }
            _state.update {
                it.copy(
                    darkMode = uiStore.darkMode,
                    enableVpn = uiStore.enableVpn,
                    running = Remote.broadcasts.clashRunning,
                    appVersion = appVersion,
                    coreVersion = coreVersion,
                )
            }
        }
    }

    override fun onCleared() {
        Remote.broadcasts.removeObserver(observer)
        super.onCleared()
    }

    private fun refreshRunning() {
        _state.update { it.copy(running = Remote.broadcasts.clashRunning) }
    }

    fun setDarkMode(mode: DarkMode) {
        uiStore.darkMode = mode
        _state.update { it.copy(darkMode = mode) }
    }

    fun setEnableVpn(enabled: Boolean) {
        uiStore.enableVpn = enabled
        _state.update {
            it.copy(
                enableVpn = enabled,
                message = app.getString(R.string.settings_enable_vpn_tip),
            )
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }
}
