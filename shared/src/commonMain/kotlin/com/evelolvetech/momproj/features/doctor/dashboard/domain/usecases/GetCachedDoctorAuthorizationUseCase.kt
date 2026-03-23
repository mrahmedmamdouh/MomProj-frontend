package com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases

import com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories.IDoctorCacheRepository

class GetCachedDoctorAuthorizationUseCase(
    private val cacheRepository: IDoctorCacheRepository
) {
    suspend fun execute(): Result<Boolean?> {
        return cacheRepository.getCachedAuthorizationStatus()
    }
}