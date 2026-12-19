package com.github.kr328.clash.ui.appsettings

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.github.kr328.clash.R
import com.github.kr328.clash.RestartReceiver
import com.github.kr328.clash.common.util.componentName
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.design.store.UiStore.Companion.mainActivityAlias
import com.github.kr328.clash.remote.Broadcasts
import com.github.kr328.clash.remote.Remote
import com.github.kr328.clash.service.store.ServiceStore
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.components.SwitchRow
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashSpacing
import java.util.UUID

@Composable
fun AppSettingsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val uiStore = remember { UiStore(context) }
    val serviceStore = remember { ServiceStore(context) }

    var autoRestart by remember { mutableStateOf(isAutoRestartEnabled(context)) }
    var hideAppIcon by remember { mutableStateOf(uiStore.hideAppIcon) }
    var hideFromRecents by remember { mutableStateOf(uiStore.hideFromRecents) }
    var dynamicNotification by remember { mutableStateOf(serviceStore.dynamicNotification) }
    var clashRunning by remember { mutableStateOf(Remote.broadcasts.clashRunning) }

    DisposableEffect(Unit) {
        val observer = object : Broadcasts.Observer {
            override fun onServiceRecreated() {
                clashRunning = Remote.broadcasts.clashRunning
            }

            override fun onStarted() {
                clashRunning = true
            }

            override fun onStopped(cause: String?) {
                clashRunning = false
            }

            override fun onProfileChanged() = Unit
            override fun onProfileLoaded() = Unit
            override fun onProfileUpdateCompleted(uuid: UUID?) = Unit
            override fun onProfileUpdateFailed(uuid: UUID?, reason: String?) = Unit
        }
        Remote.broadcasts.addObserver(observer)
        onDispose {
            Remote.broadcasts.removeObserver(observer)
        }
    }

    BackHandler(onBack = onBack)

    AppSettingsScreen(
        autoRestart = autoRestart,
        onAutoRestartChange = { value ->
            autoRestart = value
            setAutoRestartEnabled(context, value)
        },
        hideAppIcon = hideAppIcon,
        onHideAppIconChange = { value ->
            hideAppIcon = value
            uiStore.hideAppIcon = value
            setMainAliasEnabled(context, !value)
        },
        hideFromRecents = hideFromRecents,
        onHideFromRecentsChange = { value ->
            hideFromRecents = value
            uiStore.hideFromRecents = value
            applyExcludeFromRecents(context, value)
        },
        dynamicNotification = dynamicNotification,
        onDynamicNotificationChange = { value ->
            dynamicNotification = value
            serviceStore.dynamicNotification = value
        },
        clashRunning = clashRunning,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun AppSettingsScreen(
    autoRestart: Boolean,
    onAutoRestartChange: (Boolean) -> Unit,
    hideAppIcon: Boolean,
    onHideAppIconChange: (Boolean) -> Unit,
    hideFromRecents: Boolean,
    onHideFromRecentsChange: (Boolean) -> Unit,
    dynamicNotification: Boolean,
    onDynamicNotificationChange: (Boolean) -> Unit,
    clashRunning: Boolean,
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
                title = stringResource(R.string.app_settings_title),
                onBack = onBack,
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = NetClashSpacing.contentMaxWidth)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = NetClashSpacing.pageHorizontal,
                    end = NetClashSpacing.pageHorizontal,
                    top = inner.calculateTopPadding() + NetClashSpacing.pageTop,
                    bottom = NetClashSpacing.pageBottom,
                ),
                verticalArrangement = Arrangement.spacedBy(NetClashSpacing.sectionGap),
            ) {
                item {
                    SettingsSection(
                        title = stringResource(R.string.app_settings_section_behavior),
                    ) {
                        SwitchRow(
                            label = stringResource(R.string.app_settings_auto_restart),
                            subtitle = stringResource(R.string.app_settings_auto_restart_summary),
                            checked = autoRestart,
                            onCheckedChange = onAutoRestartChange,
                        )
                    }
                }
                item {
                    SettingsSection(
                        title = stringResource(R.string.app_settings_section_interface),
                    ) {
                        SwitchRow(
                            label = stringResource(R.string.app_settings_hide_app_icon),
                            subtitle = stringResource(R.string.app_settings_hide_app_icon_summary),
                            checked = hideAppIcon,
                            onCheckedChange = onHideAppIconChange,
                        )
                        SwitchRow(
                            label = stringResource(R.string.app_settings_hide_from_recents),
                            subtitle = stringResource(
                                R.string.app_settings_hide_from_recents_summary,
                            ),
                            checked = hideFromRecents,
                            onCheckedChange = onHideFromRecentsChange,
                        )
                    }
                }
                item {
                    SettingsSection(
                        title = stringResource(R.string.app_settings_section_service),
                    ) {
                        SwitchRow(
                            label = stringResource(R.string.app_settings_show_traffic),
                            subtitle = stringResource(
                                if (clashRunning) {
                                    R.string.app_settings_show_traffic_running
                                } else {
                                    R.string.app_settings_show_traffic_summary
                                },
                            ),
                            checked = dynamicNotification,
                            enabled = !clashRunning,
                            onCheckedChange = onDynamicNotificationChange,
                        )
                    }
                }
            }
        }
    }
}

private fun isAutoRestartEnabled(context: Context): Boolean {
    return context.packageManager.getComponentEnabledSetting(
        RestartReceiver::class.componentName,
    ) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
}

private fun setAutoRestartEnabled(context: Context, enabled: Boolean) {
    context.packageManager.setComponentEnabledSetting(
        RestartReceiver::class.componentName,
        if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        },
        PackageManager.DONT_KILL_APP,
    )
}

private fun setMainAliasEnabled(context: Context, enabled: Boolean) {
    context.packageManager.setComponentEnabledSetting(
        context.mainActivityAlias,
        if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        },
        PackageManager.DONT_KILL_APP,
    )
}

private fun applyExcludeFromRecents(context: Context, exclude: Boolean) {
    val activityManager = context.getSystemService(ActivityManager::class.java) ?: return
    activityManager.appTasks.forEach { task ->
        task.setExcludeFromRecents(exclude)
    }
}
