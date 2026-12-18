package com.github.kr328.clash.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import com.github.kr328.clash.ui.theme.NetClashSpacing

/**
 * 页面内容左右 margin。按 M3 breakpoints：Compact（< 600dp）16dp，其余 24dp。
 */
val LocalPageHorizontalMargin = staticCompositionLocalOf<Dp> { NetClashSpacing.lg }

/**
 * 列表底部留白：Compact 悬浮底栏覆盖内容时叠加底栏高度与底部 margin。
 */
val LocalPageBottomContentPadding = staticCompositionLocalOf<Dp> { NetClashSpacing.pageBottom }

/**
 * 重新点击当前导航项时递增；页面在值为 0 时忽略，>0 时滚回顶部。
 */
val LocalScrollToTopTick = staticCompositionLocalOf { 0 }
