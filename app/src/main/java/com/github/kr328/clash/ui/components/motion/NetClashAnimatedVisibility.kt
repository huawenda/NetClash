package com.github.kr328.clash.ui.components.motion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing

/** 单行/单字段展开收起预设：搜索栏、错误文案、进度条。 */
@Composable
fun NetClashExpandVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    label: String = "netClashExpandVisibility",
    content: @Composable () -> Unit,
) {
    val reduced = LocalReducedMotion.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduced) {
            fadeIn(tween(80))
        } else {
            fadeIn(tween(NetClashDuration.Medium, easing = NetClashEasing.Standard)) +
                expandVertically(
                    animationSpec = tween(
                        NetClashDuration.Medium,
                        easing = NetClashEasing.EmphasizedDecelerate,
                    ),
                )
        },
        exit = if (reduced) {
            fadeOut(tween(80))
        } else {
            fadeOut(tween(NetClashDuration.PressOut, easing = NetClashEasing.Standard)) +
                shrinkVertically(
                    animationSpec = tween(
                        NetClashDuration.PressOut,
                        easing = NetClashEasing.EmphasizedAccelerate,
                    ),
                )
        },
        label = label,
    ) {
        content()
    }
}

/** 仅淡入淡出预设（不改变布局）。 */
@Composable
fun NetClashFadeVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    enterMillis: Int = NetClashDuration.Short,
    exitMillis: Int = NetClashDuration.PressOut,
    label: String = "netClashFadeVisibility",
    content: @Composable () -> Unit,
) {
    val reduced = LocalReducedMotion.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(enterMillis, easing = NetClashEasing.Standard)),
        exit = fadeOut(tween(exitMillis, easing = NetClashEasing.Standard)),
        label = label,
    ) {
        content()
    }
}

/** 条件挂载型遮罩（如 CreatingOverlay / ProcessingOverlay）的入场淡入 + 缩放。 */
@Composable
fun NetClashMountFade(
    modifier: Modifier = Modifier,
    label: String = "netClashMountFade",
    content: @Composable () -> Unit,
) {
    val reduced = LocalReducedMotion.current
    val state = remember {
        MutableTransitionState(false).apply { targetState = true }
    }
    AnimatedVisibility(
        visibleState = state,
        modifier = modifier,
        enter = if (reduced) {
            fadeIn(tween(80))
        } else {
            fadeIn(tween(NetClashDuration.Short, easing = NetClashEasing.Standard)) +
                scaleIn(
                    initialScale = 0.96f,
                    animationSpec = tween(
                        NetClashDuration.Short + 20,
                        easing = NetClashEasing.EmphasizedDecelerate,
                    ),
                )
        },
        label = label,
    ) {
        content()
    }
}
