package com.github.kr328.clash.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.NetClashMotion
import com.github.kr328.clash.ui.theme.NetClashPalette

@Composable
internal fun NetClashSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = NetClashPalette.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) palette.accent else palette.controlOff,
        animationSpec = NetClashMotion.fastEffectsSpec(),
        label = "switchTrackColor",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 14.dp else 0.dp,
        animationSpec = NetClashMotion.fastEffectsSpec(),
        label = "switchThumbOffset",
    )

    Box(
        modifier = modifier
            .size(width = 34.dp, height = 20.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .background(trackColor, CircleShape)
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(16.dp)
                .background(Color.White, CircleShape),
        )
    }
}
