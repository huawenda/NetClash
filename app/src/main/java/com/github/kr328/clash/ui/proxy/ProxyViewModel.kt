package com.github.kr328.clash.ui.proxy

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.remote.Broadcasts
import com.github.kr328.clash.remote.Remote
import com.github.kr328.clash.util.withClash
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ProxyUiState(
    val loading: Boolean = true,
    val running: Boolean = false,
    val groups: List<String> = emptyList(),
    val selectedGroup: String? = null,
    val proxies: List<Proxy> = emptyList(),
    val now: String = "",
    val groupSelectable: Boolean = false,
    val sorting: ProxySort = ProxySort.Default,
    val compactNodes: Boolean = false,
    val overrideMode: TunnelState.Mode? = null,
    val mode: TunnelState.Mode? = null,
    val testing: Boolean = false,
    val refreshing: Boolean = false,
    val message: String? = null,
)

class ProxyViewModel(application: Application) : AndroidViewModel(application) {
    private val uiStore = UiStore(application)

    private val _state = MutableStateFlow(
        ProxyUiState(
            sorting = uiStore.proxySort,
            compactNodes = uiStore.proxyCompactNodes,
        ),
    )
    val state: StateFlow<ProxyUiState> = _state.asStateFlow()

    private val app: Application
        get() = getApplication()

    private var reloadJob: Job? = null

    private val observer = object : Broadcasts.Observer {
        override fun onServiceRecreated() = reloadAll()
        override fun onStarted() = reloadAll()
        override fun onStopped(cause: String?) {
            _state.update {
                it.copy(
                    running = false,
                    groups = emptyList(),
                    selectedGroup = null,
                    proxies = emptyList(),
                    now = "",
                    groupSelectable = false,
                    refreshing = false,
                )
            }
        }
        override fun onProfileChanged() = reloadAll()
        override fun onProfileUpdateCompleted(uuid: UUID?) = Unit
        override fun onProfileUpdateFailed(uuid: UUID?, reason: String?) = Unit
        override fun onProfileLoaded() = reloadAll()
    }

    init {
        Remote.broadcasts.addObserver(observer)
        reloadAll()
    }

    override fun onCleared() {
        Remote.broadcasts.removeObserver(observer)
        super.onCleared()
    }

    fun reloadAll() {
        reloadJob?.cancel()
        reloadJob = viewModelScope.launch {
            val running = Remote.broadcasts.clashRunning
            _state.update { it.copy(refreshing = true, running = running) }

            val names = runCatching {
                withClash { queryProxyGroupNames(uiStore.proxyExcludeNotSelectable) }
            }.getOrDefault(emptyList())
            val overrideMode = runCatching {
                withClash { queryOverride(Clash.OverrideSlot.Session).mode }
            }.getOrNull()
            val tunnelMode = runCatching {
                withClash { queryTunnelState().mode }
            }.getOrNull()
            val selected = uiStore.proxyLastGroup
                .takeIf { it in names }
                ?: names.firstOrNull()

            _state.update {
                it.copy(
                    groups = names,
                    selectedGroup = selected,
                    overrideMode = overrideMode,
                    mode = overrideMode ?: tunnelMode ?: it.mode,
                    sorting = uiStore.proxySort,
                    compactNodes = uiStore.proxyCompactNodes,
                    loading = false,
                    running = running,
                )
            }
            if (selected != null) {
                loadGroup(selected)
            } else {
                _state.update {
                    it.copy(
                        proxies = emptyList(),
                        now = "",
                        groupSelectable = false,
                        refreshing = false,
                    )
                }
            }
        }
    }

    fun selectGroup(name: String) {
        if (name == _state.value.selectedGroup) return
        uiStore.proxyLastGroup = name
        _state.update { it.copy(selectedGroup = name, refreshing = true) }
        viewModelScope.launch { loadGroup(name) }
    }

    fun selectProxy(proxy: Proxy) {
        val current = _state.value
        val group = current.selectedGroup ?: return
        if (!current.groupSelectable) return
        viewModelScope.launch {
            runCatching { withClash { patchSelector(group, proxy.name) } }
            if (_state.value.selectedGroup == group) {
                loadGroup(group)
            }
        }
    }

    fun testDelay() {
        val group = _state.value.selectedGroup ?: return
        if (_state.value.testing) return
        viewModelScope.launch {
            _state.update { it.copy(testing = true) }
            try {
                runCatching { withClash { healthCheck(group) } }
            } finally {
                if (_state.value.selectedGroup == group) {
                    loadGroup(group)
                }
                _state.update { it.copy(testing = false) }
            }
        }
    }

    fun setSort(sort: ProxySort) {
        if (uiStore.proxySort == sort) return
        uiStore.proxySort = sort
        _state.update { it.copy(sorting = sort) }
        val group = _state.value.selectedGroup ?: return
        viewModelScope.launch { loadGroup(group) }
    }

    fun setCompactNodes(compactNodes: Boolean) {
        if (uiStore.proxyCompactNodes == compactNodes) return
        uiStore.proxyCompactNodes = compactNodes
        _state.update { it.copy(compactNodes = compactNodes) }
    }

    fun setMode(mode: TunnelState.Mode) {
        viewModelScope.launch {
            val result = runCatching {
                withClash {
                    val override = queryOverride(Clash.OverrideSlot.Session)
                    override.mode = mode
                    patchOverride(Clash.OverrideSlot.Session, override)
                }
            }
            if (result.isSuccess) {
                _state.update {
                    it.copy(
                        overrideMode = mode,
                        mode = mode,
                        message = app.getString(R.string.proxy_mode_tip),
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        message = result.exceptionOrNull()?.message
                            ?: app.getString(R.string.profiles_operation_failed),
                    )
                }
            }
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private suspend fun loadGroup(name: String) {
        val result = runCatching {
            withClash { queryProxyGroup(name, uiStore.proxySort) }
        }
        result.onSuccess { group ->
            _state.update {
                it.copy(
                    proxies = group.proxies,
                    now = group.now,
                    groupSelectable = group.type == "Selector",
                    sorting = uiStore.proxySort,
                    refreshing = false,
                )
            }
        }.onFailure {
            _state.update {
                it.copy(
                    proxies = emptyList(),
                    now = "",
                    groupSelectable = false,
                    refreshing = false,
                )
            }
        }
    }
}
