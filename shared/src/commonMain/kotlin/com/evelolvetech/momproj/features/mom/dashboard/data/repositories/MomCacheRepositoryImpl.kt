package com.evelolvetech.momproj.features.mom.dashboard.data.repositories

import com.evelolvetech.momproj.features.mom.dashboard.data.datasources.local.IMomAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.mom.dashboard.domain.repositories.IMomCacheRepository

class MomCacheRepositoryImpl(
    private val localDataSource: IMomAuthorizationLocalDataSource
) : IMomCacheRepository {

    override suspend fun getAuthorizationStatus(): Result<Boolean?> {
        return localDataSource.getAuthorizationStatus()
    }

    override suspend fun saveAuthorizationStatus(isAuthorized: Boolean): Result<Unit> {
        return localDataSource.saveAuthorizationStatus(isAuthorized)
    }

    override suspend fun clearCache(): Result<Unit> {
        return localDataSource.clearAuthorizationStatus()
    }
}