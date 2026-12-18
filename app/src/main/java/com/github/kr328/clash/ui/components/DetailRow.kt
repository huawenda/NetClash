package com.github.kr328.clash.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.ElidedTextTooltipBox
import com.github.kr328.clash.ui.rememberElidedTextState
import com.github.kr328.clash.ui.theme.NetClashSpacing

/**
 * 详情字段行：左 label（0.38）+ 右值（0.62，单行省略）。
 * 仅当值溢出时，整行可点击显示完整值。
 */
@Composable
internal fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    mono: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val displayValue = value.ifEmpty { "-" }
    val tooltip = rememberElidedTextState()
    val onClickLabel = stringResource(R.string.action_show_full)

    ElidedTextTooltipBox(
        text = displayValue,
        state = tooltip,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = NetClashSpacing.minTouchTarget)
                .then(
                    if (tooltip.overflow) {
                        Modifier.clickable(
                            role = Role.Button,
                            onClickLabel = onClickLabel,
                            onClick = tooltip::show,
                        )
                    } else {
                        Modifier
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Box(
                    modifier = Modifier.size(18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    leadingIcon()
                }
                Spacer(Modifier.width(NetClashSpacing.sm))
            }
            Text(
                text = label,
                modifier = Modifier.weight(0.38f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(NetClashSpacing.md))
            Text(
                text = displayValue,
                modifier = Modifier.weight(0.62f),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                ),
                color = valueColor,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = tooltip::updateOverflow,
            )
        }
    }
}
