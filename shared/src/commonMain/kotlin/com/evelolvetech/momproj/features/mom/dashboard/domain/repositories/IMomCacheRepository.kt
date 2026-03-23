package com.evelolvetech.momproj.features.mom.dashboard.domain.repositories

interface IMomCacheRepository {
    suspend fun getAuthorizationStatus(): Result<Boolean?>
    suspend fun saveAuthorizationStatus(isAuthorized: Boolean): Result<Unit>
    suspend fun clearCache(): Result<Unit>
}