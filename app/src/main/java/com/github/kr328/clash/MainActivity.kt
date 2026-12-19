package com.github.kr328.clash

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

/**
 * 兼容入口：通知栏、VPN 设置、快捷设置、拨号暗码等仍指向 MainActivity 的入口
 * 统一跳转到 Compose 主界面。
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        redirectToComposeMain()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        redirectToComposeMain()
    }

    private fun redirectToComposeMain() {
        startActivity(
            Intent(this, ComposeMainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        )
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
