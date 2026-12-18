package com.github.kr328.clash.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalIsDarkTheme = staticCompositionLocalOf { false }

/**
 * 应用主题：M3E 配色 / 字阶 / 形状。
 *
 * material3 1.4.0 的 `MaterialExpressiveTheme` 与 `MotionScheme` 仍是 internal，
 * 这里使用标准 `MaterialTheme`，动效规格由 `NetClashMotion` 提供。
 */
@Composable
fun NetClashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) NetClashDarkColorScheme else NetClashLightColorScheme,
        typography = NetClashTypography,
        shapes = NetClashShapes,
    ) {
        CompositionLocalProvider(LocalIsDarkTheme provides darkTheme, content = content)
    }
}
