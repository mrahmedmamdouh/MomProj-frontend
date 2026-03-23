package com.evelolvetech.momproj.features.doctor.dashboard.data.repositories

import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.remote.IRemoteDoctorDashboardDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.data.models.toDomain
import com.evelolvetech.momproj.features.doctor.dashboard.domain.models.DoctorAuthorizationDomainModel
import com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories.IDoctorDashboardRepository

class DoctorDashboardRepositoryImpl(
    private val remoteDataSource: IRemoteDoctorDashboardDataSource
) : IDoctorDashboardRepository {

    override suspend fun checkDoctorAuthorization(): Result<DoctorAuthorizationDomainModel> {
        return remoteDataSource.checkDoctorAuthorization().map { responseModel ->
            responseModel.toDomain()
        }
    }
}