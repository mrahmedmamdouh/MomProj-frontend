package com.evelolvetech.momproj.features.mom.dashboard.data.repositories

import com.evelolvetech.momproj.features.mom.dashboard.data.datasources.remote.IRemoteMomDashboardDataSource
import com.evelolvetech.momproj.features.mom.dashboard.data.models.toDomain
import com.evelolvetech.momproj.features.mom.dashboard.domain.models.MomAuthorizationDomainModel
import com.evelolvetech.momproj.features.mom.dashboard.domain.repositories.IMomDashboardRepository

class MomDashboardRepositoryImpl(
    private val remoteDataSource: IRemoteMomDashboardDataSource
) : IMomDashboardRepository {

    override suspend fun checkMomAuthorization(): Result<MomAuthorizationDomainModel> {
        return remoteDataSource.checkMomAuthorization().map { responseModel ->
            responseModel.toDomain()
        }
    }
}