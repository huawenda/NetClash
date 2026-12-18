package com.github.kr328.clash.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.ElidedTextTooltipBox
import com.github.kr328.clash.ui.icons.AutoMirroredIcon
import com.github.kr328.clash.ui.rememberElidedTextState
import com.github.kr328.clash.ui.theme.NetClashSpacing

/**
 * 设置行：不可点击时值走 ElidedText（溢出可点击看完整值）；
 * 可点击时整行 Role.Button、值单行省略 + 右侧 Chevron（RTL 镜像）。
 */
@Composable
internal fun SettingRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    if (onClick != null) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = NetClashSpacing.minTouchTarget)
                .padding(horizontal = NetClashSpacing.rowHorizontal),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = value,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AutoMirroredIcon(
                resId = R.drawable.ic_chevron_right,
                contentDescription = null,
                modifier = Modifier
                    .padding(start = NetClashSpacing.xs)
                    .size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        val tooltip = rememberElidedTextState()
        val onClickLabel = stringResource(R.string.action_show_full)
        ElidedTextTooltipBox(
            text = value,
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
                    )
                    .padding(horizontal = NetClashSpacing.rowHorizontal),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = value,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = tooltip::updateOverflow,
                )
            }
        }
    }
}
