package com.example.data.repository

import com.example.data.local.AccessScheduleEntity
import com.example.data.local.AlertEventEntity
import com.example.data.local.DeviceAppUsageEntity
import com.example.data.local.DeviceEntity
import com.example.data.local.NetShieldDao
import com.example.data.local.SecurePrefsStore
import com.example.data.model.AccessStatus
import com.example.data.model.AlertEventUi
import com.example.data.model.AlertSeverity
import com.example.data.model.AlertType
import com.example.data.model.AppDesignStyle
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.AppThemeMode
import com.example.data.model.AppUsageItem
import com.example.data.model.BreezeAccent
import com.example.data.model.ConnectionBand
import com.example.data.model.ConnectionSettings
import com.example.data.model.DeviceType
import com.example.data.model.DeviceUiModel
import com.example.data.model.DnsProvider
import com.example.data.model.Formatters
import com.example.data.model.HistoryPoint
import com.example.data.model.QuotaPeriodType
import com.example.data.model.RouterConnectionStatus
import com.example.data.model.ScheduleRule
import com.example.data.model.TrackedApp
import com.example.data.model.UsagePeriod
import com.example.data.remote.DnsFilterClient
import com.example.data.remote.LanNetworkScanner
import com.example.data.remote.RouterResult
import com.example.data.remote.ZteRouterClient
import com.example.notifications.QuotaNotifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Calendar

class NetworkRepository(
    private val dao: NetShieldDao,
    private val prefsStore: SecurePrefsStore,
    private val lanScanner: LanNetworkScanner,
    private val routerClient: ZteRouterClient,
    private val dnsClient: DnsFilterClient,
    private val notifier: QuotaNotifier,
) {
    val settingsFlow: Flow<ConnectionSettings> = prefsStore.settingsFlow

    private fun msg(lang: AppLanguage, ar: String, en: String): String =
        if (lang == AppLanguage.ARABIC) ar else en

    private val _connectionStatus = MutableStateFlow(
        RouterConnectionStatus(
            isConnected = false,
            isLoading = true,
            isDnsConnected = false,
            message = "جاري فحص شبكة الواي فاي...",
            dnsMessage = "اربط NextDNS أو AdGuard من الإعدادات لحظر التطبيقات",
            lastSyncEpochMs = 0L,
        )
    )
    val connectionStatus: StateFlow<RouterConnectionStatus> = _connectionStatus.asStateFlow()

    val devicesFlow: Flow<List<DeviceUiModel>> = combine(
        dao.observeDevices(),
        dao.observeAllAppUsage(),
        dao.observeAllSchedules(),
    ) { devices, apps, schedules ->
        val appsByMac = apps.groupBy { it.mac }
        val schedulesByMac = schedules.groupBy { it.mac }
        devices.map { entity ->
            entity.toUiModel(
                appEntities = appsByMac[entity.mac].orEmpty(),
                scheduleEntities = schedulesByMac[entity.mac].orEmpty(),
            )
        }
    }

    fun observeDevice(mac: String): Flow<DeviceUiModel?> = combine(
        dao.observeDevice(mac),
        dao.observeAppUsageForDevice(mac),
        dao.observeSchedulesForDevice(mac),
    ) { entity, apps, schedules ->
        entity?.toUiModel(apps, schedules)
    }

    fun observeHistory(period: UsagePeriod): Flow<List<HistoryPoint>> =
        dao.observeHistory(period.name).map { list ->
            list.map { HistoryPoint(label = it.label, totalMb = it.totalMb) }
        }

    val alertsFlow: Flow<List<AlertEventUi>> = dao.observeAlerts().map { list ->
        list.map { entity ->
            AlertEventUi(
                id = entity.id,
                deviceMac = entity.deviceMac,
                deviceName = entity.deviceName,
                alertType = runCatching { AlertType.valueOf(entity.alertType) }.getOrDefault(AlertType.CONNECTION_STATUS),
                severity = runCatching { AlertSeverity.valueOf(entity.severity) }.getOrDefault(AlertSeverity.INFO),
                title = entity.title,
                message = entity.message,
                timestampEpochMs = entity.timestampEpochMs,
                isRead = entity.isRead,
            )
        }
    }

    suspend fun initializeAndScan(): String {
        val settings = prefsStore.getSettings()
        if (settings.mode == AppMode.PREVIEW) {
            ensureSeeded()
            checkExpiredTimedBlocks()
            return refreshAll()
        }
        purgePreviewMockRows()
        checkExpiredTimedBlocks()
        return refreshAll()
    }

    suspend fun ensureSeeded() {
        if (dao.countDevices() == 0) {
            dao.upsertDevices(PreviewDataSeeder.seedDevices())
            dao.upsertAppUsages(PreviewDataSeeder.seedAppUsages())
            dao.insertSchedules(PreviewDataSeeder.seedSchedules())
            dao.insertHistory(PreviewDataSeeder.seedHistory())
            dao.insertAlerts(PreviewDataSeeder.seedAlerts())
        }
    }

    private suspend fun purgePreviewMockRows() {
        dao.deleteDevicesByMacs(PreviewDataSeeder.PREVIEW_MACS)
        dao.deleteAppUsageByMacs(PreviewDataSeeder.PREVIEW_MACS)
        dao.deleteSchedulesByMacs(PreviewDataSeeder.PREVIEW_MACS)
    }

    fun detectWifiGatewayIp(): String? = lanScanner.detectActiveWifiLink()?.gatewayIp

    suspend fun refreshAll(): String {
        var settings = prefsStore.getSettings()
        val lang = settings.language
        if (settings.mode == AppMode.PREVIEW) {
            ensureSeeded()
            checkExpiredTimedBlocks()
            _connectionStatus.value = RouterConnectionStatus(
                isConnected = true,
                isLoading = false,
                isWifiConnected = false,
                requiresRouterPassword = false,
                hasRouterControl = false,
                routerModel = "ZTE ZXHN H188A (Demo)",
                isDnsConnected = false,
                message = msg(lang, "وضع المعاينة التفاعلي (بيانات تجريبية)", "Interactive preview mode (demo data)"),
                dnsMessage = if (settings.dnsProvider == DnsProvider.NONE) {
                    msg(lang, "وضع المعاينة يحاكي حظر التطبيقات عبر DNS", "Preview mode simulates DNS app blocking")
                } else {
                    msg(lang, "تم حفظ إعدادات ${settings.dnsProvider.label(lang)}", "${settings.dnsProvider.label(lang)} settings saved")
                },
                lastSyncEpochMs = System.currentTimeMillis(),
            )
            return msg(lang, "تم تحديث البيانات (وضع المعاينة)", "Data refreshed (Preview Mode)")
        }

        purgePreviewMockRows()
        _connectionStatus.value = _connectionStatus.value.copy(
            isLoading = true,
            message = msg(lang, "جاري فحص شبكة الواي فاي والأجهزة المتصلة...", "Scanning Wi-Fi network for connected devices..."),
        )

        // Step 1: Real Android Wi-Fi & LAN scan (no password required)
        val lanScan = lanScanner.scanLocalNetwork(lang)
        if (!lanScan.isWifiConnected) {
            val existing = dao.getAllDevicesOnce()
            if (existing.isNotEmpty()) {
                dao.upsertDevices(existing.map { it.copy(isOnline = false) })
            }
            val offlineMsg = msg(
                lang,
                "غير متصل بشبكة Wi-Fi — اتصل بشبكة الواي فاي ثم أعد الفحص",
                "Not connected to Wi-Fi — connect to a Wi-Fi network and rescan",
            )
            _connectionStatus.value = RouterConnectionStatus(
                isConnected = false,
                isLoading = false,
                isWifiConnected = false,
                requiresRouterPassword = false,
                hasRouterControl = false,
                routerModel = msg(lang, "لا يوجد اتصال Wi-Fi", "No Wi-Fi Connection"),
                message = offlineMsg,
                dnsMessage = msg(lang, "خدمة DNS غير مرتبطة", "DNS service not linked"),
                isDnsConnected = false,
                lastSyncEpochMs = System.currentTimeMillis(),
            )
            return offlineMsg
        }

        // Auto-detect and adopt real gateway IP if user hasn't customized a non-default gateway
        val detectedGateway = lanScan.gatewayIp
        if (!detectedGateway.isNullOrBlank() &&
            (settings.routerHost.isBlank() || settings.routerHost == "192.168.1.1") &&
            settings.routerHost != detectedGateway
        ) {
            prefsStore.setRouterHost(detectedGateway)
            settings = settings.copy(routerHost = detectedGateway)
        }
        val effectiveGateway = settings.routerHost.ifBlank { detectedGateway ?: "192.168.1.1" }

        // Step 2: Optional authenticated ZTE router host fetch (for true MACs, bands & blocking control)
        var hasRouterControl = false
        var routerErrorMsg: String? = null
        val routerHosts = if (settings.routerPassword.isNotBlank()) {
            when (
                val res = routerClient.fetchConnectedDevices(
                    host = effectiveGateway,
                    username = settings.routerUsername,
                    password = settings.routerPassword,
                    lang = lang,
                )
            ) {
                is RouterResult.Success -> {
                    hasRouterControl = true
                    res.data
                }
                is RouterResult.Error -> {
                    routerErrorMsg = res.messageAr
                    emptyList()
                }
            }
        } else {
            emptyList()
        }

        // Step 3: Merge real LAN-discovered devices + real Router hosts by IP/MAC
        val now = System.currentTimeMillis()
        val existingDevices = dao.getAllDevicesOnce()
        val existingByMac = existingDevices.associateBy { it.mac }.toMutableMap()
        val existingByIp = existingDevices.associateBy { it.ipAddress }

        val lanByIp = lanScan.hosts.associateBy { it.ipAddress }
        val routerByIp = routerHosts.associateBy { it.ipAddress }
        val mergedEntities = mutableListOf<DeviceEntity>()
        val seenKeys = mutableSetOf<String>()

        // First ingest authenticated router hosts (authoritative MACs)
        for (rHost in routerHosts) {
            val lanMatch = lanByIp[rHost.ipAddress]
            // Migrate any earlier LAN:<ip> placeholder row to this real hardware MAC
            val placeholderId = "LAN:${rHost.ipAddress}"
            val placeholderRow = existingByMac[placeholderId]
            if (placeholderRow != null && placeholderId != rHost.mac) {
                dao.migrateAppUsageMac(placeholderId, rHost.mac)
                dao.migrateSchedulesMac(placeholderId, rHost.mac)
                dao.deleteDeviceByMac(placeholderId)
                existingByMac.remove(placeholderId)
            }

            val prev = existingByMac[rHost.mac] ?: placeholderRow
            val bestName = when {
                !rHost.name.startsWith("جهاز متصل") && !rHost.name.startsWith("Connected Device") -> rHost.name
                lanMatch != null -> lanMatch.name
                else -> rHost.name
            }
            val entity = prev?.copy(
                mac = rHost.mac,
                originalName = bestName,
                ipAddress = rHost.ipAddress,
                band = rHost.band.name,
                isOnline = rHost.isOnline || lanMatch != null,
                lastSeenEpochMs = now,
            ) ?: DeviceEntity(
                mac = rHost.mac,
                originalName = bestName,
                deviceType = (lanMatch?.deviceType ?: rHost.deviceType).name,
                ipAddress = rHost.ipAddress,
                band = rHost.band.name,
                signalPercent = if (rHost.band == ConnectionBand.LAN) 100 else 88,
                isOnline = rHost.isOnline || lanMatch != null,
                accessStatus = AccessStatus.ACTIVE.name,
                dailyUsedMb = 0.0,
                weeklyUsedMb = 0.0,
                monthlyUsedMb = 0.0,
                dailyDurationMin = 0,
                weeklyDurationMin = 0,
                monthlyDurationMin = 0,
                lastSeenEpochMs = now,
            )
            mergedEntities.add(entity)
            seenKeys.add(rHost.mac)
        }

        // Next ingest any LAN-scanned devices not already covered by router host list
        for (lanHost in lanScan.hosts) {
            if (routerByIp.containsKey(lanHost.ipAddress)) continue
            val existingSameIp = existingByIp[lanHost.ipAddress]
            val targetId = when {
                lanHost.macAddress != null -> lanHost.macAddress
                existingSameIp != null && !existingSameIp.mac.startsWith("LAN:") -> existingSameIp.mac
                else -> lanHost.identifier
            }
            if (targetId in seenKeys) continue

            // If we now learned a real ARP MAC for an earlier LAN:<ip> row, migrate it
            val placeholderId = "LAN:${lanHost.ipAddress}"
            val placeholderRow = existingByMac[placeholderId]
            if (placeholderRow != null && targetId != placeholderId) {
                dao.migrateAppUsageMac(placeholderId, targetId)
                dao.migrateSchedulesMac(placeholderId, targetId)
                dao.deleteDeviceByMac(placeholderId)
                existingByMac.remove(placeholderId)
            }

            val prev = existingByMac[targetId] ?: placeholderRow
            val entity = prev?.copy(
                mac = targetId,
                originalName = lanHost.name,
                ipAddress = lanHost.ipAddress,
                band = lanHost.band.name,
                isOnline = true,
                lastSeenEpochMs = now,
            ) ?: DeviceEntity(
                mac = targetId,
                originalName = lanHost.name,
                deviceType = lanHost.deviceType.name,
                ipAddress = lanHost.ipAddress,
                band = lanHost.band.name,
                signalPercent = if (lanHost.isGateway || lanHost.band == ConnectionBand.LAN) 100 else 86,
                isOnline = true,
                accessStatus = AccessStatus.ACTIVE.name,
                dailyUsedMb = 0.0,
                weeklyUsedMb = 0.0,
                monthlyUsedMb = 0.0,
                dailyDurationMin = 0,
                weeklyDurationMin = 0,
                monthlyDurationMin = 0,
                lastSeenEpochMs = now,
            )
            mergedEntities.add(entity)
            seenKeys.add(targetId)
        }

        // Mark devices no longer visible on the LAN/router as offline instead of keeping phantom active flags
        for (old in existingDevices) {
            if (old.mac !in seenKeys && old.mac !in PreviewDataSeeder.PREVIEW_MACS) {
                mergedEntities.add(old.copy(isOnline = false))
            }
        }

        if (mergedEntities.isNotEmpty()) {
            dao.upsertDevices(mergedEntities)
        }

        val activeFoundCount = mergedEntities.count { it.isOnline }
        val requiresRouterPassword = settings.routerPassword.isBlank()
        val routerModelLabel = lanScan.routerModelHint?.takeIf { it.isNotBlank() }
            ?: msg(lang, "راوتر الشبكة ($effectiveGateway)", "Wi-Fi Gateway ($effectiveGateway)")

        val routerMsg = when {
            hasRouterControl -> msg(
                lang,
                "متصل بالراوتر ($effectiveGateway) — تم رصد $activeFoundCount جهاز حقيقي",
                "Router linked ($effectiveGateway) — $activeFoundCount live devices found",
            )
            requiresRouterPassword -> msg(
                lang,
                "تم رصد $activeFoundCount جهاز على ${lanScan.subnetCidr ?: "Wi-Fi"} — أدخل كلمة مرور الراوتر للتحكم الكامل",
                "Found $activeFoundCount devices on ${lanScan.subnetCidr ?: "Wi-Fi"} — enter router password for full control",
            )
            routerErrorMsg != null -> msg(
                lang,
                "تم رصد $activeFoundCount جهاز عبر الواي فاي | الراوتر: $routerErrorMsg",
                "Found $activeFoundCount via Wi-Fi | Router: $routerErrorMsg",
            )
            else -> msg(
                lang,
                "تم فحص الواي فاي ورصد $activeFoundCount جهاز متصل",
                "Wi-Fi scanned — $activeFoundCount connected devices",
            )
        }

        var dnsOk = false
        var dnsMsg = msg(lang, "خدمة DNS غير مرتبطة", "DNS service not linked")
        if (settings.dnsProvider != DnsProvider.NONE) {
            when (val dnsRes = dnsClient.fetchAnalyticsSummary(settings)) {
                is RouterResult.Error -> dnsMsg = dnsRes.messageAr
                is RouterResult.Success -> {
                    dnsOk = true
                    dnsMsg = msg(
                        lang,
                        "${settings.dnsProvider.label(lang)}: ${dnsRes.data.totalQueries} طلب (${dnsRes.data.blockedQueries} محظور)",
                        "${settings.dnsProvider.label(lang)}: ${dnsRes.data.totalQueries} queries (${dnsRes.data.blockedQueries} blocked)",
                    )
                    val devices = dao.getAllDevicesOnce()
                    val updates = mutableListOf<DeviceAppUsageEntity>()
                    devices.forEach { d ->
                        TrackedApp.blockableApps.forEach { app ->
                            val slug = if (settings.dnsProvider == DnsProvider.NEXTDNS) app.nextDnsSlug else app.adGuardSlug
                            val existingUsage = dao.getAppUsage(d.mac, app.id)
                            val isBlocked = dnsRes.data.blockedServiceSlugs.contains(slug)
                            if (existingUsage != null && existingUsage.isBlocked != isBlocked) {
                                updates.add(existingUsage.copy(isBlocked = isBlocked))
                            }
                        }
                    }
                    if (updates.isNotEmpty()) dao.upsertAppUsages(updates)
                }
            }
        }

        checkExpiredTimedBlocks()

        _connectionStatus.value = RouterConnectionStatus(
            isConnected = true,
            isLoading = false,
            isWifiConnected = true,
            requiresRouterPassword = requiresRouterPassword,
            hasRouterControl = hasRouterControl,
            wifiSubnet = lanScan.subnetCidr.orEmpty(),
            localIp = lanScan.localIp.orEmpty(),
            gatewayIp = effectiveGateway,
            routerModel = routerModelLabel,
            isDnsConnected = dnsOk,
            message = routerMsg,
            dnsMessage = dnsMsg,
            lastSyncEpochMs = System.currentTimeMillis(),
        )
        return routerMsg
    }

    suspend fun testRouterConnection(settings: ConnectionSettings): RouterResult<String> {
        return routerClient.testLogin(settings.routerHost, settings.routerUsername, settings.routerPassword, settings.language)
    }

    suspend fun testDnsConnection(settings: ConnectionSettings): RouterResult<String> {
        return dnsClient.testConnection(settings)
    }

    suspend fun saveSettings(settings: ConnectionSettings) {
        prefsStore.saveSettings(settings)
        if (settings.mode == AppMode.PREVIEW) {
            ensureSeeded()
            _connectionStatus.value = _connectionStatus.value.copy(
                isConnected = true,
                requiresRouterPassword = false,
                message = msg(settings.language, "تم التفعيل في وضع المعاينة للتجربة", "Preview mode active for testing"),
            )
        } else {
            refreshAll()
        }
    }

    suspend fun switchMode(mode: AppMode) {
        prefsStore.setMode(mode)
        if (mode == AppMode.PREVIEW) {
            ensureSeeded()
        } else {
            purgePreviewMockRows()
        }
        refreshAll()
    }

    suspend fun setDesignStyle(style: AppDesignStyle) {
        prefsStore.setDesignStyle(style)
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        prefsStore.setThemeMode(mode)
    }

    suspend fun setBreezeAccent(accent: BreezeAccent) {
        prefsStore.setBreezeAccent(accent)
    }

    suspend fun setLanguage(language: AppLanguage) {
        prefsStore.setLanguage(language)
        val settings = prefsStore.getSettings()
        if (settings.mode == AppMode.PREVIEW) {
            _connectionStatus.value = _connectionStatus.value.copy(
                message = msg(language, "وضع المعاينة التفاعلي جاهز للتجربة", "Interactive preview mode ready"),
                dnsMessage = if (settings.dnsProvider == DnsProvider.NONE) {
                    msg(language, "اربط NextDNS أو AdGuard من الإعدادات للتفعيل الحقيقي", "Link NextDNS or AdGuard in Settings for live DNS filtering")
                } else {
                    msg(language, "تم حفظ إعدادات ${settings.dnsProvider.label(language)}", "${settings.dnsProvider.label(language)} settings saved")
                },
            )
        } else {
            refreshAll()
        }
    }

    suspend fun updateDeviceProfile(mac: String, customName: String, deviceType: DeviceType) {
        val current = dao.getDeviceByMac(mac) ?: return
        dao.updateDevice(current.copy(customName = customName.trim(), deviceType = deviceType.name))
    }

    suspend fun setDeviceBlocked(
        mac: String,
        status: AccessStatus,
        startEpochMs: Long? = null,
        untilEpochMs: Long? = null,
    ): String {
        return setDeviceBlockedInternal(mac, status, startEpochMs, untilEpochMs).second
    }

    private suspend fun setDeviceBlockedInternal(
        mac: String,
        status: AccessStatus,
        startEpochMs: Long? = null,
        untilEpochMs: Long? = null,
    ): Pair<Boolean, String> {
        val settings = prefsStore.getSettings()
        val lang = settings.language
        var device = dao.getDeviceByMac(mac)
            ?: return false to msg(lang, "لم يتم العثور على الجهاز", "Device not found")
        var effectiveMac = mac
        val shouldBlock = status != AccessStatus.ACTIVE

        if (settings.mode == AppMode.LIVE) {
            if (settings.routerPassword.isBlank()) {
                return false to msg(
                    lang,
                    "لفصل الأجهزة فعلياً، أدخل كلمة مرور الراوتر (${settings.routerHost}) من الإعدادات أولاً.",
                    "To block devices on Wi-Fi, enter your router password (${settings.routerHost}) in Settings first.",
                )
            }
            if (shouldBlock && device.ipAddress == _connectionStatus.value.gatewayIp) {
                return false to msg(
                    lang,
                    "لا يمكن فصل الراوتر الرئيسي نفسه عن الشبكة.",
                    "Cannot block the main Wi-Fi router gateway itself.",
                )
            }
            // If this device was scanned via LAN without OS-level ARP MAC, resolve real MAC from router first
            if (effectiveMac.startsWith("LAN:")) {
                val hostsRes = routerClient.fetchConnectedDevices(
                    host = settings.routerHost,
                    username = settings.routerUsername,
                    password = settings.routerPassword,
                    lang = lang,
                )
                if (hostsRes is RouterResult.Error) {
                    return false to hostsRes.messageAr
                }
                val matched = (hostsRes as RouterResult.Success).data.firstOrNull {
                    it.ipAddress == device.ipAddress
                } ?: return false to msg(
                    lang,
                    "لم يُبلّغ الراوتر عن عنوان MAC للجهاز (${device.ipAddress}). تأكد أنه متصل بالراوتر الآن.",
                    "Router did not report a MAC address for (${device.ipAddress}). Ensure it is connected.",
                )
                dao.migrateAppUsageMac(effectiveMac, matched.mac)
                dao.migrateSchedulesMac(effectiveMac, matched.mac)
                dao.deleteDeviceByMac(effectiveMac)
                device = device.copy(mac = matched.mac)
                dao.upsertDevice(device)
                effectiveMac = matched.mac
            }

            val res = routerClient.setMacBlocked(
                host = settings.routerHost,
                username = settings.routerUsername,
                password = settings.routerPassword,
                mac = effectiveMac,
                deviceName = device.customName.ifBlank { device.originalName },
                blocked = shouldBlock,
                lang = lang,
            )
            if (res is RouterResult.Error) return false to res.messageAr
        }

        val updated = device.copy(
            accessStatus = status.name,
            isOnline = !shouldBlock,
            blockStartEpochMs = startEpochMs,
            blockUntilEpochMs = untilEpochMs,
            isQuotaLocked = if (status == AccessStatus.ACTIVE) false else device.isQuotaLocked,
            lockedReasonPeriod = if (status == AccessStatus.ACTIVE) null else device.lockedReasonPeriod,
        )
        dao.updateDevice(updated)

        val displayName = device.customName.ifBlank { device.originalName }
        val (alertType, title, message) = when (status) {
            AccessStatus.ACTIVE -> Triple(
                AlertType.MANUAL_RESTORE,
                msg(lang, "إعادة تشغيل الإنترنت — $displayName", "Internet Restored — $displayName"),
                msg(lang, "تم فتح الاتصال يدوياً للجهاز بنجاح.", "Internet access restored manually for this device."),
            )
            AccessStatus.BLOCKED_PERMANENT -> Triple(
                AlertType.BLOCK_APPLIED,
                msg(lang, "فصل دائم — $displayName", "Blocked Permanently — $displayName"),
                msg(lang, "تم حظر الإنترنت عن الجهاز حتى تعيد تفعيله يدوياً.", "Device stays blocked until restored manually."),
            )
            AccessStatus.BLOCKED_TIMED -> Triple(
                AlertType.BLOCK_APPLIED,
                msg(lang, "فصل مؤقت — $displayName", "Timed Pause — $displayName"),
                msg(lang, "تم فصل الجهاز مؤقتاً وسيتوقف الحظر عند انتهاء المؤقت.", "Device paused temporarily until the timer expires."),
            )
            AccessStatus.BLOCKED_PERIOD -> Triple(
                AlertType.BLOCK_APPLIED,
                msg(lang, "فصل لفترة محددة — $displayName", "Scheduled Block — $displayName"),
                msg(lang, "تم جدولة فصل الإنترنت عن الجهاز خلال الفترة المختارة.", "Internet blocked for the selected time window."),
            )
            else -> Triple(
                AlertType.BLOCK_APPLIED,
                msg(lang, "تحديث حالة — $displayName", "Status Updated — $displayName"),
                msg(lang, "الحالة الجديدة: ${status.label(lang)}", "New status: ${status.label(lang)}"),
            )
        }
        dao.insertAlert(
            AlertEventEntity(
                deviceMac = effectiveMac,
                deviceName = displayName,
                alertType = alertType.name,
                severity = AlertSeverity.INFO.name,
                title = title,
                message = message,
                timestampEpochMs = System.currentTimeMillis(),
            )
        )
        return true to title
    }

    suspend fun toggleAppBlock(mac: String, app: TrackedApp, blocked: Boolean): String {
        val settings = prefsStore.getSettings()
        val lang = settings.language
        val device = dao.getDeviceByMac(mac) ?: return msg(lang, "لم يتم العثور على الجهاز", "Device not found")
        if (settings.mode == AppMode.LIVE) {
            if (settings.dnsProvider == DnsProvider.NONE) {
                return msg(
                    lang,
                    "لحظر ${app.label(lang)} فعلياً على الشبكة، اربط NextDNS أو AdGuard Home من الإعدادات أولاً.",
                    "To genuinely block ${app.label(lang)}, link NextDNS or AdGuard Home in Settings first.",
                )
            }
            val res = dnsClient.setServiceBlocked(settings, app, blocked)
            if (res is RouterResult.Error) return res.messageAr
        }

        val current = dao.getAppUsage(mac, app.id)
        val updated = current?.copy(isBlocked = blocked) ?: DeviceAppUsageEntity(
            mac = mac,
            appId = app.id,
            dailyUsedMb = 0.0,
            weeklyUsedMb = 0.0,
            monthlyUsedMb = 0.0,
            dailyDurationMin = 0,
            weeklyDurationMin = 0,
            monthlyDurationMin = 0,
            isBlocked = blocked,
        )
        dao.upsertAppUsage(updated)

        val displayName = device.customName.ifBlank { device.originalName }
        val appLabel = app.label(lang)
        val actionLabel = if (blocked) {
            msg(lang, "تم حظر $appLabel", "Blocked $appLabel")
        } else {
            msg(lang, "تم إلغاء حظر $appLabel", "Unblocked $appLabel")
        }
        dao.insertAlert(
            AlertEventEntity(
                deviceMac = mac,
                deviceName = displayName,
                alertType = AlertType.APP_BLOCKED.name,
                severity = AlertSeverity.INFO.name,
                title = "$actionLabel — $displayName",
                message = if (settings.mode == AppMode.LIVE && settings.dnsProvider != DnsProvider.NONE) {
                    msg(lang, "تم تطبيق القاعدة عبر ${settings.dnsProvider.label(lang)}.", "Rule applied via ${settings.dnsProvider.label(lang)}.")
                } else {
                    msg(lang, "تم حفظ القاعدة محلياً (وضع المعاينة).", "Rule saved locally (Preview Mode).")
                },
                timestampEpochMs = System.currentTimeMillis(),
            )
        )
        return msg(lang, "$actionLabel بنجاح", actionLabel)
    }

    suspend fun addSchedule(
        mac: String,
        daysMask: Int,
        startMinutes: Int,
        endMinutes: Int,
        label: String,
    ) {
        val lang = prefsStore.getSettings().language
        dao.insertSchedule(
            AccessScheduleEntity(
                mac = mac,
                daysMask = daysMask,
                startMinutes = startMinutes,
                endMinutes = endMinutes,
                label = label.trim().ifBlank { msg(lang, "فترة تشغيل", "Access Rule") },
                isEnabled = true,
            )
        )
    }

    suspend fun toggleSchedule(rule: ScheduleRule, enabled: Boolean) {
        dao.updateSchedule(
            AccessScheduleEntity(
                id = rule.id,
                mac = rule.mac,
                daysMask = rule.daysMask,
                startMinutes = rule.startMinutes,
                endMinutes = rule.endMinutes,
                label = rule.label,
                isEnabled = enabled,
            )
        )
    }

    suspend fun deleteSchedule(id: Long) {
        dao.deleteSchedule(id)
    }

    suspend fun updateQuotas(
        mac: String,
        dailyQuotaMb: Double?,
        weeklyQuotaMb: Double?,
        monthlyQuotaMb: Double?,
    ): String {
        val lang = prefsStore.getSettings().language
        val device = dao.getDeviceByMac(mac) ?: return msg(lang, "لم يتم العثور على الجهاز", "Device not found")
        val updated = device.copy(
            dailyQuotaMb = dailyQuotaMb?.takeIf { it > 0.0 },
            weeklyQuotaMb = weeklyQuotaMb?.takeIf { it > 0.0 },
            monthlyQuotaMb = monthlyQuotaMb?.takeIf { it > 0.0 },
        )
        // If user increased quota above current usage and device was locked for that reason, unlock cleanly
        val stillExceeds = isExceedingAnyQuota(updated)
        val finalDevice = if (updated.isQuotaLocked && !stillExceeds) {
            updated.copy(
                isQuotaLocked = false,
                lockedReasonPeriod = null,
                accessStatus = AccessStatus.ACTIVE.name,
                isOnline = true,
            )
        } else {
            updated
        }
        dao.updateDevice(finalDevice)
        evaluateQuotasForDevice(finalDevice)

        return if (device.isQuotaLocked && !finalDevice.isQuotaLocked) {
            msg(lang, "تم رفع الحصة وإعادة فتح الإنترنت للجهاز", "Quota raised and device access restored")
        } else {
            msg(lang, "تم تحديث حصص البيانات بنجاح", "Data quotas updated")
        }
    }

    suspend fun increaseQuota(mac: String, period: QuotaPeriodType, addMb: Double): String {
        val lang = prefsStore.getSettings().language
        val device = dao.getDeviceByMac(mac) ?: return msg(lang, "لم يتم العثور على الجهاز", "Device not found")
        val updated = when (period) {
            QuotaPeriodType.DAILY -> device.copy(
                dailyQuotaMb = (device.dailyQuotaMb ?: device.dailyUsedMb) + addMb,
                warned80Daily = false,
            )
            QuotaPeriodType.WEEKLY -> device.copy(
                weeklyQuotaMb = (device.weeklyQuotaMb ?: device.weeklyUsedMb) + addMb,
                warned80Weekly = false,
            )
            QuotaPeriodType.MONTHLY -> device.copy(
                monthlyQuotaMb = (device.monthlyQuotaMb ?: device.monthlyUsedMb) + addMb,
                warned80Monthly = false,
            )
        }
        return updateQuotas(
            mac = mac,
            dailyQuotaMb = updated.dailyQuotaMb,
            weeklyQuotaMb = updated.weeklyQuotaMb,
            monthlyQuotaMb = updated.monthlyQuotaMb,
        )
    }

    suspend fun resetUsage(mac: String, period: QuotaPeriodType): String {
        val lang = prefsStore.getSettings().language
        val device = dao.getDeviceByMac(mac) ?: return msg(lang, "لم يتم العثور على الجهاز", "Device not found")
        val reset = when (period) {
            QuotaPeriodType.DAILY -> device.copy(
                dailyUsedMb = 0.0,
                dailyDurationMin = 0,
                warned80Daily = false,
            )
            QuotaPeriodType.WEEKLY -> device.copy(
                weeklyUsedMb = 0.0,
                weeklyDurationMin = 0,
                warned80Weekly = false,
            )
            QuotaPeriodType.MONTHLY -> device.copy(
                monthlyUsedMb = 0.0,
                monthlyDurationMin = 0,
                warned80Monthly = false,
            )
        }
        val shouldUnlock = reset.isQuotaLocked && !isExceedingAnyQuota(reset)
        dao.updateDevice(
            if (shouldUnlock) {
                reset.copy(
                    isQuotaLocked = false,
                    lockedReasonPeriod = null,
                    accessStatus = AccessStatus.ACTIVE.name,
                    isOnline = true,
                )
            } else reset
        )
        return msg(lang, "تم تصفير الاستهلاك ${period.labelAr}", "${period.labelEn} usage reset")
    }

    /**
     * Used in Preview Mode (or manual testing) to simulate additional consumption on a device
     * and verify the 80% warning alert + 100% hard-lock disconnect automatically.
     */
    suspend fun simulateAdditionalUsage(mac: String, addMb: Double): String {
        val lang = prefsStore.getSettings().language
        val device = dao.getDeviceByMac(mac) ?: return msg(lang, "لم يتم العثور على الجهاز", "Device not found")
        if (device.accessStatus != AccessStatus.ACTIVE.name) {
            return msg(lang, "الجهاز مفصول حالياً ولا يمكن زيادة استهلاكه.", "Device is currently blocked and cannot record new usage.")
        }
        val updated = device.copy(
            dailyUsedMb = device.dailyUsedMb + addMb,
            weeklyUsedMb = device.weeklyUsedMb + addMb,
            monthlyUsedMb = device.monthlyUsedMb + addMb,
            dailyDurationMin = device.dailyDurationMin + (addMb / 18.0).toInt().coerceAtLeast(1),
            weeklyDurationMin = device.weeklyDurationMin + (addMb / 18.0).toInt().coerceAtLeast(1),
            monthlyDurationMin = device.monthlyDurationMin + (addMb / 18.0).toInt().coerceAtLeast(1),
            lastSeenEpochMs = System.currentTimeMillis(),
        )
        dao.updateDevice(updated)

        // Distribute simulated usage to YouTube so charts reflect changes immediately
        val yt = dao.getAppUsage(mac, TrackedApp.YOUTUBE.id)
        if (yt != null) {
            dao.upsertAppUsage(
                yt.copy(
                    dailyUsedMb = yt.dailyUsedMb + addMb * 0.65,
                    weeklyUsedMb = yt.weeklyUsedMb + addMb * 0.65,
                    monthlyUsedMb = yt.monthlyUsedMb + addMb * 0.65,
                )
            )
        }
        val afterQuota = evaluateQuotasForDevice(updated)
        return when {
            afterQuota.isQuotaLocked -> msg(
                lang,
                "تجاوز الجهاز 100% — تم فصله تلقائياً وإرسال إشعار!",
                "Device reached 100% — automatically locked and notified!",
            )
            afterQuota.warned80Daily && !device.warned80Daily -> msg(
                lang,
                "بلغ الجهاز 80% من الحصة — تم إرسال تنبيه!",
                "Device reached 80% quota — warning alert sent!",
            )
            else -> msg(
                lang,
                "تمت إضافة ${Formatters.formatData(addMb)} لاستهلاك الجهاز.",
                "Added ${Formatters.formatData(addMb)} to device usage.",
            )
        }
    }

    suspend fun evaluateQuotasForDevice(device: DeviceEntity): DeviceEntity {
        val settings = prefsStore.getSettings()
        val lang = settings.language
        val displayName = device.customName.ifBlank { device.originalName }
        var current = device

        val checks = listOf(
            Triple(QuotaPeriodType.DAILY, current.dailyUsedMb, current.dailyQuotaMb),
            Triple(QuotaPeriodType.WEEKLY, current.weeklyUsedMb, current.weeklyQuotaMb),
            Triple(QuotaPeriodType.MONTHLY, current.monthlyUsedMb, current.monthlyQuotaMb),
        )

        for ((period, used, quota) in checks) {
            if (quota == null || quota <= 0.0) continue
            val ratio = used / quota

            if (ratio >= 1.0 && !current.isQuotaLocked) {
                current = current.copy(
                    isQuotaLocked = true,
                    lockedReasonPeriod = period.name,
                    accessStatus = AccessStatus.QUOTA_LOCKED.name,
                    isOnline = false,
                    warned80Daily = if (period == QuotaPeriodType.DAILY) true else current.warned80Daily,
                    warned80Weekly = if (period == QuotaPeriodType.WEEKLY) true else current.warned80Weekly,
                    warned80Monthly = if (period == QuotaPeriodType.MONTHLY) true else current.warned80Monthly,
                )
                dao.updateDevice(current)
                if (settings.mode == AppMode.LIVE) {
                    routerClient.setMacBlocked(
                        settings.routerHost,
                        settings.routerUsername,
                        settings.routerPassword,
                        current.mac,
                        displayName,
                        blocked = true,
                        lang = lang,
                    )
                }
                val title = msg(lang, "تم فصل $displayName (تجاوز 100%)", "Blocked $displayName (100% Quota)")
                val body = msg(
                    lang,
                    "تجاوز الجهاز الحصة ال${period.labelAr} (${Formatters.formatData(used)} / ${Formatters.formatData(quota)}). لن يعود الإنترنت إلا بعد فتحه أو زيادة الحصة من التطبيق.",
                    "Exceeded ${period.labelEn} quota (${Formatters.formatData(used)} / ${Formatters.formatData(quota)}). Restore access or raise quota to reconnect.",
                )
                dao.insertAlert(
                    AlertEventEntity(
                        deviceMac = current.mac,
                        deviceName = displayName,
                        alertType = AlertType.QUOTA_EXCEEDED_100.name,
                        severity = AlertSeverity.CRITICAL.name,
                        title = title,
                        message = body,
                        timestampEpochMs = System.currentTimeMillis(),
                    )
                )
                if (settings.notificationsEnabled) {
                    notifier.sendQuotaAlert(current.mac.hashCode() + 100, title, body, isCritical = true)
                }
                break
            } else if (ratio >= 0.8 && ratio < 1.0) {
                val alreadyWarned = when (period) {
                    QuotaPeriodType.DAILY -> current.warned80Daily
                    QuotaPeriodType.WEEKLY -> current.warned80Weekly
                    QuotaPeriodType.MONTHLY -> current.warned80Monthly
                }
                if (!alreadyWarned) {
                    current = when (period) {
                        QuotaPeriodType.DAILY -> current.copy(warned80Daily = true)
                        QuotaPeriodType.WEEKLY -> current.copy(warned80Weekly = true)
                        QuotaPeriodType.MONTHLY -> current.copy(warned80Monthly = true)
                    }
                    dao.updateDevice(current)
                    val pct = (ratio * 100).toInt()
                    val title = msg(lang, "تنبيه $pct% — $displayName", "$pct% Warning — $displayName")
                    val body = msg(
                        lang,
                        "وصل الجهاز إلى $pct% من الحصة ال${period.labelAr} (${Formatters.formatData(used)} / ${Formatters.formatData(quota)}). سيتم الفصل تلقائياً عند 100%.",
                        "Reached $pct% of ${period.labelEn} quota (${Formatters.formatData(used)} / ${Formatters.formatData(quota)}). Auto-locks at 100%.",
                    )
                    dao.insertAlert(
                        AlertEventEntity(
                            deviceMac = current.mac,
                            deviceName = displayName,
                            alertType = AlertType.QUOTA_WARNING_80.name,
                            severity = AlertSeverity.WARNING.name,
                            title = title,
                            message = body,
                            timestampEpochMs = System.currentTimeMillis(),
                        )
                    )
                    if (settings.notificationsEnabled) {
                        notifier.sendQuotaAlert(current.mac.hashCode() + 80, title, body, isCritical = false)
                    }
                }
            }
        }
        return current
    }

    suspend fun checkExpiredTimedBlocks() {
        val now = System.currentTimeMillis()
        val settings = prefsStore.getSettings()
        val lang = settings.language
        val devices = dao.getAllDevicesOnce()

        for (device in devices) {
            if (device.isQuotaLocked) continue // Hard lock NEVER auto-unlocks!
            val status = runCatching { AccessStatus.valueOf(device.accessStatus) }.getOrDefault(AccessStatus.ACTIVE)
            if ((status == AccessStatus.BLOCKED_TIMED || status == AccessStatus.BLOCKED_PERIOD) &&
                device.blockUntilEpochMs != null &&
                now >= device.blockUntilEpochMs
            ) {
                // In LIVE mode, do not report the device as restored until the router
                // confirms that its MAC-filter rule was removed. A failed request is
                // retried by the next expiry check instead of leaving local state lying.
                if (settings.mode == AppMode.LIVE) {
                    val restoreResult = routerClient.setMacBlocked(
                        settings.routerHost,
                        settings.routerUsername,
                        settings.routerPassword,
                        device.mac,
                        device.customName.ifBlank { device.originalName },
                        blocked = false,
                        lang = lang,
                    )
                    if (restoreResult is RouterResult.Error) continue
                }
                dao.updateDevice(
                    device.copy(
                        accessStatus = AccessStatus.ACTIVE.name,
                        isOnline = true,
                        blockStartEpochMs = null,
                        blockUntilEpochMs = null,
                    )
                )
                val name = device.customName.ifBlank { device.originalName }
                dao.insertAlert(
                    AlertEventEntity(
                        deviceMac = device.mac,
                        deviceName = name,
                        alertType = AlertType.TIMER_EXPIRED.name,
                        severity = AlertSeverity.INFO.name,
                        title = msg(lang, "انتهى وقت الفصل — $name", "Pause Ended — $name"),
                        message = msg(lang, "تمت إعادة الاتصال بالجهاز تلقائياً بعد انتهاء المدة المحددة.", "Device reconnected automatically after timer expiration."),
                        timestampEpochMs = now,
                    )
                )
                if (settings.notificationsEnabled) {
                    notifier.sendControlAlert(
                        device.mac.hashCode() + 200,
                        msg(lang, "انتهى وقت الفصل", "Pause Ended"),
                        msg(lang, "عاد الإنترنت للجهاز: $name", "Internet restored for: $name"),
                    )
                }
            }
        }
    }

    suspend fun pauseAllActiveDevices(): String {
        val settings = prefsStore.getSettings()
        val lang = settings.language
        if (settings.mode == AppMode.LIVE && settings.routerPassword.isBlank()) {
            return msg(
                lang,
                "لفصل الأجهزة فعلياً، أدخل كلمة مرور الراوتر (${settings.routerHost}) من الإعدادات أولاً.",
                "To pause devices on Wi-Fi, enter your router password (${settings.routerHost}) in Settings first.",
            )
        }
        val status = _connectionStatus.value
        val devices = dao.getAllDevicesOnce().filter { d ->
            d.accessStatus == AccessStatus.ACTIVE.name &&
                d.isOnline &&
                d.ipAddress != status.gatewayIp &&
                d.ipAddress != status.localIp
        }
        if (devices.isEmpty()) {
            return msg(lang, "لا توجد أجهزة أخرى متصلة حالياً", "No other active devices right now")
        }
        var count = 0
        var lastError: String? = null
        val now = System.currentTimeMillis()
        devices.forEach { d ->
            val (ok, resMsg) = setDeviceBlockedInternal(
                mac = d.mac,
                status = AccessStatus.BLOCKED_TIMED,
                startEpochMs = now,
                untilEpochMs = now + 30 * 60_000L,
            )
            if (ok) count++ else lastError = resMsg
        }
        return if (count > 0) {
            msg(lang, "تم فصل $count أجهزة مؤقتاً لمدة 30 دقيقة", "Paused $count devices for 30 minutes")
        } else {
            lastError ?: msg(lang, "تعذر فصل الأجهزة على الراوتر", "Failed to pause devices on router")
        }
    }

    suspend fun markAllAlertsRead() {
        dao.markAllAlertsRead()
    }

    private fun isExceedingAnyQuota(device: DeviceEntity): Boolean {
        val daily = device.dailyQuotaMb?.let { it > 0 && device.dailyUsedMb >= it } ?: false
        val weekly = device.weeklyQuotaMb?.let { it > 0 && device.weeklyUsedMb >= it } ?: false
        val monthly = device.monthlyQuotaMb?.let { it > 0 && device.monthlyUsedMb >= it } ?: false
        return daily || weekly || monthly
    }

    fun isNowInsideSchedule(rules: List<ScheduleRule>): Boolean {
        val enabledRules = rules.filter { it.isEnabled }
        if (enabledRules.isEmpty()) return true
        val cal = Calendar.getInstance()
        val dayBitIndex = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return enabledRules.any { rule ->
            val dayMatch = (rule.daysMask and (1 shl dayBitIndex)) != 0
            if (!dayMatch) return@any false
            if (rule.startMinutes <= rule.endMinutes) {
                nowMin in rule.startMinutes..rule.endMinutes
            } else {
                nowMin >= rule.startMinutes || nowMin <= rule.endMinutes
            }
        }
    }

    private fun DeviceEntity.toUiModel(
        appEntities: List<DeviceAppUsageEntity>,
        scheduleEntities: List<AccessScheduleEntity>,
    ): DeviceUiModel {
        val mappedApps = appEntities.map {
            AppUsageItem(
                app = TrackedApp.fromId(it.appId),
                dailyUsedMb = it.dailyUsedMb,
                weeklyUsedMb = it.weeklyUsedMb,
                monthlyUsedMb = it.monthlyUsedMb,
                dailyDurationMin = it.dailyDurationMin,
                weeklyDurationMin = it.weeklyDurationMin,
                monthlyDurationMin = it.monthlyDurationMin,
                isBlocked = it.isBlocked,
            )
        }.sortedByDescending { it.monthlyUsedMb }

        // Ensure all blockable apps are always listed in the device detail control panel
        val presentIds = mappedApps.map { it.app.id }.toSet()
        val missing = TrackedApp.blockableApps.filter { it.id !in presentIds }.map { app ->
            AppUsageItem(
                app = app,
                dailyUsedMb = 0.0,
                weeklyUsedMb = 0.0,
                monthlyUsedMb = 0.0,
                dailyDurationMin = 0,
                weeklyDurationMin = 0,
                monthlyDurationMin = 0,
                isBlocked = false,
            )
        }

        val mappedSchedules = scheduleEntities.map {
            ScheduleRule(
                id = it.id,
                mac = it.mac,
                daysMask = it.daysMask,
                startMinutes = it.startMinutes,
                endMinutes = it.endMinutes,
                label = it.label,
                isEnabled = it.isEnabled,
            )
        }

        return DeviceUiModel(
            mac = mac,
            originalName = originalName,
            customName = customName,
            deviceType = runCatching { DeviceType.valueOf(deviceType) }.getOrDefault(DeviceType.SMARTPHONE),
            ipAddress = ipAddress,
            band = runCatching { ConnectionBand.valueOf(band) }.getOrDefault(ConnectionBand.WIFI_24G),
            signalPercent = signalPercent,
            isOnline = isOnline,
            accessStatus = runCatching { AccessStatus.valueOf(accessStatus) }.getOrDefault(AccessStatus.ACTIVE),
            blockStartEpochMs = blockStartEpochMs,
            blockUntilEpochMs = blockUntilEpochMs,
            dailyUsedMb = dailyUsedMb,
            weeklyUsedMb = weeklyUsedMb,
            monthlyUsedMb = monthlyUsedMb,
            dailyDurationMin = dailyDurationMin,
            weeklyDurationMin = weeklyDurationMin,
            monthlyDurationMin = monthlyDurationMin,
            dailyQuotaMb = dailyQuotaMb,
            weeklyQuotaMb = weeklyQuotaMb,
            monthlyQuotaMb = monthlyQuotaMb,
            isQuotaLocked = isQuotaLocked,
            lockedReasonPeriod = lockedReasonPeriod?.let { runCatching { QuotaPeriodType.valueOf(it) }.getOrNull() },
            warned80Daily = warned80Daily,
            warned80Weekly = warned80Weekly,
            warned80Monthly = warned80Monthly,
            lastSeenEpochMs = lastSeenEpochMs,
            appUsages = mappedApps + missing,
            schedules = mappedSchedules,
        )
    }
}
