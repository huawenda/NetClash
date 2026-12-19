package com.github.kr328.clash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.github.kr328.clash.common.util.uuid
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.ui.properties.PropertiesRoute
import com.github.kr328.clash.ui.theme.NetClashTheme

class PropertiesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        val profileUuid = intent.uuid
        if (profileUuid == null) {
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
                PropertiesRoute(
                    uuid = profileUuid,
                    onExit = { finish() },
                    onSaved = {
                        setResult(RESULT_OK)
                        finish()
                    },
                )
            }
        }
    }
}
