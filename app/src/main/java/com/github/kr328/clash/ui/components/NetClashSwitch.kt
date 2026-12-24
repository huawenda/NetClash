package com.github.kr328.clash.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.github.kr328.clash.ui.theme.NetClashPalette
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.SwitchColors
import top.yukonga.miuix.kmp.basic.SwitchDefaults

/** 复用 Miuix Switch，颜色对齐 NetClash 品牌色。 */
@Composable
internal fun netClashSwitchColors(): SwitchColors {
    val palette = NetClashPalette.current
    return SwitchDefaults.switchColors(
        checkedThumbColor = Color.White,
        uncheckedThumbColor = Color.White,
        disabledCheckedThumbColor = Color.White.copy(alpha = 0.72f),
        disabledUncheckedThumbColor = Color.White.copy(alpha = 0.72f),
        checkedTrackColor = palette.accent,
        uncheckedTrackColor = palette.controlOff,
        disabledCheckedTrackColor = palette.accent.copy(alpha = 0.38f),
        disabledUncheckedTrackColor = palette.controlOff.copy(alpha = 0.38f),
    )
}

@Composable
internal fun NetClashSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = null,
        modifier = modifier,
        enabled = enabled,
        colors = netClashSwitchColors(),
    )
}
