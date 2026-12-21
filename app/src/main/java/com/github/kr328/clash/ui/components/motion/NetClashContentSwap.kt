package com.github.kr328.clash.ui.components.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing

/**
 * 通用内容状态切换（加载 / 内容 / 空，或 Tab / 目录切换）。
 *
 * @param direction 0 仅淡入淡出；+1 新内容从前进方向进入；-1 后退方向进入。
 */
@Composable
fun <S> NetClashContentSwap(
    targetState: S,
    modifier: Modifier = Modifier,
    direction: Int = 0,
    enterMillis: Int = NetClashDuration.Short,
    exitMillis: Int = NetClashDuration.PressOut,
    label: String = "netClashContentSwap",
    contentKey: ((S) -> Any)? = null,
    directionProvider: ((initialState: S, targetState: S) -> Int)? = null,
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    val reduced = LocalReducedMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val enterPx = with(androidx.compose.ui.platform.LocalDensity.current) { 12.dp.roundToPx() }
    val exitPx = with(androidx.compose.ui.platform.LocalDensity.current) { 8.dp.roundToPx() }

    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        contentKey = contentKey ?: { it },
        transitionSpec = {
            val rawDirection = directionProvider?.invoke(initialState, targetState) ?: direction
            val sign = when {
                rawDirection == 0 -> 0
                rtl -> -rawDirection
                else -> rawDirection
            }
            if (reduced) {
                ContentTransform(
                    targetContentEnter = EnterTransition.None,
                    initialContentExit = ExitTransition.None,
                )
            } else if (sign == 0) {
                fadeIn(tween(enterMillis, easing = NetClashEasing.Standard)) togetherWith
                    fadeOut(tween(exitMillis, easing = NetClashEasing.Standard))
            } else {
                val enter = slideInHorizontally(
                    animationSpec = tween(enterMillis, easing = NetClashEasing.EmphasizedDecelerate),
                    initialOffsetX = { sign * enterPx },
                ) + fadeIn(tween(enterMillis, easing = NetClashEasing.Standard))
                val exit = slideOutHorizontally(
                    animationSpec = tween(exitMillis, easing = NetClashEasing.EmphasizedAccelerate),
                    targetOffsetX = { -sign * exitPx },
                ) + fadeOut(tween(exitMillis, easing = NetClashEasing.Standard))
                enter togetherWith exit
            }
        },
        label = label,
        content = content,
    )
}
