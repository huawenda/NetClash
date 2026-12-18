package com.github.kr328.clash.ui.icons

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection

/**
 * 方向性图标的 RTL 镜像包装：Material Symbols 矢量 XML 没有 RTL 变体，
 * 统一在 RTL 布局下水平翻转。
 */
@Composable
internal fun AutoMirroredIcon(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val resolvedTint = if (tint == Color.Unspecified) LocalContentColor.current else tint
    Icon(
        painter = painterResource(resId),
        contentDescription = contentDescription,
        modifier = modifier.scale(
            scaleX = if (isRtl) -1f else 1f,
            scaleY = 1f,
        ),
        tint = resolvedTint,
    )
}
