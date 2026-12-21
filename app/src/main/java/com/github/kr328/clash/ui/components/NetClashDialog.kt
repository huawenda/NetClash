package com.github.kr328.clash.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
private val DialogListRowHeight = 56.dp

/** 列表弹窗行间的极细分隔线（参考系统单选框样式，左右与行内容对齐）。 */
@Composable
private fun DialogListDivider() {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = Modifier
            .padding(horizontal = DialogHorizontalPadding)
            .fillMaxWidth()
            .height(1.dp)
            .background(
                if (isDark) Color.White.copy(alpha = 0.07f) else palette.divider,
            ),
    )
}

/**
 * NetClash 弹窗体系：
 * - [NetClashOptionDialog]：单选列表弹窗（圆角内凹选项行 + 右侧单选圈，无底部按钮）
 * - [NetClashFormDialog]：输入/表单弹窗（填充式圆角输入槽 + 主色/中性纵向胶囊按钮）
 * - [NetClashConfirmDialog]：二次确认弹窗（居中标题与说明 + 胶囊按钮，破坏性操作为实心危险色）
 * - [NetClashActionDialog]：操作列表弹窗（列表行 + 右侧箭头 + 底部取消胶囊）
 * - [NetClashBusyDialog]：忙碌弹窗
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
        showCloseButton = false,
    ) {
        Spacer(Modifier.height(14.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (value, label) ->
                if (index > 0) DialogListDivider()
                val isSelected = value == selected
                val textColor by animateColorAsState(
                    targetValue = if (enabled) palette.textPrimary else palette.textPrimary.copy(alpha = 0.38f),
                    animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
                    label = "dialogOptionRowText",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = DialogListRowHeight)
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
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        ),
                        color = textColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.size(12.dp))
                    NetClashRadioIndicator(
                        selected = isSelected,
                        enabled = enabled,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        NetClashPillButton(
            text = stringResource(R.string.action_cancel),
            onClick = { controller.close(onDismissRequest) },
            modifier = Modifier.padding(horizontal = DialogHorizontalPadding),
            style = NetClashPillStyle.Neutral,
        )
        Spacer(Modifier.height(20.dp))
    }
}

/** 操作列表弹窗：标题 + 若干整行操作（右侧箭头）+ 底部中性取消胶囊（点击外部/返回也可关闭）。 */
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
        showCloseButton = false,
    ) {
        Spacer(Modifier.height(14.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            actions.forEachIndexed { index, action ->
                if (index > 0) DialogListDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = DialogListRowHeight)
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
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                        ),
                        color = if (enabled) {
                            palette.textPrimary
                        } else {
                            palette.textPrimary.copy(alpha = 0.38f)
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.size(12.dp))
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
        }
        Spacer(Modifier.height(16.dp))
        NetClashPillButton(
            text = stringResource(R.string.action_cancel),
            onClick = { controller.close(onDismissRequest) },
            modifier = Modifier.padding(horizontal = DialogHorizontalPadding),
            style = NetClashPillStyle.Neutral,
        )
        Spacer(Modifier.height(20.dp))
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
            Spacer(Modifier.height(24.dp))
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
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DialogHorizontalPadding),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary.copy(alpha = 0.82f),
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
                    NetClashPillStyle.Primary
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
private fun dialogScrimColor(isDark: Boolean): Color {
    return if (isDark) {
        Color(0xFF04080E).copy(alpha = 0.62f)
    } else {
        Color(0xFF0B1524).copy(alpha = 0.38f)
    }
}

/**
 * 弹窗统一材质：卡片色中性渐变（顶部偏白、底部微微压暗，形成受光体积感）
 * + 顶部高光描边 + 三层投影（贴边接触影 / 大范围扩散影 / 柔和环境影），营造真实悬浮层次。
 */
@Composable
private fun NetClashDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current
    val shape = NetClashShapeTokens.dialog
    val topColor = if (isDark) {
        lerp(palette.surfaceCard, Color.White, 0.07f)
    } else {
        Color.White
    }
    val bottomColor = lerp(
        palette.surfaceCard,
        palette.surfaceCanvas,
        if (isDark) 0.65f else 1.0f,
    )
    val borderBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.06f),
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White,
                palette.divider.copy(alpha = 0.9f),
            ),
        )
    }
    val contactShadow = Shadow(
        radius = 6.dp,
        color = if (isDark) Color(0x80000000) else Color(0x330E1A2B),
        spread = 0.dp,
        offset = DpOffset(x = 0.dp, y = 2.dp),
    )
    val diffuseShadow = Shadow(
        radius = 40.dp,
        color = if (isDark) Color(0xAA000000) else Color(0x5C0E1A2B),
        spread = 0.dp,
        offset = DpOffset(x = 0.dp, y = 18.dp),
    )
    val ambientShadow = Shadow(
        radius = 16.dp,
        color = if (isDark) Color(0x4D000000) else Color(0x1F0E1A2B),
        spread = 0.dp,
        offset = DpOffset(x = 0.dp, y = 6.dp),
    )

    Column(
        modifier = modifier
            .dropShadow(shape = shape, shadow = diffuseShadow)
            .dropShadow(shape = shape, shadow = ambientShadow)
            .dropShadow(shape = shape, shadow = contactShadow)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.dp, borderBrush, shape),
        content = content,
    )
}

@Composable
private fun NetClashDialogCard(
    title: String,
    onDismissRequest: () -> Unit,
    visible: Boolean,
    modifier: Modifier = Modifier,
    showCloseButton: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current
    val reduced = LocalReducedMotion.current

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(
                    tween(
                        if (reduced) 80 else NetClashDuration.Short,
                        easing = NetClashEasing.Standard,
                    ),
                ),
                exit = fadeOut(
                    tween(
                        if (reduced) 80 else NetClashDuration.PressOut,
                        easing = NetClashEasing.Standard,
                    ),
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(dialogScrimColor(isDark))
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
                                easing = NetClashEasing.Standard,
                            ),
                        ) + scaleIn(
                            initialScale = 0.94f,
                            animationSpec = tween(
                                NetClashDuration.Medium,
                                easing = NetClashEasing.EmphasizedDecelerate,
                            ),
                        ) + slideInVertically(
                            animationSpec = tween(
                                NetClashDuration.Medium,
                                easing = NetClashEasing.EmphasizedDecelerate,
                            ),
                            initialOffsetY = { it -> it / 16 },
                        )
                    },
                    exit = if (reduced) {
                        fadeOut(tween(80))
                    } else {
                        fadeOut(
                            tween(NetClashDuration.PressOut, easing = NetClashEasing.Standard),
                        ) + scaleOut(
                            targetScale = 0.97f,
                            animationSpec = tween(
                                NetClashDuration.PressOut,
                                easing = NetClashEasing.EmphasizedAccelerate,
                            ),
                        ) + slideOutVertically(
                            animationSpec = tween(
                                NetClashDuration.PressOut,
                                easing = NetClashEasing.EmphasizedAccelerate,
                            ),
                            targetOffsetY = { it -> it / 16 },
                        )
                    },
                ) {
                    NetClashDialogSurface(
                        modifier = modifier
                            .widthIn(max = DialogMaxWidth)
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectTapGestures { }
                            },
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                Spacer(Modifier.height(24.dp))
                                Text(
                                    text = title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = if (showCloseButton) 52.dp else 24.dp),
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
                            if (showCloseButton) {
                                DialogCloseButton(
                                    onClick = onDismissRequest,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 4.dp, end = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(palette.surfaceCanvas),
            contentAlignment = Alignment.Center,
        ) {
            AutoMirroredIcon(
                resId = R.drawable.ic_close,
                contentDescription = stringResource(R.string.action_close),
                modifier = Modifier.size(15.dp),
                tint = palette.textSecondary,
            )
        }
    }
}

private enum class NetClashPillStyle {
    Primary,
    Neutral,
    Destructive,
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
    val isDark = LocalIsDarkTheme.current
    val shape = CircleShape
    // 按钮样式对齐系统弹窗：纯色填充、无渐变、无描边、无投影。
    // 主按钮实心 accent + 白字；中性（取消）按钮实心浅灰 + 主色字；破坏性按钮实心 error + 白字。
    val backgroundColor: Color
    val contentColor: Color
    when (style) {
        NetClashPillStyle.Primary -> {
            backgroundColor = if (enabled) palette.accent else palette.accent.copy(alpha = 0.35f)
            contentColor = Color.White
        }

        NetClashPillStyle.Neutral -> {
            backgroundColor = when {
                !enabled -> if (isDark) {
                    lerp(palette.surfaceCard, Color.White, 0.14f).copy(alpha = 0.55f)
                } else {
                    lerp(palette.surfaceCanvas, palette.controlOff, 0.30f).copy(alpha = 0.55f)
                }
                isDark -> lerp(palette.surfaceCard, Color.White, 0.14f)
                else -> lerp(palette.surfaceCanvas, palette.controlOff, 0.30f)
            }
            contentColor = if (enabled) palette.textPrimary else palette.textSecondary.copy(alpha = 0.38f)
        }

        NetClashPillStyle.Destructive -> {
            backgroundColor = if (enabled) palette.error else palette.error.copy(alpha = 0.35f)
            contentColor = Color.White
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(backgroundColor)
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
    val activeColor by animateColorAsState(
        targetValue = if (selected) palette.accent else palette.controlOff,
        animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
        label = "radioIndicatorColor",
    )

    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = (if (selected) 2.dp else 1.4.dp).toPx()
        val color = if (selected) {
            activeColor.copy(alpha = alpha)
        } else {
            activeColor.copy(alpha = activeColor.alpha * 0.72f * alpha)
        }
        drawCircle(
            color = color,
            radius = size.minDimension / 2f - strokeWidth / 2f,
            style = Stroke(width = strokeWidth),
        )
    }
}

/** 忙碌弹窗：与普通弹窗同一材质，无操作按钮，禁止返回与点击外部关闭。 */
@Composable
internal fun NetClashBusyDialog(text: String) {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current
    val reduced = LocalReducedMotion.current
    val scrimVisible = remember { MutableTransitionState(false).apply { targetState = true } }
    val cardVisible = remember { MutableTransitionState(false).apply { targetState = true } }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visibleState = scrimVisible,
                enter = fadeIn(
                    tween(
                        if (reduced) 80 else NetClashDuration.Short,
                        easing = NetClashEasing.Standard,
                    ),
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(dialogScrimColor(isDark)),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = DialogOuterPadding),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedVisibility(
                    visibleState = cardVisible,
                    enter = if (reduced) {
                        fadeIn(tween(80))
                    } else {
                        fadeIn(
                            tween(
                                NetClashDuration.Medium,
                                easing = NetClashEasing.Standard,
                            ),
                        ) + scaleIn(
                            initialScale = 0.94f,
                            animationSpec = tween(
                                NetClashDuration.Medium,
                                easing = NetClashEasing.EmphasizedDecelerate,
                            ),
                        )
                    },
                ) {
                    NetClashDialogSurface(
                        modifier = Modifier.widthIn(min = 220.dp, max = 280.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(30.dp),
                                color = palette.accent,
                                strokeWidth = 2.5.dp,
                            )
                            Crossfade(
                                targetState = text,
                                animationSpec = tween(
                                    NetClashDuration.Micro,
                                    easing = NetClashEasing.Standard,
                                ),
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
    }
}
