package com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases

import com.evelolvetech.momproj.features.doctor.dashboard.domain.models.DoctorAuthorizationDomainModel
import com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories.IDoctorDashboardRepository

class CheckDoctorAuthorizationUseCase(
    private val repository: IDoctorDashboardRepository
) {
    suspend fun execute(): Result<DoctorAuthorizationDomainModel> {
        return repository.checkDoctorAuthorization()
    }
}