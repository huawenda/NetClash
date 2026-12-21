package com.github.kr328.clash.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.ui.theme.LocalIsDarkTheme
import com.github.kr328.clash.ui.theme.NetClashDuration
import com.github.kr328.clash.ui.theme.NetClashEasing
import com.github.kr328.clash.ui.theme.NetClashPalette

private val FieldShape = RoundedCornerShape(14.dp)

/**
 * 弹窗内统一填充式输入框（与弹窗里选项行、输入槽同一套「内凹控件槽」语言）：
 * - `14 dp` 圆角、`surfaceCanvas` 填充底（浅色浅灰槽、暗色深槽）+ `1 dp` 描边
 * - 静息描边弱化；聚焦切换 accent 描边（1.5 dp）且标签变 accent；错误态 error 描边与文案
 * - 标签内嵌在输入槽顶部（12 sp 次要色），有值/空值结构稳定；支持单行/多行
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
    val isDark = LocalIsDarkTheme.current
    var focused by remember { mutableStateOf(false) }
    val active = focused && enabled
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> palette.error
            active -> palette.accent
            else -> if (isDark) {
                Color.White.copy(alpha = 0.08f)
            } else {
                lerp(palette.divider, palette.controlOff, 0.22f)
            }
        },
        animationSpec = tween(
            durationMillis = if (isError) NetClashDuration.Micro else 150,
            easing = NetClashEasing.Standard,
        ),
        label = "textFieldBorderColor",
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> palette.error
            active -> palette.accent
            else -> palette.textSecondary
        },
        animationSpec = tween(NetClashDuration.Micro, easing = NetClashEasing.Standard),
        label = "textFieldLabelColor",
    )
    val textColor = if (enabled) palette.textPrimary else palette.textSecondary
    val placeholderColor = palette.textSecondary.copy(alpha = if (enabled) 1f else 0.6f)
    val textStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = textColor,
    )
    val fieldShape = FieldShape

    Column(modifier = modifier) {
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(fieldShape)
                        .background(palette.surfaceCanvas)
                        .border(
                            width = if (isError || active) 1.5.dp else 1.dp,
                            color = borderColor,
                            shape = fieldShape,
                        )
                        .padding(
                            horizontal = 14.dp,
                            vertical = if (label != null) 9.dp else 12.dp,
                        ),
                ) {
                    if (label != null) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                            ),
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 22.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                ),
                                color = placeholderColor,
                                maxLines = if (singleLine) 1 else maxLines,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                }
            },
        )
        if (supportingText != null) {
            Text(
                text = supportingText,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) palette.error else palette.textSecondary,
            )
        }
    }
}
