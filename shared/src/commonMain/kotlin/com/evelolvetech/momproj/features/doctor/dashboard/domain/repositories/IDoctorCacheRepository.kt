package com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories

interface IDoctorCacheRepository {
    suspend fun getCachedAuthorizationStatus(): Result<Boolean?>
    suspend fun saveAuthorizationStatus(isAuthorized: Boolean): Result<Unit>
    suspend fun saveCacheTimestamp(timestamp: Long): Result<Unit>
    suspend fun clearAllCache(): Result<Unit>
}