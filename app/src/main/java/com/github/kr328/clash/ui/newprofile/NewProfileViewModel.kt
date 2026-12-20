package com.github.kr328.clash.ui.newprofile

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.common.constants.Intents
import com.github.kr328.clash.remote.FilesClient
import com.github.kr328.clash.service.document.Paths
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.clash.util.withProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface NewProfileProvider {
    data object File : NewProfileProvider
    data object Url : NewProfileProvider
    data object Qr : NewProfileProvider
    data class External(
        val name: String,
        val summary: String,
        val icon: Drawable?,
        val intent: Intent,
        val packageName: String,
    ) : NewProfileProvider
}

data class NewProfileUiState(
    val loading: Boolean = true,
    val providers: List<NewProfileProvider> = emptyList(),
    val busy: Boolean = false,
    val message: String? = null,
    val createdUuid: UUID? = null,
)

class NewProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val app: Application
        get() = getApplication()
    private val _state = MutableStateFlow(NewProfileUiState())
    val state: StateFlow<NewProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val external = withContext(Dispatchers.IO) { queryExternalProviders() }
            _state.update {
                it.copy(
                    loading = false,
                    providers = listOf(
                        NewProfileProvider.File,
                        NewProfileProvider.Url,
                        NewProfileProvider.Qr,
                    ) + external,
                )
            }
        }
    }

    fun createFile(name: String, uri: Uri) {
        runCreate {
            val uuid = withProfile {
                create(Profile.Type.File, name)
            }
            try {
                FilesClient(app).importDocument(
                    uuid.toString(),
                    uri,
                    Paths.CONFIGURATION_ID,
                )
            } catch (e: Exception) {
                runCatching { withProfile { delete(uuid) } }
                throw e
            }
            uuid
        }
    }

    fun createUrl(name: String, url: String) {
        val trimmedUrl = url.trim()
        if (trimmedUrl.isEmpty()) return
        runCreate {
            withProfile {
                val id = create(Profile.Type.Url, name)
                patch(id, name, trimmedUrl, 0L, null)
                id
            }
        }
    }

    fun createFromQr(url: String) {
        if (url.isBlank()) {
            _state.update { it.copy(message = app.getString(R.string.new_profile_qr_empty)) }
            return
        }
        runCreate {
            withProfile {
                create(
                    Profile.Type.Url,
                    app.getString(R.string.new_profile_default_name),
                    url,
                )
            }
        }
    }

    fun createExternal(uri: Uri, initialName: String?) {
        val name = initialName?.takeIf(String::isNotBlank)
            ?: app.getString(R.string.new_profile_default_name)
        runCreate {
            withProfile {
                create(
                    Profile.Type.External,
                    name,
                    uri.toString(),
                )
            }
        }
    }

    fun consumeCreated() {
        _state.update { it.copy(createdUuid = null) }
    }

    fun reportMessage(message: String) {
        _state.update { it.copy(message = message) }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun runCreate(block: suspend () -> UUID) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }

        viewModelScope.launch {
            runCatching { block() }
                .onSuccess { uuid ->
                    _state.update { it.copy(busy = false, createdUuid = uuid) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            busy = false,
                            message = error.message?.takeIf(String::isNotBlank)
                                ?: app.getString(R.string.new_profile_operation_failed),
                        )
                    }
                }
        }
    }

    private fun queryExternalProviders(): List<NewProfileProvider> {
        val pm = app.packageManager
        return pm.queryIntentActivities(
            Intent(Intents.ACTION_PROVIDE_URL),
            0,
        ).map { info ->
            val activity = info.activityInfo
            NewProfileProvider.External(
                name = activity.applicationInfo.loadLabel(pm).toString(),
                summary = activity.loadLabel(pm).toString(),
                icon = runCatching { activity.loadIcon(pm) }.getOrNull(),
                intent = Intent(Intents.ACTION_PROVIDE_URL).setComponent(
                    ComponentName(activity.packageName, activity.name),
                ),
                packageName = activity.packageName,
            )
        }
    }
}
