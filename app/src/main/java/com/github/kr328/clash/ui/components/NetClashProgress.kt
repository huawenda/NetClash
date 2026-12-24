package com.github.kr328.clash.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.NetClashPalette
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults

/**
 * Miuix 进度条兼容层：保留现有调用方的 color / strokeWidth / trackColor 参数形态，
 * 内部委托 Miuix 的 HyperOS 风格进度条（不定进度为三段滑动/圆弧摆动）。
 */
@Composable
internal fun NetClashCircularProgress(
    modifier: Modifier = Modifier,
    color: Color = NetClashPalette.current.accent,
    strokeWidth: Dp = 2.dp,
) {
    MiuixCircularProgressIndicator(
        modifier = modifier,
        colors = ProgressIndicatorDefaults.progressIndicatorColors(
            foregroundColor = color,
            backgroundColor = Color.Transparent,
        ),
        strokeWidth = strokeWidth,
    )
}

@Composable
internal fun NetClashLinearProgress(
    modifier: Modifier = Modifier,
    color: Color = NetClashPalette.current.accent,
    trackColor: Color = Color.Transparent,
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    MiuixLinearProgressIndicator(
        modifier = modifier,
        colors = ProgressIndicatorDefaults.progressIndicatorColors(
            foregroundColor = color,
            backgroundColor = trackColor,
        ),
        height = height,
    )
}

@Composable
internal fun NetClashDeterminateLinearProgress(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = NetClashPalette.current.accent,
    trackColor: Color = Color.Transparent,
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    MiuixLinearProgressIndicator(
        progress = progress,
        modifier = modifier,
        colors = ProgressIndicatorDefaults.progressIndicatorColors(
            foregroundColor = color,
            backgroundColor = trackColor,
        ),
        height = height,
    )
}
