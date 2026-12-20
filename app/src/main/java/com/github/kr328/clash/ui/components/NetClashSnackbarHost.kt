package com.github.kr328.clash.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashSpacing

/**
 * NetClash 风格提示条：浮动圆角卡片，与底部导航/弹窗同一套材质。
 */
@Composable
internal fun NetClashSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val reduced = LocalReducedMotion.current

    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { data ->
        val visibleState = remember {
            MutableTransitionState(false).apply { targetState = true }
        }
        AnimatedVisibility(
            visibleState = visibleState,
            enter = if (reduced) {
                fadeIn(tween(80))
            } else {
                fadeIn(tween(NetClashDuration.Short, easing = NetClashEasing.Standard)) +
                    slideInVertically(
                        animationSpec = tween(
                            NetClashDuration.Short,
                            easing = NetClashEasing.EmphasizedDecelerate,
                        ),
                        initialOffsetY = { it / 2 },
                    )
            },
        ) {
            FloatingSurface(
                modifier = Modifier.widthIn(max = 340.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Box(
                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = NetClashSpacing.md,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
