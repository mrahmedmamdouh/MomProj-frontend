package com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases

import com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories.IDoctorCacheRepository

class ClearDoctorCacheUseCase(
    private val cacheRepository: IDoctorCacheRepository
) {
    suspend fun execute(): Result<Unit> {
        return cacheRepository.clearAllCache()
    }
}