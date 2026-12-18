package com.github.kr328.clash.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TooltipState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.theme.NetClashSpacing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 单行省略文本的 Tooltip 状态。只有文本实际溢出时才会触发 Tooltip。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Stable
internal class ElidedTextState internal constructor(
    internal val tooltipState: TooltipState,
    private val scope: CoroutineScope,
) {
    var overflow by mutableStateOf(false)
        private set

    private var hideJob: Job? = null

    fun updateOverflow(result: TextLayoutResult) {
        overflow = result.hasVisualOverflow
    }

    fun show() {
        if (!overflow) return
        hideJob?.cancel()
        hideJob = scope.launch {
            launch {
                delay(3000)
                tooltipState.dismiss()
            }
            tooltipState.show()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun rememberElidedTextState(): ElidedTextState {
    val tooltipState = rememberTooltipState()
    val scope = rememberCoroutineScope()
    return remember(tooltipState, scope) {
        ElidedTextState(tooltipState = tooltipState, scope = scope)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ElidedTextTooltipBox(
    text: String,
    state: ElidedTextState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            TooltipAnchorPosition.Above,
        ),
        tooltip = {
            PlainTooltip {
                Text(text = text, style = MaterialTheme.typography.bodyMedium)
            }
        },
        state = state.tooltipState,
        modifier = modifier,
        enableUserInput = false,
    ) {
        content()
    }
}

/**
 * 单行 + 省略号；仅当文本溢出时，点击显示完整内容（3 秒后自动收起）。
 */
@Composable
internal fun ElidedText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Start,
    state: ElidedTextState = rememberElidedTextState(),
    interactive: Boolean = true,
) {
    val contentAlignment = if (textAlign == TextAlign.End) {
        Alignment.CenterEnd
    } else {
        Alignment.CenterStart
    }
    val onClickLabel = stringResource(R.string.action_show_full)
    Box(
        modifier = modifier.heightIn(min = NetClashSpacing.minTouchTarget),
        contentAlignment = contentAlignment,
    ) {
        ElidedTextTooltipBox(
            text = text,
            state = state,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (interactive && state.overflow) {
                            Modifier.clickable(
                                role = Role.Button,
                                onClickLabel = onClickLabel,
                                onClick = state::show,
                            )
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = contentAlignment,
            ) {
                Text(
                    text = text,
                    style = style,
                    color = color,
                    textAlign = textAlign,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = state::updateOverflow,
                )
            }
        }
    }
}
