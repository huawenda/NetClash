package com.github.kr328.clash.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.NetClashPalette
import top.yukonga.miuix.kmp.squircle.squircleSurface

/** Miuix 超椭圆内容卡片：16 dp 圆角、surfaceCard 底、无阴影，与弹窗/抽屉统一。 */
@Composable
internal fun NetClashCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.squircleSurface(
            color = NetClashPalette.current.surfaceCard,
            cornerRadius = 16.dp,
        ),
        content = content,
    )
}
