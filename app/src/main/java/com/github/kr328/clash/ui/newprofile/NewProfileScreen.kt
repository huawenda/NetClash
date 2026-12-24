package com.github.kr328.clash.ui.newprofile

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import com.github.kr328.clash.ui.components.NetClashSnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.kr328.clash.PropertiesActivity
import com.github.kr328.clash.R
import com.github.kr328.clash.common.constants.Intents
import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.common.util.setUUID
import com.github.kr328.clash.ui.components.HubRow
import com.github.kr328.clash.ui.components.motion.NetClashFadeVisibility
import com.github.kr328.clash.ui.components.motion.NetClashMountFade
import com.github.kr328.clash.ui.components.NetClashTopBar
import com.github.kr328.clash.ui.components.SettingDivider
import com.github.kr328.clash.ui.components.SettingsSection
import com.github.kr328.clash.ui.icons.AutoMirroredIcon
import com.github.kr328.clash.ui.profiles.UrlProfileDialog
import com.github.kr328.clash.ui.profiles.queryDisplayName
import com.github.kr328.clash.ui.theme.NetClashPalette
import com.github.kr328.clash.ui.theme.NetClashShapeTokens
import com.github.kr328.clash.ui.theme.NetClashSpacing
import io.github.g00fy2.quickie.QRResult
import io.github.g00fy2.quickie.QRResult.QRError
import io.github.g00fy2.quickie.QRResult.QRMissingPermission
import io.github.g00fy2.quickie.QRResult.QRSuccess
import io.github.g00fy2.quickie.QRResult.QRUserCanceled
import io.github.g00fy2.quickie.ScanQRCode

@Composable
fun NewProfileRoute(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewProfileViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var pendingExternal by remember { mutableStateOf<NewProfileProvider.External?>(null) }
    var showUrlDialog by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val displayName = queryDisplayName(context, uri)
                ?: context.getString(R.string.new_profile_default_name)
            viewModel.createFile(displayName, uri)
        }
    }

    val propertiesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            onExit()
        }
    }

    val externalLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val provider = pendingExternal
        pendingExternal = null
        if (result.resultCode != Activity.RESULT_OK || provider == null) {
            return@rememberLauncherForActivityResult
        }
        val data = result.data
        val uri = data?.data
        if (uri != null) {
            viewModel.createExternal(uri, data.getStringExtra(Intents.EXTRA_NAME))
        }
    }

    val qrLauncher = rememberLauncherForActivityResult(ScanQRCode()) { result ->
        when (result) {
            is QRSuccess -> {
                val url = result.content.rawValue
                    ?: result.content.rawBytes?.let { String(it) }.orEmpty()
                viewModel.createFromQr(url)
            }

            QRUserCanceled -> Unit
            QRMissingPermission -> viewModel.reportMessage(
                context.getString(R.string.new_profile_qr_no_permission),
            )

            is QRError -> viewModel.reportMessage(
                context.getString(R.string.new_profile_qr_exception),
            )
        }
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeMessage()
    }

    LaunchedEffect(state.createdUuid) {
        val uuid = state.createdUuid ?: return@LaunchedEffect
        viewModel.consumeCreated()
        propertiesLauncher.launch(
            PropertiesActivity::class.intent.setUUID(uuid),
        )
    }

    BackHandler(onBack = onExit)

    NewProfileScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onExit,
        onSelect = { provider ->
            when (provider) {
                NewProfileProvider.File -> filePicker.launch(arrayOf("*/*"))
                NewProfileProvider.Url -> showUrlDialog = true
                NewProfileProvider.Qr -> qrLauncher.launch(null)
                is NewProfileProvider.External -> {
                    pendingExternal = provider
                    externalLauncher.launch(provider.intent)
                }
            }
        },
        onOpenAppDetails = { provider ->
            val data = Uri.fromParts("package", provider.packageName, null)
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(data),
                )
            }
        },
        modifier = modifier,
    )

    if (showUrlDialog) {
        UrlProfileDialog(
            onDismiss = { showUrlDialog = false },
            onConfirm = { name, url ->
                showUrlDialog = false
                viewModel.createUrl(name, url)
            },
        )
    }
}

@Composable
fun NewProfileScreen(
    state: NewProfileUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onSelect: (NewProfileProvider) -> Unit,
    onOpenAppDetails: (NewProfileProvider.External) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val externalProviders = state.providers.filterIsInstance<NewProfileProvider.External>()

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = palette.surfaceCanvas,
            contentWindowInsets = WindowInsets(0),
            snackbarHost = {
                NetClashSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(
                            horizontal = NetClashSpacing.pageHorizontal,
                            vertical = NetClashSpacing.pageBottom,
                        ),
                )
            },
            topBar = {
                NetClashTopBar(
                    title = stringResource(R.string.new_profile_title),
                    onBack = onBack,
                )
            },
        ) { inner ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (state.loading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = palette.accent,
                            strokeWidth = 2.dp,
                        )
                    }
                } else {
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
                                title = stringResource(R.string.new_profile_section_builtin),
                                dividers = false,
                            ) {
                                HubRow(
                                    title = stringResource(R.string.new_profile_file),
                                    subtitle = stringResource(R.string.new_profile_file_summary),
                                    iconRes = R.drawable.ic_file,
                                    iconColor = Color(0xFF229AF0),
                                    enabled = !state.busy,
                                    onClick = { onSelect(NewProfileProvider.File) },
                                )
                                HubRow(
                                    title = stringResource(R.string.new_profile_url),
                                    subtitle = stringResource(R.string.new_profile_url_summary),
                                    iconRes = R.drawable.ic_link,
                                    iconColor = Color(0xFF2FBBCD),
                                    enabled = !state.busy,
                                    onClick = { onSelect(NewProfileProvider.Url) },
                                )
                                HubRow(
                                    title = stringResource(R.string.new_profile_qr),
                                    subtitle = stringResource(R.string.new_profile_qr_summary),
                                    iconRes = R.drawable.ic_qr,
                                    iconColor = Color(0xFFB46CE8),
                                    enabled = !state.busy,
                                    onClick = { onSelect(NewProfileProvider.Qr) },
                                )
                            }
                        }

                        if (externalProviders.isNotEmpty()) {
                            item {
                                SettingsSection(
                                    title = stringResource(R.string.new_profile_section_apps),
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        externalProviders.forEachIndexed { index, provider ->
                                            ExternalProviderRow(
                                                provider = provider,
                                                enabled = !state.busy,
                                                showDivider = index > 0,
                                                onClick = { onSelect(provider) },
                                                onLongClick = { onOpenAppDetails(provider) },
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

        NetClashFadeVisibility(
            visible = state.busy,
            modifier = Modifier.fillMaxSize(),
            label = "creatingOverlayVisibility",
        ) {
            CreatingOverlay()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExternalProviderRow(
    provider: NewProfileProvider.External,
    enabled: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current
    val icon = remember(provider.packageName, provider.name) {
        provider.icon?.let { drawable ->
            runCatching { drawable.toBitmap(96, 96).asImageBitmap() }.getOrNull()
        }
    }
    val detailsLabel = stringResource(R.string.new_profile_app_details)

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = NetClashSpacing.rowMinHeightHub)
                .combinedClickable(
                    enabled = enabled,
                    role = Role.Button,
                    onLongClickLabel = detailsLabel,
                    onLongClick = onLongClick,
                    onClick = onClick,
                )
                .padding(
                    horizontal = NetClashSpacing.rowHorizontal,
                    vertical = NetClashSpacing.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(NetClashSpacing.iconTileSize)
                        .clip(NetClashShapeTokens.iconTile),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(NetClashSpacing.iconTileSize)
                        .clip(NetClashShapeTokens.iconTile)
                        .background(palette.surfaceSelected),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_link),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = palette.accentStrong,
                    )
                }
            }
            Spacer(Modifier.width(NetClashSpacing.lg))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = provider.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = provider.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(NetClashSpacing.sm))
            AutoMirroredIcon(
                resId = R.drawable.ic_chevron_right,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = palette.textSecondary,
            )
        }
        if (showDivider) {
            SettingDivider(
                startPadding = 64.dp,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun CreatingOverlay(
    modifier: Modifier = Modifier,
) {
    val palette = NetClashPalette.current

    NetClashMountFade(
        modifier = modifier.fillMaxSize(),
        label = "creatingOverlay",
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                shape = NetClashShapeTokens.card,
                colors = CardDefaults.cardColors(
                    containerColor = palette.surfaceCard,
                    contentColor = palette.textPrimary,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = NetClashSpacing.xl,
                        vertical = NetClashSpacing.cardPadding,
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(NetClashSpacing.md),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = palette.accent,
                        strokeWidth = 2.dp,
                    )
                    Text(
                        text = stringResource(R.string.new_profile_creating),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary,
                    )
                }
            }
        }
    }
}
