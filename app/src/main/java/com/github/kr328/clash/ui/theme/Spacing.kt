package com.github.kr328.clash.ui.theme

import androidx.compose.ui.unit.dp

/**
 * 统一间距 token（8dp 体系）。
 * 页面与组件中的 `padding` / `spacedBy` / `Spacer` / `Arrangement` 间距一律取自这里。
 */
object NetClashSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    val cardMargin = md
    val cardPadding = lg
    val rowHorizontal = lg
    val rowVertical = sm
    val sectionGap = lg
    val sectionTitleGap = sm
    val sectionHeaderHorizontal = cardMargin + cardPadding
    val sectionActionEnd = sectionHeaderHorizontal - sm
    val pageTop = sm
    val pageBottom = xxl
    val emptyStateTop = xxl * 2

    val minTouchTarget = 48.dp
    val floatingNavHeight = 64.dp
    val contentMaxWidth = 600.dp
    val twoColumnMaxWidth = 1200.dp
}
