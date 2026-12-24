package com.github.kr328.clash.ui.miuix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/**
 * 临时验证页：通过 `am start -n com.netscope.clash/com.github.kr328.clash.MainActivityAlias --ez miuix_probe true`
 * 拉起，用于确认 Miuix 主题、Scaffold 浮层宿主与 Material3 共存无冲突。
 */
@Composable
internal fun MiuixProbeScreen(onBack: () -> Unit) {
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    MiuixTheme(controller = controller) {
        var showDialog by remember { mutableStateOf(false) }
        var checked by remember { mutableStateOf(true) }
        var input by remember { mutableStateOf("") }

        Scaffold(
            topBar = {
                SmallTopAppBar(title = "Miuix 验证")
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Card {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(text = "Miuix 0.9.5-rc06 基础组件验证")
                        Text(text = "主题色：${MiuixTheme.colorScheme.primary}")
                        Switch(checked = checked, onCheckedChange = { checked = it })
                        TextField(value = input, onValueChange = { input = it }, label = "输入测试")
                        TextButton(
                            text = "打开 OverlayDialog",
                            onClick = { showDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = "返回 NetClash")
                        }
                    }
                }
            }

            OverlayDialog(
                title = "Miuix 弹窗",
                summary = "验证 Scaffold 的 MiuixPopupHost 浮层宿主",
                show = showDialog,
                onDismissRequest = { showDialog = false },
            ) {
                TextButton(
                    text = "确定",
                    onClick = { showDialog = false },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
