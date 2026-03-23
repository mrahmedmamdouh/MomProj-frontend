package com.evelolvetech.momproj.features.mom.dashboard.data.datasources.local

interface IMomAuthorizationLocalDataSource {
    suspend fun saveAuthorizationStatus(isAuthorized: Boolean): Result<Unit>
    suspend fun getAuthorizationStatus(): Result<Boolean?>
    suspend fun clearAuthorizationStatus(): Result<Unit>
    
    suspend fun saveSessionsCount(sessions: Int): Result<Unit>
    suspend fun getSessionsCount(): Result<Int?>
    suspend fun clearSessionsCount(): Result<Unit>
    
    suspend fun saveCacheTimestamp(timestamp: Long): Result<Unit>
    suspend fun getCacheTimestamp(): Result<Long?>
    suspend fun clearCacheTimestamp(): Result<Unit>
    
    suspend fun clearAllCache(): Result<Unit>
}