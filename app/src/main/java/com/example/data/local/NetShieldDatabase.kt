package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DeviceEntity::class,
        DeviceAppUsageEntity::class,
        AccessScheduleEntity::class,
        NetworkHistoryEntity::class,
        AlertEventEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class NetShieldDatabase : RoomDatabase() {
    abstract fun dao(): NetShieldDao

    companion object {
        @Volatile
        private var INSTANCE: NetShieldDatabase? = null

        fun getInstance(context: Context): NetShieldDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NetShieldDatabase::class.java,
                    "netshield_router.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
