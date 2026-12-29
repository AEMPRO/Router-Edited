package com.example.data.remote

import com.example.data.model.AppLanguage
import com.example.data.model.ConnectionSettings
import com.example.data.model.DnsProvider
import com.example.data.model.TrackedApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class DnsAnalyticsSummary(
    val provider: DnsProvider,
    val totalQueries: Long,
    val blockedQueries: Long,
    val blockedServiceSlugs: Set<String>,
    val domainHitsByApp: Map<String, Long>,
)

/**
 * REST client for NextDNS (cloud HTTPS API) and AdGuard Home (local Control API).
 */
class DnsFilterClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun msg(lang: AppLanguage, ar: String, en: String): String =
        if (lang == AppLanguage.ARABIC) ar else en

    suspend fun testConnection(settings: ConnectionSettings): RouterResult<String> =
        withContext(Dispatchers.IO) {
            val lang = settings.language
            when (settings.dnsProvider) {
                DnsProvider.NONE -> RouterResult.Error(
                    msg(lang, "اختر مزود DNS أولاً (NextDNS أو AdGuard Home).", "Select a DNS provider first (NextDNS or AdGuard Home).")
                )
                DnsProvider.NEXTDNS -> testNextDns(settings.nextDnsProfileId, settings.nextDnsApiKey, lang)
                DnsProvider.ADGUARD_HOME -> testAdGuard(
                    settings.adGuardHost,
                    settings.adGuardUsername,
                    settings.adGuardPassword,
                    lang,
                )
            }
        }

    suspend fun setServiceBlocked(
        settings: ConnectionSettings,
        app: TrackedApp,
        blocked: Boolean,
    ): RouterResult<Unit> = withContext(Dispatchers.IO) {
        val lang = settings.language
        when (settings.dnsProvider) {
            DnsProvider.NONE -> RouterResult.Success(Unit)
            DnsProvider.NEXTDNS -> setNextDnsServiceBlocked(
                profileId = settings.nextDnsProfileId,
                apiKey = settings.nextDnsApiKey,
                serviceSlug = app.nextDnsSlug,
                blocked = blocked,
                lang = lang,
            )
            DnsProvider.ADGUARD_HOME -> setAdGuardServiceBlocked(
                host = settings.adGuardHost,
                username = settings.adGuardUsername,
                password = settings.adGuardPassword,
                serviceSlug = app.adGuardSlug,
                blocked = blocked,
                lang = lang,
            )
        }
    }

    suspend fun fetchAnalyticsSummary(settings: ConnectionSettings): RouterResult<DnsAnalyticsSummary> =
        withContext(Dispatchers.IO) {
            val lang = settings.language
            when (settings.dnsProvider) {
                DnsProvider.NONE -> RouterResult.Error(msg(lang, "خدمة DNS غير مرتبطة.", "DNS filtering is not linked."))
                DnsProvider.NEXTDNS -> fetchNextDnsAnalytics(settings.nextDnsProfileId, settings.nextDnsApiKey, lang)
                DnsProvider.ADGUARD_HOME -> fetchAdGuardAnalytics(
                    settings.adGuardHost,
                    settings.adGuardUsername,
                    settings.adGuardPassword,
                    lang,
                )
            }
        }

    private fun testNextDns(profileId: String, apiKey: String, lang: AppLanguage): RouterResult<String> {
        if (profileId.isBlank() || apiKey.isBlank()) {
            return RouterResult.Error(
                msg(lang, "أدخل معرّف ملف NextDNS ومفتاح API أولاً.", "Enter NextDNS Profile ID and API Key first.")
            )
        }
        return runCatching {
            val req = Request.Builder()
                .url("https://api.nextdns.io/profiles/${profileId.trim()}")
                .header("X-Api-Key", apiKey.trim())
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    RouterResult.Success(msg(lang, "تم الاتصال بنجاح بخدمة NextDNS ($profileId).", "Connected to NextDNS ($profileId)."))
                } else if (resp.code == 401 || resp.code == 403) {
                    RouterResult.Error(msg(lang, "مفتاح API غير صالح أو لا يملك صلاحية الوصول لهذا الملف.", "Invalid API key or missing access to this profile."))
                } else {
                    RouterResult.Error(msg(lang, "تعذر الوصول لملف NextDNS (رمز ${resp.code}).", "Unable to reach NextDNS profile (HTTP ${resp.code})."))
                }
            }
        }.getOrElse { ex ->
            RouterResult.Error(msg(lang, "فشل الاتصال بـ NextDNS: ${ex.localizedMessage ?: "خطأ شبكة"}", "NextDNS connection failed: ${ex.localizedMessage ?: "Network error"}"))
        }
    }

    private fun setNextDnsServiceBlocked(
        profileId: String,
        apiKey: String,
        serviceSlug: String,
        blocked: Boolean,
        lang: AppLanguage,
    ): RouterResult<Unit> {
        if (serviceSlug.isBlank()) return RouterResult.Success(Unit)
        if (profileId.isBlank() || apiKey.isBlank()) {
            return RouterResult.Error(msg(lang, "أكمل إعدادات NextDNS في شاشة الإعدادات أولاً.", "Complete NextDNS settings first."))
        }
        return runCatching {
            val payload = JSONObject().put("active", blocked).toString()
            val req = Request.Builder()
                .url("https://api.nextdns.io/profiles/${profileId.trim()}/parentalcontrol/services/$serviceSlug")
                .header("X-Api-Key", apiKey.trim())
                .patch(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    RouterResult.Success(Unit)
                } else {
                    RouterResult.Error(msg(lang, "فشل تحديث حظر التطبيق عبر NextDNS (رمز ${resp.code}).", "Failed to update NextDNS app rule (HTTP ${resp.code})."))
                }
            }
        }.getOrElse { ex ->
            RouterResult.Error(msg(lang, "تعذر إرسال قاعدة الحظر لـ NextDNS: ${ex.localizedMessage ?: "خطأ شبكة"}", "Failed to send block rule to NextDNS: ${ex.localizedMessage ?: "Network error"}"))
        }
    }

    private fun fetchNextDnsAnalytics(profileId: String, apiKey: String, lang: AppLanguage): RouterResult<DnsAnalyticsSummary> {
        if (profileId.isBlank() || apiKey.isBlank()) {
            return RouterResult.Error(msg(lang, "بيانات NextDNS غير مكتملة.", "NextDNS credentials are incomplete."))
        }
        return runCatching {
            val statusReq = Request.Builder()
                .url("https://api.nextdns.io/profiles/${profileId.trim()}/analytics/status?from=-1d")
                .header("X-Api-Key", apiKey.trim())
                .get()
                .build()

            var totalQueries = 0L
            var blockedQueries = 0L
            client.newCall(statusReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@runCatching RouterResult.Error(msg(lang, "فشل قراءة إحصائيات NextDNS (رمز ${resp.code}).", "Failed to read NextDNS analytics (HTTP ${resp.code})."))
                }
                val data = JSONObject(resp.body?.string().orEmpty()).optJSONArray("data") ?: JSONArray()
                for (i in 0 until data.length()) {
                    val obj = data.getJSONObject(i)
                    val queries = obj.optLong("queries", 0L)
                    totalQueries += queries
                    if (obj.optString("status") == "blocked") {
                        blockedQueries += queries
                    }
                }
            }

            val domainsReq = Request.Builder()
                .url("https://api.nextdns.io/profiles/${profileId.trim()}/analytics/domains?from=-1d&limit=50")
                .header("X-Api-Key", apiKey.trim())
                .get()
                .build()

            val hitsByApp = mutableMapOf<String, Long>()
            client.newCall(domainsReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val data = JSONObject(resp.body?.string().orEmpty()).optJSONArray("data") ?: JSONArray()
                    for (i in 0 until data.length()) {
                        val obj = data.getJSONObject(i)
                        val domain = obj.optString("domain", "").lowercase()
                        val queries = obj.optLong("queries", 0L)
                        val matchedApp = TrackedApp.blockableApps.firstOrNull { app ->
                            app.domainHints.any { hint -> domain.contains(hint) }
                        } ?: TrackedApp.BROWSING
                        hitsByApp[matchedApp.id] = (hitsByApp[matchedApp.id] ?: 0L) + queries
                    }
                }
            }

            val servicesReq = Request.Builder()
                .url("https://api.nextdns.io/profiles/${profileId.trim()}/parentalcontrol/services")
                .header("X-Api-Key", apiKey.trim())
                .get()
                .build()

            val blockedSlugs = mutableSetOf<String>()
            client.newCall(servicesReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val data = JSONObject(resp.body?.string().orEmpty()).optJSONArray("data") ?: JSONArray()
                    for (i in 0 until data.length()) {
                        val obj = data.getJSONObject(i)
                        if (obj.optBoolean("active", false)) {
                            blockedSlugs.add(obj.optString("id"))
                        }
                    }
                }
            }

            RouterResult.Success(
                DnsAnalyticsSummary(
                    provider = DnsProvider.NEXTDNS,
                    totalQueries = totalQueries,
                    blockedQueries = blockedQueries,
                    blockedServiceSlugs = blockedSlugs,
                    domainHitsByApp = hitsByApp,
                )
            )
        }.getOrElse { ex ->
            RouterResult.Error(msg(lang, "خطأ قراءة بيانات NextDNS: ${ex.localizedMessage ?: "خطأ شبكة"}", "NextDNS analytics error: ${ex.localizedMessage ?: "Network error"}"))
        }
    }

    private fun normalizeAdGuardHost(host: String): String {
        val clean = host.trim().trimEnd('/')
        return if (clean.startsWith("http://") || clean.startsWith("https://")) clean else "http://$clean"
    }

    private fun testAdGuard(host: String, username: String, password: String, lang: AppLanguage): RouterResult<String> {
        if (host.isBlank()) return RouterResult.Error(msg(lang, "أدخل عنوان خادم AdGuard Home أولاً.", "Enter AdGuard Home server URL first."))
        return runCatching {
            val url = "${normalizeAdGuardHost(host)}/control/status"
            val builder = Request.Builder().url(url).get()
            if (username.isNotBlank()) {
                builder.header("Authorization", Credentials.basic(username, password))
            }
            client.newCall(builder.build()).execute().use { resp ->
                if (resp.isSuccessful) {
                    RouterResult.Success(msg(lang, "تم الاتصال بنجاح بخادم AdGuard Home.", "Connected to AdGuard Home server."))
                } else if (resp.code == 401 || resp.code == 403) {
                    RouterResult.Error(msg(lang, "بيانات دخول AdGuard Home غير صحيحة.", "Invalid AdGuard Home credentials."))
                } else {
                    RouterResult.Error(msg(lang, "تعذر الوصول لخادم AdGuard Home (رمز ${resp.code}).", "Unable to reach AdGuard Home (HTTP ${resp.code})."))
                }
            }
        }.getOrElse { ex ->
            RouterResult.Error(msg(lang, "فشل الاتصال بـ AdGuard Home: ${ex.localizedMessage ?: "خطأ شبكة"}", "AdGuard Home connection failed: ${ex.localizedMessage ?: "Network error"}"))
        }
    }

    private fun setAdGuardServiceBlocked(
        host: String,
        username: String,
        password: String,
        serviceSlug: String,
        blocked: Boolean,
        lang: AppLanguage,
    ): RouterResult<Unit> {
        if (serviceSlug.isBlank()) return RouterResult.Success(Unit)
        if (host.isBlank()) return RouterResult.Error(msg(lang, "أكمل عنوان خادم AdGuard Home أولاً.", "Complete AdGuard Home host first."))
        return runCatching {
            val base = normalizeAdGuardHost(host)
            val authHeader = if (username.isNotBlank()) Credentials.basic(username, password) else null

            val getReq = Request.Builder().url("$base/control/blocked_services/get").apply {
                if (authHeader != null) header("Authorization", authHeader)
            }.get().build()

            val currentIds = mutableSetOf<String>()
            client.newCall(getReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty().trim()
                    if (body.startsWith("{")) {
                        val arr = JSONObject(body).optJSONArray("ids") ?: JSONArray()
                        for (i in 0 until arr.length()) currentIds.add(arr.getString(i))
                    } else if (body.startsWith("[")) {
                        val arr = JSONArray(body)
                        for (i in 0 until arr.length()) currentIds.add(arr.getString(i))
                    }
                }
            }

            if (blocked) currentIds.add(serviceSlug) else currentIds.remove(serviceSlug)

            val payload = JSONObject().put("ids", JSONArray(currentIds.toList())).toString()
            val setReq = Request.Builder()
                .url("$base/control/blocked_services/set")
                .apply { if (authHeader != null) header("Authorization", authHeader) }
                .post(payload.toRequestBody(jsonMediaType))
                .build()

            client.newCall(setReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    RouterResult.Success(Unit)
                } else {
                    RouterResult.Error(msg(lang, "فشل تحديث الخدمات المحظورة في AdGuard Home (رمز ${resp.code}).", "Failed to update AdGuard Home blocked services (HTTP ${resp.code})."))
                }
            }
        }.getOrElse { ex ->
            RouterResult.Error(msg(lang, "تعذر الاتصال بـ AdGuard Home: ${ex.localizedMessage ?: "خطأ شبكة"}", "Failed to reach AdGuard Home: ${ex.localizedMessage ?: "Network error"}"))
        }
    }

    private fun fetchAdGuardAnalytics(
        host: String,
        username: String,
        password: String,
        lang: AppLanguage,
    ): RouterResult<DnsAnalyticsSummary> {
        if (host.isBlank()) return RouterResult.Error(msg(lang, "عنوان AdGuard Home غير محدد.", "AdGuard Home host is missing."))
        return runCatching {
            val base = normalizeAdGuardHost(host)
            val authHeader = if (username.isNotBlank()) Credentials.basic(username, password) else null

            val statsReq = Request.Builder().url("$base/control/stats").apply {
                if (authHeader != null) header("Authorization", authHeader)
            }.get().build()

            var totalQueries = 0L
            var blockedQueries = 0L
            val hitsByApp = mutableMapOf<String, Long>()

            client.newCall(statsReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@runCatching RouterResult.Error(msg(lang, "فشل جلب إحصائيات AdGuard (رمز ${resp.code}).", "Failed to fetch AdGuard stats (HTTP ${resp.code})."))
                }
                val json = JSONObject(resp.body?.string().orEmpty())
                totalQueries = json.optLong("num_dns_queries", 0L)
                blockedQueries = json.optLong("num_blocked_filtering", 0L)
                val topQueried = json.optJSONArray("top_queried_domains") ?: JSONArray()
                for (i in 0 until topQueried.length()) {
                    val item = topQueried.getJSONObject(i)
                    val keys = item.keys()
                    if (keys.hasNext()) {
                        val domain = keys.next().lowercase()
                        val count = item.optLong(domain, 0L)
                        val matched = TrackedApp.blockableApps.firstOrNull { app ->
                            app.domainHints.any { hint -> domain.contains(hint) }
                        } ?: TrackedApp.BROWSING
                        hitsByApp[matched.id] = (hitsByApp[matched.id] ?: 0L) + count
                    }
                }
            }

            val blockedReq = Request.Builder().url("$base/control/blocked_services/get").apply {
                if (authHeader != null) header("Authorization", authHeader)
            }.get().build()

            val blockedSlugs = mutableSetOf<String>()
            client.newCall(blockedReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty().trim()
                    val arr = if (body.startsWith("{")) {
                        JSONObject(body).optJSONArray("ids") ?: JSONArray()
                    } else if (body.startsWith("[")) {
                        JSONArray(body)
                    } else JSONArray()
                    for (i in 0 until arr.length()) blockedSlugs.add(arr.getString(i))
                }
            }

            RouterResult.Success(
                DnsAnalyticsSummary(
                    provider = DnsProvider.ADGUARD_HOME,
                    totalQueries = totalQueries,
                    blockedQueries = blockedQueries,
                    blockedServiceSlugs = blockedSlugs,
                    domainHitsByApp = hitsByApp,
                )
            )
        }.getOrElse { ex ->
            RouterResult.Error(msg(lang, "خطأ قراءة بيانات AdGuard Home: ${ex.localizedMessage ?: "خطأ شبكة"}", "AdGuard Home analytics error: ${ex.localizedMessage ?: "Network error"}"))
        }
    }
}
