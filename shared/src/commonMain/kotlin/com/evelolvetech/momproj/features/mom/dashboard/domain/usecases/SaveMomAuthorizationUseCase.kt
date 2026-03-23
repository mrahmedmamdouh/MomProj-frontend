package com.evelolvetech.momproj.features.mom.dashboard.domain.usecases

import com.evelolvetech.momproj.features.mom.dashboard.domain.repositories.IMomCacheRepository

class SaveMomAuthorizationUseCase(
    private val cacheRepository: IMomCacheRepository
) {
    suspend fun execute(isAuthorized: Boolean): Result<Unit> {
        return cacheRepository.saveAuthorizationStatus(isAuthorized)
    }
}