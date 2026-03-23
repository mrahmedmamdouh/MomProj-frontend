package com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases

import com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories.IDoctorCacheRepository

class SaveDoctorAuthorizationUseCase(
    private val cacheRepository: IDoctorCacheRepository
) {
    suspend fun execute(isAuthorized: Boolean): Result<Unit> {
        return cacheRepository.saveAuthorizationStatus(isAuthorized)
    }
}