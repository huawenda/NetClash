package com.github.kr328.clash.ui.home

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.kr328.clash.R
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.remote.Broadcasts
import com.github.kr328.clash.remote.Remote
import com.github.kr328.clash.service.store.ServiceStore
import com.github.kr328.clash.util.startClashService
import com.github.kr328.clash.util.stopClashService
import com.github.kr328.clash.util.withClash
import com.github.kr328.clash.util.withProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.SocketTimeoutException
import java.net.URL
import java.util.UUID

enum class LatencyTarget(
    val labelRes: Int,
    val host: String,
    val url: String,
) {
    BAIDU(R.string.home_latency_baidu, "www.baidu.com", "https://www.baidu.com/favicon.ico"),
    TENCENT(R.string.home_latency_tencent, "www.qq.com", "https://www.qq.com/favicon.ico"),
    GITHUB(R.string.home_latency_github, "github.com", "https://github.com/favicon.ico"),
    GOOGLE(R.string.home_latency_google, "www.google.com", "https://www.google.com/generate_204"),
}

enum class LatencyFailure {
    TIMEOUT,
    UNREACHABLE,
    FAILED,
}

enum class NetworkTransport {
    WIFI,
    MOBILE,
}

data class LatencyResult(
    val latencyMs: Long? = null,
    val failure: LatencyFailure? = null,
)

data class HomeUiState(
    val running: Boolean = false,
    val networkTransport: NetworkTransport? = null,
    val profileName: String? = null,
    val currentNode: String? = null,
    val exitIp: String? = null,
    val publicIpv6: String? = null,
    val publicIsp: String? = null,
    val publicAsn: String? = null,
    val publicLocation: String? = null,
    val publicInfoLoading: Boolean = false,
    val latencyResults: Map<LatencyTarget, LatencyResult> = emptyMap(),
    val latencyTesting: Boolean = false,
    val refreshing: Boolean = false,
    val forwardedBytes: Long = 0L,
    val busy: Boolean = false,
    val vpnRequest: Intent? = null,
    val messageRes: Int? = null,
)

private data class PublicEgressInfo(
    val ipv4: String? = null,
    val ipv6: String? = null,
    val isp: String? = null,
    val asn: String? = null,
    val location: String? = null,
)

private data class IpGeoInfo(
    val isp: String? = null,
    val asn: String? = null,
    val location: String? = null,
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val uiStore = UiStore(application)
    private val serviceStore = ServiceStore(application)
    private val connectivityManager =
        application.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()
    private var publicEgressJob: Job? = null
    private var latencyJob: Job? = null
    private var connectWarmupInProgress = false

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = updateNetworkTransport()
        override fun onLost(network: Network) = updateNetworkTransport()
        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities,
        ) = updateNetworkTransport()
    }

    private val observer = object : Broadcasts.Observer {
        override fun onServiceRecreated() = refresh()
        override fun onStarted() = refresh()
        override fun onStopped(cause: String?) = refresh()
        override fun onProfileChanged() = refresh()
        override fun onProfileUpdateCompleted(uuid: UUID?) = Unit
        override fun onProfileUpdateFailed(uuid: UUID?, reason: String?) = Unit
        override fun onProfileLoaded() = refresh()
    }

    init {
        Remote.broadcasts.addObserver(observer)
        updateNetworkTransport()
        registerNetworkCallback()
        viewModelScope.launch {
            refreshNow()
            var nodeTick = 0
            while (isActive) {
                delay(TRAFFIC_REFRESH_INTERVAL_MS)
                updateNetworkTransport()
                if (_state.value.running) {
                    runCatching { withClash { queryTrafficTotal() } }
                        .onSuccess { total ->
                            _state.update { it.copy(forwardedBytes = total) }
                        }
                    nodeTick++
                    if (nodeTick >= NODE_REFRESH_INTERVAL_TICKS) {
                        nodeTick = 0
                        val node = queryCurrentNode()
                        if (node != null && node != _state.value.currentNode) {
                            _state.update { it.copy(currentNode = node) }
                            requestPublicEgress()
                            testLatency()
                        }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        Remote.broadcasts.removeObserver(observer)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching { connectivityManager?.unregisterNetworkCallback(networkCallback) }
        }
        super.onCleared()
    }

    private fun registerNetworkCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        val manager = connectivityManager ?: return
        runCatching { manager.registerDefaultNetworkCallback(networkCallback) }
    }

    private fun updateNetworkTransport() {
        val transport = queryNetworkTransport()
        if (transport != _state.value.networkTransport) {
            _state.update { it.copy(networkTransport = transport) }
        }
    }

    private fun queryNetworkTransport(): NetworkTransport? {
        val manager = connectivityManager ?: return null
        val capabilities = runCatching {
            manager.activeNetwork?.let { manager.getNetworkCapabilities(it) }
        }.getOrNull() ?: return null
        if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return null
        // VPN 网络的 NetworkCapabilities 继承底层传输类型，已连接时也能取到 WIFI / CELLULAR
        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkTransport.WIFI
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkTransport.MOBILE
            else -> null
        }
    }

    private fun refresh() {
        viewModelScope.launch { refreshNow() }
    }

    fun refreshFromPull() {
        if (_state.value.refreshing) return
        viewModelScope.launch {
            _state.update { it.copy(refreshing = true) }
            try {
                refreshNow(manual = true)
                latencyJob?.join()
                publicEgressJob?.join()
            } finally {
                _state.update { it.copy(refreshing = false) }
            }
        }
    }

    private suspend fun refreshNow(manual: Boolean = false) {
        val wasRunning = _state.value.running
        val running = Remote.broadcasts.clashRunning
        val profileName = runCatching { withProfile { queryActive()?.name } }.getOrNull()
        val forwarded = if (running) {
            runCatching { withClash { queryTrafficTotal() } }.getOrDefault(0L)
        } else {
            0L
        }
        val node = if (running) queryCurrentNode() else null
        if (!running) {
            publicEgressJob?.cancel()
            publicEgressJob = null
            latencyJob?.cancel()
            latencyJob = null
            connectWarmupInProgress = false
        }
        _state.update {
            val updated = it.copy(
                running = running,
                profileName = profileName,
                currentNode = node,
                forwardedBytes = forwarded,
            )
            if (running) {
                updated
            } else {
                updated.copy(
                    exitIp = null,
                    publicIpv6 = null,
                    publicIsp = null,
                    publicAsn = null,
                    publicLocation = null,
                    publicInfoLoading = false,
                    latencyResults = emptyMap(),
                    latencyTesting = false,
                )
            }
        }
        if (running) {
            requestPublicEgress()
        }
        when {
            manual -> testLatency()
            !running -> testLatency(
                targets = AUTO_TARGETS_WHEN_DISCONNECTED,
            )
            !wasRunning && !connectWarmupInProgress -> testConnectWarmupLatency()
            connectWarmupInProgress -> Unit
            else -> testLatency()
        }
    }

    private suspend fun queryCurrentNode(): String? = runCatching {
        withClash {
            val names = queryProxyGroupNames(uiStore.proxyExcludeNotSelectable)
            val groupName = uiStore.proxyLastGroup.takeIf { it in names }
                ?: names.firstOrNull()
                ?: return@withClash null
            val group = queryProxyGroup(groupName, ProxySort.Default)
            val selected = group.proxies.firstOrNull { it.name == group.now }
            val raw = selected?.let {
                if (it.isGroup) it.name else it.title.ifBlank { it.name }
            } ?: group.now
            raw.trim().takeIf { it.isNotEmpty() }
        }
    }.getOrNull()

    private fun requestPublicEgress() {
        publicEgressJob?.cancel()
        if (!_state.value.running) return
        _state.update { it.copy(publicInfoLoading = true) }
        publicEgressJob = viewModelScope.launch {
            val info = fetchPublicEgress()
            if (isActive && _state.value.running) {
                _state.update {
                    it.copy(
                        exitIp = info.ipv4,
                        publicIpv6 = info.ipv6,
                        publicIsp = info.isp,
                        publicAsn = info.asn,
                        publicLocation = info.location,
                        publicInfoLoading = false,
                    )
                }
            }
        }
    }

    fun testLatency(targets: List<LatencyTarget> = LatencyTarget.entries) {
        connectWarmupInProgress = false
        latencyJob?.cancel()
        _state.update { it.copy(latencyTesting = true, latencyResults = emptyMap()) }
        latencyJob = viewModelScope.launch {
            val proxy = resolveLatencyProxy()
            if (proxy == null) {
                if (isActive) _state.update { it.copy(latencyTesting = false) }
                return@launch
            }
            if (proxy != Proxy.NO_PROXY) {
                awaitClashReady()
                if (!isActive) return@launch
                if (!_state.value.running) {
                    _state.update { it.copy(latencyTesting = false) }
                    return@launch
                }
            }
            // 手动/刷新检测连续测两轮，丢弃第一轮，展示第二轮结果
            probeAllTargets(proxy, targets)
            if (!isActive) return@launch
            if (!_state.value.running && proxy != Proxy.NO_PROXY) {
                _state.update { it.copy(latencyTesting = false) }
                return@launch
            }
            val results = probeAllTargets(proxy, targets)
            if (isActive) {
                _state.update {
                    it.copy(
                        latencyResults = results,
                        latencyTesting = false,
                    )
                }
            }
        }
    }

    /**
     * 连接从 OFF 变为 ON 时：先静默跑一轮预热探测（只显示加载动效、丢弃结果），
     * 结束后立即自动再测一轮，作为最终展示结果。
     */
    private fun testConnectWarmupLatency() {
        connectWarmupInProgress = true
        latencyJob?.cancel()
        _state.update { it.copy(latencyTesting = true, latencyResults = emptyMap()) }
        latencyJob = viewModelScope.launch {
            try {
                val proxy = resolveLatencyProxy()
                if (proxy == null) {
                    if (isActive) _state.update { it.copy(latencyTesting = false) }
                    return@launch
                }
                // 服务启动广播早于配置加载与 TUN 挂载，等 Clash 核心就绪后再开始预热探测
                awaitClashReady()
                if (!isActive) return@launch
                if (!_state.value.running) {
                    _state.update { it.copy(latencyTesting = false) }
                    return@launch
                }
                // 预热轮：服务刚启动时上游可能尚未就绪，快速不可达时静默重试，直到有目标成功
                var warmAttempt = 0
                while (isActive && _state.value.running) {
                    val warm = probeAllTargets(proxy, LatencyTarget.entries)
                    if (warm.values.any { it.failure == null }) break
                    val fastFailure = warm.values.any {
                        it.failure == LatencyFailure.UNREACHABLE || it.failure == LatencyFailure.FAILED
                    }
                    if (!fastFailure || warmAttempt >= WARMUP_MAX_ATTEMPTS) break
                    warmAttempt++
                    delay(WARMUP_RETRY_DELAY_MS)
                }
                if (!isActive) return@launch
                if (!_state.value.running) {
                    _state.update { it.copy(latencyTesting = false) }
                    return@launch
                }
                delay(WARMUP_TO_FINAL_DELAY_MS)
                if (!isActive) return@launch
                if (!_state.value.running) {
                    _state.update { it.copy(latencyTesting = false) }
                    return@launch
                }
                val results = probeAllTargets(proxy, LatencyTarget.entries)
                if (isActive) {
                    _state.update {
                        it.copy(
                            latencyResults = results,
                            latencyTesting = false,
                        )
                    }
                }
            } finally {
                connectWarmupInProgress = false
            }
        }
    }

    /** 等待配置加载完成（核心能返回分组列表），避免在 TUN/配置就绪前探测导致全部不可达。 */
    private suspend fun awaitClashReady() {
        repeat(CORE_READY_WAIT_RETRIES) {
            if (!_state.value.running) return
            val ready = runCatching {
                withClash { queryProxyGroupNames(uiStore.proxyExcludeNotSelectable) }
            }.isSuccess
            if (ready) return
            delay(CORE_READY_WAIT_INTERVAL_MS)
        }
    }

    private suspend fun resolveLatencyProxy(): Proxy? {
        val running = _state.value.running
        return if (running) {
            val localProxy = awaitLocalHttpProxy() ?: return null
            Proxy(Proxy.Type.HTTP, InetSocketAddress(localProxy.first, localProxy.second))
        } else {
            Proxy.NO_PROXY
        }
    }

    private suspend fun probeAllTargets(
        proxy: Proxy,
        targets: List<LatencyTarget>,
    ): Map<LatencyTarget, LatencyResult> =
        coroutineScope {
            targets
                .map { target ->
                    async(Dispatchers.IO) {
                        target to probeLatency(target.url, proxy)
                    }
                }
                .awaitAll()
                .toMap()
        }

    private fun probeLatency(url: String, proxy: Proxy): LatencyResult {
        val startedAt = System.nanoTime()
        return try {
            val connection = (URL(url).openConnection(proxy) as HttpURLConnection).apply {
                connectTimeout = LATENCY_TIMEOUT_MS
                readTimeout = LATENCY_TIMEOUT_MS
                requestMethod = "GET"
                useCaches = false
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "NetClash")
            }
            try {
                connection.responseCode
                LatencyResult(
                    latencyMs = (System.nanoTime() - startedAt) / NANOS_PER_MILLI,
                )
            } finally {
                connection.disconnect()
            }
        } catch (e: SocketTimeoutException) {
            LatencyResult(failure = LatencyFailure.TIMEOUT)
        } catch (e: IOException) {
            LatencyResult(failure = LatencyFailure.UNREACHABLE)
        } catch (e: Exception) {
            LatencyResult(failure = LatencyFailure.FAILED)
        }
    }

    private suspend fun fetchPublicEgress(): PublicEgressInfo = coroutineScope {
        val localProxy = awaitLocalHttpProxy()
        if (_state.value.running && localProxy == null) {
            return@coroutineScope PublicEgressInfo()
        }
        val proxy = localProxy?.let {
            Proxy(Proxy.Type.HTTP, InetSocketAddress(it.first, it.second))
        }
        val ipv4 = async(Dispatchers.IO) { fetchTextIp(IPV4_ENDPOINTS, proxy) { it.isIpv4() } }
        val ipv6 = async(Dispatchers.IO) { fetchTextIp(IPV6_ENDPOINTS, proxy) { it.isIpv6() } }
        val geo = async(Dispatchers.IO) { fetchIpGeo(proxy) }
        val geoInfo = geo.await()
        PublicEgressInfo(
            ipv4 = ipv4.await(),
            ipv6 = ipv6.await(),
            isp = geoInfo.isp,
            asn = geoInfo.asn,
            location = geoInfo.location,
        )
    }

    private suspend fun awaitLocalHttpProxy(): Pair<String, Int>? {
        repeat(LOCAL_PROXY_WAIT_RETRIES) {
            val host = runCatching { serviceStore.httpProxyHost }.getOrDefault("")
            val port = runCatching { serviceStore.httpProxyPort }.getOrDefault(0)
            if (host.isNotBlank() && port in 1..65535 && isLocalProxyAlive(host, port)) {
                return host to port
            }
            if (!_state.value.running) return null
            delay(LOCAL_PROXY_WAIT_INTERVAL_MS)
        }
        return null
    }

    /**
     * 服务启动广播早于新监听端口写入共享存储，此时读到的可能是上一轮残留的旧端点，
     * 必须确认端口真的可连后再使用，否则会立刻 ConnectException 导致全部不可达。
     */
    private suspend fun isLocalProxyAlive(host: String, port: Int): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            java.net.Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), LOCAL_PROXY_PROBE_TIMEOUT_MS)
            }
            true
        }.getOrDefault(false)
    }

    private suspend fun fetchTextIp(
        endpoints: List<String>,
        proxy: Proxy?,
        validate: (String) -> Boolean,
    ): String? = withContext(Dispatchers.IO) {
        for (endpoint in endpoints) {
            val value = fetchUrlText(endpoint, proxy)?.trim()
            if (value != null && validate(value)) return@withContext value
        }
        null
    }

    private suspend fun fetchIpGeo(proxy: Proxy?): IpGeoInfo = withContext(Dispatchers.IO) {
        val body = fetchUrlText(GEO_URL, proxy) ?: return@withContext IpGeoInfo()
        runCatching {
            val json = JSONObject(body)
            if (json.has("success") && !json.optBoolean("success", true)) {
                return@runCatching IpGeoInfo()
            }
            val connection = json.optJSONObject("connection")
            val isp = connection?.cleanString("isp") ?: connection?.cleanString("org")
            val asn = connection?.optInt("asn", 0)
                ?.takeIf { it > 0 }
                ?.let { "AS$it" }
            val location = listOfNotNull(
                json.cleanString("country"),
                json.cleanString("region"),
                json.cleanString("city"),
            ).distinct().joinToString(" · ").takeIf { it.isNotBlank() }
            IpGeoInfo(
                isp = isp,
                asn = asn,
                location = location,
            )
        }.getOrDefault(IpGeoInfo())
    }

    private fun fetchUrlText(url: String, proxy: Proxy?): String? = runCatching {
        val opened = if (proxy != null) {
            URL(url).openConnection(proxy)
        } else {
            URL(url).openConnection()
        }
        val connection = (opened as HttpURLConnection).apply {
            connectTimeout = IP_TIMEOUT_MS
            readTimeout = IP_TIMEOUT_MS
            requestMethod = "GET"
            useCaches = false
            instanceFollowRedirects = true
            setRequestProperty("Accept", "*/*")
            setRequestProperty("User-Agent", "NetClash")
        }
        try {
            if (connection.responseCode !in 200..299) return@runCatching null
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }.getOrNull()

    private fun JSONObject.cleanString(name: String): String? =
        optString(name).trim().takeIf { it.isNotEmpty() && it != "null" }

    private fun String.isIpv4(): Boolean = IPV4_REGEX.matches(this)

    private fun String.isIpv6(): Boolean =
        length in 2..45 &&
            contains(':') &&
            all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' || it == ':' || it == '.' }

    fun toggleConnection() {
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            try {
                if (Remote.broadcasts.clashRunning) {
                    getApplication<Application>().stopClashService()
                } else {
                    val active = withProfile { queryActive() }
                    if (active == null || !active.imported) {
                        _state.update { it.copy(messageRes = R.string.home_message_no_profile) }
                    } else {
                        val request = getApplication<Application>().startClashService()
                        if (request != null) {
                            _state.update { it.copy(vpnRequest = request) }
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(messageRes = R.string.home_message_start_failed) }
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }

    fun onVpnPermissionResult(granted: Boolean) {
        if (!granted) return
        viewModelScope.launch {
            runCatching { getApplication<Application>().startClashService() }
        }
    }

    fun onVpnRequestConsumed() {
        _state.update { it.copy(vpnRequest = null) }
    }

    fun onMessageShown() {
        _state.update { it.copy(messageRes = null) }
    }

    private companion object {
        const val TRAFFIC_REFRESH_INTERVAL_MS = 1000L
        const val NODE_REFRESH_INTERVAL_TICKS = 3
        const val IP_TIMEOUT_MS = 6000
        const val LOCAL_PROXY_WAIT_RETRIES = 50
        const val LOCAL_PROXY_WAIT_INTERVAL_MS = 200L
        const val LOCAL_PROXY_PROBE_TIMEOUT_MS = 300
        const val LATENCY_TIMEOUT_MS = 4000
        const val WARMUP_TO_FINAL_DELAY_MS = 500L
        const val WARMUP_MAX_ATTEMPTS = 4
        const val WARMUP_RETRY_DELAY_MS = 400L
        const val CORE_READY_WAIT_RETRIES = 50
        const val CORE_READY_WAIT_INTERVAL_MS = 100L
        val AUTO_TARGETS_WHEN_DISCONNECTED = listOf(
            LatencyTarget.BAIDU,
            LatencyTarget.TENCENT,
        )
        const val NANOS_PER_MILLI = 1_000_000L
        const val GEO_URL = "https://ipwho.is"
        val IPV4_ENDPOINTS = listOf(
            "https://ipv4.icanhazip.com",
            "https://v4.ident.me",
        )
        val IPV6_ENDPOINTS = listOf(
            "https://ipv6.icanhazip.com",
            "https://v6.ident.me",
        )
        val IPV4_REGEX = Regex(
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}" +
                "(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$",
        )
    }
}
