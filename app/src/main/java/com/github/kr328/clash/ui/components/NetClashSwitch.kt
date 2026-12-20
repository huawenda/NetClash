package com.github.kr328.clash.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
        animationSpec = NetClashMotion.fastSpatialSpec(),
        label = "switchThumbOffset",
    )
    val enabledAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.38f,
        animationSpec = NetClashMotion.fastEffectsSpec(),
        label = "switchEnabledAlpha",
    )

    Box(
        modifier = modifier
            .size(width = 34.dp, height = 20.dp)
            .alpha(enabledAlpha)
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
