package com.github.kr328.clash.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens

/**
 * 统一的 Telegram 风格对话框：白色卡片、主色文字按钮。
 */
@Composable
internal fun NetClashDialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    content: (@Composable () -> Unit)? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    destructive: Boolean = false,
    showDismiss: Boolean = true,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val palette = NetClashPalette.current

    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = NetClashShapeTokens.dialog,
        containerColor = palette.surfaceCard,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        tonalElevation = 0.dp,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
            )
        },
        text = when {
            content != null -> content
            message != null -> {
                {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                    )
                }
            }

            else -> null
        },
        confirmButton = {
            if (confirmText != null && onConfirm != null) {
                TextButton(
                    onClick = onConfirm,
                    enabled = confirmEnabled,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (destructive) palette.error else palette.accentText,
                        disabledContentColor = palette.textSecondary.copy(alpha = 0.4f),
                    ),
                ) {
                    Text(
                        text = confirmText,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
        dismissButton = if (showDismiss) {
            {
                TextButton(
                    onClick = onDismiss ?: onDismissRequest,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = palette.textSecondary,
                    ),
                ) {
                    Text(
                        text = dismissText ?: stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        } else {
            null
        },
    )
}
