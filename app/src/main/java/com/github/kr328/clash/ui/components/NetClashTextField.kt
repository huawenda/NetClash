package com.github.kr328.clash.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.ui.theme.NetClashPalette
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults

/**
 * 弹窗内统一输入框：直接复用 Miuix TextField，配色映射到 NetClash 语义色。
 * 保留 [label]/[placeholder]/[supportingText]/[isError] 等调用方参数，避免改动所有表单页。
 */
@Composable
internal fun NetClashTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    enabled: Boolean = true,
) {
    val palette = NetClashPalette.current
    val colors = TextFieldDefaults.textFieldColors(
        backgroundColor = palette.surfaceCanvas,
        labelColor = if (isError) palette.error else palette.textSecondary,
        borderColor = if (isError) palette.error else palette.accent,
    )
    val fieldLabel = label ?: placeholder.orEmpty()

    Column(modifier = modifier) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            colors = colors,
            label = fieldLabel,
            useLabelAsPlaceholder = label == null && placeholder != null,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
        )
        if (supportingText != null) {
            Text(
                text = supportingText,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) palette.error else palette.textSecondary,
            )
        }
    }
}
