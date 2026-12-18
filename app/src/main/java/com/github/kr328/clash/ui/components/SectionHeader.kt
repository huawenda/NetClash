package com.github.kr328.clash.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.github.kr328.clash.ui.theme.NetClashSpacing

/**
 * 分组标题：水平内边距 = 卡片 12dp 外边距 + 16dp 内衬，
 * 保证标题与卡片内 label 对齐。
 */
@Composable
internal fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        modifier = modifier.padding(horizontal = NetClashSpacing.sectionHeaderHorizontal),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
