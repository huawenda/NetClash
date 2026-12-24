package com.github.kr328.clash.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.ElidedTextTooltipBox
import com.github.kr328.clash.ui.rememberElidedTextState
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashSpacing
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.preference.ArrowPreference

/**
 * 设置行：复用 Miuix BasicComponent / ArrowPreference 的按压反馈与字阶。
 * 不可点击时值走 ElidedText（溢出可点击看完整值）；
 * 可点击时整行 Role.Button，有值则右对齐显示值，无值则显示 Miuix 箭头。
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
    val disabledColor = palette.textPrimary.copy(alpha = 0.38f)
    val titleColor = BasicComponentColors(palette.textPrimary, disabledColor)
    val insideMargin = PaddingValues(
        horizontal = NetClashSpacing.rowHorizontal,
        vertical = NetClashSpacing.rowVertical,
    )

    Box(modifier = modifier.fillMaxWidth()) {
        when {
            onClick != null && value.isEmpty() -> {
                ArrowPreference(
                    title = label,
                    titleColor = titleColor,
                    insideMargin = insideMargin,
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            onClick != null -> {
                BasicComponent(
                    title = label,
                    titleColor = titleColor,
                    insideMargin = insideMargin,
                    endActions = {
                        Text(
                            text = value,
                            style = MaterialTheme.typography.titleMedium,
                            color = valueColor,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = NetClashSpacing.sm),
                        )
                    },
                    onClick = onClick,
                    role = Role.Button,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            else -> {
                val tooltip = rememberElidedTextState()
                val onClickLabel = stringResource(R.string.action_show_full)
                ElidedTextTooltipBox(
                    text = value,
                    state = tooltip,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    BasicComponent(
                        insideMargin = insideMargin,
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
                            modifier = Modifier.fillMaxWidth(),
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
                    }
                }
            }
        }
        if (hasDivider) {
            SettingDivider(
                startPadding = NetClashSpacing.rowHorizontal,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}
