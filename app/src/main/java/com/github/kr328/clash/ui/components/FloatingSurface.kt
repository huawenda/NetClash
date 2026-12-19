package com.github.kr328.clash.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.NetClashPalette

@Composable
internal fun FloatingSurface(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current
    val shadowColor = if (isDark) {
        Color.Black.copy(alpha = 0.48f)
    } else {
        Color(0xFF1A1D21).copy(alpha = 0.16f)
    }
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        Color.White
    }

    Surface(
        modifier = modifier.shadow(
            elevation = 10.dp,
            shape = shape,
            clip = false,
            ambientColor = shadowColor,
            spotColor = shadowColor,
        ),
        shape = shape,
        color = palette.surfaceFloating,
        contentColor = palette.textPrimary,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, borderColor),
        content = content,
    )
}
