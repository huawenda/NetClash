package com.github.kr328.clash.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.github.kr328.clash.R
import com.github.kr328.clash.ui.components.NetClashFormDialog
import com.github.kr328.clash.ui.components.NetClashTextField
import com.github.kr328.clash.ui.components.RadioOptionDialog
import com.github.kr328.clash.ui.components.SettingRow

/** 三态（不修改 / 启用 / 禁用）设置行。 */
@Composable
internal fun BooleanSettingRow(
    label: String,
    value: Boolean?,
    onValueChange: (Boolean?) -> Unit,
    @StringRes trueLabelRes: Int = R.string.override_enable,
    @StringRes falseLabelRes: Int = R.string.override_disable,
) {
    var showDialog by remember { mutableStateOf(false) }
    SettingRow(
        label = label,
        value = when (value) {
            true -> stringResource(trueLabelRes)
            false -> stringResource(falseLabelRes)
            null -> stringResource(R.string.override_dont_modify)
        },
        onClick = { showDialog = true },
    )
    if (showDialog) {
        RadioOptionDialog(
            title = label,
            options = listOf<Pair<Boolean?, String>>(
                null to stringResource(R.string.override_dont_modify),
                true to stringResource(trueLabelRes),
                false to stringResource(falseLabelRes),
            ),
            current = value,
            onDismiss = { showDialog = false },
            onSelect = {
                showDialog = false
                onValueChange(it)
            },
        )
    }
}

@Composable
internal fun <T> OptionSettingRow(
    label: String,
    value: T,
    options: List<Pair<T, String>>,
    onValueChange: (T) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    SettingRow(
        label = label,
        value = options.firstOrNull { it.first == value }?.second.orEmpty(),
        onClick = { showDialog = true },
    )
    if (showDialog) {
        RadioOptionDialog(
            title = label,
            options = options,
            current = value,
            onDismiss = { showDialog = false },
            onSelect = {
                showDialog = false
                onValueChange(it)
            },
        )
    }
}

@Composable
internal fun PortSettingRow(
    label: String,
    value: Int?,
    onValueChange: (Int?) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    SettingRow(
        label = label,
        value = value?.toString() ?: stringResource(R.string.override_dont_modify),
        onClick = { showDialog = true },
    )
    if (showDialog) {
        TextInputDialog(
            title = label,
            initial = value?.toString().orEmpty(),
            onDismiss = { showDialog = false },
            onConfirm = {
                showDialog = false
                onValueChange(it.trim().toIntOrNull())
            },
            validator = { text ->
                text.isBlank() || text.trim().toIntOrNull()?.let { it in 1..65535 } == true
            },
        )
    }
}

@Composable
internal fun StringSettingRow(
    label: String,
    value: String?,
    onValueChange: (String?) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    SettingRow(
        label = label,
        value = value?.takeIf { it.isNotBlank() } ?: stringResource(R.string.override_dont_modify),
        onClick = { showDialog = true },
    )
    if (showDialog) {
        TextInputDialog(
            title = label,
            initial = value.orEmpty(),
            onDismiss = { showDialog = false },
            onConfirm = {
                showDialog = false
                onValueChange(it.trim().takeIf { s -> s.isNotEmpty() })
            },
        )
    }
}

@Composable
internal fun ListSettingRow(
    label: String,
    value: List<String>?,
    onValueChange: (List<String>?) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    SettingRow(
        label = label,
        value = value?.takeIf { it.isNotEmpty() }?.joinToString(", ")
            ?: stringResource(R.string.override_dont_modify),
        onClick = { showDialog = true },
    )
    if (showDialog) {
        ListInputDialog(
            title = label,
            initial = value,
            onDismiss = { showDialog = false },
            onConfirm = {
                showDialog = false
                onValueChange(it)
            },
        )
    }
}

@Composable
internal fun TextInputDialog(
    title: String,
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    validator: (String) -> Boolean = { true },
) {
    var text by remember { mutableStateOf(initial) }
    NetClashFormDialog(
        title = title,
        onDismissRequest = onDismiss,
        onDismiss = onDismiss,
        content = {
            NetClashTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = !validator(text),
            )
        },
        confirmText = stringResource(R.string.action_confirm),
        onConfirm = { onConfirm(text) },
        confirmEnabled = validator(text),
    )
}

@Composable
internal fun ListInputDialog(
    title: String,
    initial: List<String>?,
    onDismiss: () -> Unit,
    onConfirm: (List<String>?) -> Unit,
) {
    var text by remember { mutableStateOf(initial.orEmpty().joinToString("\n")) }
    NetClashFormDialog(
        title = title,
        onDismissRequest = onDismiss,
        onDismiss = onDismiss,
        content = {
            NetClashTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                minLines = 1,
                maxLines = 6,
            )
        },
        confirmText = stringResource(R.string.action_confirm),
        onConfirm = {
            val items = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
            onConfirm(items.takeIf { it.isNotEmpty() })
        },
    )
}
