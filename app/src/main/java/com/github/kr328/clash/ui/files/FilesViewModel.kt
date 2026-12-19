package com.github.kr328.clash.ui.files

import android.app.Application
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.common.util.PatternFileName
import com.github.kr328.clash.design.model.File
import com.github.kr328.clash.remote.FilesClient
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.clash.util.fileName
import com.github.kr328.clash.util.withProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class DirectoryNode(
    val id: String,
    val name: String,
)

data class FileNameDialogState(
    val fileId: String?,
    val initialName: String,
    val parentId: String? = null,
)

data class FilesUiState(
    val loading: Boolean = true,
    val files: List<File> = emptyList(),
    val stack: List<DirectoryNode> = emptyList(),
    val configurationEditable: Boolean = true,
    val now: Long = System.currentTimeMillis(),
    val busy: Boolean = false,
    val nameDialog: FileNameDialogState? = null,
    val message: String? = null,
    val finished: Boolean = false,
)

fun isValidFileName(name: String): Boolean {
    return name.isNotBlank() && PatternFileName.matches(name)
}

class FilesViewModel(application: Application) : AndroidViewModel(application) {
    private val app: Application
        get() = getApplication()
    private val client = FilesClient(application)
    private val _state = MutableStateFlow(FilesUiState())
    val state: StateFlow<FilesUiState> = _state.asStateFlow()

    private var initializedUuid: UUID? = null
    private var rootId: String = ""
    private var profileLoaded: Boolean = false
    private var pendingNewImportUri: Uri? = null

    fun initialize(uuid: UUID) {
        if (initializedUuid == uuid) return
        initializedUuid = uuid
        rootId = uuid.toString()

        viewModelScope.launch {
            val profile = withProfile { queryByUUID(uuid) }
            if (profile == null) {
                _state.update { it.copy(loading = false, finished = true) }
                return@launch
            }

            profileLoaded = true
            _state.update {
                it.copy(configurationEditable = profile.type != Profile.Type.Url)
            }
            refresh()

            launch {
                while (isActive) {
                    delay(TICK_INTERVAL_MS)
                    _state.update { it.copy(now = System.currentTimeMillis()) }
                }
            }
        }
    }

    fun refresh() {
        if (!profileLoaded) return
        val stack = _state.value.stack

        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            runCatching { loadFiles(stack) }
                .onSuccess { files ->
                    _state.update { current ->
                        if (current.stack != stack) {
                            current
                        } else {
                            current.copy(loading = false, files = files)
                        }
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            loading = false,
                            message = error.message?.takeIf(String::isNotBlank)
                                ?: app.getString(R.string.files_operation_failed),
                        )
                    }
                }
        }
    }

    fun openDirectory(file: File) {
        _state.update {
            it.copy(stack = it.stack + DirectoryNode(file.id, file.name))
        }
        refresh()
    }

    fun popDirectory(): Boolean {
        val stack = _state.value.stack
        if (stack.isEmpty()) return false

        _state.update {
            it.copy(stack = stack.dropLast(1))
        }
        refresh()
        return true
    }

    fun requestRename(file: File) {
        _state.update {
            it.copy(nameDialog = FileNameDialogState(fileId = file.id, initialName = file.name))
        }
    }

    fun requestNewImport(uri: Uri) {
        pendingNewImportUri = uri
        _state.update {
            it.copy(
                nameDialog = FileNameDialogState(
                    fileId = null,
                    initialName = uri.fileName ?: DEFAULT_FILE_NAME,
                    parentId = it.stack.lastOrNull()?.id ?: rootId,
                ),
            )
        }
    }

    fun dismissNameDialog() {
        pendingNewImportUri = null
        _state.update { it.copy(nameDialog = null) }
    }

    fun confirmName(name: String) {
        val dialog = _state.value.nameDialog ?: return
        val trimmed = name.trim()
        if (!isValidFileName(trimmed)) return

        _state.update { it.copy(nameDialog = null) }

        val fileId = dialog.fileId
        if (fileId != null) {
            runOperation(R.string.files_renamed) {
                client.renameDocument(fileId, trimmed)
            }
            return
        }

        val uri = pendingNewImportUri ?: return
        val parentId = dialog.parentId ?: return
        pendingNewImportUri = null
        runOperation(R.string.files_imported) {
            client.importDocument(parentId, uri, trimmed)
        }
    }

    fun importInto(file: File, uri: Uri) {
        runOperation(R.string.files_imported) {
            client.copyDocument(file.id, uri)
        }
    }

    fun export(file: File, uri: Uri) {
        runOperation(R.string.files_exported) {
            client.copyDocument(uri, file.id)
        }
    }

    fun delete(file: File) {
        runOperation(R.string.files_deleted) {
            client.deleteDocument(file.id)
        }
    }

    fun reportOperationFailed() {
        _state.update { it.copy(message = app.getString(R.string.files_operation_failed)) }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun runOperation(
        @StringRes successMessage: Int,
        block: suspend () -> Unit,
    ) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }

        viewModelScope.launch {
            val result = runCatching { block() }
            _state.update {
                it.copy(
                    busy = false,
                    message = result.exceptionOrNull()?.let { error ->
                        error.message?.takeIf(String::isNotBlank)
                            ?: app.getString(R.string.files_operation_failed)
                    } ?: app.getString(successMessage),
                )
            }
            refresh()
        }
    }

    private suspend fun loadFiles(stack: List<DirectoryNode>): List<File> {
        val documentId = stack.lastOrNull()?.id ?: rootId
        return if (stack.isEmpty()) {
            val list = client.list(documentId).map { file ->
                if (file.id.endsWith("/providers")) {
                    file.copy(isDirectory = true, size = 0L, lastModified = 0L)
                } else {
                    file
                }
            }
            val config = list.firstOrNull { it.id.endsWith("config.yaml") }
            if (config == null || config.size > 0) list else listOf(config)
        } else {
            client.list(documentId)
        }
    }

    companion object {
        private const val TICK_INTERVAL_MS = 60_000L
        private const val DEFAULT_FILE_NAME = "File"
    }
}
