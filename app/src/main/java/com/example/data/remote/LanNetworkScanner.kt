package com.example.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import com.example.data.model.AppLanguage
import com.example.data.model.ConnectionBand
import com.example.data.model.DeviceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.net.ConnectException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

data class DiscoveredLanHost(
    val identifier: String, // Real MAC if known, else "LAN:<ip>"
    val macAddress: String?,
    val ipAddress: String,
    val name: String,
    val deviceType: DeviceType,
    val band: ConnectionBand,
    val isGateway: Boolean,
    val isThisPhone: Boolean,
    val openPorts: List<Int> = emptyList(),
    val latencyMs: Int? = null,
)

data class LanScanResult(
    val isWifiConnected: Boolean,
    val localIp: String?,
    val gatewayIp: String?,
    val subnetCidr: String?,
    val dnsServers: List<String>,
    val phoneBand: ConnectionBand,
    val linkSpeedMbps: Int?,
    val routerModelHint: String?,
    val hosts: List<DiscoveredLanHost>,
)

/**
 * Real non-root Android LAN & Wi-Fi scanner.
 * Discovers active local devices using ConnectivityManager LinkProperties,
 * SSDP multicast, NetBIOS UDP/137 queries, ARP/neighbor inspection, and concurrent
 * TCP/ICMP subnet probing — without requiring location permissions.
 */
class LanNetworkScanner(private val context: Context) {

    data class ActiveWifiLink(
        val localIp: String,
        val prefixLength: Int,
        val gatewayIp: String,
        val dnsServers: List<String>,
        val band: ConnectionBand,
        val linkSpeedMbps: Int?,
    )

    fun detectActiveWifiLink(): ActiveWifiLink? {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return null
        val network = cm.activeNetwork ?: return null
        val caps = cm.getNetworkCapabilities(network) ?: return null
        val isWifiOrLan = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        if (!isWifiOrLan) return null

        val linkProps: LinkProperties = cm.getLinkProperties(network) ?: return null
        val ipv4Link = linkProps.linkAddresses.firstOrNull { addr ->
            val a = addr.address
            a is Inet4Address && !a.isLoopbackAddress
        } ?: return null

        val localIp = ipv4Link.address.hostAddress ?: return null
        val prefix = ipv4Link.prefixLength.coerceIn(8, 30)

        val routeGateway = linkProps.routes
            .firstOrNull { it.isDefaultRoute && it.gateway is Inet4Address }
            ?.gateway?.hostAddress

        val wifiInfo: WifiInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            caps.transportInfo as? WifiInfo
        } else {
            @Suppress("DEPRECATION")
            (context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager)?.connectionInfo
        }

        val band = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionBand.LAN
            wifiInfo != null && wifiInfo.frequency >= 4900 -> ConnectionBand.WIFI_5G
            else -> ConnectionBand.WIFI_24G
        }
        val linkSpeed = wifiInfo?.linkSpeed?.takeIf { it > 0 }

        @Suppress("DEPRECATION")
        val dhcpGateway = if (routeGateway.isNullOrBlank()) {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val gwInt = wm?.dhcpInfo?.gateway ?: 0
            if (gwInt != 0) intToIpv4(gwInt) else null
        } else {
            null
        }

        val gatewayIp = routeGateway
            ?.takeIf { it != "0.0.0.0" }
            ?: dhcpGateway?.takeIf { it != "0.0.0.0" }
            ?: fallbackGatewayForIp(localIp)

        val dnsList = linkProps.dnsServers
            .filterIsInstance<Inet4Address>()
            .mapNotNull { it.hostAddress }

        return ActiveWifiLink(
            localIp = localIp,
            prefixLength = prefix,
            gatewayIp = gatewayIp,
            dnsServers = dnsList,
            band = band,
            linkSpeedMbps = linkSpeed,
        )
    }

    suspend fun scanLocalNetwork(lang: AppLanguage = AppLanguage.ARABIC): LanScanResult =
        withContext(Dispatchers.IO) {
            val link = detectActiveWifiLink()
            if (link == null) {
                return@withContext LanScanResult(
                    isWifiConnected = false,
                    localIp = null,
                    gatewayIp = null,
                    subnetCidr = null,
                    dnsServers = emptyList(),
                    phoneBand = ConnectionBand.WIFI_24G,
                    linkSpeedMbps = null,
                    routerModelHint = null,
                    hosts = emptyList(),
                )
            }

            val subnetBase = link.localIp.substringBeforeLast('.')
            val subnetCidr = "$subnetBase.0/${minOf(link.prefixLength, 24)}"
            val targetIps = computeSubnetHostIps(link.localIp, link.prefixLength, link.gatewayIp)

            val wifiManager =
                context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val multicastLock = runCatching {
                wifiManager?.createMulticastLock("netshield_lan_scan")?.apply {
                    setReferenceCounted(false)
                    acquire()
                }
            }.getOrNull()

            try {
                coroutineScope {
                    // 1. Run SSDP discovery & Gateway HTTP title probe in parallel with subnet sweep
                    val ssdpDeferred = async { discoverSsdpDevices(timeoutMs = 950) }
                    val gatewayHintDeferred = async { probeGatewayTitle(link.gatewayIp) }
                    val arpTableDeferred = async { readLocalArpAndNeighborTable() }

                    val semaphore = Semaphore(48)
                    val discoveredByIp = ConcurrentHashMap<String, ProbeHit>()

                    val probeJobs = targetIps.map { ip ->
                        async {
                            if (ip == link.localIp) return@async
                            semaphore.withPermit {
                                val hit = probeSingleHost(ip, isGateway = (ip == link.gatewayIp))
                                if (hit != null) {
                                    discoveredByIp[ip] = hit
                                }
                            }
                        }
                    }

                    probeJobs.awaitAll()
                    val ssdpMap = ssdpDeferred.await()
                    val routerModelHint = gatewayHintDeferred.await()
                    val arpMap = arpTableDeferred.await()

                    // Enrich discovered IPs + any extra SSDP/ARP IPs on the same subnet
                    val allLiveIps = (discoveredByIp.keys + ssdpMap.keys + listOf(link.gatewayIp, link.localIp))
                        .distinct()
                        .filter { it.startsWith("$subnetBase.") || it == link.gatewayIp || it == link.localIp }

                    val resolvedHosts = allLiveIps.map { ip ->
                        async {
                            val isSelf = ip == link.localIp
                            val isGw = ip == link.gatewayIp
                            val hit = discoveredByIp[ip]
                            val ssdp = ssdpMap[ip]
                            val arpMac = arpMap[ip]

                            val netbiosName = if (!isSelf && (hit != null || isGw)) {
                                queryNetBiosName(ip)
                            } else {
                                null
                            }
                            val reverseDns = if (!isSelf && netbiosName == null && ssdp?.friendlyName == null) {
                                runCatching {
                                    val host = InetAddress.getByName(ip).canonicalHostName
                                    if (host != ip && host.isNotBlank()) host.substringBefore(".local") else null
                                }.getOrNull()
                            } else {
                                null
                            }

                            val displayName = when {
                                isSelf -> {
                                    val model = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}".trim()
                                    if (lang == AppLanguage.ARABIC) "$model (هذا الهاتف)" else "$model (This Phone)"
                                }
                                isGw -> {
                                    routerModelHint?.takeIf { it.isNotBlank() }
                                        ?: ssdp?.friendlyName
                                        ?: if (lang == AppLanguage.ARABIC) "الراوتر الرئيسي" else "Wi-Fi Router"
                                }
                                !ssdp?.friendlyName.isNullOrBlank() -> ssdp!!.friendlyName!!
                                !netbiosName.isNullOrBlank() -> netbiosName
                                !reverseDns.isNullOrBlank() -> reverseDns
                                hit?.openPorts?.contains(62078) == true ->
                                    if (lang == AppLanguage.ARABIC) "جهاز Apple ($ip)" else "Apple Device ($ip)"
                                hit?.openPorts?.contains(8008) == true ->
                                    if (lang == AppLanguage.ARABIC) "شاشة ذكية / Cast ($ip)" else "Smart Display / Cast ($ip)"
                                hit?.openPorts?.contains(554) == true ->
                                    if (lang == AppLanguage.ARABIC) "كاميرا شبكة ($ip)" else "IP Camera ($ip)"
                                hit?.openPorts?.contains(9100) == true ->
                                    if (lang == AppLanguage.ARABIC) "طابعة شبكة ($ip)" else "Network Printer ($ip)"
                                hit?.openPorts?.contains(445) == true ->
                                    if (lang == AppLanguage.ARABIC) "كمبيوتر Windows ($ip)" else "Windows PC ($ip)"
                                else -> if (lang == AppLanguage.ARABIC) "جهاز متصل ($ip)" else "Network Device ($ip)"
                            }

                            val deviceType = inferDeviceType(
                                name = displayName,
                                openPorts = hit?.openPorts.orEmpty(),
                                isGateway = isGw,
                                isSelf = isSelf,
                                serverHint = ssdp?.serverHint.orEmpty(),
                            )

                            val band = when {
                                isSelf -> link.band
                                isGw -> ConnectionBand.LAN
                                hit?.openPorts?.contains(9100) == true -> ConnectionBand.LAN
                                else -> link.band
                            }

                            DiscoveredLanHost(
                                identifier = arpMac ?: "LAN:$ip",
                                macAddress = arpMac,
                                ipAddress = ip,
                                name = displayName,
                                deviceType = deviceType,
                                band = band,
                                isGateway = isGw,
                                isThisPhone = isSelf,
                                openPorts = hit?.openPorts.orEmpty(),
                                latencyMs = hit?.latencyMs,
                            )
                        }
                    }.awaitAll()
                        .sortedWith(
                            compareByDescending<DiscoveredLanHost> { it.isGateway }
                                .thenByDescending { it.isThisPhone }
                                .thenBy { ipSortKey(it.ipAddress) }
                        )

                    LanScanResult(
                        isWifiConnected = true,
                        localIp = link.localIp,
                        gatewayIp = link.gatewayIp,
                        subnetCidr = subnetCidr,
                        dnsServers = link.dnsServers,
                        phoneBand = link.band,
                        linkSpeedMbps = link.linkSpeedMbps,
                        routerModelHint = routerModelHint,
                        hosts = resolvedHosts,
                    )
                }
            } finally {
                runCatching {
                    if (multicastLock?.isHeld == true) multicastLock.release()
                }
            }
        }

    private data class ProbeHit(
        val openPorts: List<Int>,
        val latencyMs: Int,
    )

    private data class SsdpDeviceInfo(
        val friendlyName: String?,
        val serverHint: String?,
    )

    private fun probeSingleHost(ip: String, isGateway: Boolean): ProbeHit? {
        val openPorts = mutableListOf<Int>()
        var responsive = false
        var bestRtt = Int.MAX_VALUE

        val portsToCheck = if (isGateway) {
            listOf(80, 443, 53, 8080)
        } else {
            // 62078: iOS lockdownd, 8008: Chromecast/AndroidTV, 445: SMB/Windows,
            // 80/443: HTTP/HTTPS devices, 22: SSH/macOS/Linux, 554: IP Cam, 9100: Printer
            listOf(80, 443, 62078, 8008, 445, 22, 554, 9100)
        }

        val timeoutMs = if (isGateway) 350 else 210
        for (port in portsToCheck) {
            val start = System.nanoTime()
            val socket = Socket()
            try {
                socket.connect(InetSocketAddress(ip, port), timeoutMs)
                val rtt = ((System.nanoTime() - start) / 1_000_000L).toInt().coerceAtLeast(1)
                bestRtt = minOf(bestRtt, rtt)
                openPorts.add(port)
                responsive = true
            } catch (ex: ConnectException) {
                val msg = ex.message?.lowercase().orEmpty()
                val elapsed = ((System.nanoTime() - start) / 1_000_000L).toInt().coerceAtLeast(1)
                // An immediate ECONNREFUSED on LAN proves a live host exists and actively rejected the TCP SYN.
                if (!msg.contains("ehostunreach") && !msg.contains("enetunreach") && elapsed < timeoutMs - 15) {
                    bestRtt = minOf(bestRtt, elapsed)
                    responsive = true
                }
            } catch (_: Exception) {
                // SocketTimeoutException or unreachable
            } finally {
                runCatching { socket.close() }
            }
            if (responsive && openPorts.isNotEmpty() && !isGateway) {
                // Already confirmed alive with an open service port; check remaining key signature ports quickly
                continue
            }
        }

        if (!responsive) {
            val start = System.nanoTime()
            val reachable = runCatching { InetAddress.getByName(ip).isReachable(220) }.getOrDefault(false)
            if (reachable) {
                val rtt = ((System.nanoTime() - start) / 1_000_000L).toInt().coerceAtLeast(1)
                bestRtt = minOf(bestRtt, rtt)
                responsive = true
            }
        }

        return if (responsive) {
            ProbeHit(
                openPorts = openPorts.distinct(),
                latencyMs = if (bestRtt == Int.MAX_VALUE) 1 else bestRtt,
            )
        } else {
            null
        }
    }

    private fun discoverSsdpDevices(timeoutMs: Int): Map<String, SsdpDeviceInfo> {
        val result = mutableMapOf<String, SsdpDeviceInfo>()
        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket().apply {
                soTimeout = 350
                broadcast = true
            }
            val query = (
                "M-SEARCH * HTTP/1.1\r\n" +
                    "HOST: 239.255.255.250:1900\r\n" +
                    "MAN: \"ssdp:discover\"\r\n" +
                    "MX: 1\r\n" +
                    "ST: ssdp:all\r\n\r\n"
                ).toByteArray(Charsets.UTF_8)
            val mcastAddr = InetAddress.getByName("239.255.255.250")
            socket.send(DatagramPacket(query, query.size, mcastAddr, 1900))

            val locationsByIp = mutableMapOf<String, Pair<String?, String?>>()
            val deadline = System.currentTimeMillis() + timeoutMs
            val buf = ByteArray(2048)
            while (System.currentTimeMillis() < deadline) {
                val packet = DatagramPacket(buf, buf.size)
                try {
                    socket.receive(packet)
                    val senderIp = packet.address.hostAddress ?: continue
                    val text = String(packet.data, 0, packet.length, Charsets.UTF_8)
                    val location = Regex("(?i)^LOCATION:\\s*(.+)$", RegexOption.MULTILINE)
                        .find(text)?.groupValues?.get(1)?.trim()
                    val server = Regex("(?i)^SERVER:\\s*(.+)$", RegexOption.MULTILINE)
                        .find(text)?.groupValues?.get(1)?.trim()
                    if (!locationsByIp.containsKey(senderIp) || location != null) {
                        locationsByIp[senderIp] = location to server
                    }
                } catch (_: Exception) {
                    break
                }
            }

            for ((ip, pair) in locationsByIp) {
                val (location, server) = pair
                val friendly = if (location != null && location.startsWith("http://")) {
                    fetchUpnpFriendlyName(location)
                } else {
                    null
                }
                result[ip] = SsdpDeviceInfo(friendlyName = friendly, serverHint = server)
            }
        } catch (_: Exception) {
            // Multicast unavailable
        } finally {
            runCatching { socket?.close() }
        }
        return result
    }

    private fun fetchUpnpFriendlyName(urlStr: String): String? {
        return runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 450
                readTimeout = 450
                requestMethod = "GET"
            }
            conn.inputStream.bufferedReader().use { reader ->
                val xml = reader.readText().take(8192)
                val friendly = Regex("<friendlyName>(.*?)</friendlyName>", RegexOption.IGNORE_CASE)
                    .find(xml)?.groupValues?.get(1)?.trim()
                val model = Regex("<modelName>(.*?)</modelName>", RegexOption.IGNORE_CASE)
                    .find(xml)?.groupValues?.get(1)?.trim()
                friendly?.takeIf { it.isNotBlank() } ?: model?.takeIf { it.isNotBlank() }
            }
        }.getOrNull()
    }

    private fun queryNetBiosName(ip: String): String? {
        var socket: DatagramSocket? = null
        return runCatching {
            socket = DatagramSocket().apply { soTimeout = 180 }
            val query = byteArrayOf(
                0x82.toByte(), 0x28, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x20, 0x43, 0x4B, 0x41,
                0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41,
                0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41,
                0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41,
                0x41, 0x41, 0x41, 0x41, 0x41, 0x00, 0x00, 0x21,
                0x00, 0x01,
            )
            val addr = InetAddress.getByName(ip)
            socket!!.send(DatagramPacket(query, query.size, addr, 137))
            val buf = ByteArray(1024)
            val resp = DatagramPacket(buf, buf.size)
            socket!!.receive(resp)
            parseNetBiosResponse(resp.data, resp.length)
        }.getOrNull().also {
            runCatching { socket?.close() }
        }
    }

    private fun probeGatewayTitle(gatewayIp: String): String? {
        // Try HTTP first, then HTTPS with local-LAN trust
        for (scheme in listOf("http", "https")) {
            val detected = runCatching {
                val url = URL("$scheme://$gatewayIp/")
                val conn = url.openConnection() as HttpURLConnection
                if (conn is HttpsURLConnection) {
                    val trustAll = arrayOf<TrustManager>(object : X509TrustManager {
                        override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
                        override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit
                        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
                    })
                    val ssl = SSLContext.getInstance("TLS").apply {
                        init(null, trustAll, SecureRandom())
                    }
                    conn.sslSocketFactory = ssl.socketFactory
                    conn.hostnameVerifier = HostnameVerifier { _, _ -> true }
                }
                conn.connectTimeout = 900
                conn.readTimeout = 900
                conn.instanceFollowRedirects = true
                val serverHeader = conn.getHeaderField("Server").orEmpty()
                val body = runCatching {
                    conn.inputStream.bufferedReader().use { it.readText().take(8192) }
                }.getOrDefault("")
                val title = Regex("<title>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                    .find(body)?.groupValues?.get(1)
                    ?.replace(Regex("\\s+"), " ")
                    ?.trim()
                when {
                    body.contains("ZXHN", ignoreCase = true) || title?.contains("ZXHN", ignoreCase = true) == true -> {
                        Regex("ZXHN\\s+[A-Z0-9-]+", RegexOption.IGNORE_CASE).find(body)?.value
                            ?.let { "ZTE ${it.uppercase(Locale.US)}" } ?: "ZTE ZXHN"
                    }
                    !title.isNullOrBlank() && title.length <= 48 && !title.contains("404") -> title
                    serverHeader.isNotBlank() -> serverHeader.take(36)
                    else -> null
                }
            }.getOrNull()
            if (!detected.isNullOrBlank()) return detected
        }
        return null
    }

    private fun readLocalArpAndNeighborTable(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        // Try /proc/net/arp (works on Android < 10)
        runCatching {
            val file = File("/proc/net/arp")
            if (file.canRead()) {
                map.putAll(parseArpTable(file.readLines()))
            }
        }
        // Try `ip neigh show` fallback
        if (map.isEmpty()) {
            runCatching {
                val proc = ProcessBuilder("ip", "neigh", "show").redirectErrorStream(true).start()
                val lines = proc.inputStream.bufferedReader().readLines()
                proc.waitFor()
                map.putAll(parseIpNeighLines(lines))
            }
        }
        return map
    }

    companion object {
        fun intToIpv4(addr: Int): String {
            val bytes = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(addr).array()
            return bytes.joinToString(".") { (it.toInt() and 0xFF).toString() }
        }

        fun fallbackGatewayForIp(ip: String): String {
            val parts = ip.split('.')
            return if (parts.size == 4) "${parts[0]}.${parts[1]}.${parts[2]}.1" else "192.168.1.1"
        }

        fun computeSubnetHostIps(localIp: String, prefixLength: Int, gatewayIp: String): List<String> {
            val parts = localIp.split('.').mapNotNull { it.toIntOrNull() }
            if (parts.size != 4) return listOfNotNull(gatewayIp.takeIf { it.isNotBlank() })
            val prefix = prefixLength.coerceIn(8, 30)
            // Cap scan range to /24 (max 254 host IPs) so scanning completes in ~2 seconds
            val subnetPrefix = "${parts[0]}.${parts[1]}.${parts[2]}"
            val hosts = (1..254).map { "$subnetPrefix.$it" }.toMutableList()
            if (gatewayIp.isNotBlank() && gatewayIp !in hosts) {
                hosts.add(0, gatewayIp)
            }
            if (prefix >= 25) {
                // For smaller subnets (/25../30), compute exact host mask range
                val ipInt = (parts[0] shl 24) or (parts[1] shl 16) or (parts[2] shl 8) or parts[3]
                val mask = -1 shl (32 - prefix)
                val network = ipInt and mask
                val broadcast = network or mask.inv()
                val exact = mutableListOf<String>()
                for (addr in (network + 1) until broadcast) {
                    exact.add(
                        "${(addr ushr 24) and 0xFF}.${(addr ushr 16) and 0xFF}.${(addr ushr 8) and 0xFF}.${addr and 0xFF}"
                    )
                }
                if (gatewayIp.isNotBlank() && gatewayIp !in exact) exact.add(0, gatewayIp)
                return exact
            }
            return hosts
        }

        fun parseArpTable(lines: List<String>): Map<String, String> {
            val result = mutableMapOf<String, String>()
            val macRegex = Regex("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")
            for (line in lines.drop(1)) {
                val cols = line.trim().split(Regex("\\s+"))
                if (cols.size >= 4) {
                    val ip = cols[0]
                    val mac = cols[3].uppercase(Locale.US)
                    if (macRegex.matches(mac) && mac != "00:00:00:00:00:00") {
                        result[ip] = mac
                    }
                }
            }
            return result
        }

        fun parseIpNeighLines(lines: List<String>): Map<String, String> {
            val result = mutableMapOf<String, String>()
            val regex = Regex("""^(\d+\.\d+\.\d+\.\d+)\s+dev\s+\S+\s+lladdr\s+([0-9A-Fa-f:]{17})\b""")
            for (line in lines) {
                val match = regex.find(line.trim()) ?: continue
                val ip = match.groupValues[1]
                val mac = match.groupValues[2].uppercase(Locale.US)
                if (mac != "00:00:00:00:00:00") {
                    result[ip] = mac
                }
            }
            return result
        }

        fun parseNetBiosResponse(data: ByteArray, length: Int): String? {
            if (length < 57) return null
            val numNames = data[56].toInt() and 0xFF
            var offset = 57
            for (i in 0 until numNames) {
                if (offset + 18 > length) break
                val rawName = String(data, offset, 15, Charsets.US_ASCII).trim()
                val suffix = data[offset + 15].toInt() and 0xFF
                val flags = ((data[offset + 16].toInt() and 0xFF) shl 8) or (data[offset + 17].toInt() and 0xFF)
                val isGroup = (flags and 0x8000) != 0
                if (!isGroup && suffix == 0x00 && rawName.isNotBlank() && !rawName.startsWith("__MSBROWSE__")) {
                    return rawName
                }
                offset += 18
            }
            return null
        }

        fun inferDeviceType(
            name: String,
            openPorts: List<Int>,
            isGateway: Boolean,
            isSelf: Boolean,
            serverHint: String,
        ): DeviceType {
            if (isSelf) return DeviceType.SMARTPHONE
            if (isGateway) return DeviceType.IOT
            val lower = "$name $serverHint".lowercase(Locale.US)
            return when {
                lower.contains("tv") || lower.contains("bravia") || lower.contains("tizen") ||
                    lower.contains("webos") || lower.contains("roku") || lower.contains("chromecast") ||
                    8008 in openPorts -> DeviceType.SMART_TV
                lower.contains("ps4") || lower.contains("ps5") || lower.contains("playstation") ||
                    lower.contains("xbox") || lower.contains("nintendo") -> DeviceType.GAMING
                lower.contains("ipad") || lower.contains("tab") || lower.contains("tablet") -> DeviceType.TABLET
                lower.contains("macbook") || lower.contains("desktop") || lower.contains("laptop") ||
                    lower.contains("windows") || lower.contains("pc") || lower.contains("dell") ||
                    lower.contains("lenovo") || 445 in openPorts -> DeviceType.LAPTOP
                lower.contains("cam") || lower.contains("esp") || lower.contains("tuya") ||
                    lower.contains("printer") || lower.contains("echo") || 554 in openPorts ||
                    9100 in openPorts -> DeviceType.IOT
                else -> DeviceType.SMARTPHONE
            }
        }

        private fun ipSortKey(ip: String): Long {
            val parts = ip.split('.').mapNotNull { it.toLongOrNull() }
            if (parts.size != 4) return Long.MAX_VALUE
            return (parts[0] shl 24) or (parts[1] shl 16) or (parts[2] shl 8) or parts[3]
        }
    }
}
