package com.example.data.repository

import com.example.data.local.AccessScheduleEntity
import com.example.data.local.AlertEventEntity
import com.example.data.local.DeviceAppUsageEntity
import com.example.data.local.DeviceEntity
import com.example.data.local.NetworkHistoryEntity
import com.example.data.model.AccessStatus
import com.example.data.model.AlertSeverity
import com.example.data.model.AlertType
import com.example.data.model.ConnectionBand
import com.example.data.model.DeviceType
import com.example.data.model.QuotaPeriodType
import com.example.data.model.TrackedApp

object PreviewDataSeeder {

    val PREVIEW_MACS: List<String> = listOf(
        "A4:83:E7:21:4B:10",
        "3C:22:FB:98:C2:04",
        "88:66:5A:14:9E:77",
        "D8:3B:BF:09:7A:33",
        "F0:18:98:41:55:21",
        "70:20:84:6D:02:9F",
        "B8:27:EB:A0:3F:12",
    )

    fun seedDevices(now: Long = System.currentTimeMillis()): List<DeviceEntity> = listOf(
        DeviceEntity(
            mac = "A4:83:E7:21:4B:10",
            originalName = "Samsung-S24-Ultra",
            customName = "هاتف أحمد",
            deviceType = DeviceType.SMARTPHONE.name,
            ipAddress = "192.168.1.12",
            band = ConnectionBand.WIFI_5G.name,
            signalPercent = 94,
            isOnline = true,
            accessStatus = AccessStatus.ACTIVE.name,
            dailyUsedMb = 1_840.0,
            weeklyUsedMb = 11_420.0,
            monthlyUsedMb = 44_680.0,
            dailyDurationMin = 215,
            weeklyDurationMin = 1_420,
            monthlyDurationMin = 5_880,
            dailyQuotaMb = 4_096.0,
            weeklyQuotaMb = 25_600.0,
            monthlyQuotaMb = 102_400.0,
            lastSeenEpochMs = now,
        ),
        DeviceEntity(
            mac = "3C:22:FB:98:C2:04",
            originalName = "Xiaomi-Note-13",
            customName = "هاتف عمر (الابن)",
            deviceType = DeviceType.SMARTPHONE.name,
            ipAddress = "192.168.1.18",
            band = ConnectionBand.WIFI_5G.name,
            signalPercent = 82,
            isOnline = true,
            accessStatus = AccessStatus.ACTIVE.name,
            dailyUsedMb = 2_610.0, // 85% of 3 GB daily quota -> amber warning!
            weeklyUsedMb = 15_900.0,
            monthlyUsedMb = 52_300.0,
            dailyDurationMin = 290,
            weeklyDurationMin = 1_840,
            monthlyDurationMin = 6_910,
            dailyQuotaMb = 3_072.0,
            weeklyQuotaMb = 20_480.0,
            monthlyQuotaMb = 71_680.0,
            warned80Daily = true,
            lastSeenEpochMs = now,
        ),
        DeviceEntity(
            mac = "88:66:5A:14:9E:77",
            originalName = "iPad-Air-M2",
            customName = "تابلت سارة",
            deviceType = DeviceType.TABLET.name,
            ipAddress = "192.168.1.24",
            band = ConnectionBand.WIFI_5G.name,
            signalPercent = 76,
            isOnline = false,
            accessStatus = AccessStatus.QUOTA_LOCKED.name,
            dailyUsedMb = 2_120.0, // Exceeded 2 GB daily quota -> hard locked!
            weeklyUsedMb = 12_800.0,
            monthlyUsedMb = 38_450.0,
            dailyDurationMin = 248,
            weeklyDurationMin = 1_310,
            monthlyDurationMin = 4_920,
            dailyQuotaMb = 2_048.0,
            weeklyQuotaMb = 14_336.0,
            monthlyQuotaMb = 51_200.0,
            isQuotaLocked = true,
            lockedReasonPeriod = QuotaPeriodType.DAILY.name,
            warned80Daily = true,
            lastSeenEpochMs = now - 18 * 60_000L,
        ),
        DeviceEntity(
            mac = "D8:3B:BF:09:7A:33",
            originalName = "LG-OLED-TV-55",
            customName = "تلفاز الصالة الذكي",
            deviceType = DeviceType.SMART_TV.name,
            ipAddress = "192.168.1.30",
            band = ConnectionBand.LAN.name,
            signalPercent = 100,
            isOnline = true,
            accessStatus = AccessStatus.ACTIVE.name,
            dailyUsedMb = 4_350.0,
            weeklyUsedMb = 28_600.0,
            monthlyUsedMb = 112_400.0,
            dailyDurationMin = 195,
            weeklyDurationMin = 1_510,
            monthlyDurationMin = 6_240,
            dailyQuotaMb = null,
            weeklyQuotaMb = 40_960.0,
            monthlyQuotaMb = 153_600.0,
            lastSeenEpochMs = now,
        ),
        DeviceEntity(
            mac = "F0:18:98:41:55:21",
            originalName = "Dell-XPS-15",
            customName = "لابتوب العمل",
            deviceType = DeviceType.LAPTOP.name,
            ipAddress = "192.168.1.35",
            band = ConnectionBand.WIFI_5G.name,
            signalPercent = 88,
            isOnline = true,
            accessStatus = AccessStatus.ACTIVE.name,
            dailyUsedMb = 1_260.0,
            weeklyUsedMb = 9_750.0,
            monthlyUsedMb = 36_200.0,
            dailyDurationMin = 310,
            weeklyDurationMin = 1_960,
            monthlyDurationMin = 7_420,
            dailyQuotaMb = 8_192.0,
            weeklyQuotaMb = 51_200.0,
            monthlyQuotaMb = null,
            lastSeenEpochMs = now,
        ),
        DeviceEntity(
            mac = "70:20:84:6D:02:9F",
            originalName = "PS5-Console",
            customName = "بلايستيشن 5",
            deviceType = DeviceType.GAMING.name,
            ipAddress = "192.168.1.44",
            band = ConnectionBand.LAN.name,
            signalPercent = 100,
            isOnline = false,
            accessStatus = AccessStatus.BLOCKED_TIMED.name,
            blockStartEpochMs = now - 15 * 60_000L,
            blockUntilEpochMs = now + 45 * 60_000L,
            dailyUsedMb = 3_420.0,
            weeklyUsedMb = 22_140.0,
            monthlyUsedMb = 76_900.0,
            dailyDurationMin = 140,
            weeklyDurationMin = 890,
            monthlyDurationMin = 3_620,
            dailyQuotaMb = 5_120.0,
            weeklyQuotaMb = 30_720.0,
            monthlyQuotaMb = 102_400.0,
            lastSeenEpochMs = now - 15 * 60_000L,
        ),
        DeviceEntity(
            mac = "B8:27:EB:A0:3F:12",
            originalName = "Ezviz-Cam-Gate",
            customName = "كاميرا المدخل",
            deviceType = DeviceType.IOT.name,
            ipAddress = "192.168.1.50",
            band = ConnectionBand.WIFI_24G.name,
            signalPercent = 69,
            isOnline = true,
            accessStatus = AccessStatus.ACTIVE.name,
            dailyUsedMb = 420.0,
            weeklyUsedMb = 2_890.0,
            monthlyUsedMb = 11_650.0,
            dailyDurationMin = 1_440,
            weeklyDurationMin = 10_080,
            monthlyDurationMin = 43_200,
            lastSeenEpochMs = now,
        ),
    )

    fun seedAppUsages(): List<DeviceAppUsageEntity> {
        val list = mutableListOf<DeviceAppUsageEntity>()

        fun addProfile(
            mac: String,
            weights: Map<TrackedApp, Double>,
            dailyTotal: Double,
            weeklyTotal: Double,
            monthlyTotal: Double,
            dailyMins: Int,
            blocked: Set<TrackedApp> = emptySet(),
        ) {
            weights.forEach { (app, ratio) ->
                list.add(
                    DeviceAppUsageEntity(
                        mac = mac,
                        appId = app.id,
                        dailyUsedMb = dailyTotal * ratio,
                        weeklyUsedMb = weeklyTotal * ratio,
                        monthlyUsedMb = monthlyTotal * ratio,
                        dailyDurationMin = (dailyMins * ratio).toInt().coerceAtLeast(1),
                        weeklyDurationMin = (dailyMins * ratio * 6.5).toInt().coerceAtLeast(5),
                        monthlyDurationMin = (dailyMins * ratio * 26.0).toInt().coerceAtLeast(20),
                        isBlocked = blocked.contains(app),
                    )
                )
            }
        }

        // هاتف أحمد
        addProfile(
            "A4:83:E7:21:4B:10",
            mapOf(
                TrackedApp.YOUTUBE to 0.34,
                TrackedApp.INSTAGRAM to 0.20,
                TrackedApp.FACEBOOK to 0.16,
                TrackedApp.TIKTOK to 0.08,
                TrackedApp.NETFLIX to 0.06,
                TrackedApp.SNAPCHAT to 0.04,
                TrackedApp.GAMING to 0.02,
                TrackedApp.BROWSING to 0.10,
            ),
            dailyTotal = 1840.0, weeklyTotal = 11420.0, monthlyTotal = 44680.0, dailyMins = 215,
        )

        // هاتف عمر (85% daily warning)
        addProfile(
            "3C:22:FB:98:C2:04",
            mapOf(
                TrackedApp.TIKTOK to 0.38,
                TrackedApp.YOUTUBE to 0.26,
                TrackedApp.GAMING to 0.16,
                TrackedApp.INSTAGRAM to 0.10,
                TrackedApp.SNAPCHAT to 0.05,
                TrackedApp.FACEBOOK to 0.02,
                TrackedApp.NETFLIX to 0.00,
                TrackedApp.BROWSING to 0.03,
            ),
            dailyTotal = 2610.0, weeklyTotal = 15900.0, monthlyTotal = 52300.0, dailyMins = 290,
            blocked = setOf(TrackedApp.TIKTOK),
        )

        // تابلت سارة (مقفول لتجاوز الحصة)
        addProfile(
            "88:66:5A:14:9E:77",
            mapOf(
                TrackedApp.YOUTUBE to 0.48,
                TrackedApp.NETFLIX to 0.21,
                TrackedApp.TIKTOK to 0.14,
                TrackedApp.GAMING to 0.09,
                TrackedApp.INSTAGRAM to 0.03,
                TrackedApp.SNAPCHAT to 0.01,
                TrackedApp.FACEBOOK to 0.00,
                TrackedApp.BROWSING to 0.04,
            ),
            dailyTotal = 2120.0, weeklyTotal = 12800.0, monthlyTotal = 38450.0, dailyMins = 248,
            blocked = setOf(TrackedApp.SNAPCHAT),
        )

        // تلفاز الصالة
        addProfile(
            "D8:3B:BF:09:7A:33",
            mapOf(
                TrackedApp.NETFLIX to 0.50,
                TrackedApp.YOUTUBE to 0.42,
                TrackedApp.BROWSING to 0.08,
            ),
            dailyTotal = 4350.0, weeklyTotal = 28600.0, monthlyTotal = 112400.0, dailyMins = 195,
        )

        // لابتوب العمل
        addProfile(
            "F0:18:98:41:55:21",
            mapOf(
                TrackedApp.BROWSING to 0.68,
                TrackedApp.YOUTUBE to 0.18,
                TrackedApp.FACEBOOK to 0.06,
                TrackedApp.INSTAGRAM to 0.04,
                TrackedApp.NETFLIX to 0.04,
            ),
            dailyTotal = 1260.0, weeklyTotal = 9750.0, monthlyTotal = 36200.0, dailyMins = 310,
        )

        // PS5
        addProfile(
            "70:20:84:6D:02:9F",
            mapOf(
                TrackedApp.GAMING to 0.80,
                TrackedApp.YOUTUBE to 0.12,
                TrackedApp.NETFLIX to 0.08,
            ),
            dailyTotal = 3420.0, weeklyTotal = 22140.0, monthlyTotal = 76900.0, dailyMins = 140,
        )

        // كاميرا المدخل
        addProfile(
            "B8:27:EB:A0:3F:12",
            mapOf(TrackedApp.BROWSING to 1.0),
            dailyTotal = 420.0, weeklyTotal = 2890.0, monthlyTotal = 11650.0, dailyMins = 1440,
        )

        return list
    }

    fun seedSchedules(): List<AccessScheduleEntity> = listOf(
        AccessScheduleEntity(
            mac = "3C:22:FB:98:C2:04",
            daysMask = 0b0111110, // Sun - Thu
            startMinutes = 14 * 60, // 2:00 PM
            endMinutes = 22 * 60,   // 10:00 PM
            label = "أيام الدراسة",
            isEnabled = true,
        ),
        AccessScheduleEntity(
            mac = "3C:22:FB:98:C2:04",
            daysMask = 0b1000001, // Fri & Sat
            startMinutes = 10 * 60,
            endMinutes = 23 * 60 + 30,
            label = "عطلة نهاية الأسبوع",
            isEnabled = true,
        ),
        AccessScheduleEntity(
            mac = "88:66:5A:14:9E:77",
            daysMask = 0b1111111,
            startMinutes = 15 * 60,
            endMinutes = 21 * 60,
            label = "وقت الاستخدام المسموح",
            isEnabled = true,
        ),
        AccessScheduleEntity(
            mac = "70:20:84:6D:02:9F",
            daysMask = 0b1000001,
            startMinutes = 16 * 60,
            endMinutes = 23 * 60,
            label = "وقت الألعاب",
            isEnabled = true,
        ),
    )

    fun seedHistory(): List<NetworkHistoryEntity> {
        val dailyLabels = listOf("12 ص", "4 ص", "8 ص", "12 م", "4 م", "8 م", "الآن")
        val dailyValues = listOf(840.0, 520.0, 1480.0, 2650.0, 3890.0, 4620.0, 2020.0)

        val weeklyLabels = listOf("السبت", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة")
        val weeklyValues = listOf(14800.0, 11900.0, 13200.0, 14500.0, 15100.0, 17800.0, 23200.0)

        val monthlyLabels = listOf("أسبوع 1", "أسبوع 2", "أسبوع 3", "أسبوع 4")
        val monthlyValues = listOf(86400.0, 94200.0, 89100.0, 102880.0)

        return buildList {
            dailyLabels.forEachIndexed { idx, label ->
                add(NetworkHistoryEntity(periodKey = "DAILY", label = label, totalMb = dailyValues[idx], sortOrder = idx))
            }
            weeklyLabels.forEachIndexed { idx, label ->
                add(NetworkHistoryEntity(periodKey = "WEEKLY", label = label, totalMb = weeklyValues[idx], sortOrder = idx))
            }
            monthlyLabels.forEachIndexed { idx, label ->
                add(NetworkHistoryEntity(periodKey = "MONTHLY", label = label, totalMb = monthlyValues[idx], sortOrder = idx))
            }
        }
    }

    fun seedAlerts(now: Long = System.currentTimeMillis()): List<AlertEventEntity> = listOf(
        AlertEventEntity(
            deviceMac = "88:66:5A:14:9E:77",
            deviceName = "تابلت سارة",
            alertType = AlertType.QUOTA_EXCEEDED_100.name,
            severity = AlertSeverity.CRITICAL.name,
            title = "تم فصل تابلت سارة (تجاوز 100%)",
            message = "استهلك الجهاز 2.07 GB وتجاوز الحصة اليومية (2.00 GB). سيبقى مقفولاً حتى تعيد فتحه أو تزيد الحصة.",
            timestampEpochMs = now - 18 * 60_000L,
            isRead = false,
        ),
        AlertEventEntity(
            deviceMac = "3C:22:FB:98:C2:04",
            deviceName = "هاتف عمر (الابن)",
            alertType = AlertType.QUOTA_WARNING_80.name,
            severity = AlertSeverity.WARNING.name,
            title = "تنبيه 85% — هاتف عمر (الابن)",
            message = "اقترب الجهاز من نفاد الحصة اليومية (2.55 GB من 3.00 GB). سيتم الفصل تلقائياً عند 100%.",
            timestampEpochMs = now - 42 * 60_000L,
            isRead = false,
        ),
        AlertEventEntity(
            deviceMac = "70:20:84:6D:02:9F",
            deviceName = "بلايستيشن 5",
            alertType = AlertType.BLOCK_APPLIED.name,
            severity = AlertSeverity.INFO.name,
            title = "فصل مؤقت لمدة ساعة",
            message = "تم فصل بلايستيشن 5 مؤقتاً وسيعود الاتصال تلقائياً عند انتهاء المؤقت.",
            timestampEpochMs = now - 15 * 60_000L,
            isRead = true,
        ),
        AlertEventEntity(
            deviceMac = "3C:22:FB:98:C2:04",
            deviceName = "هاتف عمر (الابن)",
            alertType = AlertType.APP_BLOCKED.name,
            severity = AlertSeverity.INFO.name,
            title = "حظر تطبيق تيك توك",
            message = "تم تفعيل قاعدة حظر تيك توك لهذا الجهاز عبر DNS.",
            timestampEpochMs = now - 3 * 3600_000L,
            isRead = true,
        ),
    )
}
