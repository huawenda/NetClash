package com.github.kr328.clash.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.compositionLocalOf

object NetClashDuration {
    const val PressIn = 90
    const val PressOut = 140
    const val Micro = 120
    const val Short = 160
    const val Medium = 200
    const val Long = 240
    const val ScrollToTop = 280
    const val Theme = 200
}

object NetClashEasing {
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val Linear = LinearEasing
}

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

    fun <T> standardTween(durationMillis: Int = NetClashDuration.Medium): TweenSpec<T> =
        tween(durationMillis, easing = NetClashEasing.Standard)

    fun <T> enterTween(durationMillis: Int = NetClashDuration.Medium): TweenSpec<T> =
        tween(durationMillis, easing = NetClashEasing.EmphasizedDecelerate)

    fun <T> exitTween(durationMillis: Int = NetClashDuration.PressOut): TweenSpec<T> =
        tween(durationMillis, easing = NetClashEasing.EmphasizedAccelerate)
}

/** 系统关闭动画（animator_duration_scale = 0）时由主题根提供。 */
val LocalReducedMotion = compositionLocalOf { false }
