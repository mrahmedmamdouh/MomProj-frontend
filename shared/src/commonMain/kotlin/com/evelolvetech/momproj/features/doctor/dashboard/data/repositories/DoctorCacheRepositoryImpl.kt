package com.evelolvetech.momproj.features.doctor.dashboard.data.repositories

import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.local.IDoctorAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories.IDoctorCacheRepository

class DoctorCacheRepositoryImpl(
    private val localDataSource: IDoctorAuthorizationLocalDataSource
) : IDoctorCacheRepository {

    override suspend fun getCachedAuthorizationStatus(): Result<Boolean?> {
        return localDataSource.getAuthorizationStatus()
    }

    override suspend fun saveAuthorizationStatus(isAuthorized: Boolean): Result<Unit> {
        return localDataSource.saveAuthorizationStatus(isAuthorized)
    }

    override suspend fun saveCacheTimestamp(timestamp: Long): Result<Unit> {
        return localDataSource.saveCacheTimestamp(timestamp)
    }

    override suspend fun clearAllCache(): Result<Unit> {
        return localDataSource.clearAllCache()
    }
}