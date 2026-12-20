package com.github.kr328.clash.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens

internal val LocalSettingsSectionDividers = staticCompositionLocalOf { false }

/** 设置分组：可选卡片内标题 + 白色无阴影卡片。 */
@Composable
internal fun SettingsSection(
    title: String? = null,
    dividers: Boolean = true,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val palette = NetClashPalette.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = NetClashShapeTokens.card,
        colors = CardDefaults.cardColors(
            containerColor = palette.surfaceCard,
            contentColor = palette.textPrimary,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (!title.isNullOrBlank()) {
                SectionHeader(title = title, trailing = trailing)
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                CompositionLocalProvider(
                    LocalSettingsSectionDividers provides dividers,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        content()
                    }
                }
                if (dividers) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.surfaceCard)
                            .zIndex(1f),
                    )
                }
            }
        }
    }
}
