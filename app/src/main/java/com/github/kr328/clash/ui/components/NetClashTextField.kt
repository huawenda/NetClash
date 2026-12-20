package com.github.kr328.clash.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette

/**
 * 弹窗内统一下划线输入框：
 * - 无外框、无填充底色；底部 1.5dp 下划线
 * - 静息为弱化次要色，聚焦主色，错误错误色
 * - 可选标签位于上方小字；支持单行/多行与错误说明
 */
@Composable
internal fun NetClashTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    enabled: Boolean = true,
) {
    val palette = NetClashPalette.current
    var focused by remember { mutableStateOf(false) }
    val lineColor by animateColorAsState(
        targetValue = when {
            isError -> palette.error
            focused && enabled -> palette.accent
            else -> palette.textSecondary.copy(alpha = if (enabled) 0.32f else 0.16f)
        },
        animationSpec = tween(
            durationMillis = if (isError) NetClashDuration.Micro else 150,
            easing = NetClashEasing.Standard,
        ),
        label = "textFieldLineColor",
    )
    val labelColor by animateColorAsState(
        targetValue = if (isError) palette.error else palette.textSecondary,
        animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
        label = "textFieldLabelColor",
    )
    val textColor = if (enabled) palette.textPrimary else palette.textSecondary
    val placeholderColor = palette.textSecondary.copy(alpha = if (enabled) 1f else 0.6f)
    val textStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = textColor,
    )

    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label,
                modifier = Modifier.padding(start = 2.dp, bottom = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused },
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = textStyle,
            cursorBrush = SolidColor(palette.accent),
            decorationBox = { innerTextField ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 17.sp,
                                    lineHeight = 24.sp,
                                ),
                                color = placeholderColor,
                                maxLines = if (singleLine) 1 else maxLines,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(lineColor),
                    )
                }
            },
        )
        if (supportingText != null) {
            Text(
                text = supportingText,
                modifier = Modifier.padding(start = 2.dp, top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = labelColor,
            )
        }
    }
}
