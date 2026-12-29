package com.example.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AccessStatus
import com.example.data.model.AlertEventUi
import com.example.data.model.AppDesignStyle
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.AppThemeMode
import com.example.data.model.BreezeAccent
import com.example.data.model.ConnectionSettings
import com.example.data.model.DeviceType
import com.example.data.model.DeviceUiModel
import com.example.data.model.HistoryPoint
import com.example.data.model.QuotaPeriodType
import com.example.data.model.RouterConnectionStatus
import com.example.data.model.ScheduleRule
import com.example.data.model.TrackedApp
import com.example.data.model.UsagePeriod
import com.example.data.remote.RouterResult
import com.example.data.repository.NetworkRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class DeviceFilter(val labelAr: String, val labelEn: String) {
    ALL("الكل", "All"),
    ONLINE("المتصلون", "Online"),
    BLOCKED("المحظورون", "Blocked"),
    QUOTA_LOCKED("تجاوزوا الحصة", "Quota Locked"),
    WARNING_80("قريبون من 80%", "Near 80%");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ARABIC) labelAr else labelEn
}

@Immutable
data class TestFeedback(
    val isTestingRouter: Boolean = false,
    val routerResult: String? = null,
    val routerSuccess: Boolean? = null,
    val isTestingDns: Boolean = false,
    val dnsResult: String? = null,
    val dnsSuccess: Boolean? = null,
)

/**
 * Immutable UI snapshot with all derived collections precomputed on Dispatchers.Default.
 * Intentionally excludes the 1-second countdown clock so timer ticks NEVER recompose whole screens!
 */
@Immutable
data class NetShieldUiState(
    val devices: List<DeviceUiModel> = emptyList(),
    val filteredDevices: List<DeviceUiModel> = emptyList(),
    val topDevices: List<DeviceUiModel> = emptyList(),
    val lockedDevices: List<DeviceUiModel> = emptyList(),
    val warningDevices: List<DeviceUiModel> = emptyList(),
    val networkAppBreakdown: List<Pair<TrackedApp, Double>> = emptyList(),
    val deviceTypeBreakdown: List<Pair<DeviceType, Double>> = emptyList(),
    val alerts: List<AlertEventUi> = emptyList(),
    val history: List<HistoryPoint> = emptyList(),
    val settings: ConnectionSettings = ConnectionSettings(),
    val connectionStatus: RouterConnectionStatus = RouterConnectionStatus(),
    val selectedPeriod: UsagePeriod = UsagePeriod.DAILY,
    val deviceFilter: DeviceFilter = DeviceFilter.ALL,
    val searchQuery: String = "",
    val unreadAlertsCount: Int = 0,
    val onlineCount: Int = 0,
    val blockedCount: Int = 0,
    val lockedCount: Int = 0,
    val warning80Count: Int = 0,
    val totalUsageMb: Double = 0.0,
    val totalQuotaMb: Double? = null,
    val testFeedback: TestFeedback = TestFeedback(),
    val isRefreshing: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class NetShieldViewModel(
    private val repository: NetworkRepository,
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(UsagePeriod.DAILY)
    private val _deviceFilter = MutableStateFlow(DeviceFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _testFeedback = MutableStateFlow(TestFeedback())
    private val _isRefreshing = MutableStateFlow(false)

    // Isolated 1-second clock observed ONLY by tiny CountdownTimerText leaf composables
    private val _countdownNowMs = MutableStateFlow(System.currentTimeMillis())
    val countdownNowMs: StateFlow<Long> = _countdownNowMs.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val historyFlow = _selectedPeriod.flatMapLatest { period ->
        repository.observeHistory(period)
    }

    val uiState: StateFlow<NetShieldUiState> = combine(
        combine(
            repository.devicesFlow,
            repository.alertsFlow,
            historyFlow,
            repository.settingsFlow,
            repository.connectionStatus,
        ) { devices, alerts, history, settings, status ->
            BaseData(devices, alerts, history, settings, status)
        },
        combine(
            _selectedPeriod,
            _deviceFilter,
            _searchQuery,
            _testFeedback,
            _isRefreshing,
        ) { period, filter, query, feedback, refreshing ->
            FilterData(period, filter, query, feedback, refreshing)
        },
    ) { base, filter ->
        val devices = base.devices
        val period = filter.period
        val q = filter.query.trim().lowercase()

        val filtered = devices.filter { device ->
            val matchesFilter = when (filter.filter) {
                DeviceFilter.ALL -> true
                DeviceFilter.ONLINE -> device.accessStatus == AccessStatus.ACTIVE && device.isOnline
                DeviceFilter.BLOCKED -> device.isBlocked
                DeviceFilter.QUOTA_LOCKED -> device.isQuotaLocked
                DeviceFilter.WARNING_80 -> device.isWarning80
            }
            val matchesQuery = q.isEmpty() ||
                device.displayName.lowercase().contains(q) ||
                device.originalName.lowercase().contains(q) ||
                device.ipAddress.lowercase().contains(q) ||
                device.mac.lowercase().contains(q) ||
                device.deviceType.labelAr.contains(q) ||
                device.deviceType.labelEn.lowercase().contains(q)
            matchesFilter && matchesQuery
        }

        val appTotals = HashMap<TrackedApp, Double>(12)
        val typeTotals = HashMap<DeviceType, Double>(8)
        var online = 0
        var blocked = 0
        var locked = 0
        var warning80 = 0
        var totalUsage = 0.0
        var quotaSum = 0.0
        var hasQuota = false
        val lockedList = ArrayList<DeviceUiModel>()
        val warningList = ArrayList<DeviceUiModel>()

        for (device in devices) {
            if (device.accessStatus == AccessStatus.ACTIVE && device.isOnline) online++
            if (device.isBlocked) blocked++
            if (device.isQuotaLocked) {
                locked++
                lockedList.add(device)
            }
            if (device.isWarning80) {
                warning80++
                warningList.add(device)
            }
            val used = device.usedMb(period)
            totalUsage += used
            if (used > 0.0) {
                typeTotals[device.deviceType] = (typeTotals[device.deviceType] ?: 0.0) + used
            }
            val qMb = device.quotaMb(period)
            if (qMb != null) {
                quotaSum += qMb
                hasQuota = true
            }
            for (appUsage in device.appUsages) {
                val appMb = appUsage.usedMb(period)
                if (appMb > 0.0) {
                    appTotals[appUsage.app] = (appTotals[appUsage.app] ?: 0.0) + appMb
                }
            }
        }

        NetShieldUiState(
            devices = devices,
            filteredDevices = filtered,
            topDevices = devices.sortedByDescending { it.usedMb(period) }.take(5),
            lockedDevices = lockedList,
            warningDevices = warningList,
            networkAppBreakdown = appTotals.entries.sortedByDescending { it.value }.map { it.key to it.value },
            deviceTypeBreakdown = typeTotals.entries.sortedByDescending { it.value }.map { it.key to it.value },
            alerts = base.alerts,
            history = base.history,
            settings = base.settings,
            connectionStatus = base.status,
            selectedPeriod = period,
            deviceFilter = filter.filter,
            searchQuery = filter.query,
            unreadAlertsCount = base.alerts.count { !it.isRead },
            onlineCount = online,
            blockedCount = blocked,
            lockedCount = locked,
            warning80Count = warning80,
            totalUsageMb = totalUsage,
            totalQuotaMb = if (hasQuota) quotaSum else null,
            testFeedback = filter.feedback,
            isRefreshing = filter.refreshing,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NetShieldUiState(),
        )

    private val _activeDeviceMac = MutableStateFlow<String?>(null)
    val activeDevice: StateFlow<DeviceUiModel?> = _activeDeviceMac
        .flatMapLatest { mac ->
            if (mac == null) MutableStateFlow(null) else repository.observeDevice(mac)
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _isRefreshing.value = true
            repository.initializeAndScan()
            _isRefreshing.value = false
        }
        // Only updates the isolated countdown clock flow — NEVER triggers root UI recomposition!
        viewModelScope.launch(Dispatchers.Default) {
            var ticks = 0
            while (isActive) {
                delay(1_000L)
                _countdownNowMs.value = System.currentTimeMillis()
                ticks++
                if (ticks % 15 == 0) {
                    repository.checkExpiredTimedBlocks()
                }
            }
        }
    }

    fun selectPeriod(period: UsagePeriod) {
        _selectedPeriod.value = period
    }

    fun selectDeviceFilter(filter: DeviceFilter) {
        _deviceFilter.value = filter
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setActiveDevice(mac: String?) {
        _activeDeviceMac.value = mac
    }

    fun refreshAll() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val msg = repository.refreshAll()
            _isRefreshing.value = false
            _snackbarEvents.tryEmit(msg)
        }
    }

    private fun currentLang(): AppLanguage = uiState.value.settings.language

    private fun msg(lang: AppLanguage, ar: String, en: String): String =
        if (lang == AppLanguage.ARABIC) ar else en

    fun switchMode(mode: AppMode) {
        viewModelScope.launch {
            val lang = currentLang()
            repository.switchMode(mode)
            _snackbarEvents.tryEmit(msg(lang, "تم التبديل إلى ${mode.labelAr}", "Switched to ${mode.labelEn}"))
        }
    }

    fun setDesignStyle(style: AppDesignStyle) {
        viewModelScope.launch {
            val lang = currentLang()
            repository.setDesignStyle(style)
            _snackbarEvents.tryEmit(msg(lang, "تم تطبيق تصميم ${style.labelAr}", "Applied ${style.labelEn} design"))
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setBreezeAccent(accent: BreezeAccent) {
        viewModelScope.launch {
            repository.setBreezeAccent(accent)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
            _snackbarEvents.tryEmit(
                if (language == AppLanguage.ARABIC) "تم التبديل إلى العربية" else "Switched to English"
            )
        }
    }

    fun detectGatewayIp(): String? = repository.detectWifiGatewayIp()

    fun saveSettings(settings: ConnectionSettings) {
        viewModelScope.launch {
            _isRefreshing.value = true
            repository.saveSettings(settings)
            _isRefreshing.value = false
            _snackbarEvents.tryEmit(
                msg(settings.language, "تم حفظ الإعدادات وتحديث الاتصال", "Settings saved and connection refreshed")
            )
        }
    }

    fun testRouterConnection(settings: ConnectionSettings) {
        viewModelScope.launch {
            _testFeedback.value = _testFeedback.value.copy(
                isTestingRouter = true,
                routerResult = null,
                routerSuccess = null,
            )
            when (val res = repository.testRouterConnection(settings)) {
                is RouterResult.Success -> _testFeedback.value = _testFeedback.value.copy(
                    isTestingRouter = false,
                    routerResult = res.data,
                    routerSuccess = true,
                )
                is RouterResult.Error -> _testFeedback.value = _testFeedback.value.copy(
                    isTestingRouter = false,
                    routerResult = res.messageAr,
                    routerSuccess = false,
                )
            }
        }
    }

    fun testDnsConnection(settings: ConnectionSettings) {
        viewModelScope.launch {
            _testFeedback.value = _testFeedback.value.copy(
                isTestingDns = true,
                dnsResult = null,
                dnsSuccess = null,
            )
            when (val res = repository.testDnsConnection(settings)) {
                is RouterResult.Success -> _testFeedback.value = _testFeedback.value.copy(
                    isTestingDns = false,
                    dnsResult = res.data,
                    dnsSuccess = true,
                )
                is RouterResult.Error -> _testFeedback.value = _testFeedback.value.copy(
                    isTestingDns = false,
                    dnsResult = res.messageAr,
                    dnsSuccess = false,
                )
            }
        }
    }

    fun updateDeviceProfile(mac: String, customName: String, type: DeviceType) {
        viewModelScope.launch {
            val lang = currentLang()
            repository.updateDeviceProfile(mac, customName, type)
            _snackbarEvents.tryEmit(msg(lang, "تم تحديث بيانات الجهاز", "Device profile updated"))
        }
    }

    fun blockDevicePermanent(mac: String) {
        viewModelScope.launch {
            val msg = repository.setDeviceBlocked(mac, AccessStatus.BLOCKED_PERMANENT)
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun blockDeviceTimed(mac: String, durationMinutes: Int) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val until = now + durationMinutes.coerceAtLeast(1) * 60_000L
            val msg = repository.setDeviceBlocked(mac, AccessStatus.BLOCKED_TIMED, now, until)
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun blockDevicePeriod(mac: String, startEpochMs: Long, endEpochMs: Long) {
        viewModelScope.launch {
            val lang = currentLang()
            if (endEpochMs <= startEpochMs) {
                _snackbarEvents.tryEmit(
                    msg(lang, "وقت نهاية الفصل يجب أن يكون بعد وقت البداية", "End time must be after start time")
                )
                return@launch
            }
            val msg = repository.setDeviceBlocked(mac, AccessStatus.BLOCKED_PERIOD, startEpochMs, endEpochMs)
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun restoreDevice(mac: String) {
        viewModelScope.launch {
            val msg = repository.setDeviceBlocked(mac, AccessStatus.ACTIVE)
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun toggleAppBlock(mac: String, app: TrackedApp, blocked: Boolean) {
        viewModelScope.launch {
            val msg = repository.toggleAppBlock(mac, app, blocked)
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun addSchedule(mac: String, daysMask: Int, startMinutes: Int, endMinutes: Int, label: String) {
        viewModelScope.launch {
            val lang = currentLang()
            if (daysMask == 0) {
                _snackbarEvents.tryEmit(msg(lang, "اختر يوماً واحداً على الأقل", "Select at least one day"))
                return@launch
            }
            repository.addSchedule(mac, daysMask, startMinutes, endMinutes, label)
            _snackbarEvents.tryEmit(msg(lang, "تمت إضافة موعد التشغيل بنجاح", "Access schedule added"))
        }
    }

    fun toggleSchedule(rule: ScheduleRule, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleSchedule(rule, enabled)
        }
    }

    fun deleteSchedule(id: Long) {
        viewModelScope.launch {
            val lang = currentLang()
            repository.deleteSchedule(id)
            _snackbarEvents.tryEmit(msg(lang, "تم حذف الموعد", "Schedule deleted"))
        }
    }

    fun updateQuotas(mac: String, dailyMb: Double?, weeklyMb: Double?, monthlyMb: Double?) {
        viewModelScope.launch {
            val msg = repository.updateQuotas(mac, dailyMb, weeklyMb, monthlyMb)
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun increaseQuota(mac: String, period: QuotaPeriodType, addMb: Double) {
        viewModelScope.launch {
            val msg = repository.increaseQuota(mac, period, addMb)
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun resetUsage(mac: String, period: QuotaPeriodType) {
        viewModelScope.launch {
            val msg = repository.resetUsage(mac, period)
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun simulateUsage(mac: String, addMb: Double) {
        viewModelScope.launch {
            val msg = repository.simulateAdditionalUsage(mac, addMb)
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun pauseAllActiveDevices() {
        viewModelScope.launch {
            val resultMsg = repository.pauseAllActiveDevices()
            _snackbarEvents.tryEmit(resultMsg)
        }
    }

    fun markAllAlertsRead() {
        viewModelScope.launch {
            repository.markAllAlertsRead()
        }
    }

    private data class BaseData(
        val devices: List<DeviceUiModel>,
        val alerts: List<AlertEventUi>,
        val history: List<HistoryPoint>,
        val settings: ConnectionSettings,
        val status: RouterConnectionStatus,
    )

    private data class FilterData(
        val period: UsagePeriod,
        val filter: DeviceFilter,
        val query: String,
        val feedback: TestFeedback,
        val refreshing: Boolean,
    )

    class Factory(private val repository: NetworkRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NetShieldViewModel::class.java)) {
                return NetShieldViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
