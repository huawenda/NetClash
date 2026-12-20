package com.github.kr328.clash.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashSpacing

/**
 * NetClash 风格提示条：浮动圆角卡片，与底部导航/弹窗同一套材质。
 */
@Composable
internal fun NetClashSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { data ->
        FloatingSurface(
            modifier = Modifier.widthIn(max = 340.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Box(
                modifier = Modifier.padding(
                    horizontal = 18.dp,
                    vertical = NetClashSpacing.md,
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
