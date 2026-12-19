package com.github.kr328.clash.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens

/**
 * 统一 Telegram 风格弹窗：
 * - 20dp 圆角白卡、最大宽 340dp、无阴影
 * - 标题居中，说明居中，内容区默认左右 20dp 内边距（列表类可用 [contentBleed] 铺满）
 * - 底部操作栏整宽分栏，顶部与栏间 1dp 分隔线，文字 16sp SemiBold
 * - 卡片内容超出屏幕时可内部滚动，键盘弹出时整体上移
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
    contentBleed: Boolean = false,
) {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current
    val view = LocalView.current
    val hasConfirm = confirmText != null && onConfirm != null
    val hasDismiss = showDismiss
    val hasActions = hasConfirm || hasDismiss

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.setDimAmount(0f)
        }
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = if (isDark) 0.56f else 0.42f),
                    )
                    .pointerInput(onDismissRequest) {
                        detectTapGestures(onTap = { onDismissRequest() })
                    },
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .systemBarsPadding()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = modifier
                        .widthIn(max = 340.dp)
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectTapGestures { }
                        },
                    shape = NetClashShapeTokens.dialog,
                    color = palette.surfaceCard,
                    contentColor = palette.textPrimary,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Spacer(Modifier.height(22.dp))
                        Text(
                            text = title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                        if (!message.isNullOrEmpty()) {
                            Spacer(Modifier.height(if (content != null) 8.dp else 10.dp))
                            Text(
                                text = message,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                        if (content != null) {
                            Spacer(Modifier.height(if (message.isNullOrEmpty()) 18.dp else 16.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (contentBleed) {
                                            Modifier
                                        } else {
                                            Modifier.padding(horizontal = 20.dp)
                                        },
                                    ),
                            ) {
                                content()
                            }
                        }
                        if (!contentBleed) {
                            Spacer(Modifier.height(22.dp))
                        }
                        if (hasActions) {
                            NetClashDialogDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                            ) {
                                if (hasDismiss) {
                                    NetClashDialogButton(
                                        text = dismissText ?: stringResource(R.string.action_cancel),
                                        enabled = true,
                                        onClick = onDismiss ?: onDismissRequest,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (hasDismiss && hasConfirm) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .fillMaxHeight()
                                            .background(palette.divider),
                                    )
                                }
                                if (hasConfirm) {
                                    NetClashDialogButton(
                                        text = confirmText.orEmpty(),
                                        enabled = confirmEnabled,
                                        destructive = destructive,
                                        onClick = onConfirm ?: {},
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NetClashDialogButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    val palette = NetClashPalette.current
    val contentColor = when {
        !enabled -> palette.textSecondary.copy(alpha = 0.38f)
        destructive -> palette.error
        else -> palette.accentText
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun NetClashDialogDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(NetClashPalette.current.divider),
    )
}

/** 弹窗内容中的整行文字操作（如“添加方式”列表），通常配合 `contentBleed = true` 使用。 */
@Composable
internal fun NetClashDialogActionRow(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    val palette = NetClashPalette.current
    val contentColor = when {
        !enabled -> palette.textSecondary.copy(alpha = 0.38f)
        destructive -> palette.error
        else -> palette.accentText
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = contentColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

/** 弹窗内容中的单选项行，配合 `contentBleed = true` 使用。 */
@Composable
internal fun NetClashDialogOptionRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = NetClashPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        NetClashRadioIndicator(
            selected = selected,
            enabled = enabled,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) {
                palette.textPrimary
            } else {
                palette.textPrimary.copy(alpha = 0.38f)
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun NetClashRadioIndicator(
    selected: Boolean,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val alpha = if (enabled) 1f else 0.38f

    Canvas(modifier = modifier.size(22.dp)) {
        val radius = size.minDimension / 2f
        if (selected) {
            drawCircle(
                color = palette.accent.copy(alpha = alpha),
                radius = radius,
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = radius * 0.32f,
            )
        } else {
            drawCircle(
                color = palette.controlOff.copy(alpha = alpha),
                radius = radius - 0.8.dp.toPx(),
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }
    }
}

/** 忙碌弹窗：与普通弹窗同一圆角/底色，无操作按钮，禁止返回与点击外部关闭。 */
@Composable
internal fun NetClashBusyDialog(text: String) {
    val palette = NetClashPalette.current

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Surface(
            modifier = Modifier.widthIn(min = 240.dp, max = 280.dp),
            shape = NetClashShapeTokens.dialog,
            color = palette.surfaceCard,
            contentColor = palette.textPrimary,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = palette.accent,
                    strokeWidth = 2.5.dp,
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
