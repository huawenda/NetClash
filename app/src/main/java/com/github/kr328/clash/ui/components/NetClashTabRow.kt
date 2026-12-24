package com.github.kr328.clash.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour

/**
 * Miuix `TabRowWithContour` 兼容层：无未选中描边、200ms 平滑滑动胶囊、
 * 5dp 轨道内缩（圆角 19dp + 5dp = 24dp 全圆胶囊），等分宽度、无 hover 高亮。
 */
@Composable
internal fun NetClashTabRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trackColor: Color,
    indicatorColor: Color,
    selectedTextColor: Color,
    unselectedTextColor: Color,
) {
    if (options.isEmpty()) return
    TabRowWithContour(
        tabs = options,
        selectedTabIndex = selectedIndex.coerceIn(0, options.lastIndex),
        onTabSelected = { if (enabled) onSelect(it) },
        modifier = modifier,
        colors = TabRowDefaults.tabRowColors(
            backgroundColor = trackColor,
            contentColor = unselectedTextColor,
            selectedBackgroundColor = indicatorColor,
            selectedContentColor = selectedTextColor,
        ),
        height = 48.dp,
        cornerRadius = 19.dp,
        minWidth = 0.dp,
        maxWidth = 1000.dp,
        itemSpacing = 0.dp,
    )
}
