package com.github.kr328.clash.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import com.github.kr328.clash.ui.components.NetClashCircularProgress as CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.components.motion.netClashPressScale
import com.github.kr328.clash.ui.icons.AutoMirroredIcon
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashSpacing
import top.yukonga.miuix.kmp.basic.FloatingToolbar
import top.yukonga.miuix.kmp.basic.IconButton

@Composable
internal fun NetClashTopBar(
    title: String,
    modifier: Modifier = Modifier,
    titleMaxLines: Int = 1,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val palette = NetClashPalette.current
    val backInset = NetClashSpacing.minTouchTarget +
        NetClashSpacing.topBarHorizontal +
        NetClashSpacing.xs
    val actionsInset = NetClashSpacing.topBarActionItemWidth * 2 +
        NetClashSpacing.topBarHorizontal +
        NetClashSpacing.xs
    val titleInset = maxOf(
        NetClashSpacing.pageHorizontal,
        if (onBack != null) backInset else 0.dp,
        if (actions != null) actionsInset else 0.dp,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val canvas = palette.surfaceCanvas
                val fadePx = NetClashSpacing.topBarFadeHeight.toPx()
                val height = size.height.coerceAtLeast(1f)
                val solidEnd = (size.height - fadePx).coerceAtLeast(1f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to canvas.copy(alpha = 0.98f),
                            (solidEnd * 0.82f / height).coerceIn(0f, 1f) to
                                canvas.copy(alpha = 0.96f),
                            (solidEnd / height).coerceIn(0f, 1f) to
                                canvas.copy(alpha = 0.88f),
                            1f to canvas.copy(alpha = 0f),
                        ),
                    ),
                )
            }
            .statusBarsPadding()
            .padding(bottom = NetClashSpacing.topBarFadeHeight),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(NetClashSpacing.topBarActionHeight)
                .padding(horizontal = NetClashSpacing.topBarHorizontal),
            contentAlignment = Alignment.Center,
        ) {
            if (onBack != null) {
                FloatingBackButton(
                    onBack = onBack,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }

            Crossfade(
                targetState = title,
                animationSpec = tween(NetClashDuration.Short, easing = NetClashEasing.Standard),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = titleInset),
                label = "topBarTitle",
            ) { text ->
                Text(
                    text = text,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = titleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (actions != null) {
                FloatingToolbar(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    color = palette.surfaceFloating,
                    outSidePadding = PaddingValues(0.dp),
                    cornerRadius = NetClashSpacing.topBarActionPillHeight / 2,
                ) {
                    Row(
                        modifier = Modifier
                            .height(NetClashSpacing.topBarActionPillHeight),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        actions.invoke(this)
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingBackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    IconButton(
        onClick = onBack,
        modifier = modifier.size(NetClashSpacing.minTouchTarget),
    ) {
        FloatingSurface(
            modifier = Modifier.size(NetClashSpacing.topBarButtonSize),
        ) {
            Box(contentAlignment = Alignment.Center) {
                AutoMirroredIcon(
                    resId = R.drawable.ic_arrow_back,
                    contentDescription = stringResource(R.string.action_back),
                    modifier = Modifier.size(NetClashSpacing.topBarIconSize),
                    tint = palette.textPrimary,
                )
            }
        }
    }
}

@Composable
internal fun NetClashTopBarAction(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val palette = NetClashPalette.current
    val interaction = remember { MutableInteractionSource() }
    val indication: Indication = LocalIndication.current
    val contentColor by animateColorAsState(
        targetValue = when {
            loading -> palette.accent
            enabled -> palette.textPrimary
            else -> palette.textPrimary.copy(alpha = 0.38f)
        },
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "topBarActionColor",
    )

    Box(
        modifier = modifier
            .size(
                width = NetClashSpacing.topBarActionItemWidth,
                height = NetClashSpacing.topBarActionPillHeight,
            )
            .netClashPressScale(
                interaction,
                enabled = enabled && !loading,
                pressedScale = 0.94f,
                includeHover = true,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // 所有交互高亮（press、松手 200ms 残留、hover、focus、holdDown）均由 MiuixIndication
        // 按 clickable 节点整尺寸绘制。胶囊左端为 R23dp 半圆，按钮圆心相对其偏 2dp，
        // 内缩 2dp 才能保证高亮边缘在任何角度都不接触胶囊边框。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = indication,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(
                targetState = loading,
                animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
                label = "topBarActionLoading",
            ) { isLoading ->
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = contentColor,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = contentDescription,
                        modifier = Modifier.size(NetClashSpacing.topBarIconSize),
                        tint = contentColor,
                    )
                }
            }
        }
    }
}
