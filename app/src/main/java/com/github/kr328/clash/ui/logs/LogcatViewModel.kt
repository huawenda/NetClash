package com.github.kr328.clash.ui.logs

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.net.Uri
import android.os.IBinder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.LogcatService
import com.github.kr328.clash.R
import com.github.kr328.clash.common.compat.startForegroundServiceCompat
import com.github.kr328.clash.common.log.Log
import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.design.model.LogFile
import com.github.kr328.clash.log.LogcatFilter
import com.github.kr328.clash.log.LogcatReader
import com.github.kr328.clash.util.logsDir
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStreamWriter
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class LogEntry(
    val id: Long,
    val message: LogMessage,
)

data class LogcatUiState(
    val streaming: Boolean = false,
    val loading: Boolean = true,
    val messages: List<LogEntry> = emptyList(),
    val fileName: String? = null,
    val exporting: Boolean = false,
    val exportProgress: Float? = null,
    val deleted: Boolean = false,
    val message: String? = null,
)

class LogcatViewModel(application: Application) : AndroidViewModel(application) {
    private val app: Application
        get() = getApplication()
    private val _state = MutableStateFlow(LogcatUiState())
    val state: StateFlow<LogcatUiState> = _state.asStateFlow()

    private var serviceConnection: ServiceConnection? = null
    private var streamingJob: Job? = null
    private var openedFileName: String? = null
    private var currentFile: LogFile? = null

    fun openFile(file: LogFile) {
        if (openedFileName == file.fileName) return
        openedFileName = file.fileName
        currentFile = file

        viewModelScope.launch {
            _state.update {
                it.copy(
                    streaming = false,
                    loading = true,
                    fileName = file.fileName,
                    messages = emptyList(),
                )
            }

            val messages = withContext(Dispatchers.IO) {
                runCatching {
                    LogcatReader(app, file).use { it.readAll() }
                }.onFailure {
                    Log.e("Fail to read log file ${file.fileName}: ${it.message}", it)
                }.getOrNull()
            }

            if (messages == null) {
                _state.update {
                    it.copy(
                        loading = false,
                        message = app.getString(R.string.logcat_invalid_file),
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        loading = false,
                        messages = messages.mapIndexed { index, message ->
                            LogEntry(index.toLong(), message)
                        },
                    )
                }
            }
        }
    }

    fun startStreaming() {
        if (streamingJob?.isActive == true) return

        _state.update {
            it.copy(
                streaming = true,
                loading = true,
                fileName = null,
                messages = emptyList(),
            )
        }

        app.startForegroundServiceCompat(LogcatService::class.intent)

        streamingJob = viewModelScope.launch {
            try {
                val service = bindLogcatService()
                var initial = true
                var nextId = 0L

                while (isActive) {
                    val snapshot = service.snapshot(initial)
                    if (snapshot != null) {
                        val wasInitial = initial
                        initial = false

                        _state.update { current ->
                            val entries = when {
                                wasInitial ||
                                    snapshot.removed > 0 ||
                                    snapshot.appended >= snapshot.messages.size ->
                                    snapshot.messages.map { LogEntry(nextId++, it) }

                                snapshot.appended > 0 -> {
                                    val appended = snapshot.messages.takeLast(snapshot.appended)
                                    current.messages + appended.map { LogEntry(nextId++, it) }
                                }

                                else -> current.messages
                            }

                            current.copy(
                                loading = false,
                                messages = entries,
                            )
                        }
                    }

                    delay(SNAPSHOT_INTERVAL_MS)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Fail to observe logcat: ${e.message}", e)
                _state.update {
                    it.copy(
                        loading = false,
                        message = app.getString(R.string.logcat_observe_failed),
                    )
                }
            }
        }
    }

    fun stopStreaming() {
        streamingJob?.cancel()
        streamingJob = null
        unbindLogcatService()
        app.stopService(LogcatService::class.intent)
    }

    fun deleteFile(file: LogFile) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching { app.logsDir.resolve(file.fileName).delete() }
            }
            _state.update { it.copy(deleted = true) }
        }
    }

    fun export(uri: Uri) {
        val file = currentFile ?: return
        if (_state.value.exporting) return

        val messages = _state.value.messages.map { it.message }

        viewModelScope.launch {
            _state.update { it.copy(exporting = true, exportProgress = null) }

            try {
                withContext(Dispatchers.IO) {
                    val output = app.contentResolver.openOutputStream(uri)
                        ?: throw IOException("Cannot open output stream")

                    LogcatFilter(OutputStreamWriter(output), app).use { filter ->
                        filter.writeHeader(file.date)
                        messages.forEachIndexed { index, message ->
                            filter.writeMessage(message)
                            if (index % PROGRESS_INTERVAL == 0 || index == messages.lastIndex) {
                                _state.update {
                                    it.copy(
                                        exportProgress = (index + 1).toFloat() / messages.size,
                                    )
                                }
                            }
                        }
                    }
                }

                _state.update {
                    it.copy(
                        exporting = false,
                        exportProgress = null,
                        message = app.getString(R.string.logcat_exported),
                    )
                }
            } catch (e: Exception) {
                Log.e("Fail to export log file ${file.fileName}: ${e.message}", e)
                val reason = e.message
                _state.update {
                    it.copy(
                        exporting = false,
                        exportProgress = null,
                        message = if (reason.isNullOrBlank()) {
                            app.getString(R.string.logcat_export_failed)
                        } else {
                            app.getString(R.string.logcat_export_failed_reason, reason)
                        },
                    )
                }
            }
        }
    }

    fun copyMessage(message: LogMessage) {
        val clipboard = app.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText("log_message", message.message))
        _state.update { it.copy(message = app.getString(R.string.logcat_copied)) }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    override fun onCleared() {
        streamingJob?.cancel()
        streamingJob = null
        unbindLogcatService()
        super.onCleared()
    }

    private suspend fun bindLogcatService(): LogcatService = suspendCancellableCoroutine { continuation ->
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                val service = binder?.queryLocalInterface("") as? LogcatService
                if (service == null) {
                    continuation.resumeWithException(
                        IllegalStateException("LogcatService unavailable"),
                    )
                    return
                }
                serviceConnection = this
                continuation.resume(service)
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                serviceConnection = null
            }
        }

        app.bindService(LogcatService::class.intent, connection, Context.BIND_AUTO_CREATE)

        continuation.invokeOnCancellation {
            runCatching { app.unbindService(connection) }
            if (serviceConnection === connection) {
                serviceConnection = null
            }
        }
    }

    private fun unbindLogcatService() {
        val connection = serviceConnection ?: return
        serviceConnection = null
        runCatching { app.unbindService(connection) }
    }

    companion object {
        private const val SNAPSHOT_INTERVAL_MS = 500L
        private const val PROGRESS_INTERVAL = 16
    }
}
