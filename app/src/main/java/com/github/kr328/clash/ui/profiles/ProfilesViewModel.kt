package com.github.kr328.clash.ui.profiles

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.core.model.FetchStatus
import com.github.kr328.clash.remote.Broadcasts
import com.github.kr328.clash.remote.FilesClient
import com.github.kr328.clash.remote.Remote
import com.github.kr328.clash.service.document.Paths
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.clash.util.withProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ProfilesUiState(
    val loading: Boolean = true,
    val profiles: List<Profile> = emptyList(),
    val busy: Boolean = false,
    val progressText: String? = null,
    val message: String? = null,
)

class ProfilesViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(ProfilesUiState())
    val state: StateFlow<ProfilesUiState> = _state.asStateFlow()

    private val app: Application
        get() = getApplication()

    private val observer = object : Broadcasts.Observer {
        override fun onServiceRecreated() = refresh()
        override fun onStarted() = Unit
        override fun onStopped(cause: String?) = Unit
        override fun onProfileChanged() = refresh()
        override fun onProfileLoaded() = refresh()

        override fun onProfileUpdateCompleted(uuid: UUID?) {
            if (uuid != null) {
                _state.update { it.copy(message = app.getString(R.string.profiles_updated)) }
            }
            refresh()
        }

        override fun onProfileUpdateFailed(uuid: UUID?, reason: String?) {
            if (uuid != null) {
                _state.update {
                    it.copy(
                        message = app.getString(
                            R.string.profiles_update_failed,
                            reason ?: app.getString(R.string.profiles_operation_failed),
                        ),
                    )
                }
            }
            refresh()
        }
    }

    init {
        Remote.broadcasts.addObserver(observer)
        refresh()
    }

    override fun onCleared() {
        Remote.broadcasts.removeObserver(observer)
        super.onCleared()
    }

    private fun refresh() {
        viewModelScope.launch {
            val profiles = runCatching { withProfile { queryAll() } }
                .getOrDefault(emptyList())
                .sortedWith(
                    compareByDescending<Profile> { it.active }.thenByDescending { it.updatedAt },
                )
            _state.update { it.copy(profiles = profiles, loading = false) }
        }
    }

    fun addUrl(name: String, url: String) {
        val trimmedUrl = url.trim()
        if (trimmedUrl.isEmpty()) return
        runOperation {
            val uuid = withProfile {
                val id = create(Profile.Type.Url, name)
                patch(id, name, trimmedUrl, 0L, null)
                id
            }
            commitProfile(uuid)
        }
    }

    fun addFile(name: String, uri: Uri) {
        runOperation {
            val uuid = withProfile { create(Profile.Type.File, name) }
            FilesClient(app).importDocument(uuid.toString(), uri, Paths.CONFIGURATION_ID)
            commitProfile(uuid)
        }
    }

    fun select(profile: Profile) {
        if (profile.active) return
        runOperation {
            if (!profile.imported) {
                commitProfile(profile.uuid)
            }
            val latest = withProfile { queryByUUID(profile.uuid) }
            if (latest == null || !latest.imported) {
                throw IllegalStateException(app.getString(R.string.profiles_operation_failed))
            }
            withProfile { setActive(latest) }
        }
    }

    fun update(profile: Profile) {
        runOperation {
            withProfile { update(profile.uuid) }
        }
    }

    fun updateAll() {
        runOperation {
            withProfile {
                queryAll().forEach { profile ->
                    if (profile.imported && profile.type != Profile.Type.File) {
                        update(profile.uuid)
                    }
                }
            }
        }
    }

    fun edit(profile: Profile, name: String, source: String, intervalMinutes: Long) {
        runOperation {
            val intervalMs = TimeUnit.MINUTES.toMillis(intervalMinutes)
            val normalizedSource = if (profile.type == Profile.Type.Url) source.trim() else profile.source
            withProfile {
                patch(profile.uuid, name.trim(), normalizedSource, intervalMs, profile.ageSecretKey)
            }
            commitProfile(profile.uuid)
        }
    }

    fun delete(profile: Profile) {
        runOperation {
            withProfile { delete(profile.uuid) }
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun runOperation(block: suspend () -> Unit) {
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, progressText = null) }
            try {
                block()
            } catch (e: Exception) {
                _state.update {
                    it.copy(message = e.message ?: app.getString(R.string.profiles_operation_failed))
                }
            } finally {
                _state.update {
                    it.copy(
                        busy = false,
                        progressText = null,
                        loading = false,
                    )
                }
                refresh()
            }
        }
    }

    private suspend fun commitProfile(uuid: UUID) {
        withProfile {
            commit(uuid) { status ->
                _state.update { it.copy(progressText = statusText(status)) }
            }
        }
    }

    private fun statusText(status: FetchStatus): String = when (status.action) {
        FetchStatus.Action.FetchConfiguration -> app.getString(R.string.profiles_status_fetch_config)
        FetchStatus.Action.FetchProviders -> app.getString(R.string.profiles_status_fetch_provider)
        FetchStatus.Action.SubscriptionInfo -> app.getString(R.string.profiles_status_subscription)
        FetchStatus.Action.Verifying -> app.getString(R.string.profiles_status_verifying)
    }
}
