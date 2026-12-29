package com.example.ui.theme

import androidx.compose.runtime.Immutable
import com.example.data.model.AppLanguage

@Immutable
interface AppStrings {
    val language: AppLanguage
    // App & Nav
    val appTitle: String
    val routerModel: String
    val navHome: String
    val navDevices: String
    val navAnalytics: String
    val navSettings: String
    val navSchedules: String
    val navUsage: String
    val navProfile: String
    // Common actions & labels
    val back: String
    val refresh: String
    val save: String
    val cancel: String
    val close: String
    val confirm: String
    val delete: String
    val edit: String
    val reset: String
    val apply: String
    val add: String
    val restore: String
    val blockNow: String
    val exportLabel: String
    val searchPlaceholder: String
    val noResults: String
    val unlimited: String
    val allDevices: String
    val selectedCd: String
    val toggleThemeCd: String
    val routerBannerCd: String
    // Splash
    val splashSubtitle: String
    val splashFromLabel: String
    // Dashboard (Default)
    val dashControlCenter: String
    val dashPauseAll30m: String
    val dashAllDevices: String
    val dashTotalConsumption: String
    val dashTotalQuotas: String
    val dashActiveOfTotal: String
    val dashBlockedLabel: String
    val dashQuotaAlertsLabel: String
    val dashRouterLinkTitle: String
    val dashConnected: String
    val dashPreview: String
    val dashDnsSettings: String
    val dashLastSync: String
    val dashAlertsActionRequired: String
    val dashExceeded100Restore: String
    val dashCloseTo80: String
    val dashRestoreNow: String
    val dashTopConsumers: String
    val dashViewAll: String
    // Devices (Default)
    val devicesTitle: String
    val devicesConnectedSubtitle: String
    val devicesSearchPlaceholder: String
    val devicesNoMatch: String
    val devicesTryClearSearch: String
    val devicesRestoreNet: String
    val devicesManage: String
    // Analytics (Default)
    val analyticsTitle: String
    val analyticsSubtitle: String
    val analyticsNoQuotaData: String
    val analyticsSetQuotaHint: String
    val analyticsTimeline: String
    val analyticsTopApps: String
    val analyticsByDeviceType: String
    val analyticsQuotaStatus: String
    val analyticsAlertsLog: String
    val analyticsMarkAllRead: String
    val analyticsNoAlerts: String
    // Settings (Default)
    val settingsTitle: String
    val settingsSubtitle: String
    val settingsLanguageTitle: String
    val settingsLanguageSubtitle: String
    val settingsDesignTitle: String
    val settingsDesignSubtitle: String
    val settingsThemeTitle: String
    val settingsAccentTitle: String
    val settingsOperationMode: String
    val settingsModePreviewDesc: String
    val settingsModeLiveDesc: String
    val settingsRouterTitle: String
    val settingsRouterIpLabel: String
    val settingsUsernameLabel: String
    val settingsPasswordLabel: String
    val settingsTesting: String
    val settingsTestRouterConn: String
    val settingsDnsTitle: String
    val settingsDnsDesc: String
    val settingsNextDnsProfileId: String
    val settingsNextDnsApiKey: String
    val settingsAdGuardHost: String
    val settingsTestDnsConn: String
    val settingsNotificationsTitle: String
    val settingsNotificationsDesc: String
    val settingsSaveEncrypted: String
    // Device Detail (Default)
    val detailNotFound: String
    val detailInfoTitle: String
    val detailQuickActions: String
    val detailSimulate500Mb: String
    val detailQuotasTitle: String
    val detailDailyLimitGb: String
    val detailWeeklyLimitGb: String
    val detailMonthlyLimitGb: String
    val detailAdd1Gb: String
    val detailAppsTitle: String
    val detailNoAppData: String
    val detailBlockedBadge: String
    val detailSchedulesTitle: String
    val detailNoSchedules: String
    val detailEditDialogTitle: String
    val detailCustomNameLabel: String
    val detailDeviceTypeLabel: String
    val detailAddScheduleTitle: String
    val detailScheduleNameLabel: String
    val detailScheduleDefaultLabel: String
    val detailWeekdaysLabel: String
    val detailFromTime: String
    val detailToTime: String
    val detailAddQuotasAction: String
    val detailEditQuotasDialogTitle: String
    val detailLeaveBlankUnlimited: String
    // Block Options Sheet
    val blockSheetTitle: String
    val blockModePerm: String
    val blockModePermDesc: String
    val blockModeTimed: String
    val blockModeTimedDesc: String
    val blockModePeriod: String
    val blockModePeriodDesc: String
    val blockDurationLabel: String
    val blockStartTime: String
    val blockEndTime: String
    val blockPeriodSummary: String
    val blockApplyPerm: String
    val blockApplyTimed: String
    val blockApplyPeriod: String
    val blockDuration15m: String
    val blockDuration30m: String
    val blockDuration1h: String
    val blockDuration2h: String
    val blockDuration4h: String
    // Charts
    val chartNoAppData: String
    val chartNoHistoryData: String
    val chartTotalLabel: String
    // Common Status Badges
    val statusRestoredMsg: String
    val statusQuotaLocked: String
    val statusNearQuota: String
    val statusBlocked: String
    val statusActive: String
    // Wireframe Strings
    val wfTopDevicesSub: String
    val wfTopSchedulesSub: String
    val wfTopUsageSub: String
    val wfTopSettingsSub: String
    val wfTopProfileSub: String
    val wfTopDetailSub: String
    val wfOverviewTitle: String
    val wfActiveDevicesCap: String
    val wfTotalTrafficCap: String
    val wfBlockedCap: String
    val wfTodayLabel: String
    val wfBandUsageTitle: String
    val wfBand5Ghz: String
    val wfBand24Ghz: String
    val wfBandLan: String
    val wfDevicesSectionTitle: String
    val wfPauseAll: String
    val wfFilterAll: String
    val wfFilterActive: String
    val wfFilterPaused: String
    val wfFilterBlocked: String
    val wfNoDevicesMatch: String
    val wfTapToManage: String
    val wfDeviceQuotaUsage: String
    val wfDeviceStatusPaused: String
    val wfDeviceStatusOnline: String
    val wfDeviceQuotaBadge: String
    val wfPause: String
    val wfResume: String
    val wfQuotaExceededShort: String
    val wfNearQuotaShort: String
    val wfSchedulesTitle: String
    val wfAddRule: String
    val wfActiveRulesTitle: String
    val wfNoSchedules: String
    val wfUsageTitle: String
    val wfExportCsv: String
    val wfUsageTotalCap: String
    val wfUsageQuotaCap: String
    val wfUsageDailyTrend: String
    val wfUsageHourlyTimeline: String
    val wfUsageNoTimeline: String
    val wfUsageTopConsumers: String
    val wfUsageAppBreakdown: String
    val wfUsageActive: String
    val wfUsageBlocked: String
    val wfUsageUsedUnit: String
    val wfUsageAlertsCap: String
    val wfUsageMarkRead: String
    val wfUsageExportOk: String
    val wfProfileAdminName: String
    val wfProfileRole: String
    val wfProfileRouterInfo: String
    val wfProfileRouterHost: String
    val wfProfileMode: String
    val wfProfileModeLive: String
    val wfProfileModePreview: String
    val wfProfileDnsFilter: String
    val wfProfileQuickActions: String
    val wfProfileRefreshNow: String
    val wfProfilePauseAll: String
    val wfProfileSettingsAction: String
    val wfSettingsAppPrefs: String
    val wfSettingsDarkMode: String
    val wfSettingsDarkOn: String
    val wfSettingsDarkOff: String
    val wfSettingsLanguage: String
    val wfSettingsDesignStyle: String
    val wfSettingsDesignSub: String
    val wfSettingsNotifications: String
    val wfSettingsNotificationsSub: String
    val wfSettingsLiveRouter: String
    val wfSettingsLiveOnSub: String
    val wfSettingsLiveOffSub: String
    val wfSettingsRouterNet: String
    val wfSettingsRouterHost: String
    val wfSettingsRouterCreds: String
    val wfSettingsDnsService: String
    val wfSettingsTapConfigure: String
    val wfDetailIdentity: String
    val wfDetailStatusCap: String
    val wfDetailBandCap: String
    val wfDetailIpCap: String
    val wfDetailMacCap: String
    val wfDetailAccessControl: String
    val wfDetailQuickPause: String
    val wfDetail1h: String
    val wfDetail2h: String
    val wfDetailPermBlock: String
    val wfDetailQuotasSection: String
    val wfDetailEditLimits: String
    val wfDetailSimUsage: String
    val wfDetailAppsSection: String
    val wfDetailAppBlocked: String
    val wfDetailAppAllowed: String
    val wfDialogStatusTitle: String
    val wfDialogScanNow: String
    val wfDialogAlertsTitle: String
    val wfDialogNoAlerts: String
    val wfDialogBlockTitle: String
    val wfDialogTimedPause1h: String
    val wfDialogTimedPause2h: String
    val wfDialogPermBlock: String
    val wfDialogCustomPeriod: String
    val wfDialogStartHour: String
    val wfDialogEndHour: String
    val wfDialogApplySchedule: String
    val wfDialogQuotasTitle: String
    val wfDialogSaveQuotas: String
    val wfDialogAddScheduleTitle: String
    val wfDialogScheduleLabel: String
    val wfDialogSaveSchedule: String
    val wfDialogRouterTitle: String
    val wfDialogRouterIp: String
    val wfDialogTest: String
    val wfDialogDnsTitle: String
    // Breeze Strings
    val bzSubtitle: String
    val bzHeaderRouterStatusCd: String
    val bzHeaderAlertsCd: String
    val bzOnlinePill: String
    val bzTotalUsageLabel: String
    val bzDevicesFilterBtn: String
    val bzDevicesPauseAllBtn: String
    val bzAllDevicesHeading: String
    val bzManagedChip: String
    val bzDevicesEmpty: String
    val bzBandOnlineTag: String
    val bzBlockedTag: String
    val bzUsageUsedLabel: String
    val bzQuotaLabel: String
    val bzUnlimitedLabel: String
    val bzPausedLabel: String
    val bzActiveLabel: String
    val bzSchedulesHeading: String
    val bzAddScheduleBtn: String
    val bzWeekOfLabel: String
    val bzActiveSchedulesLabel: String
    val bzSchedulesEmpty: String
    val bzTapAddRuleHint: String
    val bzRuleActive: String
    val bzRuleDisabled: String
    val bzUsageHeading: String
    val bzUsageDailyTotal: String
    val bzUsageMonthlyQuota: String
    val bzUsageTimeline: String
    val bzUsageAppsByTraffic: String
    val bzUsageAppsCap: String
    val bzUsageDeviceLeaderboard: String
    val bzUsageViewAll: String
    val bzUsageUsedWord: String
    val bzUsageActiveWord: String
    val bzUsageBlockedWord: String
    val bzDetailOnlineBand: String
    val bzDetailBlockedStatus: String
    val bzDetailQuotaUsageTitle: String
    val bzDetailEditQuotas: String
    val bzDetailAdd1Gb: String
    val bzDetailSim500Mb: String
    val bzDetailEditProfile: String
    val bzDetailPause1h: String
    val bzDetailBlockPerm: String
    val bzDetailBlockAppsTitle: String
    val bzDetailSchedulesTitle: String
    val bzDetailNoSchedules: String
    val bzProfileTitle: String
    val bzProfileAdminTitle: String
    val bzProfileOnlineCount: String
    val bzProfileBlockedCount: String
    val bzProfileRouterCardTitle: String
    val bzProfileRouterModelLabel: String
    val bzProfileIpAddressLabel: String
    val bzProfileOperationModeLabel: String
    val bzProfileDnsProviderLabel: String
    val bzProfileQuickActions: String
    val bzProfileRefreshDevices: String
    val bzProfilePauseAll30m: String
    val bzSettingsMgmtLogs: String
    val bzSettingsExportBtn: String
    val bzSettingsSuperuserLogin: String
    val bzSettingsAdminSession: String
    val bzSettingsPreviewSession: String
    val bzSettingsFirmwareCheck: String
    val bzSettingsFirmwareUpToDate: String
    val bzSettingsQuotaEnforcements: String
    val bzSettingsDevicesMonitored: String
    val bzSettingsSysPrefs: String
    val bzSettingsLanguage: String
    val bzSettingsLanguageSub: String
    val bzSettingsDesignStyle: String
    val bzSettingsDesignSubPrefix: String
    val bzSettingsSuperuserAccess: String
    val bzSettingsEnabled: String
    val bzSettingsPreview: String
    val bzSettingsAdminCredsFor: String
    val bzSettingsDualBandOp: String
    val bzSettingsDualBandOnlineHint: String
    val bzSettingsNextDnsConnected: String
    val bzSettingsFirmwareVersion: String
    val bzSettingsFirmwareSub: String
    val bzSettingsAppearance: String
    val bzSettingsDarkMode: String
    val bzSettingsDarkModeSub: String
    val bzSettingsAccentColor: String
    val bzSettingsPresetsCount: String
    val bzDialogScanNetwork: String
    val bzDialogMarkRead: String
    val bzDialogEditDeviceTitle: String
    val bzDialogDeviceNameLabel: String
    val bzDialogDeviceTypeLabel: String
    val bzDialogQuotasDesc: String
    val bzDialogAddScheduleTitle: String
    val bzDialogDefaultBedtime: String
    val bzDialogDeviceSelect: String
    val bzDialogStart: String
    val bzDialogEnd: String
}

object ArabicStrings : AppStrings {
    override val language = AppLanguage.ARABIC
    override val appTitle = "درع الشبكة"
    override val routerModel = "ZTE ZXHN H188A"
    override val navHome = "الرئيسية"
    override val navDevices = "الأجهزة"
    override val navAnalytics = "التحليلات"
    override val navSettings = "الإعدادات"
    override val navSchedules = "الجدولة"
    override val navUsage = "الاستهلاك"
    override val navProfile = "الحساب"
    override val back = "رجوع"
    override val refresh = "تحديث البيانات"
    override val save = "حفظ"
    override val cancel = "إلغاء"
    override val close = "إغلاق"
    override val confirm = "تأكيد"
    override val delete = "حذف"
    override val edit = "تعديل"
    override val reset = "تصفير"
    override val apply = "تطبيق"
    override val add = "إضافة"
    override val restore = "تشغيل"
    override val blockNow = "فصل"
    override val exportLabel = "تصدير"
    override val searchPlaceholder = "بحث..."
    override val noResults = "لا توجد نتائج"
    override val unlimited = "بلا حد"
    override val allDevices = "كل الأجهزة"
    override val selectedCd = "محدد"
    override val toggleThemeCd = "تبديل وضع الألوان"
    override val routerBannerCd = "خلفية لوحة راوتر ZTE ZXHN H188A"
    override val splashSubtitle = "مراقبة وحماية شبكة ZXHN H188A"
    override val splashFromLabel = "from"
    override val dashControlCenter = "مركز التحكم"
    override val dashPauseAll30m = "فصل الكل 30 د"
    override val dashAllDevices = "كل الأجهزة"
    override val dashTotalConsumption = "الاستهلاك الكلي"
    override val dashTotalQuotas = "إجمالي الحصص"
    override val dashActiveOfTotal = "متصل من"
    override val dashBlockedLabel = "أجهزة مفصولة"
    override val dashQuotaAlertsLabel = "تنبيهات الحصة"
    override val dashRouterLinkTitle = "ربط راوتر ZTE ZXHN H188A"
    override val dashConnected = "متصل"
    override val dashPreview = "معاينة"
    override val dashDnsSettings = "إعدادات DNS"
    override val dashLastSync = "آخر مزامنة:"
    override val dashAlertsActionRequired = "تنبيهات تحتاج تدخّلك"
    override val dashExceeded100Restore = "تجاوز 100% — مقفول تلقائياً"
    override val dashCloseTo80 = "اقترب من 80% من الحصة"
    override val dashRestoreNow = "فتح الآن"
    override val dashTopConsumers = "الأكثر استهلاكاً"
    override val dashViewAll = "عرض الكل"
    override val devicesTitle = "الأجهزة المتصلة"
    override val devicesConnectedSubtitle = "أجهزة متصلة في الشبكة"
    override val devicesSearchPlaceholder = "ابحث بالاسم أو IP أو MAC..."
    override val devicesNoMatch = "لا توجد أجهزة مطابقة"
    override val devicesTryClearSearch = "جرّب مسح البحث أو تغيير الفلتر."
    override val devicesRestoreNet = "فتح الإنترنت"
    override val devicesManage = "إدارة"
    override val analyticsTitle = "التحليلات والتنبيهات"
    override val analyticsSubtitle = "توزيع الاستهلاك حسب التطبيقات ونوع الأجهزة"
    override val analyticsNoQuotaData = "لا توجد بيانات كافية لعرض الحصص."
    override val analyticsSetQuotaHint = "يمكنك ضبط حصص الأجهزة من صفحة كل جهاز."
    override val analyticsTimeline = "خط الاستهلاك الزمني"
    override val analyticsTopApps = "أكثر التطبيقات استهلاكاً"
    override val analyticsByDeviceType = "الاستهلاك حسب نوع الجهاز"
    override val analyticsQuotaStatus = "حالة الحصص لجميع الأجهزة"
    override val analyticsAlertsLog = "سجل التنبيهات والأحداث"
    override val analyticsMarkAllRead = "قراءة الكل"
    override val analyticsNoAlerts = "لا توجد تنبيهات مسجلة."
    override val settingsTitle = "الإعدادات والربط"
    override val settingsSubtitle = "تخصيص التصميم، اللغة، وبيانات راوتر ZTE ZXHN H188A"
    override val settingsLanguageTitle = "لغة التطبيق واتجاه الواجهة"
    override val settingsLanguageSubtitle = "التبديل الفوري بين العربية (RTL) والإنجليزية (LTR)."
    override val settingsDesignTitle = "تصميم التطبيق والمظهر"
    override val settingsDesignSubtitle = "يمكنك التبديل فوراً بين التصاميم المضافة مع خط مخصص لكل تصميم."
    override val settingsThemeTitle = "وضع الألوان"
    override val settingsAccentTitle = "اللون الأساسي لتصميم breeze"
    override val settingsOperationMode = "وضع التشغيل"
    override val settingsModePreviewDesc = "يعرض بيانات محاكاة دقيقة لاختبار الفصل والحصص"
    override val settingsModeLiveDesc = "يتصل مباشرة براوتر ZTE عبر Wi‑Fi المحلي + DNS"
    override val settingsRouterTitle = "بيانات دخول راوتر ZTE ZXHN H188A"
    override val settingsRouterIpLabel = "عنوان IP للراوتر"
    override val settingsUsernameLabel = "اسم المستخدم"
    override val settingsPasswordLabel = "كلمة المرور"
    override val settingsTesting = "جارٍ الفحص..."
    override val settingsTestRouterConn = "اختبار الاتصال بالراوتر"
    override val settingsDnsTitle = "ربط فلترة التطبيقات (DNS)"
    override val settingsDnsDesc = "يُستخدم لحظر يوتيوب وتيك توك وتطبيقات الألعاب على مستوى الشبكة."
    override val settingsNextDnsProfileId = "معرّف ملف NextDNS (Profile ID)"
    override val settingsNextDnsApiKey = "مفتاح API لـ NextDNS"
    override val settingsAdGuardHost = "عنوان خادم AdGuard Home"
    override val settingsTestDnsConn = "اختبار اتصال DNS"
    override val settingsNotificationsTitle = "إشعارات التنبيه (80% و 100%)"
    override val settingsNotificationsDesc = "تنبيه فوري عند اقتراب أي جهاز من نفاد الحصة أو فصله"
    override val settingsSaveEncrypted = "حفظ الإعدادات بشكل مشفّر"
    override val detailNotFound = "لم يتم العثور على الجهاز."
    override val detailInfoTitle = "معلومات الجهاز"
    override val detailQuickActions = "إجراءات سريعة"
    override val detailSimulate500Mb = "+500 MB تجربة"
    override val detailQuotasTitle = "الحصص الزمنية والبيانات"
    override val detailDailyLimitGb = "حصة يومية (GB)"
    override val detailWeeklyLimitGb = "حصة أسبوعية (GB)"
    override val detailMonthlyLimitGb = "حصة شهرية (GB)"
    override val detailAdd1Gb = "+1 GB"
    override val detailAppsTitle = "استهلاك وحظر التطبيقات (DNS)"
    override val detailNoAppData = "لا توجد بيانات تطبيقات بعد."
    override val detailBlockedBadge = "محظور"
    override val detailSchedulesTitle = "جدول ساعات التشغيل المسموحة"
    override val detailNoSchedules = "لا توجد جداول. الجهاز يعمل طوال اليوم عند السماح له."
    override val detailEditDialogTitle = "تعديل بيانات الجهاز"
    override val detailCustomNameLabel = "الاسم المخصّص"
    override val detailDeviceTypeLabel = "نوع الجهاز:"
    override val detailAddScheduleTitle = "إضافة موعد تشغيل جديد"
    override val detailScheduleNameLabel = "اسم الموعد"
    override val detailScheduleDefaultLabel = "وقت تشغيل يومي"
    override val detailWeekdaysLabel = "أيام الأسبوع:"
    override val detailFromTime = "من الساعة"
    override val detailToTime = "إلى الساعة"
    override val detailAddQuotasAction = "ضبط / تعديل"
    override val detailEditQuotasDialogTitle = "تعديل حصص البيانات (GB)"
    override val detailLeaveBlankUnlimited = "اترك الخانة فارغة لجعل الحصة غير محدودة."
    override val blockSheetTitle = "إدارة حظر الإنترنت"
    override val blockModePerm = "فصل دائم"
    override val blockModePermDesc = "يستمر الفصل حتى تعيد فتحه يدوياً من التطبيق"
    override val blockModeTimed = "فصل مؤقت"
    override val blockModeTimedDesc = "يفصل لعدد دقائق محدد ثم يعود تلقائياً"
    override val blockModePeriod = "فصل لفترة محددة"
    override val blockModePeriodDesc = "تحديد وقت البداية والنهاية خلال اليوم"
    override val blockDurationLabel = "اختر مدة الفصل:"
    override val blockStartTime = "بداية الفصل"
    override val blockEndTime = "نهاية الفصل"
    override val blockPeriodSummary = "سيتم فصل الجهاز من %s إلى %s ثم يعود الاتصال تلقائياً."
    override val blockApplyPerm = "تطبيق الفصل الدائم"
    override val blockApplyTimed = "فصل لمدة %s"
    override val blockApplyPeriod = "فصل خلال الفترة المحددة"
    override val blockDuration15m = "15 د"
    override val blockDuration30m = "30 د"
    override val blockDuration1h = "1 ساعة"
    override val blockDuration2h = "2 ساعة"
    override val blockDuration4h = "4 ساعات"
    override val chartNoAppData = "لا توجد بيانات استهلاك تطبيقات حتى الآن."
    override val chartNoHistoryData = "لا توجد بيانات زمنية مسجلة."
    override val chartTotalLabel = "الإجمالي"
    override val statusRestoredMsg = "تم فتح الإنترنت"
    override val statusQuotaLocked = "مقفول للحصة"
    override val statusNearQuota = "قريب من الحد"
    override val statusBlocked = "مفصول"
    override val statusActive = "متصل"
    override val wfTopDevicesSub = "ZTE ZXHN H188A · لوحة الشبكة"
    override val wfTopSchedulesSub = "ZTE ZXHN H188A · قواعد الوصول"
    override val wfTopUsageSub = "ZTE ZXHN H188A · تقارير البيانات"
    override val wfTopSettingsSub = "ZTE ZXHN H188A · التفضيلات"
    override val wfTopProfileSub = "ZTE ZXHN H188A · ملف المسؤول"
    override val wfTopDetailSub = "تفاصيل الجهاز · الحصص والتحكم"
    override val wfOverviewTitle = "نظرة عامة"
    override val wfActiveDevicesCap = "الأجهزة النشطة"
    override val wfTotalTrafficCap = "إجمالي الاستهلاك"
    override val wfBlockedCap = "محظور"
    override val wfTodayLabel = "اليوم"
    override val wfBandUsageTitle = "استهلاك النطاقات"
    override val wfBand5Ghz = "واي فاي 5 GHz"
    override val wfBand24Ghz = "واي فاي 2.4 GHz"
    override val wfBandLan = "إيثرنت LAN"
    override val wfDevicesSectionTitle = "الأجهزة"
    override val wfPauseAll = "إيقاف الكل"
    override val wfFilterAll = "الكل"
    override val wfFilterActive = "نشط"
    override val wfFilterPaused = "متوقف"
    override val wfFilterBlocked = "محظور"
    override val wfNoDevicesMatch = "لا توجد أجهزة مطابقة للفلتر."
    override val wfTapToManage = "اضغط لإدارة الحصص والتطبيقات"
    override val wfDeviceQuotaUsage = "استهلاك الحصة"
    override val wfDeviceStatusPaused = "متوقف"
    override val wfDeviceStatusOnline = "متصل"
    override val wfDeviceQuotaBadge = "حصة"
    override val wfPause = "إيقاف"
    override val wfResume = "تشغيل"
    override val wfQuotaExceededShort = "تجاوز الحصة"
    override val wfNearQuotaShort = "قريب من الحد"
    override val wfSchedulesTitle = "جداول الوصول"
    override val wfAddRule = "إضافة قاعدة"
    override val wfActiveRulesTitle = "القواعد النشطة"
    override val wfNoSchedules = "لا توجد جداول. اضغط «إضافة قاعدة» لإنشاء قاعدة."
    override val wfUsageTitle = "تقارير الاستهلاك"
    override val wfExportCsv = "تصدير CSV"
    override val wfUsageTotalCap = "الاستهلاك الكلي"
    override val wfUsageQuotaCap = "إجمالي الحصص"
    override val wfUsageDailyTrend = "معدل الاستهلاك اليومي"
    override val wfUsageHourlyTimeline = "الخط الزمني"
    override val wfUsageNoTimeline = "لا توجد بيانات زمنية."
    override val wfUsageTopConsumers = "الأكثر استهلاكاً"
    override val wfUsageAppBreakdown = "استهلاك التطبيقات"
    override val wfUsageActive = "متاح"
    override val wfUsageBlocked = "محظور"
    override val wfUsageUsedUnit = "مستخدم"
    override val wfUsageAlertsCap = "التنبيهات الأخيرة"
    override val wfUsageMarkRead = "قراءة الكل"
    override val wfUsageExportOk = "تم تصدير تقرير الاستهلاك بصيغة CSV"
    override val wfProfileAdminName = "مدير الشبكة"
    override val wfProfileRole = "المسؤول · ZTE ZXHN H188A"
    override val wfProfileRouterInfo = "معلومات الراوتر"
    override val wfProfileRouterHost = "عنوان الراوتر"
    override val wfProfileMode = "وضع التشغيل"
    override val wfProfileModeLive = "متصل بالراوتر"
    override val wfProfileModePreview = "وضع المعاينة"
    override val wfProfileDnsFilter = "فلترة DNS"
    override val wfProfileQuickActions = "إجراءات سريعة"
    override val wfProfileRefreshNow = "تحديث الأجهزة الآن"
    override val wfProfilePauseAll = "إيقاف كل الأجهزة 30 د"
    override val wfProfileSettingsAction = "إعدادات الراوتر وDNS"
    override val wfSettingsAppPrefs = "تفضيلات التطبيق"
    override val wfSettingsDarkMode = "الوضع الداكن"
    override val wfSettingsDarkOn = "مظهر داكن أحادي اللون مفعّل"
    override val wfSettingsDarkOff = "مظهر نهاري أبيض نقي مفعّل"
    override val wfSettingsLanguage = "لغة التطبيق"
    override val wfSettingsDesignStyle = "نمط التصميم"
    override val wfSettingsDesignSub = "اضغط للتبديل بين التصاميم"
    override val wfSettingsNotifications = "تنبيهات الحصص"
    override val wfSettingsNotificationsSub = "إشعارات عند 80% و 100% من الحصة"
    override val wfSettingsLiveRouter = "الاتصال المباشر بالراوتر"
    override val wfSettingsLiveOnSub = "التحكم في ZTE ZXHN H188A عبر Wi‑Fi"
    override val wfSettingsLiveOffSub = "وضع المعاينة المحلية للتجربة"
    override val wfSettingsRouterNet = "الراوتر والشبكة"
    override val wfSettingsRouterHost = "عنوان الراوتر"
    override val wfSettingsRouterCreds = "بيانات الدخول"
    override val wfSettingsDnsService = "خدمة فلترة DNS"
    override val wfSettingsTapConfigure = "اضغط للإعداد"
    override val wfDetailIdentity = "هوية الجهاز"
    override val wfDetailStatusCap = "الحالة"
    override val wfDetailBandCap = "النطاق"
    override val wfDetailIpCap = "عنوان IP"
    override val wfDetailMacCap = "عنوان MAC"
    override val wfDetailAccessControl = "التحكم بالوصول"
    override val wfDetailQuickPause = "إيقاف سريع:"
    override val wfDetail1h = "1 س"
    override val wfDetail2h = "2 س"
    override val wfDetailPermBlock = "حظر دائم"
    override val wfDetailQuotasSection = "حصص البيانات"
    override val wfDetailEditLimits = "تعديل الحدود"
    override val wfDetailSimUsage = "+500 MB تجربة"
    override val wfDetailAppsSection = "التطبيقات والخدمات (DNS)"
    override val wfDetailAppBlocked = "محظور"
    override val wfDetailAppAllowed = "مسموح"
    override val wfDialogStatusTitle = "حالة الراوتر"
    override val wfDialogScanNow = "فحص الآن"
    override val wfDialogAlertsTitle = "تنبيهات الشبكة"
    override val wfDialogNoAlerts = "لا توجد تنبيهات مسجلة."
    override val wfDialogBlockTitle = "خيارات فصل الإنترنت"
    override val wfDialogTimedPause1h = "فصل مؤقت — ساعة واحدة"
    override val wfDialogTimedPause2h = "فصل مؤقت — ساعتان"
    override val wfDialogPermBlock = "فصل دائم حتى الفتح يدوياً"
    override val wfDialogCustomPeriod = "فترة مخصصة (ساعات)"
    override val wfDialogStartHour = "ساعة البداية"
    override val wfDialogEndHour = "ساعة النهاية"
    override val wfDialogApplySchedule = "تطبيق الجدول"
    override val wfDialogQuotasTitle = "تعديل حصص البيانات (GB)"
    override val wfDialogSaveQuotas = "حفظ الحصص"
    override val wfDialogAddScheduleTitle = "إضافة جدول تشغيل"
    override val wfDialogScheduleLabel = "اسم القاعدة"
    override val wfDialogSaveSchedule = "حفظ القاعدة"
    override val wfDialogRouterTitle = "إعدادات اتصال الراوتر"
    override val wfDialogRouterIp = "عنوان IP للراوتر"
    override val wfDialogTest = "اختبار"
    override val wfDialogDnsTitle = "مزود فلترة DNS"
    override val bzSubtitle = "ZTE ZXHN H188A · 5 GHz و 2.4 GHz"
    override val bzHeaderRouterStatusCd = "حالة الراوتر"
    override val bzHeaderAlertsCd = "تنبيهات الشبكة"
    override val bzOnlinePill = "متصل"
    override val bzTotalUsageLabel = "إجمالي الاستهلاك"
    override val bzDevicesFilterBtn = "تصفية"
    override val bzDevicesPauseAllBtn = "فصل الكل"
    override val bzAllDevicesHeading = "كل الأجهزة"
    override val bzManagedChip = "مُدار"
    override val bzDevicesEmpty = "لا توجد أجهزة مطابقة للفلتر."
    override val bzBandOnlineTag = "متصل"
    override val bzBlockedTag = "محظور"
    override val bzUsageUsedLabel = "الاستهلاك"
    override val bzQuotaLabel = "الحصة"
    override val bzUnlimitedLabel = "بلا حد"
    override val bzPausedLabel = "متوقف"
    override val bzActiveLabel = "نشط"
    override val bzSchedulesHeading = "جداول الوصول"
    override val bzAddScheduleBtn = "إضافة جدول"
    override val bzWeekOfLabel = "أسبوع"
    override val bzActiveSchedulesLabel = "القواعد النشطة"
    override val bzSchedulesEmpty = "لا توجد جداول لهذا اليوم"
    override val bzTapAddRuleHint = "اضغط «إضافة جدول» لإنشاء قاعدة جديدة"
    override val bzRuleActive = "مفعّل"
    override val bzRuleDisabled = "معطّل"
    override val bzUsageHeading = "تقرير الاستهلاك"
    override val bzUsageDailyTotal = "استهلاك اليوم"
    override val bzUsageMonthlyQuota = "الحصة الشهرية"
    override val bzUsageTimeline = "الخط الزمني"
    override val bzUsageAppsByTraffic = "التطبيقات حسب الاستهلاك"
    override val bzUsageAppsCap = "تطبيقات"
    override val bzUsageDeviceLeaderboard = "ترتيب الأجهزة"
    override val bzUsageViewAll = "عرض الكل"
    override val bzUsageUsedWord = "مستخدم"
    override val bzUsageActiveWord = "نشط"
    override val bzUsageBlockedWord = "محظور"
    override val bzDetailOnlineBand = "متصل"
    override val bzDetailBlockedStatus = "مفصول"
    override val bzDetailQuotaUsageTitle = "الاستهلاك والحصص"
    override val bzDetailEditQuotas = "تعديل الحصص"
    override val bzDetailAdd1Gb = "+1 GB"
    override val bzDetailSim500Mb = "+500 MB"
    override val bzDetailEditProfile = "تعديل الملف"
    override val bzDetailPause1h = "فصل ساعة"
    override val bzDetailBlockPerm = "حظر دائم"
    override val bzDetailBlockAppsTitle = "حظر التطبيقات (DNS)"
    override val bzDetailSchedulesTitle = "جداول التشغيل"
    override val bzDetailNoSchedules = "لا توجد جداول مخصصة لهذا الجهاز."
    override val bzProfileTitle = "حساب المسؤول"
    override val bzProfileAdminTitle = "مسؤول الشبكة"
    override val bzProfileOnlineCount = "متصل"
    override val bzProfileBlockedCount = "محظور"
    override val bzProfileRouterCardTitle = "راوتر ZTE ZXHN H188A"
    override val bzProfileRouterModelLabel = "موديل الراوتر"
    override val bzProfileIpAddressLabel = "عنوان IP"
    override val bzProfileOperationModeLabel = "وضع التشغيل"
    override val bzProfileDnsProviderLabel = "مزود DNS"
    override val bzProfileQuickActions = "إجراءات سريعة"
    override val bzProfileRefreshDevices = "تحديث الأجهزة"
    override val bzProfilePauseAll30m = "فصل كل الأجهزة 30 دقيقة"
    override val bzSettingsMgmtLogs = "سجلات الإدارة"
    override val bzSettingsExportBtn = "تصدير"
    override val bzSettingsSuperuserLogin = "دخول المسؤول المباشر"
    override val bzSettingsAdminSession = "جلسة تحكم مفعّلة مع"
    override val bzSettingsPreviewSession = "وضع المعاينة مفعّل على"
    override val bzSettingsFirmwareCheck = "فحص النظام"
    override val bzSettingsFirmwareUpToDate = "ZXHN H188A V1.0 محدّث"
    override val bzSettingsQuotaEnforcements = "تطبيق حدود الحصص"
    override val bzSettingsDevicesMonitored = "أجهزة تحت المراقبة"
    override val bzSettingsSysPrefs = "تفضيلات النظام"
    override val bzSettingsLanguage = "لغة التطبيق"
    override val bzSettingsLanguageSub = "العربية (RTL) أو الإنجليزية (LTR)"
    override val bzSettingsDesignStyle = "نمط التصميم"
    override val bzSettingsDesignSubPrefix = "الحالي:"
    override val bzSettingsSuperuserAccess = "صلاحية المسؤول"
    override val bzSettingsEnabled = "مفعّل"
    override val bzSettingsPreview = "معاينة"
    override val bzSettingsAdminCredsFor = "بيانات دخول الراوتر"
    override val bzSettingsDualBandOp = "تشغيل النطاق المزدوج وDNS"
    override val bzSettingsDualBandOnlineHint = "5 GHz و 2.4 GHz متصلان · اضغط لإعداد DNS"
    override val bzSettingsNextDnsConnected = "NextDNS متصل · ملف"
    override val bzSettingsFirmwareVersion = "إصدار البرنامج"
    override val bzSettingsFirmwareSub = "نسخة ZXHN H188A V1.0"
    override val bzSettingsAppearance = "المظهر والألوان"
    override val bzSettingsDarkMode = "الوضع الداكن"
    override val bzSettingsDarkModeSub = "التبديل بين النهاري والداكن"
    override val bzSettingsAccentColor = "لون التمييز"
    override val bzSettingsPresetsCount = "8 ألوان"
    override val bzDialogScanNetwork = "فحص الشبكة"
    override val bzDialogMarkRead = "تحديد كمقروء"
    override val bzDialogEditDeviceTitle = "تعديل بيانات الجهاز"
    override val bzDialogDeviceNameLabel = "اسم الجهاز"
    override val bzDialogDeviceTypeLabel = "نوع الجهاز"
    override val bzDialogQuotasDesc = "حدد الحصة اليومية أو الأسبوعية أو الشهرية للجهاز %s. اتركها فارغة لعدم التحديد."
    override val bzDialogAddScheduleTitle = "إضافة جدول وصول"
    override val bzDialogDefaultBedtime = "وقت النوم"
    override val bzDialogDeviceSelect = "الجهاز"
    override val bzDialogStart = "البداية"
    override val bzDialogEnd = "النهاية"
}

object EnglishStrings : AppStrings {
    override val language = AppLanguage.ENGLISH
    override val appTitle = "NetShield"
    override val routerModel = "ZTE ZXHN H188A"
    override val navHome = "Home"
    override val navDevices = "Devices"
    override val navAnalytics = "Analytics"
    override val navSettings = "Settings"
    override val navSchedules = "Schedules"
    override val navUsage = "Usage"
    override val navProfile = "Profile"
    override val back = "Back"
    override val refresh = "Refresh data"
    override val save = "Save"
    override val cancel = "Cancel"
    override val close = "Close"
    override val confirm = "Confirm"
    override val delete = "Delete"
    override val edit = "Edit"
    override val reset = "Reset"
    override val apply = "Apply"
    override val add = "Add"
    override val restore = "Restore"
    override val blockNow = "Block"
    override val exportLabel = "Export"
    override val searchPlaceholder = "Search..."
    override val noResults = "No results"
    override val unlimited = "Unlimited"
    override val allDevices = "All Devices"
    override val selectedCd = "Selected"
    override val toggleThemeCd = "Toggle color mode"
    override val routerBannerCd = "ZTE ZXHN H188A router banner"
    override val splashSubtitle = "ZXHN H188A Network Shield & Control"
    override val splashFromLabel = "from"
    override val dashControlCenter = "Control Center"
    override val dashPauseAll30m = "Pause All 30m"
    override val dashAllDevices = "All Devices"
    override val dashTotalConsumption = "Total Consumption"
    override val dashTotalQuotas = "Total Quotas"
    override val dashActiveOfTotal = "online of"
    override val dashBlockedLabel = "Blocked Devices"
    override val dashQuotaAlertsLabel = "Quota Alerts"
    override val dashRouterLinkTitle = "ZTE ZXHN H188A Router"
    override val dashConnected = "Connected"
    override val dashPreview = "Preview"
    override val dashDnsSettings = "DNS Settings"
    override val dashLastSync = "Last sync:"
    override val dashAlertsActionRequired = "Alerts Need Attention"
    override val dashExceeded100Restore = "Exceeded 100% — Auto-locked"
    override val dashCloseTo80 = "Approaching 80% quota"
    override val dashRestoreNow = "Restore"
    override val dashTopConsumers = "Top Consumers"
    override val dashViewAll = "View All"
    override val devicesTitle = "Connected Devices"
    override val devicesConnectedSubtitle = "devices on your network"
    override val devicesSearchPlaceholder = "Search by name, IP, or MAC..."
    override val devicesNoMatch = "No matching devices"
    override val devicesTryClearSearch = "Try clearing the search query or changing filters."
    override val devicesRestoreNet = "Restore Internet"
    override val devicesManage = "Manage"
    override val analyticsTitle = "Analytics & Alerts"
    override val analyticsSubtitle = "Traffic breakdown by apps and device types"
    override val analyticsNoQuotaData = "Not enough quota data yet."
    override val analyticsSetQuotaHint = "Configure device quotas from each device's detail screen."
    override val analyticsTimeline = "Usage Timeline"
    override val analyticsTopApps = "Top Apps"
    override val analyticsByDeviceType = "By Device Type"
    override val analyticsQuotaStatus = "Device Quota Status"
    override val analyticsAlertsLog = "Alerts & Activity Log"
    override val analyticsMarkAllRead = "Mark All Read"
    override val analyticsNoAlerts = "No alerts recorded yet."
    override val settingsTitle = "Settings & Router"
    override val settingsSubtitle = "Customize style, language, and ZTE ZXHN H188A credentials"
    override val settingsLanguageTitle = "Language & Layout Direction"
    override val settingsLanguageSubtitle = "Switch immediately between Arabic (RTL) and English (LTR)."
    override val settingsDesignTitle = "App Design & Typography"
    override val settingsDesignSubtitle = "Switch instantly between themes, each paired with a distinct font."
    override val settingsThemeTitle = "Color Mode"
    override val settingsAccentTitle = "Breeze Accent Color"
    override val settingsOperationMode = "Operation Mode"
    override val settingsModePreviewDesc = "Simulates traffic, blocks, and quotas locally for safe testing"
    override val settingsModeLiveDesc = "Connects directly to your ZTE router over local Wi-Fi + DNS"
    override val settingsRouterTitle = "ZTE ZXHN H188A Router Credentials"
    override val settingsRouterIpLabel = "Router IP Address"
    override val settingsUsernameLabel = "Username"
    override val settingsPasswordLabel = "Password"
    override val settingsTesting = "Testing..."
    override val settingsTestRouterConn = "Test Router Connection"
    override val settingsDnsTitle = "DNS App Filtering"
    override val settingsDnsDesc = "Used to block YouTube, TikTok, and games network-wide."
    override val settingsNextDnsProfileId = "NextDNS Profile ID"
    override val settingsNextDnsApiKey = "NextDNS API Key"
    override val settingsAdGuardHost = "AdGuard Home Server URL"
    override val settingsTestDnsConn = "Test DNS Connection"
    override val settingsNotificationsTitle = "Quota Alerts (80% & 100%)"
    override val settingsNotificationsDesc = "Instant notification when a device nears or hits its quota limit"
    override val settingsSaveEncrypted = "Save Encrypted Settings"
    override val detailNotFound = "Device not found."
    override val detailInfoTitle = "Device Information"
    override val detailQuickActions = "Quick Actions"
    override val detailSimulate500Mb = "+500 MB Test"
    override val detailQuotasTitle = "Data & Time Quotas"
    override val detailDailyLimitGb = "Daily Quota (GB)"
    override val detailWeeklyLimitGb = "Weekly Quota (GB)"
    override val detailMonthlyLimitGb = "Monthly Quota (GB)"
    override val detailAdd1Gb = "+1 GB"
    override val detailAppsTitle = "App Traffic & DNS Blocking"
    override val detailNoAppData = "No app traffic recorded yet."
    override val detailBlockedBadge = "Blocked"
    override val detailSchedulesTitle = "Allowed Access Schedules"
    override val detailNoSchedules = "No schedules set. Device is allowed whenever unblocked."
    override val detailEditDialogTitle = "Edit Device Profile"
    override val detailCustomNameLabel = "Custom Name"
    override val detailDeviceTypeLabel = "Device Type:"
    override val detailAddScheduleTitle = "Add Access Schedule"
    override val detailScheduleNameLabel = "Schedule Label"
    override val detailScheduleDefaultLabel = "Daily Access"
    override val detailWeekdaysLabel = "Weekdays:"
    override val detailFromTime = "From"
    override val detailToTime = "To"
    override val detailAddQuotasAction = "Configure"
    override val detailEditQuotasDialogTitle = "Edit Data Quotas (GB)"
    override val detailLeaveBlankUnlimited = "Leave empty for unlimited."
    override val blockSheetTitle = "Manage Internet Access"
    override val blockModePerm = "Block Permanently"
    override val blockModePermDesc = "Stays blocked until you manually restore access"
    override val blockModeTimed = "Timed Pause"
    override val blockModeTimedDesc = "Blocks for a set duration then restores automatically"
    override val blockModePeriod = "Scheduled Block"
    override val blockModePeriodDesc = "Set a start and end time window for today"
    override val blockDurationLabel = "Choose block duration:"
    override val blockStartTime = "Block Start"
    override val blockEndTime = "Block End"
    override val blockPeriodSummary = "Device will stay blocked from %s to %s then reconnect automatically."
    override val blockApplyPerm = "Apply Permanent Block"
    override val blockApplyTimed = "Block for %s"
    override val blockApplyPeriod = "Block Selected Window"
    override val blockDuration15m = "15m"
    override val blockDuration30m = "30m"
    override val blockDuration1h = "1h"
    override val blockDuration2h = "2h"
    override val blockDuration4h = "4h"
    override val chartNoAppData = "No app usage data available yet."
    override val chartNoHistoryData = "No timeline history recorded."
    override val chartTotalLabel = "Total"
    override val statusRestoredMsg = "Access restored"
    override val statusQuotaLocked = "Quota Locked"
    override val statusNearQuota = "Near Limit"
    override val statusBlocked = "Blocked"
    override val statusActive = "Online"
    override val wfTopDevicesSub = "ZTE ZXHN H188A · Network Dashboard"
    override val wfTopSchedulesSub = "ZTE ZXHN H188A · Access Rules"
    override val wfTopUsageSub = "ZTE ZXHN H188A · Data Reports"
    override val wfTopSettingsSub = "ZTE ZXHN H188A · Preferences"
    override val wfTopProfileSub = "ZTE ZXHN H188A · Admin Profile"
    override val wfTopDetailSub = "Device Details · Quotas & Controls"
    override val wfOverviewTitle = "Overview"
    override val wfActiveDevicesCap = "ACTIVE DEVICES"
    override val wfTotalTrafficCap = "TOTAL TRAFFIC"
    override val wfBlockedCap = "BLOCKED"
    override val wfTodayLabel = "today"
    override val wfBandUsageTitle = "Band Usage"
    override val wfBand5Ghz = "5 GHz Wi-Fi"
    override val wfBand24Ghz = "2.4 GHz Wi-Fi"
    override val wfBandLan = "LAN Ethernet"
    override val wfDevicesSectionTitle = "Devices"
    override val wfPauseAll = "Pause All"
    override val wfFilterAll = "All"
    override val wfFilterActive = "Active"
    override val wfFilterPaused = "Paused"
    override val wfFilterBlocked = "Blocked"
    override val wfNoDevicesMatch = "No devices match the current filter."
    override val wfTapToManage = "Tap to manage quotas & apps"
    override val wfDeviceQuotaUsage = "Quota Usage"
    override val wfDeviceStatusPaused = "Paused"
    override val wfDeviceStatusOnline = "Online"
    override val wfDeviceQuotaBadge = "QUOTA"
    override val wfPause = "Pause"
    override val wfResume = "Resume"
    override val wfQuotaExceededShort = "Quota exceeded"
    override val wfNearQuotaShort = "Near quota"
    override val wfSchedulesTitle = "Access Schedules"
    override val wfAddRule = "Add Rule"
    override val wfActiveRulesTitle = "Active Rules"
    override val wfNoSchedules = "No schedules configured. Tap Add Rule to create one."
    override val wfUsageTitle = "Usage Reports"
    override val wfExportCsv = "Export CSV"
    override val wfUsageTotalCap = "TOTAL USAGE"
    override val wfUsageQuotaCap = "TOTAL QUOTA"
    override val wfUsageDailyTrend = "Daily Usage Trend"
    override val wfUsageHourlyTimeline = "Timeline"
    override val wfUsageNoTimeline = "No timeline data yet."
    override val wfUsageTopConsumers = "Top Consumers"
    override val wfUsageAppBreakdown = "App Breakdown"
    override val wfUsageActive = "ACTIVE"
    override val wfUsageBlocked = "BLOCKED"
    override val wfUsageUsedUnit = "used"
    override val wfUsageAlertsCap = "RECENT ALERTS"
    override val wfUsageMarkRead = "Mark Read"
    override val wfUsageExportOk = "Exported usage report (CSV)"
    override val wfProfileAdminName = "Network Admin"
    override val wfProfileRole = "Superuser · ZTE ZXHN H188A"
    override val wfProfileRouterInfo = "Router Info"
    override val wfProfileRouterHost = "Router Host"
    override val wfProfileMode = "Mode"
    override val wfProfileModeLive = "Live Router"
    override val wfProfileModePreview = "Preview"
    override val wfProfileDnsFilter = "DNS Filter"
    override val wfProfileQuickActions = "Quick Actions"
    override val wfProfileRefreshNow = "Refresh Devices Now"
    override val wfProfilePauseAll = "Pause All Devices (30m)"
    override val wfProfileSettingsAction = "Router & DNS Settings"
    override val wfSettingsAppPrefs = "App Preferences"
    override val wfSettingsDarkMode = "Dark Mode"
    override val wfSettingsDarkOn = "Monochrome dark theme enabled"
    override val wfSettingsDarkOff = "Clean white theme enabled"
    override val wfSettingsLanguage = "Language"
    override val wfSettingsDesignStyle = "Design Style"
    override val wfSettingsDesignSub = "Switch between themes"
    override val wfSettingsNotifications = "Quota Alerts"
    override val wfSettingsNotificationsSub = "Notify at 80% and 100% quota"
    override val wfSettingsLiveRouter = "Live Router Connection"
    override val wfSettingsLiveOnSub = "Controlling ZTE ZXHN H188A over Wi-Fi"
    override val wfSettingsLiveOffSub = "Preview simulation mode active"
    override val wfSettingsRouterNet = "Router & Network"
    override val wfSettingsRouterHost = "Router Host"
    override val wfSettingsRouterCreds = "Router Credentials"
    override val wfSettingsDnsService = "DNS Filtering Service"
    override val wfSettingsTapConfigure = "Tap to configure"
    override val wfDetailIdentity = "Device Identity"
    override val wfDetailStatusCap = "Status"
    override val wfDetailBandCap = "Band"
    override val wfDetailIpCap = "IP Address"
    override val wfDetailMacCap = "MAC Address"
    override val wfDetailAccessControl = "Access Control"
    override val wfDetailQuickPause = "Quick Pause:"
    override val wfDetail1h = "1h"
    override val wfDetail2h = "2h"
    override val wfDetailPermBlock = "Block Perm"
    override val wfDetailQuotasSection = "Data Quotas"
    override val wfDetailEditLimits = "Edit Limits"
    override val wfDetailSimUsage = "+500 MB Test"
    override val wfDetailAppsSection = "Apps & Services (DNS)"
    override val wfDetailAppBlocked = "Blocked"
    override val wfDetailAppAllowed = "Allowed"
    override val wfDialogStatusTitle = "Router Status"
    override val wfDialogScanNow = "Scan Now"
    override val wfDialogAlertsTitle = "Network Alerts"
    override val wfDialogNoAlerts = "No alerts recorded yet."
    override val wfDialogBlockTitle = "Block Internet Options"
    override val wfDialogTimedPause1h = "Timed Pause — 1 Hour"
    override val wfDialogTimedPause2h = "Timed Pause — 2 Hours"
    override val wfDialogPermBlock = "Block Permanently"
    override val wfDialogCustomPeriod = "Custom Window (hours)"
    override val wfDialogStartHour = "Start Hour"
    override val wfDialogEndHour = "End Hour"
    override val wfDialogApplySchedule = "Apply Window"
    override val wfDialogQuotasTitle = "Edit Quotas (GB)"
    override val wfDialogSaveQuotas = "Save Quotas"
    override val wfDialogAddScheduleTitle = "Add Access Schedule"
    override val wfDialogScheduleLabel = "Schedule Label"
    override val wfDialogSaveSchedule = "Save Rule"
    override val wfDialogRouterTitle = "Router Connection"
    override val wfDialogRouterIp = "Router IP"
    override val wfDialogTest = "Test"
    override val wfDialogDnsTitle = "DNS Filtering Provider"
    override val bzSubtitle = "ZTE ZXHN H188A · 5 GHz & 2.4 GHz"
    override val bzHeaderRouterStatusCd = "Router Status"
    override val bzHeaderAlertsCd = "Network Alerts"
    override val bzOnlinePill = "ONLINE"
    override val bzTotalUsageLabel = "Total Usage"
    override val bzDevicesFilterBtn = "Filter"
    override val bzDevicesPauseAllBtn = "Pause All"
    override val bzAllDevicesHeading = "All Devices"
    override val bzManagedChip = "Managed"
    override val bzDevicesEmpty = "No devices match the current filter."
    override val bzBandOnlineTag = "online"
    override val bzBlockedTag = "blocked"
    override val bzUsageUsedLabel = "Usage"
    override val bzQuotaLabel = "Quota"
    override val bzUnlimitedLabel = "Unlimited"
    override val bzPausedLabel = "Paused"
    override val bzActiveLabel = "Active"
    override val bzSchedulesHeading = "Access Schedules"
    override val bzAddScheduleBtn = "Add Schedule"
    override val bzWeekOfLabel = "Week of"
    override val bzActiveSchedulesLabel = "Active Schedules"
    override val bzSchedulesEmpty = "No schedules for this day"
    override val bzTapAddRuleHint = "Tap Add Schedule to create a rule"
    override val bzRuleActive = "Active"
    override val bzRuleDisabled = "Disabled"
    override val bzUsageHeading = "Usage Report"
    override val bzUsageDailyTotal = "Daily Total"
    override val bzUsageMonthlyQuota = "Monthly Quota"
    override val bzUsageTimeline = "Timeline"
    override val bzUsageAppsByTraffic = "Apps by Traffic"
    override val bzUsageAppsCap = "apps"
    override val bzUsageDeviceLeaderboard = "Device Leaderboard"
    override val bzUsageViewAll = "View All"
    override val bzUsageUsedWord = "used"
    override val bzUsageActiveWord = "ACTIVE"
    override val bzUsageBlockedWord = "BLOCKED"
    override val bzDetailOnlineBand = "Online"
    override val bzDetailBlockedStatus = "Blocked"
    override val bzDetailQuotaUsageTitle = "Quota & Usage"
    override val bzDetailEditQuotas = "Edit Quotas"
    override val bzDetailAdd1Gb = "+1 GB"
    override val bzDetailSim500Mb = "+500 MB"
    override val bzDetailEditProfile = "Edit Profile"
    override val bzDetailPause1h = "Pause 1h"
    override val bzDetailBlockPerm = "Block Perm"
    override val bzDetailBlockAppsTitle = "App Blocking (DNS)"
    override val bzDetailSchedulesTitle = "Schedules"
    override val bzDetailNoSchedules = "No custom schedules configured."
    override val bzProfileTitle = "Admin Profile"
    override val bzProfileAdminTitle = "Network Administrator"
    override val bzProfileOnlineCount = "online"
    override val bzProfileBlockedCount = "blocked"
    override val bzProfileRouterCardTitle = "ZTE ZXHN H188A"
    override val bzProfileRouterModelLabel = "Router Model"
    override val bzProfileIpAddressLabel = "IP Address"
    override val bzProfileOperationModeLabel = "Operation Mode"
    override val bzProfileDnsProviderLabel = "DNS Provider"
    override val bzProfileQuickActions = "Quick Actions"
    override val bzProfileRefreshDevices = "Refresh Devices"
    override val bzProfilePauseAll30m = "Pause All Devices (30m)"
    override val bzSettingsMgmtLogs = "Management Logs"
    override val bzSettingsExportBtn = "Export"
    override val bzSettingsSuperuserLogin = "Superuser Login"
    override val bzSettingsAdminSession = "Admin session initiated from"
    override val bzSettingsPreviewSession = "Preview mode active on"
    override val bzSettingsFirmwareCheck = "Firmware Check"
    override val bzSettingsFirmwareUpToDate = "ZXHN H188A V1.0 up to date"
    override val bzSettingsQuotaEnforcements = "Quota Enforcements"
    override val bzSettingsDevicesMonitored = "connected devices monitored"
    override val bzSettingsSysPrefs = "System Preferences"
    override val bzSettingsLanguage = "Language"
    override val bzSettingsLanguageSub = "Arabic (RTL) or English (LTR)"
    override val bzSettingsDesignStyle = "Design Style"
    override val bzSettingsDesignSubPrefix = "Current:"
    override val bzSettingsSuperuserAccess = "Superuser Access"
    override val bzSettingsEnabled = "Enabled"
    override val bzSettingsPreview = "Preview"
    override val bzSettingsAdminCredsFor = "Admin user credentials for"
    override val bzSettingsDualBandOp = "Dual-Band Operation"
    override val bzSettingsDualBandOnlineHint = "5 GHz and 2.4 GHz online · Tap to configure DNS"
    override val bzSettingsNextDnsConnected = "NextDNS connected · Profile"
    override val bzSettingsFirmwareVersion = "Firmware Version"
    override val bzSettingsFirmwareSub = "ZXHN H188A V1.0 software build"
    override val bzSettingsAppearance = "Appearance"
    override val bzSettingsDarkMode = "Dark Mode"
    override val bzSettingsDarkModeSub = "Switch between Light and Dark theme"
    override val bzSettingsAccentColor = "Accent Color"
    override val bzSettingsPresetsCount = "8 presets"
    override val bzDialogScanNetwork = "Scan Network"
    override val bzDialogMarkRead = "Mark Read"
    override val bzDialogEditDeviceTitle = "Edit Device Profile"
    override val bzDialogDeviceNameLabel = "Device Name"
    override val bzDialogDeviceTypeLabel = "Device Type"
    override val bzDialogQuotasDesc = "Set daily, weekly, or monthly limits for %s. Leave blank for unlimited."
    override val bzDialogAddScheduleTitle = "Add Access Schedule"
    override val bzDialogDefaultBedtime = "Bedtime Rule"
    override val bzDialogDeviceSelect = "Device"
    override val bzDialogStart = "Start"
    override val bzDialogEnd = "End"
}

fun appStringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.ARABIC) ArabicStrings else EnglishStrings
