package com.github.kr328.clash.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object NetClashShapeTokens {
    val card = RoundedCornerShape(16.dp)
    val hero = RoundedCornerShape(20.dp)
    val dialog = RoundedCornerShape(20.dp)
    val iconTile = RoundedCornerShape(9.dp)
    val themePreview = RoundedCornerShape(12.dp)
    val field = RoundedCornerShape(12.dp)
    val pill = CircleShape
}

/** Material 形状槽位与 NetClash 组件语义形状。 */
val NetClashShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = NetClashShapeTokens.themePreview,
    large = NetClashShapeTokens.card,
    extraLarge = RoundedCornerShape(28.dp),
)
