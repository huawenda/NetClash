package com.github.kr328.clash.ui

/**
 * 将名称开头连续的 emoji / 旗帜符号与后续文本拆开。
 * 返回 `(图标文本, 剩余标题)`；没有前导 emoji 时图标为 null。
 */
internal fun splitLeadingEmoji(name: String): Pair<String?, String> {
    if (name.isEmpty()) return null to name
    val firstType = Character.getType(name.codePointAt(0))
    if (firstType != Character.OTHER_SYMBOL.toInt()) return null to name

    val icon = StringBuilder()
    var index = 0
    while (index < name.length) {
        val codePoint = name.codePointAt(index)
        val type = Character.getType(codePoint)
        val isSymbol = type == Character.OTHER_SYMBOL.toInt() ||
            type == Character.MODIFIER_SYMBOL.toInt()
        val isJoiner = codePoint == 0x200D ||
            type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.FORMAT.toInt()
        if (!isSymbol && !isJoiner) break
        icon.appendCodePoint(codePoint)
        index += Character.charCount(codePoint)
    }

    val iconText = icon.toString()
    val title = name.substring(index).trimStart()
    return if (iconText.isNotEmpty() && title.isNotEmpty()) {
        iconText to title
    } else {
        null to name
    }
}
