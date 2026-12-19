package com.github.kr328.clash.ui.providers

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.core.model.Provider
import com.github.kr328.clash.util.withClash
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ProviderItem(
    val provider: Provider,
    val updatedAt: Long,
    val updating: Boolean = false,
)

data class ProvidersUiState(
    val loading: Boolean = true,
    val items: List<ProviderItem> = emptyList(),
    val now: Long = System.currentTimeMillis(),
    val message: String? = null,
)

class ProvidersViewModel(application: Application) : AndroidViewModel(application) {
    private val app: Application
        get() = getApplication()
    private val _state = MutableStateFlow(ProvidersUiState())
    val state: StateFlow<ProvidersUiState> = _state.asStateFlow()

    private var loadedOnce: Boolean = false

    init {
        refresh()
        viewModelScope.launch {
            while (isActive) {
                delay(TICK_INTERVAL_MS)
                _state.update { it.copy(now = System.currentTimeMillis()) }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            if (!loadedOnce) {
                _state.update { it.copy(loading = true) }
            }

            runCatching { withClash { queryProviders().sorted() } }
                .onSuccess { providers ->
                    loadedOnce = true
                    _state.update { current ->
                        val existing = current.items.associateBy { it.provider }
                        current.copy(
                            loading = false,
                            items = providers.map { provider ->
                                val old = existing[provider]
                                ProviderItem(
                                    provider = provider,
                                    updatedAt = maxOf(
                                        provider.updatedAt,
                                        old?.updatedAt ?: 0L,
                                    ),
                                    updating = old?.updating == true,
                                )
                            },
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            loading = false,
                            message = error.message?.takeIf(String::isNotBlank)
                                ?: app.getString(R.string.providers_operation_failed),
                        )
                    }
                }
        }
    }

    fun update(provider: Provider) {
        val item = _state.value.items.firstOrNull { it.provider == provider } ?: return
        if (item.updating) return

        setItemUpdating(provider, true)

        viewModelScope.launch {
            val result = runCatching {
                withClash {
                    updateProvider(provider.type, provider.name)
                }
            }

            _state.update { current ->
                current.copy(
                    items = current.items.map { item ->
                        if (item.provider == provider) {
                            item.copy(
                                updating = false,
                                updatedAt = if (result.isSuccess) {
                                    System.currentTimeMillis()
                                } else {
                                    item.updatedAt
                                },
                            )
                        } else {
                            item
                        }
                    },
                )
            }

            result.exceptionOrNull()?.let { error ->
                val reason = error.message?.takeIf(String::isNotBlank)
                    ?: app.getString(R.string.providers_operation_failed)
                _state.update {
                    it.copy(
                        message = app.getString(
                            R.string.providers_update_failed,
                            provider.name,
                            reason,
                        ),
                    )
                }
            }
        }
    }

    fun updateAll() {
        _state.value.items
            .filter {
                it.provider.vehicleType != Provider.VehicleType.Inline && !it.updating
            }
            .forEach { update(it.provider) }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun setItemUpdating(provider: Provider, updating: Boolean) {
        _state.update { current ->
            current.copy(
                items = current.items.map { item ->
                    if (item.provider == provider) {
                        item.copy(updating = updating)
                    } else {
                        item
                    }
                },
            )
        }
    }

    companion object {
        private const val TICK_INTERVAL_MS = 60_000L
    }
}
