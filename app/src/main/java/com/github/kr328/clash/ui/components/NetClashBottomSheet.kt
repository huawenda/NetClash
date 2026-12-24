package com.github.kr328.clash.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.kr328.clash.ui.theme.NetClashPalette
import top.yukonga.miuix.kmp.window.WindowBottomSheet

/**
 * NetClash 底部抽屉：复用 Miuix WindowBottomSheet 的贴底材质、拖拽关闭与动效。
 * 必须传 onDismissRequest（返回/拖拽/点外部关闭只回调它）；若只传 onDismissFinished，
 * 调用方不会移除本组件，Dialog 窗口会残留并拦截后续触摸。
 */
@Composable
internal fun NetClashBottomSheet(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = NetClashPalette.current
    WindowBottomSheet(
        show = true,
        title = title,
        backgroundColor = palette.surfaceCard,
        dragHandleColor = palette.divider,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            content()
        }
    }
}
