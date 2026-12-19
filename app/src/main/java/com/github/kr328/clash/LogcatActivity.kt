package com.github.kr328.clash

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.github.kr328.clash.common.util.fileName
import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.model.LogFile
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.ui.logs.LogcatRoute
import com.github.kr328.clash.ui.logs.LogcatViewModel
import com.github.kr328.clash.ui.theme.NetClashTheme

class LogcatActivity : ComponentActivity() {
    private val viewModel: LogcatViewModel by viewModels()

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        if (uri != null) {
            viewModel.export(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val fileName = intent.fileName
        val file = fileName?.let { LogFile.parseFromFileName(it) }

        if (fileName != null && file == null) {
            Toast.makeText(this, R.string.logcat_invalid_file, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val darkMode = remember { UiStore(context).darkMode }
            val darkTheme = when (darkMode) {
                DarkMode.Auto -> isSystemInDarkTheme()
                DarkMode.ForceLight -> false
                DarkMode.ForceDark -> true
            }
            NetClashTheme(darkTheme = darkTheme) {
                LogcatRoute(
                    file = file,
                    onBack = { finish() },
                    onStopRecording = {
                        viewModel.stopStreaming()
                        startActivity(LogsActivity::class.intent)
                        finish()
                    },
                    onExport = { name -> exportLauncher.launch(name) },
                    viewModel = viewModel,
                )
            }
        }
    }
}
