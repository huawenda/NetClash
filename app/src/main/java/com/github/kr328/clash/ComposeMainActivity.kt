package com.github.kr328.clash

import android.Manifest
import android.app.ActivityManager
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.view.WindowCompat
import com.github.kr328.clash.common.constants.Intents
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.ui.NetClashApp
import com.github.kr328.clash.ui.miuix.MiuixProbeScreen
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashTheme
import kotlinx.coroutines.delay
import com.github.kr328.clash.design.R as DesignR

class ComposeMainActivity : ComponentActivity() {
    private var themeSnapshot by mutableStateOf<ImageBitmap?>(null)
    private var snapshotAlpha by mutableStateOf(1f)
    private var snapshotVersion by mutableStateOf(0)
    private var lastSystemNight: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lastSystemNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        requestNotificationPermissionIfNeeded()
        runCatching {
            getSystemService(ActivityManager::class.java)?.appTasks?.forEach { task ->
                task.setExcludeFromRecents(UiStore(this).hideFromRecents)
            }
        }
        setupShortcuts()
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val rootView = LocalView.current
            var darkMode by remember { mutableStateOf(UiStore(context).darkMode) }
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (darkMode) {
                DarkMode.Auto -> systemDark
                DarkMode.ForceLight -> false
                DarkMode.ForceDark -> true
            }

            // 状态栏/导航栏图标与页面主题保持一致（暗色主题用亮色图标）
            SideEffect {
                WindowCompat.getInsetsController(
                    this@ComposeMainActivity.window,
                    rootView,
                ).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            // 临时 Miuix 验证入口：--ez miuix_probe true
            if (intent?.getBooleanExtra("miuix_probe", false) == true) {
                MiuixProbeScreen(onBack = { finish() })
                return@setContent
            }

            NetClashTheme(darkTheme = darkTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    NetClashApp(
                        onDarkModeChange = { mode ->
                            val nextDark = when (mode) {
                                DarkMode.Auto -> systemDark
                                DarkMode.ForceLight -> false
                                DarkMode.ForceDark -> true
                            }
                            if (nextDark != darkTheme && animationsEnabled()) {
                                captureViewSnapshot(rootView)?.let { bitmap ->
                                    themeSnapshot = bitmap
                                    snapshotAlpha = 1f
                                    snapshotVersion += 1
                                }
                            }
                            darkMode = mode
                        },
                    )

                    val snapshot = themeSnapshot
                    if (snapshot != null) {
                        val alpha by animateFloatAsState(
                            targetValue = snapshotAlpha,
                            animationSpec = tween(
                                NetClashDuration.Theme,
                                easing = NetClashEasing.Standard,
                            ),
                            label = "themeSnapshotAlpha",
                        )
                        LaunchedEffect(snapshotVersion) {
                            snapshotAlpha = 0f
                            delay((NetClashDuration.Theme + 30).toLong())
                            themeSnapshot = null
                        }
                        Image(
                            bitmap = snapshot,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { this.alpha = alpha },
                            contentScale = ContentScale.FillBounds,
                        )
                    }
                }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val night = (newConfig.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val changed = night != lastSystemNight
        lastSystemNight = night
        if (changed && UiStore(this).darkMode == DarkMode.Auto && animationsEnabled()) {
            captureViewSnapshot(window.decorView)?.let { bitmap ->
                themeSnapshot = bitmap
                snapshotAlpha = 1f
                snapshotVersion += 1
            }
        }
    }

    private fun animationsEnabled(): Boolean = runCatching {
        Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) > 0f
    }.getOrDefault(true)

    private fun captureViewSnapshot(view: View): ImageBitmap? = runCatching {
        val width = view.width
        val height = view.height
        if (width <= 0 || height <= 0) return@runCatching null
        val bitmap = Bitmap.createBitmap(
            width / 2,
            height / 2,
            Bitmap.Config.ARGB_8888,
        )
        val canvas = Canvas(bitmap)
        canvas.scale(0.5f, 0.5f)
        view.draw(canvas)
        bitmap.asImageBitmap()
    }.getOrNull()

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val launcher = registerForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) {}
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun setupShortcuts() {
        if (UiStore(this).hideAppIcon) return

        val flags = Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
            Intent.FLAG_ACTIVITY_NO_ANIMATION

        val toggle = ShortcutInfoCompat.Builder(this, "toggle_clash")
            .setShortLabel(getString(DesignR.string.shortcut_toggle_short))
            .setLongLabel(getString(DesignR.string.shortcut_toggle_long))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_all))
            .setIntent(
                Intent(Intents.ACTION_TOGGLE_CLASH)
                    .setClassName(this, ExternalControlActivity::class.java.name)
                    .addFlags(flags),
            )
            .setRank(0)
            .build()

        val start = ShortcutInfoCompat.Builder(this, "start_clash")
            .setShortLabel(getString(DesignR.string.shortcut_start_short))
            .setLongLabel(getString(DesignR.string.shortcut_start_long))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_on))
            .setIntent(
                Intent(Intents.ACTION_START_CLASH)
                    .setClassName(this, ExternalControlActivity::class.java.name)
                    .addFlags(flags),
            )
            .setRank(1)
            .build()

        val stop = ShortcutInfoCompat.Builder(this, "stop_clash")
            .setShortLabel(getString(DesignR.string.shortcut_stop_short))
            .setLongLabel(getString(DesignR.string.shortcut_stop_long))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_off))
            .setIntent(
                Intent(Intents.ACTION_STOP_CLASH)
                    .setClassName(this, ExternalControlActivity::class.java.name)
                    .addFlags(flags),
            )
            .setRank(2)
            .build()

        ShortcutManagerCompat.setDynamicShortcuts(this, listOf(toggle, start, stop))
    }
}
