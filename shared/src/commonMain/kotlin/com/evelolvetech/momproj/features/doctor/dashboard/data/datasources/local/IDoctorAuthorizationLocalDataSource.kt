package com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.local

interface IDoctorAuthorizationLocalDataSource {
    suspend fun saveAuthorizationStatus(isAuthorized: Boolean): Result<Unit>
    suspend fun getAuthorizationStatus(): Result<Boolean?>
    suspend fun clearAuthorizationStatus(): Result<Unit>
    suspend fun saveCacheTimestamp(timestamp: Long): Result<Unit>
    suspend fun getCacheTimestamp(): Result<Long?>
    suspend fun clearCacheTimestamp(): Result<Unit>
    suspend fun clearAllCache(): Result<Unit>
}