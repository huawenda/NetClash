package com.github.kr328.clash.ui.access

import android.Manifest.permission.INTERNET
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.design.model.AppInfo
import com.github.kr328.clash.design.model.AppInfoSort
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.remote.StatusClient
import com.github.kr328.clash.service.store.ServiceStore
import com.github.kr328.clash.util.startClashService
import com.github.kr328.clash.util.stopClashService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AccessControlUiState(
    val loading: Boolean = true,
    val apps: List<AppInfo> = emptyList(),
    val selected: Set<String> = emptySet(),
    val query: String = "",
    val searchActive: Boolean = false,
    val sort: AppInfoSort = AppInfoSort.Label,
    val reverse: Boolean = false,
    val includeSystemApps: Boolean = false,
    val message: String? = null,
)

private data class InstalledApp(
    val info: AppInfo,
    val isSystemApp: Boolean,
)

class AccessControlViewModel(application: Application) : AndroidViewModel(application) {
    private val uiStore = UiStore(application)
    private val persistScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(AccessControlUiState())
    val state: StateFlow<AccessControlUiState> = _state.asStateFlow()

    private var installedApps: List<InstalledApp> = emptyList()
    private var selectedPackages: Set<String> = emptySet()
    private var originalSelected: Set<String> = emptySet()

    init {
        viewModelScope.launch {
            val initialSelected = withContext(Dispatchers.IO) {
                ServiceStore(application).accessControlPackages.toSet()
            }
            originalSelected = initialSelected
            selectedPackages = initialSelected
            _state.update {
                it.copy(
                    selected = initialSelected,
                    sort = uiStore.accessControlSort,
                    reverse = uiStore.accessControlReverse,
                    includeSystemApps = uiStore.accessControlSystemApp,
                )
            }
            reloadApps()
        }
    }

    fun toggleApp(packageName: String) {
        selectedPackages = if (packageName in selectedPackages) {
            selectedPackages - packageName
        } else {
            selectedPackages + packageName
        }
        _state.update { it.copy(selected = selectedPackages) }
    }

    fun selectAll() {
        selectedPackages = _state.value.apps.mapTo(mutableSetOf(), AppInfo::packageName)
        _state.update { it.copy(selected = selectedPackages) }
    }

    fun selectNone() {
        selectedPackages = emptySet()
        _state.update { it.copy(selected = emptySet()) }
    }

    fun selectInvert() {
        val visible = _state.value.apps.mapTo(mutableSetOf(), AppInfo::packageName)
        selectedPackages = visible - selectedPackages
        _state.update { it.copy(selected = selectedPackages) }
    }

    fun toggleSearch() {
        val active = !_state.value.searchActive
        _state.update {
            it.copy(
                searchActive = active,
                query = if (active) it.query else "",
            )
        }
        publishVisible()
    }

    fun setQuery(query: String) {
        _state.update { it.copy(query = query) }
        publishVisible()
    }

    fun setSort(sort: AppInfoSort) {
        uiStore.accessControlSort = sort
        _state.update { it.copy(sort = sort) }
        publishVisible()
    }

    fun setReverse(reverse: Boolean) {
        uiStore.accessControlReverse = reverse
        _state.update { it.copy(reverse = reverse) }
        publishVisible()
    }

    fun setIncludeSystemApps(include: Boolean) {
        uiStore.accessControlSystemApp = include
        _state.update { it.copy(includeSystemApps = include) }
        publishVisible()
    }

    fun importFromClipboard() {
        val app = getApplication<Application>()
        val clipboard = app.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = clipboard?.primaryClip
        val packages = if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).text
                ?.toString()
                .orEmpty()
                .lineSequence()
                .map(String::trim)
                .filter(String::isNotEmpty)
                .toSet()
        } else {
            emptySet()
        }
        val visiblePackages = _state.value.apps.mapTo(mutableSetOf(), AppInfo::packageName)
        selectedPackages = visiblePackages.intersect(packages)
        _state.update {
            it.copy(
                selected = selectedPackages,
                message = app.getString(
                    R.string.access_imported_count,
                    selectedPackages.size,
                ),
            )
        }
    }

    fun exportToClipboard() {
        val app = getApplication<Application>()
        val clipboard = app.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(
            ClipData.newPlainText(
                "packages",
                selectedPackages.joinToString("\n"),
            ),
        )
        _state.update {
            it.copy(
                message = app.getString(
                    R.string.access_exported_count,
                    selectedPackages.size,
                ),
            )
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private suspend fun reloadApps() {
        _state.update { it.copy(loading = true) }
        installedApps = loadInstalledApps()
        publishVisible(loading = false)
    }

    private fun publishVisible(loading: Boolean = _state.value.loading) {
        val current = _state.value
        val query = current.query.trim()
        val filtered = installedApps.asSequence()
            .filter { current.includeSystemApps || !it.isSystemApp }
            .map(InstalledApp::info)
            .filter {
                query.isEmpty() ||
                    it.label.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
            .toList()
        val selectedFirst = compareByDescending<AppInfo> {
            it.packageName in selectedPackages
        }
        val comparator = if (current.reverse) {
            selectedFirst.thenDescending(current.sort)
        } else {
            selectedFirst.then(current.sort)
        }
        _state.update {
            it.copy(
                loading = loading,
                apps = filtered.sortedWith(comparator),
            )
        }
    }

    private suspend fun loadInstalledApps(): List<InstalledApp> =
        withContext(Dispatchers.IO) {
            val app = getApplication<Application>()
            val pm = app.packageManager
            val placeholderIcon = ColorDrawable(Color.TRANSPARENT)
            pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
                .asSequence()
                .filter { it.packageName != app.packageName }
                .filter { it.applicationInfo != null }
                .filter {
                    it.requestedPermissions?.contains(INTERNET) == true ||
                        it.applicationInfo!!.uid < android.os.Process.FIRST_APPLICATION_UID
                }
                .map { packageInfo ->
                    val appInfo = packageInfo.applicationInfo!!
                    InstalledApp(
                        info = AppInfo(
                            packageName = packageInfo.packageName,
                            label = appInfo.loadLabel(pm).toString(),
                            icon = placeholderIcon,
                            installTime = packageInfo.firstInstallTime,
                            updateDate = packageInfo.lastUpdateTime,
                        ),
                        isSystemApp = appInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0,
                    )
                }
                .toList()
        }

    override fun onCleared() {
        commitSelection()
        super.onCleared()
    }

    private fun commitSelection() {
        val selected = selectedPackages.toSet()
        if (selected == originalSelected) return

        val app = getApplication<Application>()
        persistScope.launch {
            val store = ServiceStore(app)
            val changed = selected != store.accessControlPackages
            if (!changed) return@launch

            store.accessControlPackages = selected
            if (StatusClient(app).currentProfile() == null) return@launch

            app.stopClashService()
            var attempts = 0
            while (StatusClient(app).currentProfile() != null && attempts < 50) {
                delay(200)
                attempts++
            }
            app.startClashService()
        }
    }
}
