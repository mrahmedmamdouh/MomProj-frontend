package com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases

import com.evelolvetech.momproj.features.doctor.profile.domain.models.DoctorProfileDomainModel
import com.evelolvetech.momproj.features.doctor.profile.domain.repositories.IDoctorProfileRepository

class GetDoctorProfileUseCase(
    private val repository: IDoctorProfileRepository
) {
    suspend fun execute(): Result<DoctorProfileDomainModel?> {
        return repository.getDoctorProfile()
    }
}