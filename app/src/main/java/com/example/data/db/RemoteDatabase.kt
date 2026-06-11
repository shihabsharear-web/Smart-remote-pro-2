package com.example.data.db

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("SELECT * FROM remote_devices ORDER BY lastConnected DESC")
    fun getAllDevices(): Flow<List<RemoteDevice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: RemoteDevice)

    @Update
    suspend fun updateDevice(device: RemoteDevice)

    @Delete
    suspend fun deleteDevice(device: RemoteDevice)
}

@Dao
interface AutomationDao {
    @Query("SELECT * FROM automation_routines ORDER BY id DESC")
    fun getAllRoutines(): Flow<List<AutomationRoutine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: AutomationRoutine)

    @Update
    suspend fun updateRoutine(routine: AutomationRoutine)

    @Delete
    suspend fun deleteRoutine(routine: AutomationRoutine)
}

@Dao
interface AnalyticsDao {
    @Query("SELECT * FROM usage_analytics ORDER BY timestamp DESC")
    fun getAllAnalytics(): Flow<List<UsageAnalytic>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalytic(analytic: UsageAnalytic)

    @Query("DELETE FROM usage_analytics")
    suspend fun clearAnalytics()
}

@Dao
interface SecurityDao {
    @Query("SELECT * FROM security_settings WHERE id = 1")
    fun getSecuritySettings(): Flow<SecuritySetting?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSecuritySetting(setting: SecuritySetting)
}

@Database(
    entities = [RemoteDevice::class, AutomationRoutine::class, UsageAnalytic::class, SecuritySetting::class],
    version = 1,
    exportSchema = false
)
abstract class RemoteDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun automationDao(): AutomationDao
    abstract fun analyticsDao(): AnalyticsDao
    abstract fun securityDao(): SecurityDao

    companion object {
        @Volatile
        private var INSTANCE: RemoteDatabase? = null

        fun getDatabase(context: android.content.Context): RemoteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    RemoteDatabase::class.java,
                    "remote_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
