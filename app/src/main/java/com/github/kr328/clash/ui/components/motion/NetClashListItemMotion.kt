package com.github.kr328.clash.ui.components.motion

import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashMotion

/**
 * 列表项增删/重排预设。
 *
 * @param placementOnly true 时只做位置平滑，不淡入/淡出（排序/筛选场景）。
 */
@Composable
fun LazyItemScope.netClashAnimateItem(
    enabled: Boolean = true,
    placementOnly: Boolean = false,
): Modifier {
    val reduced = LocalReducedMotion.current
    if (!enabled || reduced) return Modifier
    return Modifier.animateItem(
        fadeInSpec = if (placementOnly) {
            null
        } else {
            tween(NetClashDuration.Short, easing = NetClashEasing.Standard)
        },
        placementSpec = NetClashMotion.defaultSpatialSpec(),
        fadeOutSpec = if (placementOnly) {
            null
        } else {
            tween(NetClashDuration.Short, easing = NetClashEasing.Standard)
        },
    )
}

@Composable
fun LazyGridItemScope.netClashAnimateItem(
    enabled: Boolean = true,
    placementOnly: Boolean = false,
): Modifier {
    val reduced = LocalReducedMotion.current
    if (!enabled || reduced) return Modifier
    return Modifier.animateItem(
        fadeInSpec = if (placementOnly) {
            null
        } else {
            tween(NetClashDuration.Short, easing = NetClashEasing.Standard)
        },
        placementSpec = NetClashMotion.defaultSpatialSpec(),
        fadeOutSpec = if (placementOnly) {
            null
        } else {
            tween(NetClashDuration.Short, easing = NetClashEasing.Standard)
        },
    )
}
