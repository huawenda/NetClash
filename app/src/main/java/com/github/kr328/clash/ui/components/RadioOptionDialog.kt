package com.github.kr328.clash.ui.components

import androidx.compose.runtime.Composable

/** 单选弹窗：用于设置项与覆写项的选择。 */
@Composable
internal fun <T> RadioOptionDialog(
    title: String,
    options: List<Pair<T, String>>,
    current: T,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit,
) {
    NetClashOptionDialog(
        title = title,
        options = options,
        selected = current,
        onDismissRequest = onDismiss,
        onSelect = onSelect,
    )
}
