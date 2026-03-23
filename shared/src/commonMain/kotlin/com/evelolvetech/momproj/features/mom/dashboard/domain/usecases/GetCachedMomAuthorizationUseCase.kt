package com.evelolvetech.momproj.features.mom.dashboard.domain.usecases

import com.evelolvetech.momproj.features.mom.dashboard.domain.repositories.IMomCacheRepository

class GetCachedMomAuthorizationUseCase(
    private val cacheRepository: IMomCacheRepository
) {
    suspend fun execute(): Result<Boolean?> {
        return cacheRepository.getAuthorizationStatus()
    }
}