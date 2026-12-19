package com.github.kr328.clash.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.github.kr328.clash.ui.theme.NetClashPalette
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
    val palette = NetClashPalette.current
    val hasDivider = LocalSettingsSectionDividers.current
    val valueColor = if (onClick != null) palette.accentText else palette.textSecondary

    if (onClick != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = NetClashSpacing.rowMinHeightSingleLine)
                    .padding(
                        horizontal = NetClashSpacing.rowHorizontal,
                        vertical = NetClashSpacing.rowVertical,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                )
                if (value.isNotEmpty()) {
                    Text(
                        text = value,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = valueColor,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                if (value.isEmpty()) {
                    AutoMirroredIcon(
                        resId = R.drawable.ic_chevron_right,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = NetClashSpacing.xs)
                            .size(16.dp),
                        tint = palette.textSecondary,
                    )
                }
            }
            if (hasDivider) {
                SettingDivider(
                    startPadding = NetClashSpacing.rowHorizontal,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    } else {
        val tooltip = rememberElidedTextState()
        val onClickLabel = stringResource(R.string.action_show_full)
        ElidedTextTooltipBox(
            text = value,
            state = tooltip,
            modifier = modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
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
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = NetClashSpacing.rowMinHeightSingleLine)
                        .padding(
                            horizontal = NetClashSpacing.rowHorizontal,
                            vertical = NetClashSpacing.rowVertical,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = value,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = valueColor,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = tooltip::updateOverflow,
                    )
                }
                if (hasDivider) {
                    SettingDivider(
                        startPadding = NetClashSpacing.rowHorizontal,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                }
            }
        }
    }
}
