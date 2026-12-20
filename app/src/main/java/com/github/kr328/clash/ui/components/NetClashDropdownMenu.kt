package com.github.kr328.clash.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing

private val DropdownMenuMaxHeight = 360.dp
private val MenuPaddingHorizontal = 8.dp
private val MenuItemPaddingHorizontal = 10.dp

/** 菜单项内容相对菜单卡片左缘的水平内缩，用于让弹层内容与锚点内容左对齐。 */
internal val NetClashDropdownContentInset = MenuPaddingHorizontal + MenuItemPaddingHorizontal

@Composable
internal fun NetClashDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset.Zero,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = NetClashPalette.current
    val isDark = LocalIsDarkTheme.current

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier
            .widthIn(
                min = 220.dp,
                max = 300.dp,
            )
            .heightIn(max = DropdownMenuMaxHeight),
        offset = offset,
        shape = NetClashShapeTokens.card,
        containerColor = palette.surfaceCard,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) {
                Color.White.copy(alpha = 0.12f)
            } else {
                Color.White
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MenuPaddingHorizontal),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            content()
        }
    }
}

@Composable
internal fun NetClashDropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    leadingSlotSize: Dp = 24.dp,
    leadingGap: Dp = NetClashSpacing.sm,
    leadingSlotAlignment: Alignment = Alignment.Center,
) {
    val palette = NetClashPalette.current
    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> palette.textPrimary.copy(alpha = 0.38f)
            selected -> palette.accentStrong
            else -> palette.textPrimary
        },
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "dropdownItemContentColor",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (selected && enabled) palette.surfaceSelected else Color.Transparent,
        animationSpec = tween(150, easing = NetClashEasing.Standard),
        label = "dropdownItemBackground",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = NetClashSpacing.minTouchTarget)
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = MenuItemPaddingHorizontal),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Box(
                modifier = Modifier.size(leadingSlotSize),
                contentAlignment = leadingSlotAlignment,
            ) {
                leadingIcon()
            }
            Spacer(Modifier.width(leadingGap))
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
