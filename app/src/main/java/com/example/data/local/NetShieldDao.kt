package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NetShieldDao {

    @Query("SELECT * FROM devices ORDER BY isOnline DESC, dailyUsedMb DESC")
    fun observeDevices(): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE mac = :mac LIMIT 1")
    fun observeDevice(mac: String): Flow<DeviceEntity?>

    @Query("SELECT * FROM devices WHERE mac = :mac LIMIT 1")
    suspend fun getDeviceByMac(mac: String): DeviceEntity?

    @Query("SELECT * FROM devices")
    suspend fun getAllDevicesOnce(): List<DeviceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDevices(devices: List<DeviceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDevice(device: DeviceEntity)

    @Update
    suspend fun updateDevice(device: DeviceEntity)

    @Query("SELECT * FROM device_app_usage")
    fun observeAllAppUsage(): Flow<List<DeviceAppUsageEntity>>

    @Query("SELECT * FROM device_app_usage WHERE mac = :mac ORDER BY monthlyUsedMb DESC")
    fun observeAppUsageForDevice(mac: String): Flow<List<DeviceAppUsageEntity>>

    @Query("SELECT * FROM device_app_usage WHERE mac = :mac AND appId = :appId LIMIT 1")
    suspend fun getAppUsage(mac: String, appId: String): DeviceAppUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppUsages(items: List<DeviceAppUsageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppUsage(item: DeviceAppUsageEntity)

    @Query("SELECT * FROM access_schedules ORDER BY startMinutes ASC")
    fun observeAllSchedules(): Flow<List<AccessScheduleEntity>>

    @Query("SELECT * FROM access_schedules WHERE mac = :mac ORDER BY startMinutes ASC")
    fun observeSchedulesForDevice(mac: String): Flow<List<AccessScheduleEntity>>

    @Query("SELECT * FROM access_schedules WHERE mac = :mac")
    suspend fun getSchedulesForDeviceOnce(mac: String): List<AccessScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: AccessScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedules(schedules: List<AccessScheduleEntity>)

    @Update
    suspend fun updateSchedule(schedule: AccessScheduleEntity)

    @Query("DELETE FROM access_schedules WHERE id = :id")
    suspend fun deleteSchedule(id: Long)

    @Query("SELECT * FROM network_history WHERE periodKey = :periodKey ORDER BY sortOrder ASC")
    fun observeHistory(periodKey: String): Flow<List<NetworkHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(points: List<NetworkHistoryEntity>)

    @Query("DELETE FROM network_history WHERE periodKey = :periodKey")
    suspend fun clearHistory(periodKey: String)

    @Query("SELECT * FROM alert_events ORDER BY timestampEpochMs DESC LIMIT 100")
    fun observeAlerts(): Flow<List<AlertEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<AlertEventEntity>)

    @Query("UPDATE alert_events SET isRead = 1")
    suspend fun markAllAlertsRead()

    @Query("DELETE FROM alert_events")
    suspend fun clearAlerts()

    @Query("SELECT COUNT(*) FROM devices")
    suspend fun countDevices(): Int

    @Query("DELETE FROM devices WHERE mac = :mac")
    suspend fun deleteDeviceByMac(mac: String)

    @Query("DELETE FROM devices WHERE mac IN (:macs)")
    suspend fun deleteDevicesByMacs(macs: List<String>)

    @Query("DELETE FROM device_app_usage WHERE mac = :mac")
    suspend fun deleteAppUsageByMac(mac: String)

    @Query("DELETE FROM device_app_usage WHERE mac IN (:macs)")
    suspend fun deleteAppUsageByMacs(macs: List<String>)

    @Query("DELETE FROM access_schedules WHERE mac IN (:macs)")
    suspend fun deleteSchedulesByMacs(macs: List<String>)

    @Query("UPDATE device_app_usage SET mac = :newMac WHERE mac = :oldMac")
    suspend fun migrateAppUsageMac(oldMac: String, newMac: String)

    @Query("UPDATE access_schedules SET mac = :newMac WHERE mac = :oldMac")
    suspend fun migrateSchedulesMac(oldMac: String, newMac: String)

    @Query("DELETE FROM network_history")
    suspend fun clearAllHistory()

    @Query("DELETE FROM devices")
    suspend fun clearAllDevices()
}
