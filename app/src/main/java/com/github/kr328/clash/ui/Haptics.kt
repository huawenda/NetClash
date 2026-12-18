package com.github.kr328.clash.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * 统一的触感反馈入口。
 *
 * - [tick]：轻触，用于选择、刷新这类高频动作
 * - [confirm]：确认感，用于一次性动作
 */
class Haptics internal constructor(private val view: View) {

    fun tick() {
        perform(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun confirm() {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        perform(constant)
    }

    private fun perform(constant: Int) {
        runCatching { view.performHapticFeedback(constant) }
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { Haptics(view) }
}
