package com.github.kr328.clash.ui.logs

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.design.model.LogFile
import com.github.kr328.clash.util.logsDir
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LogsUiState(
    val loading: Boolean = true,
    val files: List<LogFile> = emptyList(),
)

class LogsViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(LogsUiState())
    val state: StateFlow<LogsUiState> = _state.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            reloadNow()
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                getApplication<Application>().logsDir.deleteRecursively()
            }
            reloadNow()
        }
    }

    private suspend fun reloadNow() {
        val files = withContext(Dispatchers.IO) {
            getApplication<Application>()
                .logsDir
                .listFiles()
                .orEmpty()
                .mapNotNull { LogFile.parseFromFileName(it.name) }
                .sortedByDescending { it.date }
        }
        _state.update {
            it.copy(
                loading = false,
                files = files,
            )
        }
    }
}
