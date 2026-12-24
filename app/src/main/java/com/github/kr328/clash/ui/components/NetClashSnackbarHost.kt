package com.github.kr328.clash.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState

/** NetClash 提示条：复用 Miuix SnackbarHost 的材质、动效与手势关闭。 */
@Composable
internal fun NetClashSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        state = hostState,
        modifier = modifier,
    )
}
