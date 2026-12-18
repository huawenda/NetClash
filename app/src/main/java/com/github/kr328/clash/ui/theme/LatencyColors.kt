package com.github.kr328.clash.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 延迟分档色：绿 / 黄 / 红。
 *
 * M3 ColorScheme 没有 success / warning 角色，这里集中定义应用级语义色。
 */
@Composable
fun latencyFastColor(): Color = if (LocalIsDarkTheme.current) {
    Color(0xFF7BD88F)
} else {
    Color(0xFF2E7D32)
}

@Composable
fun latencyNormalColor(): Color = if (LocalIsDarkTheme.current) {
    Color(0xFFFFC857)
} else {
    Color(0xFF8A5A00)
}

@Composable
fun latencySlowColor(): Color = MaterialTheme.colorScheme.error

/** ≤100 ms 快（绿），100–300 ms 正常（黄），>300 ms 或失败（红）。 */
const val LATENCY_FAST_MS = 100L
const val LATENCY_SLOW_MS = 300L
