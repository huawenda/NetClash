package com.github.kr328.clash.ui.theme

import androidx.compose.ui.unit.dp

/**
 * 统一间距与尺寸 token。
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
    val cardPadding = 20.dp
    val rowHorizontal = 20.dp
    val rowVertical = sm
    val pageHorizontal = md
    val cardGap = md
    val rowIconGap = 16.dp
    val sectionGap = md
    val sectionTitleGap = sm
    val sectionHeaderHorizontal = cardMargin + cardPadding
    val sectionActionEnd = sectionHeaderHorizontal - sm
    val pageTop = 0.dp
    val pageBottom = xxl
    val emptyStateTop = xxl * 2

    val minTouchTarget = 48.dp
    val rowMinHeightCompact = 56.dp
    val rowMinHeightSingleLine = 50.dp
    val rowMinHeightHub = 60.dp
    val rowMinHeightRich = 64.dp
    val sectionHeaderHeight = 40.dp
    val iconTileSize = 28.dp
    val avatarCompactSize = 44.dp
    val avatarLargeSize = 92.dp
    val fabSize = 48.dp
    val topBarButtonSize = 46.dp
    val topBarActionHeight = 52.dp
    val topBarActionPillHeight = 46.dp
    val topBarActionItemWidth = 42.dp
    val topBarIconSize = 24.dp
    val topBarHorizontal = 6.dp
    val topBarFadeHeight = 8.dp
    val floatingNavHeight = 55.5.dp
    val floatingNavMaxWidth = 329.dp
    val floatingNavSelectedHeight = 48.dp
    val floatingNavSidePadding = 4.dp
    val floatingNavItemHorizontalPadding = 23.5.dp
    val floatingNavIconSize = 24.dp
    val bottomNavFadeHeight = 24.dp
    val contentMaxWidth = 600.dp
    val twoColumnMaxWidth = 1200.dp
}
