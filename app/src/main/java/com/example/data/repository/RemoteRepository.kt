package com.example.data.repository

import com.example.data.db.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class RemoteRepository(
    private val deviceDao: DeviceDao,
    private val automationDao: AutomationDao,
    private val analyticsDao: AnalyticsDao,
    private val securityDao: SecurityDao
) {
    val allDevices: Flow<List<RemoteDevice>> = deviceDao.getAllDevices()
    val allRoutines: Flow<List<AutomationRoutine>> = automationDao.getAllRoutines()
    val allAnalytics: Flow<List<UsageAnalytic>> = analyticsDao.getAllAnalytics()
    val securitySettings: Flow<SecuritySetting?> = securityDao.getSecuritySettings()

    suspend fun insertDevice(device: RemoteDevice) = deviceDao.insertDevice(device)
    suspend fun updateDevice(device: RemoteDevice) = deviceDao.updateDevice(device)
    suspend fun deleteDevice(device: RemoteDevice) = deviceDao.deleteDevice(device)

    suspend fun insertRoutine(routine: AutomationRoutine) = automationDao.insertRoutine(routine)
    suspend fun updateRoutine(routine: AutomationRoutine) = automationDao.updateRoutine(routine)
    suspend fun deleteRoutine(routine: AutomationRoutine) = automationDao.deleteRoutine(routine)

    suspend fun insertAnalytic(button: String, device: String) {
        analyticsDao.insertAnalytic(UsageAnalytic(buttonName = button, deviceName = device))
    }
    suspend fun clearAnalytics() = analyticsDao.clearAnalytics()

    suspend fun updateSecuritySettings(settings: SecuritySetting) = securityDao.insertSecuritySetting(settings)
}
