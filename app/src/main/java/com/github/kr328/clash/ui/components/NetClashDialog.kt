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
private val DialogListHorizontalPadding = 12.dp
private val DialogListRowPadding = 14.dp
private val DialogListRowGap = 8.dp
private val DialogRowShape = RoundedCornerShape(14.dp)

/**
 * 选项/操作行的「内凹控件槽」配色：浅色用 surfaceCanvas 灰槽 + 细描边，
 * 暗色用 surfaceCanvas 深槽 + 白 8% 描边，与弹窗里输入框的填充槽保持同一语言；
 * 选中行切换为 surfaceSelected 浅蓝 + accent 描边。
 */
@Composable
private fun dialogRowContainerColors(selected: Boolean, enabled: Boolean): Pair<Color, Color> {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current
    val background = when {
        !enabled -> palette.surfaceCanvas.copy(alpha = 0.6f)
        selected -> palette.surfaceSelected
        else -> palette.surfaceCanvas
    }
    val border = when {
        !enabled -> if (isDark) Color.White.copy(alpha = 0.05f) else palette.divider.copy(alpha = 0.7f)
        selected -> palette.accent.copy(alpha = if (isDark) 0.45f else 0.30f)
        else -> if (isDark) Color.White.copy(alpha = 0.08f) else lerp(palette.divider, palette.controlOff, 0.22f)
    }
    return background to border
}

/**
 * NetClash 弹窗体系：
 * - [NetClashOptionDialog]：单选列表弹窗（圆角内凹选项行 + 右侧单选圈，无底部按钮）
 * - [NetClashFormDialog]：输入/表单弹窗（填充式圆角输入槽 + 主色/中性纵向胶囊按钮）
 * - [NetClashConfirmDialog]：二次确认弹窗（居中标题与说明 + 胶囊按钮，破坏性操作为实心危险色）
 * - [NetClashActionDialog]：操作列表弹窗（列表行 + 右侧箭头，无底部按钮）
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
    ) {
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DialogListHorizontalPadding),
        ) {
            options.forEachIndexed { index, (value, label) ->
                if (index > 0) Spacer(Modifier.height(DialogListRowGap))
                val isSelected = value == selected
                val (targetBackground, targetBorder) = dialogRowContainerColors(
                    selected = isSelected,
                    enabled = enabled,
                )
                val rowBackground by animateColorAsState(
                    targetValue = targetBackground,
                    animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
                    label = "dialogOptionRowBackground",
                )
                val rowBorder by animateColorAsState(
                    targetValue = targetBorder,
                    animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
                    label = "dialogOptionRowBorder",
                )
                val textColor by animateColorAsState(
                    targetValue = when {
                        !enabled -> palette.textPrimary.copy(alpha = 0.38f)
                        isSelected -> palette.accentStrong
                        else -> palette.textPrimary
                    },
                    animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
                    label = "dialogOptionRowText",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(DialogRowShape)
                        .background(rowBackground)
                        .border(1.dp, rowBorder, DialogRowShape)
                        .selectable(
                            selected = isSelected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = { controller.close { onSelect(value) } },
                        )
                        .padding(horizontal = DialogListRowPadding, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DialogListHorizontalPadding),
        ) {
            actions.forEachIndexed { index, action ->
                if (index > 0) Spacer(Modifier.height(DialogListRowGap))
                val (rowBackground, rowBorder) = dialogRowContainerColors(
                    selected = false,
                    enabled = enabled,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(DialogRowShape)
                        .background(rowBackground)
                        .border(1.dp, rowBorder, DialogRowShape)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = { controller.close(action.onClick) },
                        )
                        .padding(horizontal = DialogListRowPadding, vertical = 10.dp),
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
        Spacer(Modifier.height(12.dp))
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
                                        .padding(horizontal = 52.dp),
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
    val isDark = LocalIsDarkTheme.current
    val shape = CircleShape
    val backgroundBrush: Brush?
    val backgroundColor: Color
    val contentColor: Color
    val borderColor: Color?
    when (style) {
        NetClashPillStyle.Primary -> {
            backgroundBrush = if (enabled) {
                Brush.linearGradient(
                    listOf(
                        lerp(palette.accent, Color.White, 0.16f),
                        lerp(palette.accent, Color.Black, 0.18f),
                    ),
                )
            } else {
                null
            }
            backgroundColor = if (enabled) Color.Transparent else palette.accent.copy(alpha = 0.35f)
            contentColor = Color.White
            // 与中性按钮统一：主按钮同样带 1dp 描边（白色高光边，禁用时更淡）
            borderColor = Color.White.copy(alpha = if (enabled) 0.28f else 0.10f)
        }

        // 中性按钮：底色比弹窗底部（渐变到 surfaceCanvas）更亮一档，
        // 浅色用内容卡片白、暗色在卡片色上提亮 10%，再配可见描边与细微贴边阴影，
        // 避免按钮与弹窗底色融在一起、失去按钮语义。
        NetClashPillStyle.Neutral -> {
            backgroundBrush = null
            backgroundColor = if (isDark) {
                lerp(palette.surfaceCard, Color.White, 0.10f)
            } else {
                palette.surfaceCard
            }
            contentColor = if (enabled) palette.textPrimary else palette.textSecondary.copy(alpha = 0.38f)
            borderColor = if (isDark) {
                Color.White.copy(alpha = 0.16f)
            } else {
                lerp(palette.divider, palette.controlOff, 0.45f)
            }
        }

        // 破坏性按钮：与主按钮对称的实心危险色（error 渐变 + 白色文字 + 白色高光描边），
        // 让删除等破坏性操作在确认弹窗里与蓝色主按钮形成同等份量的视觉重心。
        NetClashPillStyle.Destructive -> {
            backgroundBrush = if (enabled) {
                Brush.linearGradient(
                    listOf(
                        lerp(palette.error, Color.White, 0.16f),
                        lerp(palette.error, Color.Black, 0.18f),
                    ),
                )
            } else {
                null
            }
            backgroundColor = if (enabled) Color.Transparent else palette.error.copy(alpha = 0.35f)
            contentColor = Color.White
            borderColor = Color.White.copy(alpha = if (enabled) 0.28f else 0.10f)
        }

        NetClashPillStyle.AccentOnNeutral -> {
            backgroundBrush = null
            backgroundColor = palette.surfaceSelected
            contentColor = if (enabled) palette.accentStrong else palette.textSecondary.copy(alpha = 0.38f)
            borderColor = palette.accent.copy(alpha = if (isDark) 0.28f else 0.16f)
        }
    }
    val shadowModifier = when {
        (style == NetClashPillStyle.Primary || style == NetClashPillStyle.Destructive) && enabled -> {
            // 与中性按钮同款的贴边投影，让实心主按钮 / 危险按钮和取消按钮同样浮在卡片上；
            // 再叠一层很淡的同色光晕（主按钮 accent、破坏性按钮 error）保留强调感
            val glowColor = if (style == NetClashPillStyle.Destructive) palette.error else palette.accent
            Modifier
                .dropShadow(
                    shape = shape,
                    shadow = Shadow(
                        radius = 8.dp,
                        color = if (isDark) Color(0x80000000) else Color(0x3D0E1A2B),
                        spread = 0.dp,
                        offset = DpOffset(x = 0.dp, y = 3.dp),
                    ),
                )
                .dropShadow(
                    shape = shape,
                    shadow = Shadow(
                        radius = 16.dp,
                        color = glowColor.copy(alpha = if (isDark) 0.32f else 0.22f),
                        spread = 0.dp,
                        offset = DpOffset(x = 0.dp, y = 8.dp),
                    ),
                )
        }

        style == NetClashPillStyle.Neutral && enabled -> {
            // 键帽式贴边阴影，让中性/取消按钮在弹窗底部也保留轻微浮起感
            Modifier.dropShadow(
                shape = shape,
                shadow = Shadow(
                    radius = 4.dp,
                    color = if (isDark) Color(0x66000000) else Color(0x240E1A2B),
                    spread = 0.dp,
                    offset = DpOffset(x = 0.dp, y = 2.dp),
                ),
            )
        }

        else -> Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(shadowModifier)
            .clip(shape)
            .then(
                if (backgroundBrush != null) {
                    Modifier.background(backgroundBrush)
                } else {
                    Modifier.background(backgroundColor)
                },
            )
            .then(
                if (borderColor != null) {
                    Modifier.border(1.dp, borderColor, shape)
                } else {
                    Modifier
                },
            )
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

    Canvas(modifier = modifier.size(22.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        val outerRadius = size.minDimension / 2f - strokeWidth / 2f
        if (selected) {
            val color = activeColor.copy(alpha = alpha)
            drawCircle(
                color = color,
                radius = outerRadius,
                style = Stroke(width = strokeWidth),
            )
            drawCircle(
                color = color,
                radius = outerRadius * 0.52f,
            )
        } else {
            drawCircle(
                color = activeColor.copy(alpha = alpha),
                radius = outerRadius,
                style = Stroke(width = strokeWidth),
            )
        }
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
