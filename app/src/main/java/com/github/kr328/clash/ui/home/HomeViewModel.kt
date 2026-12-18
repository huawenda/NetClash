package com.github.kr328.clash.ui.home

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.remote.Broadcasts
import com.github.kr328.clash.remote.Remote
import com.github.kr328.clash.util.startClashService
import com.github.kr328.clash.util.stopClashService
import com.github.kr328.clash.util.withClash
import com.github.kr328.clash.util.withProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class HomeUiState(
    val running: Boolean = false,
    val profileName: String? = null,
    val forwardedBytes: Long = 0L,
    val busy: Boolean = false,
    val vpnRequest: Intent? = null,
    val messageRes: Int? = null,
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val observer = object : Broadcasts.Observer {
        override fun onServiceRecreated() = refresh()
        override fun onStarted() = refresh()
        override fun onStopped(cause: String?) = refresh()
        override fun onProfileChanged() = refresh()
        override fun onProfileUpdateCompleted(uuid: UUID?) = Unit
        override fun onProfileUpdateFailed(uuid: UUID?, reason: String?) = Unit
        override fun onProfileLoaded() = refresh()
    }

    init {
        Remote.broadcasts.addObserver(observer)
        viewModelScope.launch {
            refreshNow()
            while (isActive) {
                delay(TRAFFIC_REFRESH_INTERVAL_MS)
                if (_state.value.running) {
                    runCatching { withClash { queryTrafficTotal() } }
                        .onSuccess { total ->
                            _state.update { it.copy(forwardedBytes = total) }
                        }
                }
            }
        }
    }

    override fun onCleared() {
        Remote.broadcasts.removeObserver(observer)
        super.onCleared()
    }

    private fun refresh() {
        viewModelScope.launch { refreshNow() }
    }

    private suspend fun refreshNow() {
        val running = Remote.broadcasts.clashRunning
        val profileName = runCatching { withProfile { queryActive()?.name } }.getOrNull()
        val forwarded = if (running) {
            runCatching { withClash { queryTrafficTotal() } }.getOrDefault(0L)
        } else {
            0L
        }
        _state.update {
            it.copy(
                running = running,
                profileName = profileName,
                forwardedBytes = forwarded,
            )
        }
    }

    fun toggleConnection() {
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            try {
                if (Remote.broadcasts.clashRunning) {
                    getApplication<Application>().stopClashService()
                } else {
                    val active = withProfile { queryActive() }
                    if (active == null || !active.imported) {
                        _state.update { it.copy(messageRes = R.string.home_message_no_profile) }
                    } else {
                        val request = getApplication<Application>().startClashService()
                        if (request != null) {
                            _state.update { it.copy(vpnRequest = request) }
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(messageRes = R.string.home_message_start_failed) }
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }

    fun onVpnPermissionResult(granted: Boolean) {
        if (!granted) return
        viewModelScope.launch {
            runCatching { getApplication<Application>().startClashService() }
        }
    }

    fun onVpnRequestConsumed() {
        _state.update { it.copy(vpnRequest = null) }
    }

    fun onMessageShown() {
        _state.update { it.copy(messageRes = null) }
    }

    private companion object {
        const val TRAFFIC_REFRESH_INTERVAL_MS = 1000L
    }
}
