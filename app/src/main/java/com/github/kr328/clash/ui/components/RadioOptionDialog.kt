package com.github.kr328.clash.ui.components

import androidx.compose.foundation.layout.Column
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
    NetClashDialog(
        title = title,
        onDismissRequest = onDismiss,
        onDismiss = onDismiss,
        contentBleed = true,
        content = {
            Column {
                options.forEach { (value, label) ->
                    NetClashDialogOptionRow(
                        text = label,
                        selected = current == value,
                        onClick = { onSelect(value) },
                    )
                }
            }
        },
    )
}
