package com.github.kr328.clash

import android.app.ActivityManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.ui.NetClashApp
import com.github.kr328.clash.ui.theme.NetClashTheme

class ComposeMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            getSystemService(ActivityManager::class.java)?.appTasks?.forEach { task ->
                task.setExcludeFromRecents(UiStore(this).hideFromRecents)
            }
        }
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            var darkMode by remember { mutableStateOf(UiStore(context).darkMode) }
            val darkTheme = when (darkMode) {
                DarkMode.Auto -> isSystemInDarkTheme()
                DarkMode.ForceLight -> false
                DarkMode.ForceDark -> true
            }
            NetClashTheme(darkTheme = darkTheme) {
                NetClashApp(onDarkModeChange = { darkMode = it })
            }
        }
    }
}
