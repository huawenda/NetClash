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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.icons.AutoMirroredIcon
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.LocalReducedMotion
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val DialogHorizontalPadding = 20.dp
private val DialogMaxWidth = 340.dp
private val DialogOuterPadding = 28.dp

/**
 * NetClash 弹窗体系（3 种类型）：
 * - [NetClashOptionDialog]：单选列表弹窗（选项列表 + 右侧单选圈，无底部按钮）
 * - [NetClashFormDialog]：输入/表单弹窗（下划线输入框 + 主色/中性纵向胶囊按钮）
 * - [NetClashConfirmDialog]：二次确认弹窗（居中标题与说明 + 中性胶囊按钮，破坏性操作为红字）
 * - [NetClashActionDialog]：操作列表弹窗（列表行 + 右侧箭头，无底部按钮）
 */
@Composable
internal fun <T> NetClashOptionDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onDismissRequest: () -> Unit,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = NetClashPalette.current
    val controller = rememberDialogController()

    NetClashDialogCard(
        title = title,
        onDismissRequest = { controller.close(onDismissRequest) },
        visible = controller.visible,
        modifier = modifier,
    ) {
        Spacer(Modifier.height(16.dp))
        options.forEachIndexed { index, (value, label) ->
            if (index > 0) {
                NetClashDialogDivider(
                    modifier = Modifier.padding(start = DialogHorizontalPadding),
                )
            }
            val isSelected = value == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { controller.close { onSelect(value) } },
                    )
                    .padding(horizontal = DialogHorizontalPadding, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) {
                        palette.textPrimary
                    } else {
                        palette.textPrimary.copy(alpha = 0.38f)
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(12.dp))
                NetClashRadioIndicator(
                    selected = isSelected,
                    enabled = enabled,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

/** 操作列表弹窗：标题 + 若干整行操作（右侧箭头），默认无底部取消按钮（点击外部/返回关闭）。 */
@Composable
internal fun NetClashActionDialog(
    title: String,
    actions: List<NetClashDialogAction>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = NetClashPalette.current
    val controller = rememberDialogController()

    NetClashDialogCard(
        title = title,
        onDismissRequest = { controller.close(onDismissRequest) },
        visible = controller.visible,
        modifier = modifier,
    ) {
        Spacer(Modifier.height(14.dp))
        actions.forEachIndexed { index, action ->
            if (index > 0) {
                NetClashDialogDivider(
                    modifier = Modifier.padding(start = DialogHorizontalPadding),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClick = { controller.close(action.onClick) },
                    )
                    .padding(horizontal = DialogHorizontalPadding, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = action.label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) {
                        palette.textPrimary
                    } else {
                        palette.textPrimary.copy(alpha = 0.38f)
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(12.dp))
                AutoMirroredIcon(
                    resId = R.drawable.ic_chevron_right,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (enabled) {
                        palette.textSecondary
                    } else {
                        palette.textSecondary.copy(alpha = 0.38f)
                    },
                )
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
internal fun NetClashFormDialog(
    title: String,
    onDismissRequest: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    onDismiss: (() -> Unit)? = null,
    dismissText: String? = null,
    content: @Composable () -> Unit,
) {
    val controller = rememberDialogController()
    NetClashDialogCard(
        title = title,
        onDismissRequest = { controller.close(onDismissRequest) },
        visible = controller.visible,
        modifier = modifier,
    ) {
        Spacer(Modifier.height(18.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DialogHorizontalPadding),
        ) {
            content()
            Spacer(Modifier.height(26.dp))
            NetClashPillButton(
                text = confirmText,
                onClick = { controller.close(onConfirm) },
                enabled = confirmEnabled,
                style = NetClashPillStyle.Primary,
            )
            Spacer(Modifier.height(12.dp))
            NetClashPillButton(
                text = dismissText ?: stringResource(R.string.action_cancel),
                onClick = { controller.close(onDismiss ?: onDismissRequest) },
                style = NetClashPillStyle.Neutral,
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
internal fun NetClashConfirmDialog(
    title: String,
    message: String,
    onDismissRequest: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String? = null,
    destructive: Boolean = false,
    confirmEnabled: Boolean = true,
    onDismiss: (() -> Unit)? = null,
) {
    val palette = NetClashPalette.current
    val controller = rememberDialogController()

    NetClashDialogCard(
        title = title,
        onDismissRequest = { controller.close(onDismissRequest) },
        visible = controller.visible,
        modifier = modifier,
    ) {
        Spacer(Modifier.height(10.dp))
        Text(
            text = message,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DialogHorizontalPadding),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary.copy(alpha = 0.80f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DialogHorizontalPadding),
        ) {
            NetClashPillButton(
                text = confirmText,
                onClick = { controller.close(onConfirm) },
                enabled = confirmEnabled,
                style = if (destructive) {
                    NetClashPillStyle.Destructive
                } else {
                    NetClashPillStyle.AccentOnNeutral
                },
            )
            Spacer(Modifier.height(12.dp))
            NetClashPillButton(
                text = dismissText ?: stringResource(R.string.action_cancel),
                onClick = { controller.close(onDismiss ?: onDismissRequest) },
                style = NetClashPillStyle.Neutral,
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

internal data class NetClashDialogAction(
    val label: String,
    val onClick: () -> Unit,
)

@Composable
private fun rememberDialogController(): NetClashDialogController {
    val scope = rememberCoroutineScope()
    val reduced = LocalReducedMotion.current
    return remember(scope, reduced) {
        NetClashDialogController(
            scope = scope,
            exitDelayMillis = if (reduced) 80L else NetClashDuration.PressOut.toLong(),
        )
    }
}

private class NetClashDialogController(
    private val scope: CoroutineScope,
    private val exitDelayMillis: Long,
) {
    var visible by mutableStateOf(true)
        private set
    private var closing = false

    fun close(after: () -> Unit) {
        if (closing) return
        closing = true
        visible = false
        scope.launch {
            delay(exitDelayMillis)
            after()
        }
    }
}

@Composable
private fun NetClashDialogCard(
    title: String,
    onDismissRequest: () -> Unit,
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current
    val reduced = LocalReducedMotion.current
    val view = LocalView.current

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
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(
                    tween(if (reduced) 80 else NetClashDuration.PressOut, easing = NetClashEasing.Standard),
                ),
                exit = fadeOut(
                    tween(if (reduced) 80 else NetClashDuration.PressOut, easing = NetClashEasing.Standard),
                ),
            ) {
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
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .systemBarsPadding()
                    .padding(horizontal = DialogOuterPadding),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedVisibility(
                    visible = visible,
                    enter = if (reduced) {
                        fadeIn(tween(80))
                    } else {
                        fadeIn(
                            tween(
                                NetClashDuration.Medium,
                                easing = NetClashEasing.EmphasizedDecelerate,
                            ),
                        ) + scaleIn(
                            initialScale = 0.96f,
                            animationSpec = tween(
                                NetClashDuration.Medium,
                                easing = NetClashEasing.EmphasizedDecelerate,
                            ),
                        ) + slideInVertically(
                            animationSpec = tween(
                                NetClashDuration.Medium,
                                easing = NetClashEasing.EmphasizedDecelerate,
                            ),
                            initialOffsetY = { it -> it / 12 },
                        )
                    },
                    exit = if (reduced) {
                        fadeOut(tween(80))
                    } else {
                        fadeOut(
                            tween(NetClashDuration.PressOut, easing = NetClashEasing.Standard),
                        ) + scaleOut(
                            targetScale = 0.98f,
                            animationSpec = tween(
                                NetClashDuration.PressOut,
                                easing = NetClashEasing.EmphasizedAccelerate,
                            ),
                        ) + slideOutVertically(
                            animationSpec = tween(
                                NetClashDuration.PressOut,
                                easing = NetClashEasing.EmphasizedAccelerate,
                            ),
                            targetOffsetY = { it -> it / 12 },
                        )
                    },
                ) {
                Card(
                    modifier = modifier
                        .widthIn(max = DialogMaxWidth)
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectTapGestures { }
                        },
                    shape = NetClashShapeTokens.card,
                    colors = CardDefaults.cardColors(
                        containerColor = palette.surfaceCard,
                        contentColor = palette.textPrimary,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Spacer(Modifier.height(28.dp))
                        Text(
                            text = title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = DialogHorizontalPadding),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                        content()
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun NetClashDialogDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(NetClashPalette.current.divider),
    )
}

private enum class NetClashPillStyle {
    Primary,
    Neutral,
    Destructive,
    AccentOnNeutral,
}

@Composable
private fun NetClashPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: NetClashPillStyle,
) {
    val palette = NetClashPalette.current
    val containerColor: Color
    val contentColor: Color
    when (style) {
        NetClashPillStyle.Primary -> {
            containerColor = if (enabled) palette.accent else palette.accent.copy(alpha = 0.35f)
            contentColor = Color.White
        }

        NetClashPillStyle.Neutral -> {
            containerColor = palette.surfaceCanvas
            contentColor = if (enabled) palette.textPrimary else palette.textSecondary.copy(alpha = 0.38f)
        }

        NetClashPillStyle.Destructive -> {
            containerColor = palette.surfaceCanvas
            contentColor = if (enabled) palette.error else palette.error.copy(alpha = 0.38f)
        }

        NetClashPillStyle.AccentOnNeutral -> {
            containerColor = palette.surfaceCanvas
            contentColor = if (enabled) palette.accentText else palette.textSecondary.copy(alpha = 0.38f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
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
internal fun NetClashRadioIndicator(
    selected: Boolean,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val alpha = if (enabled) 1f else 0.38f

    Canvas(modifier = modifier.size(22.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        val outerRadius = size.minDimension / 2f - strokeWidth / 2f
        val activeColor = palette.accent.copy(alpha = alpha)
        if (selected) {
            drawCircle(
                color = activeColor,
                radius = outerRadius,
                style = Stroke(width = strokeWidth),
            )
            drawCircle(
                color = activeColor,
                radius = outerRadius * 0.52f,
            )
        } else {
            drawCircle(
                color = palette.controlOff.copy(alpha = alpha),
                radius = outerRadius,
                style = Stroke(width = strokeWidth),
            )
        }
    }
}

/** 忙碌弹窗：与大圆角弹窗同一圆角/底色，无操作按钮，禁止返回与点击外部关闭。 */
@Composable
internal fun NetClashBusyDialog(text: String) {
    val palette = NetClashPalette.current
    val reduced = LocalReducedMotion.current
    val contentVisible = remember { MutableTransitionState(false).apply { targetState = true } }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        AnimatedVisibility(
            visibleState = contentVisible,
            enter = if (reduced) {
                fadeIn(tween(80))
            } else {
                fadeIn(
                    tween(
                        NetClashDuration.Short + 20,
                        easing = NetClashEasing.EmphasizedDecelerate,
                    ),
                ) + scaleIn(
                    initialScale = 0.96f,
                    animationSpec = tween(
                        NetClashDuration.Short + 20,
                        easing = NetClashEasing.EmphasizedDecelerate,
                    ),
                )
            },
        ) {
            Card(
                modifier = Modifier.widthIn(min = 220.dp, max = 280.dp),
                shape = NetClashShapeTokens.card,
                colors = CardDefaults.cardColors(
                    containerColor = palette.surfaceCard,
                    contentColor = palette.textPrimary,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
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
                    Crossfade(
                        targetState = text,
                        animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
                        label = "busyDialogText",
                    ) { value ->
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
