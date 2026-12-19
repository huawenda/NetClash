package com.github.kr328.clash.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.NetClashPalette

@Composable
internal fun SettingDivider(
    startPadding: Dp,
    modifier: Modifier = Modifier,
) {
    HorizontalDivider(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startPadding),
        thickness = 1.dp,
        color = NetClashPalette.current.divider,
    )
}
