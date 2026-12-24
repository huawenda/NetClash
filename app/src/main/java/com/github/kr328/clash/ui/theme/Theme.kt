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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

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
/** 将 NetClash 语义色映射到 Miuix 配色，使 Miuix 组件与现有页面共用同一套颜色。 */
private fun miuixLightColors(p: NetClashColors) = lightColorScheme(
    primary = p.accent,
    onPrimary = Color.White,
    primaryVariant = p.accent,
    onPrimaryVariant = p.accentText,
    primaryContainer = p.accent,
    onPrimaryContainer = Color.White,
    secondary = p.surfaceCanvas,
    onSecondary = p.textPrimary,
    secondaryContainer = p.surfaceCanvas,
    onSecondaryContainer = p.textPrimary,
    secondaryContainerVariant = p.surfaceCanvas,
    tertiaryContainer = p.surfaceSelected,
    onTertiaryContainer = p.accentStrong,
    background = p.surfaceCanvas,
    onBackground = p.textPrimary,
    surface = p.surfaceCanvas,
    onSurface = p.textPrimary,
    surfaceVariant = p.surfaceCard,
    onSurfaceSecondary = p.textSecondary,
    surfaceContainer = p.surfaceCard,
    onSurfaceContainer = p.textPrimary,
    onSurfaceContainerVariant = p.textSecondary,
    surfaceContainerHigh = p.surfaceCanvas,
    surfaceContainerHighest = p.divider,
    outline = p.controlOff,
    dividerLine = p.divider,
    error = p.error,
    onError = Color.White,
    errorContainer = p.surfaceCard,
    onErrorContainer = p.error,
    windowDimming = Color(0xFF0B1524).copy(alpha = 0.38f),
)

private fun miuixDarkColors(p: NetClashColors) = darkColorScheme(
    primary = p.accent,
    onPrimary = Color.White,
    primaryVariant = p.accent,
    onPrimaryVariant = p.accentText,
    primaryContainer = p.accent,
    onPrimaryContainer = Color.White,
    secondary = p.surfaceCanvas,
    onSecondary = p.textPrimary,
    secondaryContainer = p.surfaceCanvas,
    onSecondaryContainer = p.textPrimary,
    secondaryContainerVariant = p.surfaceFloating,
    tertiaryContainer = p.surfaceSelected,
    onTertiaryContainer = p.accentStrong,
    background = p.surfaceCanvas,
    onBackground = p.textPrimary,
    surface = p.surfaceCanvas,
    onSurface = p.textPrimary,
    surfaceVariant = p.surfaceCard,
    onSurfaceSecondary = p.textSecondary,
    surfaceContainer = p.surfaceCard,
    onSurfaceContainer = p.textPrimary,
    onSurfaceContainerVariant = p.textSecondary,
    surfaceContainerHigh = p.surfaceFloating,
    surfaceContainerHighest = p.divider,
    outline = p.controlOff,
    dividerLine = p.divider,
    error = p.error,
    onError = Color.White,
    errorContainer = p.surfaceCard,
    onErrorContainer = p.error,
    windowDimming = Color(0xFF04080E).copy(alpha = 0.62f),
)

@Composable
fun NetClashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) NetClashDarkColors else NetClashLightColors
    val reducedMotion = rememberReducedMotion()
    val controller = remember(darkTheme) {
        ThemeController(
            ColorSchemeMode.System,
            isDark = darkTheme,
            lightColors = miuixLightColors(NetClashLightColors),
            darkColors = miuixDarkColors(NetClashDarkColors),
        )
    }

    val miuixTextStyles = MiuixTheme.textStyles.copy(
        paragraph = NetClashTypography.bodyLarge,
        body1 = NetClashTypography.bodyLarge,
        body2 = NetClashTypography.bodyMedium,
        button = NetClashTypography.labelLarge,
        footnote1 = NetClashTypography.bodySmall,
        headline1 = NetClashTypography.titleMedium,
        headline2 = NetClashTypography.titleSmall,
        subtitle = NetClashTypography.titleMedium,
    )

    MiuixTheme(controller = controller, textStyles = miuixTextStyles) {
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
}
