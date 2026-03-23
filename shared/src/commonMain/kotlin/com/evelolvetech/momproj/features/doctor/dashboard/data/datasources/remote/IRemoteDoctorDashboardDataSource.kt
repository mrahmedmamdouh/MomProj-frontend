package com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.remote

import com.evelolvetech.momproj.features.doctor.dashboard.data.models.DoctorAuthorizationResponseModel

interface IRemoteDoctorDashboardDataSource {
    suspend fun checkDoctorAuthorization(): Result<DoctorAuthorizationResponseModel>
}