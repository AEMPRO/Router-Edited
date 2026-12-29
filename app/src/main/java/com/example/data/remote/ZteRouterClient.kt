package com.example.data.remote

import com.example.data.model.AppLanguage
import com.example.data.model.ConnectionBand
import com.example.data.model.DeviceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

data class LiveRouterHost(
    val mac: String,
    val name: String,
    val ipAddress: String,
    val band: ConnectionBand,
    val deviceType: DeviceType,
    val isOnline: Boolean,
)

sealed class RouterResult<out T> {
    data class Success<T>(val data: T) : RouterResult<T>()
    data class Error(val messageAr: String) : RouterResult<Nothing>()
}

/**
 * Authenticated local HTTP/HTTPS client for ZTE ZXHN series WebUI (H188A / H168N / H267A / H108N).
 * Supports SHA-256 login challenge tokens, multiple Lua host endpoints, real MAC-filter _InstID lookup,
 * and automatic HTTP -> HTTPS fallback on local private LAN gateways.
 */
class ZteRouterClient {

    private val cookieStore = mutableMapOf<String, MutableList<Cookie>>()

    private val cookieJar = object : CookieJar {
        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            val list = cookieStore.getOrPut(url.host) { mutableListOf() }
            cookies.forEach { newCookie ->
                list.removeAll { it.name == newCookie.name }
                list.add(newCookie)
            }
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            return cookieStore[url.host]?.toList().orEmpty()
        }
    }

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(7, TimeUnit.SECONDS)
        .writeTimeout(7, TimeUnit.SECONDS)
        .cookieJar(cookieJar)
        .build()

    // Local routers with self-signed HTTPS certificates require a LAN-scoped TLS trust manager.
    private val localHttpsClient: OkHttpClient by lazy {
        val trustAll = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        })
        val ssl = SSLContext.getInstance("TLS").apply {
            init(null, trustAll, SecureRandom())
        }
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(7, TimeUnit.SECONDS)
            .writeTimeout(7, TimeUnit.SECONDS)
            .sslSocketFactory(ssl.socketFactory, trustAll[0] as X509TrustManager)
            .hostnameVerifier(HostnameVerifier { hostname, _ -> isPrivateLanHost(hostname) })
            .cookieJar(cookieJar)
            .build()
    }

    private fun clientFor(baseUrl: String): OkHttpClient =
        if (baseUrl.startsWith("https://")) localHttpsClient else httpClient

    private fun candidateBaseUrls(host: String): List<String> {
        val clean = host.trim().trimEnd('/')
        return when {
            clean.startsWith("http://") || clean.startsWith("https://") -> listOf(clean)
            isPrivateLanHost(clean) -> listOf("http://$clean", "https://$clean")
            else -> listOf("https://$clean", "http://$clean")
        }
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun msg(lang: AppLanguage, ar: String, en: String): String =
        if (lang == AppLanguage.ARABIC) ar else en

    data class AuthSession(
        val baseUrl: String,
        val token: String,
    )

    suspend fun testLogin(
        host: String,
        username: String,
        password: String,
        lang: AppLanguage = AppLanguage.ARABIC,
    ): RouterResult<String> = withContext(Dispatchers.IO) {
        if (host.isBlank() || username.isBlank() || password.isBlank()) {
            return@withContext RouterResult.Error(
                msg(lang, "يرجى إدخال عنوان الراوتر واسم المستخدم وكلمة المرور.", "Please enter router IP, username, and password.")
            )
        }
        when (val auth = login(host, username, password, lang)) {
            is RouterResult.Error -> auth
            is RouterResult.Success -> RouterResult.Success(
                msg(
                    lang,
                    "تم الاتصال والمصادقة بنجاح مع الراوتر (${auth.data.baseUrl}).",
                    "Authenticated successfully with router (${auth.data.baseUrl}).",
                )
            )
        }
    }

    suspend fun login(
        host: String,
        username: String,
        password: String,
        lang: AppLanguage = AppLanguage.ARABIC,
    ): RouterResult<AuthSession> = withContext(Dispatchers.IO) {
        if (host.isBlank() || username.isBlank() || password.isBlank()) {
            return@withContext RouterResult.Error(
                msg(lang, "بيانات دخول الراوتر غير مكتملة (أدخل كلمة المرور).", "Router credentials are incomplete (password required).")
            )
        }

        var lastError: RouterResult.Error? = null
        for (base in candidateBaseUrls(host)) {
            val attempt = attemptLoginOnBase(base, username, password, lang)
            if (attempt is RouterResult.Success) {
                return@withContext attempt
            }
            lastError = attempt as RouterResult.Error
            // If credentials were explicitly rejected by the router, don't retry HTTPS and lock the account.
            if (lastError.messageAr.contains("غير صحيحة") ||
                lastError.messageAr.contains("Invalid router") ||
                lastError.messageAr.contains("تجاوز محاولات") ||
                lastError.messageAr.contains("Too many login")
            ) {
                return@withContext lastError
            }
        }
        lastError ?: RouterResult.Error(
            msg(lang, "تعذر الاتصال بالراوتر ($host).", "Could not reach router ($host).")
        )
    }

    private fun attemptLoginOnBase(
        base: String,
        username: String,
        password: String,
        lang: AppLanguage,
    ): RouterResult<AuthSession> {
        return runCatching {
            cookieStore.clear()
            val c = clientFor(base)

            // Pre-seed cookie jar with root hit if needed by some ZTE firmwares
            runCatching {
                c.newCall(Request.Builder().url("$base/").get().build()).execute().close()
            }

            // Step 1: Request login challenge token
            val tokenReq = Request.Builder()
                .url("$base/?_type=loginData&_tag=login_token")
                .header("X-Requested-With", "XMLHttpRequest")
                .header("Referer", "$base/")
                .get()
                .build()

            val tokenBody = c.newCall(tokenReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return RouterResult.Error(
                        msg(lang, "تعذر الوصول لصفحة دخول الراوتر (رمز ${resp.code}).", "Unable to reach router login page (HTTP ${resp.code}).")
                    )
                }
                resp.body?.string().orEmpty()
            }

            val token = extractLoginToken(tokenBody)
            if (token.isBlank()) {
                return RouterResult.Error(
                    msg(
                        lang,
                        "الراوتر ($base) لا يستجيب ببروتوكول ZTE المعتاد أو لم يُرجع رمز الجلسة.",
                        "Router ($base) did not return a ZTE login challenge token.",
                    )
                )
            }

            // Step 2: Submit SHA-256 hashed password + challenge token
            val hashedPassword = sha256Hex(password + token)
            val form = FormBody.Builder()
                .add("action", "login")
                .add("Username", username)
                .add("Password", hashedPassword)
                .add("Frm_Logintoken", token)
                .build()

            val loginReq = Request.Builder()
                .url("$base/?_type=loginData&_tag=login_entry")
                .header("X-Requested-With", "XMLHttpRequest")
                .header("Referer", "$base/")
                .post(form)
                .build()

            val loginBody = c.newCall(loginReq).execute().use { resp ->
                resp.body?.string().orEmpty()
            }

            if (loginBody.contains("login_max_err", ignoreCase = true) ||
                loginBody.contains("lockingTime", ignoreCase = true)
            ) {
                return RouterResult.Error(
                    msg(lang, "تم تجاوز محاولات الدخول. انتظر دقيقة وحاول مرة أخرى.", "Too many login attempts. Wait a minute and retry.")
                )
            }

            val authFailed = loginBody.contains("\"login_need_refresh\":true") ||
                (loginBody.contains("loginErrMsg") && loginBody.contains("invalid", ignoreCase = true)) ||
                loginBody.contains("\"login_error\":") ||
                loginBody.contains("Username or password error", ignoreCase = true) ||
                loginBody.contains("Frm_Logintoken", ignoreCase = true)

            if (authFailed) {
                return RouterResult.Error(
                    msg(lang, "اسم المستخدم أو كلمة مرور الراوتر غير صحيحة.", "Invalid router username or password.")
                )
            }

            RouterResult.Success(AuthSession(baseUrl = base, token = token))
        }.getOrElse { ex ->
            RouterResult.Error(
                msg(
                    lang,
                    "تعذر الاتصال بالراوتر ($base): تأكد أنك متصل بنفس شبكة الواي فاي. (${ex.localizedMessage ?: "خطأ شبكة"})",
                    "Could not reach router ($base): ensure you are on the same Wi-Fi network. (${ex.localizedMessage ?: "Network error"})",
                )
            )
        }
    }

    suspend fun fetchConnectedDevices(
        host: String,
        username: String,
        password: String,
        lang: AppLanguage = AppLanguage.ARABIC,
    ): RouterResult<List<LiveRouterHost>> = withContext(Dispatchers.IO) {
        val session = when (val loginRes = login(host, username, password, lang)) {
            is RouterResult.Error -> return@withContext loginRes
            is RouterResult.Success -> loginRes.data
        }

        runCatching {
            val base = session.baseUrl
            val c = clientFor(base)
            val tags = listOf(
                "accessdev_homepage_lua.lua",
                "lan_host_info_lua.lua",
                "accessdev_landevs_lua.lua",
                "wlan_client_stat_lua.lua",
            )

            val combined = mutableListOf<LiveRouterHost>()
            var lastHttpCode = 0
            for (tag in tags) {
                val hostsReq = Request.Builder()
                    .url("$base/?_type=menuData&_tag=$tag")
                    .header("X-Requested-With", "XMLHttpRequest")
                    .header("Referer", "$base/")
                    .get()
                    .build()

                val body = c.newCall(hostsReq).execute().use { resp ->
                    lastHttpCode = resp.code
                    if (resp.isSuccessful) resp.body?.string().orEmpty() else ""
                }
                if (body.isNotBlank()) {
                    val parsed = parseAccessDevXml(body, lang)
                    if (parsed.isNotEmpty()) {
                        combined.addAll(parsed)
                        break
                    }
                }
            }

            if (combined.isEmpty() && lastHttpCode >= 400) {
                return@withContext RouterResult.Error(
                    msg(lang, "فشل جلب قائمة الأجهزة المتصلة من الراوتر (رمز $lastHttpCode).", "Failed to fetch connected devices from router (HTTP $lastHttpCode).")
                )
            }

            RouterResult.Success(combined.distinctBy { it.mac })
        }.getOrElse { ex ->
            RouterResult.Error(
                msg(lang, "حدث خطأ أثناء قراءة الأجهزة من الراوتر: ${ex.localizedMessage ?: "خطأ غير معروف"}", "Error reading devices from router: ${ex.localizedMessage ?: "Unknown error"}")
            )
        }
    }

    suspend fun setMacBlocked(
        host: String,
        username: String,
        password: String,
        mac: String,
        deviceName: String,
        blocked: Boolean,
        lang: AppLanguage = AppLanguage.ARABIC,
    ): RouterResult<Unit> = withContext(Dispatchers.IO) {
        val session = when (val loginRes = login(host, username, password, lang)) {
            is RouterResult.Error -> return@withContext loginRes
            is RouterResult.Success -> loginRes.data
        }

        runCatching {
            val base = session.baseUrl
            val c = clientFor(base)
            val normalizedMac = mac.trim().uppercase(Locale.US)
            val filterTags = listOf("wlan_macfilter_lua.lua", "fw_macfilter_lua.lua")

            var activeTag = filterTags.first()
            var existingInstId: String? = null

            // Inspect current MAC filter table so Delete uses the real router _InstID and Apply avoids duplicates
            for (tag in filterTags) {
                val getReq = Request.Builder()
                    .url("$base/?_type=menuData&_tag=$tag")
                    .header("X-Requested-With", "XMLHttpRequest")
                    .header("Referer", "$base/")
                    .get()
                    .build()
                val body = c.newCall(getReq).execute().use { resp ->
                    if (resp.isSuccessful) resp.body?.string().orEmpty() else ""
                }
                if (body.contains("MACAddress", ignoreCase = true) || body.contains("wlan_macfilter", ignoreCase = true) || body.contains("<OBJ_")) {
                    activeTag = tag
                    existingInstId = findMacFilterInstId(body, normalizedMac)
                    break
                }
            }

            if (!blocked && existingInstId == null) {
                // Rule is not present on router MAC filter anymore -> already unblocked.
                return@withContext RouterResult.Success(Unit)
            }
            if (blocked && existingInstId != null) {
                // Already in router MAC filter blocklist
                return@withContext RouterResult.Success(Unit)
            }

            val action = if (blocked) "Apply" else "Delete"
            val instId = if (blocked) "-1" else (existingInstId ?: normalizedMac)
            val cleanName = deviceName.replace(Regex("[^A-Za-z0-9_ -]"), "").trim().ifBlank { "Device" }.take(24)

            val form = FormBody.Builder()
                .add("IF_ACTION", action)
                .add("_InstID", instId)
                .add("Name", cleanName)
                .add("MACAddress", normalizedMac)
                .add("Enable", if (blocked) "1" else "0")
                .add("Mode", "Discard")
                .build()

            val req = Request.Builder()
                .url("$base/?_type=menuData&_tag=$activeTag")
                .header("X-Requested-With", "XMLHttpRequest")
                .header("Referer", "$base/")
                .post(form)
                .build()

            val respBody = c.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext RouterResult.Error(
                        msg(lang, "لم يقبل الراوتر تعديل قاعدة الحظر للجهاز ($normalizedMac). رمز ${resp.code}", "Router rejected block rule for ($normalizedMac). HTTP ${resp.code}")
                    )
                }
                resp.body?.string().orEmpty()
            }

            val errorStr = Regex("<IF_ERRORSTR>(.*?)</IF_ERRORSTR>", RegexOption.DOT_MATCHES_ALL)
                .find(respBody)?.groupValues?.get(1)?.trim()
            if (!errorStr.isNullOrBlank() && errorStr != "SUCC" && errorStr != "0") {
                return@withContext RouterResult.Error(
                    msg(lang, "رفض الراوتر تطبيق قاعدة MAC ($errorStr).", "Router declined MAC filter rule ($errorStr).")
                )
            }

            RouterResult.Success(Unit)
        }.getOrElse { ex ->
            RouterResult.Error(
                msg(lang, "تعذر إرسال أمر الحظر للراوتر: ${ex.localizedMessage ?: "خطأ اتصال"}", "Failed to send block command to router: ${ex.localizedMessage ?: "Connection error"}")
            )
        }
    }

    internal fun extractLoginToken(tokenBody: String): String {
        val xmlMatch = Regex("<ajax_response_xml_root>(.*?)</ajax_response_xml_root>", RegexOption.DOT_MATCHES_ALL)
            .find(tokenBody)?.groupValues?.get(1)?.trim()
        if (!xmlMatch.isNullOrBlank() && !xmlMatch.contains("<")) return xmlMatch
        return Regex("\"login_token\"\\s*:\\s*\"([^\"]+)\"").find(tokenBody)?.groupValues?.get(1)?.trim()
            ?: Regex("Frm_Logintoken[\"']?\\s*[:=]\\s*[\"']([^\"']+)[\"']").find(tokenBody)?.groupValues?.get(1)?.trim()
            ?: ""
    }

    internal fun findMacFilterInstId(xml: String, targetMac: String): String? {
        val normTarget = targetMac.trim().uppercase(Locale.US)
        val instances = Regex("<Instance>(.*?)</Instance>", RegexOption.DOT_MATCHES_ALL).findAll(xml)
        for (match in instances) {
            val block = match.groupValues[1]
            val mac = (extractParam(block, "MACAddress") ?: extractParam(block, "MacAddr"))
                ?.trim()?.uppercase(Locale.US) ?: continue
            if (mac == normTarget) {
                return extractParam(block, "_InstID")
                    ?: Regex("<ID>(.*?)</ID>").find(block)?.groupValues?.get(1)?.trim()
            }
        }
        return null
    }

    internal fun parseAccessDevXml(xml: String, lang: AppLanguage = AppLanguage.ARABIC): List<LiveRouterHost> {
        val instances = Regex("<Instance>(.*?)</Instance>", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml)
        val hosts = mutableListOf<LiveRouterHost>()

        for (match in instances) {
            val block = match.groupValues[1]
            val rawMac = extractParam(block, "MACAddress")
                ?: extractParam(block, "MacAddr")
                ?: extractParam(block, "PhysAddress")
                ?: continue
            val mac = rawMac.trim().uppercase(Locale.US)
            if (mac.length < 12) continue

            val name = (extractParam(block, "HostName")
                ?: extractParam(block, "DevName")
                ?: extractParam(block, "Name"))
                .orEmpty().ifBlank { msg(lang, "جهاز متصل", "Connected Device") }
            val ip = (extractParam(block, "IPAddress")
                ?: extractParam(block, "IpAddr"))
                .orEmpty().ifBlank { "—" }
            val iface = extractParam(block, "AliasName").orEmpty()
                .ifBlank { extractParam(block, "InterfaceType").orEmpty() }
                .ifBlank { extractParam(block, "SSID").orEmpty() }
            val active = extractParam(block, "Active") ?: extractParam(block, "OnlineStatus")
            val band = when {
                iface.contains("5G", ignoreCase = true) || iface.contains("SSID5", ignoreCase = true) || iface.contains("5.0", ignoreCase = true) -> ConnectionBand.WIFI_5G
                iface.contains("LAN", ignoreCase = true) || iface.contains("ETH", ignoreCase = true) -> ConnectionBand.LAN
                else -> ConnectionBand.WIFI_24G
            }
            hosts.add(
                LiveRouterHost(
                    mac = mac,
                    name = name,
                    ipAddress = ip,
                    band = band,
                    deviceType = guessDeviceType(name),
                    isOnline = active == null || active == "1" || active.equals("true", ignoreCase = true) || active.equals("online", ignoreCase = true),
                )
            )
        }
        return hosts.distinctBy { it.mac }
    }

    private fun extractParam(block: String, key: String): String? {
        val pattern = Regex("<ParaName>$key</ParaName>\\s*<ParaValue>(.*?)</ParaValue>", RegexOption.DOT_MATCHES_ALL)
        return pattern.find(block)?.groupValues?.get(1)?.trim()
    }

    private fun guessDeviceType(hostName: String): DeviceType {
        val lower = hostName.lowercase(Locale.US)
        return when {
            lower.contains("tv") || lower.contains("lg") || lower.contains("bravia") || lower.contains("tizen") -> DeviceType.SMART_TV
            lower.contains("laptop") || lower.contains("macbook") || lower.contains("pc") || lower.contains("desktop") || lower.contains("dell") || lower.contains("hp") -> DeviceType.LAPTOP
            lower.contains("ipad") || lower.contains("tab") || lower.contains("tablet") -> DeviceType.TABLET
            lower.contains("ps4") || lower.contains("ps5") || lower.contains("playstation") || lower.contains("xbox") || lower.contains("nintendo") -> DeviceType.GAMING
            lower.contains("cam") || lower.contains("bulb") || lower.contains("echo") || lower.contains("esp") || lower.contains("iot") -> DeviceType.IOT
            else -> DeviceType.SMARTPHONE
        }
    }

    companion object {
        fun isPrivateLanHost(host: String): Boolean {
            val clean = host.trim().lowercase(Locale.US)
            if (clean == "localhost" || clean == "10.0.2.2") return true
            val parts = clean.split('.').mapNotNull { it.toIntOrNull() }
            if (parts.size != 4) return clean.endsWith(".local")
            val (a, b, _, _) = parts
            return a == 10 || (a == 192 && b == 168) || (a == 172 && b in 16..31)
        }
    }
}
