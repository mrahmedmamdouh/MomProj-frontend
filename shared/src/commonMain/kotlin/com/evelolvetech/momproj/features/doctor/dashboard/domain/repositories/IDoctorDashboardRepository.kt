package com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories

import com.evelolvetech.momproj.features.doctor.dashboard.domain.models.DoctorAuthorizationDomainModel

interface IDoctorDashboardRepository {
    suspend fun checkDoctorAuthorization(): Result<DoctorAuthorizationDomainModel>
}