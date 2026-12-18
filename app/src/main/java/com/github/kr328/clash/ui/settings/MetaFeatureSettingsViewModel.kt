package com.github.kr328.clash.ui.settings

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.util.clashDir
import com.github.kr328.clash.util.withClash
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class GeoFileKind {
    GeoIp, GeoSite, Country, Asn
}

data class MetaFeatureSettingsUiState(
    val loaded: Boolean = false,
    val unifiedDelay: Boolean? = null,
    val geodataMode: Boolean? = null,
    val tcpConcurrent: Boolean? = null,
    val findProcessMode: ConfigurationOverride.FindProcessMode? = null,
    val snifferEnable: Boolean? = null,
    val forceDnsMapping: Boolean? = null,
    val parsePureIp: Boolean? = null,
    val overrideDestination: Boolean? = null,
    val forceDomain: List<String>? = null,
    val skipDomain: List<String>? = null,
    val skipSrcAddress: List<String>? = null,
    val skipDstAddress: List<String>? = null,
    val sniffHttpPorts: List<String>? = null,
    val sniffTlsPorts: List<String>? = null,
    val sniffQuicPorts: List<String>? = null,
    val message: String? = null,
)

class MetaFeatureSettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val app: Application
        get() = getApplication()

    private var config: ConfigurationOverride? = null

    private val _state = MutableStateFlow(MetaFeatureSettingsUiState())
    val state: StateFlow<MetaFeatureSettingsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val loaded = runCatching {
                withClash { queryOverride(Clash.OverrideSlot.Persist) }
            }.getOrNull() ?: ConfigurationOverride()
            config = loaded
            _state.update { snapshot(loaded).copy(message = it.message) }
        }
    }

    fun setUnifiedDelay(value: Boolean?) = mutate { it.unifiedDelay = value }
    fun setGeodataMode(value: Boolean?) = mutate { it.geodataMode = value }
    fun setTcpConcurrent(value: Boolean?) = mutate { it.tcpConcurrent = value }
    fun setFindProcessMode(value: ConfigurationOverride.FindProcessMode?) =
        mutate { it.findProcessMode = value }
    fun setSnifferEnable(value: Boolean?) = mutate { it.sniffer.enable = value }
    fun setForceDnsMapping(value: Boolean?) = mutate { it.sniffer.forceDnsMapping = value }
    fun setParsePureIp(value: Boolean?) = mutate { it.sniffer.parsePureIp = value }
    fun setOverrideDestination(value: Boolean?) = mutate { it.sniffer.overrideDestination = value }
    fun setForceDomain(value: List<String>?) = mutate { it.sniffer.forceDomain = value }
    fun setSkipDomain(value: List<String>?) = mutate { it.sniffer.skipDomain = value }
    fun setSkipSrcAddress(value: List<String>?) = mutate { it.sniffer.skipSrcAddress = value }
    fun setSkipDstAddress(value: List<String>?) = mutate { it.sniffer.skipDstAddress = value }
    fun setSniffHttpPorts(value: List<String>?) = mutate { it.sniffer.sniff.http.ports = value }
    fun setSniffTlsPorts(value: List<String>?) = mutate { it.sniffer.sniff.tls.ports = value }
    fun setSniffQuicPorts(value: List<String>?) = mutate { it.sniffer.sniff.quic.ports = value }

    fun reset() {
        viewModelScope.launch {
            runCatching { withClash { clearOverride(Clash.OverrideSlot.Persist) } }
            val fresh = ConfigurationOverride()
            config = fresh
            _state.update {
                snapshot(fresh).copy(message = app.getString(R.string.override_reset_done))
            }
        }
    }

    fun importGeo(kind: GeoFileKind, uri: Uri) {
        viewModelScope.launch {
            val message = runCatching {
                withContext(Dispatchers.IO) {
                    val displayName = queryDisplayName(uri).orEmpty()
                    val ext = "." + displayName.substringAfterLast('.', "")
                    if (ext !in VALID_DB_EXTENSIONS) {
                        throw IllegalArgumentException(app.getString(R.string.meta_geo_invalid_format))
                    }
                    val fileName = when (kind) {
                        GeoFileKind.GeoIp -> "geoip$ext"
                        GeoFileKind.GeoSite -> "geosite$ext"
                        GeoFileKind.Country -> "country$ext"
                        GeoFileKind.Asn -> "ASN$ext"
                    }
                    val output = File(app.clashDir, fileName)
                    app.contentResolver.openInputStream(uri)?.use { input ->
                        output.outputStream().use { out -> input.copyTo(out) }
                    } ?: throw IllegalStateException(app.getString(R.string.meta_geo_import_failed))
                }
                app.getString(R.string.meta_geo_imported)
            }.getOrElse {
                it.message ?: app.getString(R.string.meta_geo_import_failed)
            }
            _state.update { it.copy(message = message) }
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun mutate(block: (ConfigurationOverride) -> Unit) {
        val current = config ?: return
        val next = current.deepCopy()
        block(next)
        config = next
        _state.update { snapshot(next).copy(message = it.message) }
        viewModelScope.launch {
            runCatching {
                withClash { patchOverride(Clash.OverrideSlot.Persist, next) }
            }.onFailure { e ->
                _state.update { it.copy(message = e.message ?: app.getString(R.string.profiles_operation_failed)) }
            }
        }
    }

    private fun snapshot(c: ConfigurationOverride): MetaFeatureSettingsUiState =
        MetaFeatureSettingsUiState(
            loaded = true,
            unifiedDelay = c.unifiedDelay,
            geodataMode = c.geodataMode,
            tcpConcurrent = c.tcpConcurrent,
            findProcessMode = c.findProcessMode,
            snifferEnable = c.sniffer.enable,
            forceDnsMapping = c.sniffer.forceDnsMapping,
            parsePureIp = c.sniffer.parsePureIp,
            overrideDestination = c.sniffer.overrideDestination,
            forceDomain = c.sniffer.forceDomain,
            skipDomain = c.sniffer.skipDomain,
            skipSrcAddress = c.sniffer.skipSrcAddress,
            skipDstAddress = c.sniffer.skipDstAddress,
            sniffHttpPorts = c.sniffer.sniff.http.ports,
            sniffTlsPorts = c.sniffer.sniff.tls.ports,
            sniffQuicPorts = c.sniffer.sniff.quic.ports,
        )

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        app.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()

    private companion object {
        val VALID_DB_EXTENSIONS = setOf(".metadb", ".db", ".dat", ".mmdb")
    }
}
