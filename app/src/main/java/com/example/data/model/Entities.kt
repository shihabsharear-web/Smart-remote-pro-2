package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "remote_devices")
data class RemoteDevice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "WI_FI" or "IR"
    val brand: String, // e.g. "Sony", "Samsung", "AOC", "LG"
    val ipAddress: String? = null,
    val isFavorite: Boolean = false,
    val lastConnected: Long = System.currentTimeMillis(),
    val isOnline: Boolean = false
)

@Entity(tableName = "automation_routines")
data class AutomationRoutine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val actionType: String, // "SHUTDOWN", "LAUNCH_APP", "MUTE_ALL", "SLEEP_TIMER"
    val time: String, // "HH:MM" format
    val repeatDays: String, // comma separated e.g. "Mon,Wed,Fri"
    val isActive: Boolean = true,
    val appToLaunch: String? = null, // e.g. "Netflix", "YouTube"
    val isRunning: Boolean = false
)

@Entity(tableName = "usage_analytics")
data class UsageAnalytic(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val buttonName: String,
    val deviceName: String,
    val durationSeconds: Int = 5 // Simulates duration of interactive sessions
)

@Entity(tableName = "security_settings")
data class SecuritySetting(
    @PrimaryKey val id: Int = 1, // Only 1 settings record
    val isAppLockEnabled: Boolean = false,
    val pinCode: String = "",
    val isFingerprintEnabled: Boolean = false,
    val isChildLockEnabled: Boolean = false
)
