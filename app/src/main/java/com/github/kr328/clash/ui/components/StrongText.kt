package com.github.kr328.clash.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight

/** 将 `<strong>...</strong>` 标记解析为加粗文本。 */
internal fun buildStrongText(raw: String): AnnotatedString = buildAnnotatedString {
    val tagRegex = Regex("</?strong>")
    var bold = false
    var last = 0

    fun appendChunk(chunk: String) {
        if (chunk.isEmpty()) return
        val style = SpanStyle(
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
        )
        pushStyle(style)
        append(chunk)
        pop()
    }

    tagRegex.findAll(raw).forEach { match ->
        appendChunk(raw.substring(last, match.range.first))
        bold = match.value == "<strong>"
        last = match.range.last + 1
    }
    appendChunk(raw.substring(last))
}
