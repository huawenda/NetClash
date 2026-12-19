package com.github.kr328.clash.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens

/** 统一风格的圆角输入框。 */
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

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        isError = isError,
        shape = NetClashShapeTokens.themePreview,
        textStyle = MaterialTheme.typography.bodyLarge,
        label = label?.let {
            {
                Text(
                    text = it,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        placeholder = placeholder?.let {
            {
                Text(
                    text = it,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        supportingText = supportingText?.let {
            {
                Text(text = it)
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
            disabledTextColor = palette.textSecondary,
            focusedContainerColor = palette.surfaceCard,
            unfocusedContainerColor = palette.surfaceCard,
            disabledContainerColor = palette.surfaceCard,
            cursorColor = palette.accent,
            focusedBorderColor = palette.accent,
            unfocusedBorderColor = palette.textSecondary.copy(alpha = 0.35f),
            disabledBorderColor = palette.divider,
            errorBorderColor = palette.error,
            focusedLabelColor = palette.accentText,
            unfocusedLabelColor = palette.textSecondary,
            errorLabelColor = palette.error,
            focusedPlaceholderColor = palette.textSecondary,
            unfocusedPlaceholderColor = palette.textSecondary,
            errorSupportingTextColor = palette.error,
            focusedSupportingTextColor = palette.textSecondary,
            unfocusedSupportingTextColor = palette.textSecondary,
        ),
    )
}
