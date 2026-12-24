package com.github.kr328.clash.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashSpacing
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.preference.SwitchPreference

/** 设置开关行：复用 Miuix SwitchPreference，整行可点，右侧 Miuix Switch。 */
@Composable
internal fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    subtitle: String? = null,
) {
    val palette = NetClashPalette.current
    val hasDivider = LocalSettingsSectionDividers.current
    val disabledColor = palette.textPrimary.copy(alpha = 0.38f)
    val disabledSubtitleColor = palette.textSecondary.copy(alpha = 0.38f)

    Box(modifier = modifier.fillMaxWidth()) {
        SwitchPreference(
            checked = checked,
            onCheckedChange = onCheckedChange,
            title = label,
            summary = subtitle,
            titleColor = BasicComponentColors(palette.textPrimary, disabledColor),
            summaryColor = BasicComponentColors(palette.textSecondary, disabledSubtitleColor),
            switchColors = netClashSwitchColors(),
            insideMargin = PaddingValues(
                horizontal = NetClashSpacing.rowHorizontal,
                vertical = NetClashSpacing.rowVertical,
            ),
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
        if (hasDivider) {
            SettingDivider(
                startPadding = NetClashSpacing.rowHorizontal,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}
