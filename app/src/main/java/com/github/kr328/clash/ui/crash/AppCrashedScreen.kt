package com.github.kr328.clash.ui.crash

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import com.github.kr328.clash.ui.components.motion.NetClashContentSwap
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.R
import com.github.kr328.clash.common.compat.versionCodeCompat
import com.github.kr328.clash.common.log.Log
import com.github.kr328.clash.log.SystemLogcat
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AppCrashedRoute(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val logs by produceState<String?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                Log.i(
                    "App version: versionName = ${packageInfo.versionName} " +
                        "versionCode = ${packageInfo.versionCodeCompat}",
                )
                SystemLogcat.dumpCrash()
            }.getOrElse { error ->
                error.message.orEmpty()
            }
        }
    }

    BackHandler(onBack = onExit)

    AppCrashedScreen(
        logs = logs,
        onBack = onExit,
        modifier = modifier,
    )
}

@Composable
fun AppCrashedScreen(
    logs: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    Scaffold(
        modifier = modifier,
        containerColor = palette.surfaceCanvas,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NetClashTopBar(
                title = stringResource(R.string.app_crashed_title),
                onBack = onBack,
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val contentKey = when {
                logs == null -> 0
                logs.isBlank() -> 1
                else -> 2
            }
            NetClashContentSwap(
                targetState = contentKey,
                modifier = Modifier.fillMaxSize(),
                enterMillis = 160,
                exitMillis = 140,
                label = "crashContentState",
            ) { key ->
                when (key) {
                    0 -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = palette.accent,
                                strokeWidth = 2.dp,
                            )
                            Text(
                                text = stringResource(R.string.app_crashed_loading),
                                modifier = Modifier.padding(top = NetClashSpacing.md),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                            )
                        }
                    }

                    1 -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = inner.calculateTopPadding(),
                                    start = NetClashSpacing.pageHorizontal,
                                    end = NetClashSpacing.pageHorizontal,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.app_crashed_empty),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .widthIn(max = NetClashSpacing.contentMaxWidth)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(
                                    start = NetClashSpacing.pageHorizontal,
                                    end = NetClashSpacing.pageHorizontal,
                                    top = inner.calculateTopPadding() + NetClashSpacing.pageTop,
                                    bottom = NetClashSpacing.pageBottom,
                                ),
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = NetClashShapeTokens.card,
                                colors = CardDefaults.cardColors(
                                    containerColor = palette.surfaceCard,
                                    contentColor = palette.textPrimary,
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = logs ?: "",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                horizontal = NetClashSpacing.cardPadding,
                                                vertical = NetClashSpacing.lg,
                                            ),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 20.sp,
                                        ),
                                        color = palette.textPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
