package com.github.kr328.clash.ui.components.motion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing

/**
 * 悬浮按钮 / 胶囊 / 导航项的按压缩放。
 * 行、卡片不使用该修饰符（依赖默认 bounded ripple）。
 */
@Composable
fun Modifier.netClashPressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    includeHover: Boolean = false,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val reduced = LocalReducedMotion.current
    val active = (pressed || (includeHover && hovered)) && enabled && !reduced
    val scale by animateFloatAsState(
        targetValue = if (active) pressedScale else 1f,
        animationSpec = tween(
            durationMillis = if (active) NetClashDuration.PressIn else NetClashDuration.PressOut,
            easing = NetClashEasing.Standard,
        ),
        label = "netClashPressScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
