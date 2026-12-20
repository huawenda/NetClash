package com.github.kr328.clash.ui.theme

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

val LocalIsDarkTheme = staticCompositionLocalOf { false }
val LocalNetClashColors = staticCompositionLocalOf { NetClashLightColors }

@Composable
private fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun read(): Boolean = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }.getOrDefault(false)

    var reduced by remember { mutableStateOf(read()) }
    DisposableEffect(context, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                reduced = read()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    return reduced
}

object NetClashPalette {
    val current: NetClashColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNetClashColors.current
}

/**
 * 应用主题：NetClash 配色 / 字阶 / 形状。
 *
 * material3 1.4.0 的 `MaterialExpressiveTheme` 与 `MotionScheme` 仍是 internal，
 * 这里使用标准 `MaterialTheme`，动效规格由 `NetClashMotion` 提供。
 */
@Composable
fun NetClashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) NetClashDarkColors else NetClashLightColors
    val reducedMotion = rememberReducedMotion()

    MaterialTheme(
        colorScheme = if (darkTheme) NetClashDarkColorScheme else NetClashLightColorScheme,
        typography = NetClashTypography,
        shapes = NetClashShapes,
    ) {
        CompositionLocalProvider(
            LocalIsDarkTheme provides darkTheme,
            LocalNetClashColors provides palette,
            LocalReducedMotion provides reducedMotion,
            content = content,
        )
    }
}
