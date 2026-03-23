package com.evelolvetech.momproj.features.mom.dashboard.domain.usecases

import com.evelolvetech.momproj.features.mom.dashboard.domain.repositories.IMomCacheRepository

class ClearMomCacheUseCase(
    private val cacheRepository: IMomCacheRepository
) {
    suspend fun execute(): Result<Unit> {
        return cacheRepository.clearCache()
    }
}