package com.github.kr328.clash.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring

/**
 * M3E expressive 动效规格，取值与 material3 1.5.0 `MotionScheme.expressive()` 一致。
 *
 * material3 1.4.0 尚未公开 `MotionScheme`，升级到 1.5.0 后可直接替换为
 * `MaterialTheme.motionScheme.*`。
 */
object NetClashMotion {
    fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> =
        spring<T>(dampingRatio = 0.8f, stiffness = 380f)

    fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> =
        spring<T>(dampingRatio = 0.6f, stiffness = 800f)

    fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> =
        spring<T>(dampingRatio = 0.8f, stiffness = 200f)

    fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> =
        spring<T>(dampingRatio = 1f, stiffness = 1600f)

    fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> =
        spring<T>(dampingRatio = 1f, stiffness = 3800f)

    fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> =
        spring<T>(dampingRatio = 1f, stiffness = 800f)
}
