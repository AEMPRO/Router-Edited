package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val mac: String,
    val originalName: String,
    val customName: String = "",
    val deviceType: String,
    val ipAddress: String,
    val band: String,
    val signalPercent: Int,
    val isOnline: Boolean,
    val accessStatus: String,
    val blockStartEpochMs: Long? = null,
    val blockUntilEpochMs: Long? = null,
    val dailyUsedMb: Double,
    val weeklyUsedMb: Double,
    val monthlyUsedMb: Double,
    val dailyDurationMin: Int,
    val weeklyDurationMin: Int,
    val monthlyDurationMin: Int,
    val dailyQuotaMb: Double? = null,
    val weeklyQuotaMb: Double? = null,
    val monthlyQuotaMb: Double? = null,
    val isQuotaLocked: Boolean = false,
    val lockedReasonPeriod: String? = null,
    val warned80Daily: Boolean = false,
    val warned80Weekly: Boolean = false,
    val warned80Monthly: Boolean = false,
    val lastSeenEpochMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "device_app_usage",
    primaryKeys = ["mac", "appId"]
)
data class DeviceAppUsageEntity(
    val mac: String,
    val appId: String,
    val dailyUsedMb: Double,
    val weeklyUsedMb: Double,
    val monthlyUsedMb: Double,
    val dailyDurationMin: Int,
    val weeklyDurationMin: Int,
    val monthlyDurationMin: Int,
    val isBlocked: Boolean = false,
)

@Entity(tableName = "access_schedules")
data class AccessScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mac: String,
    val daysMask: Int,
    val startMinutes: Int,
    val endMinutes: Int,
    val label: String,
    val isEnabled: Boolean = true,
)

@Entity(tableName = "network_history")
data class NetworkHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val periodKey: String, // DAILY, WEEKLY, MONTHLY
    val label: String,
    val totalMb: Double,
    val sortOrder: Int,
)

@Entity(tableName = "alert_events")
data class AlertEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceMac: String,
    val deviceName: String,
    val alertType: String,
    val severity: String,
    val title: String,
    val message: String,
    val timestampEpochMs: Long,
    val isRead: Boolean = false,
)
