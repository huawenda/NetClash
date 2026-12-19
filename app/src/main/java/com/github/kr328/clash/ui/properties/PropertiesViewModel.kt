package com.github.kr328.clash.ui.properties

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.core.model.FetchStatus
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.clash.util.withProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class PropertiesUiState(
    val loading: Boolean = true,
    val profile: Profile? = null,
    val dirty: Boolean = false,
    val processing: Boolean = false,
    val processingText: String? = null,
    val message: String? = null,
    val saved: Boolean = false,
    val finished: Boolean = false,
)

class PropertiesViewModel(application: Application) : AndroidViewModel(application) {
    private val app: Application
        get() = getApplication()
    private val _state = MutableStateFlow(PropertiesUiState())
    val state: StateFlow<PropertiesUiState> = _state.asStateFlow()

    private var initializedUuid: UUID? = null
    private var original: Profile? = null
    private var releaseOnClear: Boolean = false

    fun initialize(uuid: UUID) {
        if (initializedUuid == uuid) return
        initializedUuid = uuid

        viewModelScope.launch {
            val profile = withProfile { queryByUUID(uuid) }
            if (profile == null) {
                _state.update { it.copy(loading = false, finished = true) }
                return@launch
            }

            original = profile
            releaseOnClear = true
            _state.update {
                it.copy(
                    loading = false,
                    profile = profile,
                    dirty = false,
                )
            }
        }
    }

    fun updateName(name: String) {
        updateProfile { it.copy(name = name) }
    }

    fun updateSource(source: String) {
        updateProfile { it.copy(source = source) }
    }

    fun updateAgeSecretKey(ageSecretKey: String?) {
        updateProfile { it.copy(ageSecretKey = ageSecretKey?.takeIf(String::isNotBlank)) }
    }

    fun updateInterval(intervalMs: Long) {
        updateProfile { it.copy(interval = intervalMs) }
    }

    fun save() {
        val profile = _state.value.profile ?: return
        if (_state.value.processing) return

        val name = profile.name.trim()
        if (name.isEmpty()) {
            _state.update {
                it.copy(message = app.getString(R.string.properties_error_name_empty))
            }
            return
        }
        if (profile.type != Profile.Type.File && profile.source.isBlank()) {
            _state.update {
                it.copy(message = app.getString(R.string.properties_error_url_empty))
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    processing = true,
                    processingText = app.getString(R.string.properties_processing_init),
                )
            }

            val result = runCatching {
                withProfile {
                    patch(
                        profile.uuid,
                        name,
                        profile.source,
                        profile.interval,
                        profile.ageSecretKey,
                    )
                    commit(profile.uuid) { status ->
                        val text = statusText(status)
                        if (text != null) {
                            _state.update { it.copy(processingText = text) }
                        }
                    }
                }
            }

            result.onSuccess {
                _state.update {
                    it.copy(
                        processing = false,
                        processingText = null,
                        saved = true,
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        processing = false,
                        processingText = null,
                        message = error.message?.takeIf(String::isNotBlank)
                            ?: app.getString(R.string.properties_operation_failed),
                    )
                }
            }
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    override fun onCleared() {
        if (releaseOnClear && !_state.value.saved) {
            val uuid = initializedUuid
            if (uuid != null) {
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching { withProfile { release(uuid) } }
                }
            }
        }
        super.onCleared()
    }

    private fun updateProfile(transform: (Profile) -> Profile) {
        if (_state.value.processing) return
        _state.update { current ->
            val profile = current.profile ?: return@update current
            val updated = transform(profile)
            current.copy(
                profile = updated,
                dirty = updated != original,
            )
        }
    }

    private fun statusText(status: FetchStatus): String? = when (status.action) {
        FetchStatus.Action.FetchConfiguration -> app.getString(
            R.string.properties_fetch_config,
            status.args.firstOrNull().orEmpty(),
        )

        FetchStatus.Action.FetchProviders -> app.getString(
            R.string.properties_fetch_provider,
            status.args.firstOrNull().orEmpty(),
        )

        FetchStatus.Action.Verifying -> app.getString(R.string.properties_verifying)
        FetchStatus.Action.SubscriptionInfo -> null
    }
}
