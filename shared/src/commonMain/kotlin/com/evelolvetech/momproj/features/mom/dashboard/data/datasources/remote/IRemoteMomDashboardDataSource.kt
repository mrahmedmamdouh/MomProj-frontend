package com.evelolvetech.momproj.features.mom.dashboard.data.datasources.remote

import com.evelolvetech.momproj.features.mom.dashboard.data.models.MomAuthorizationResponseModel

interface IRemoteMomDashboardDataSource {
    suspend fun checkMomAuthorization(): Result<MomAuthorizationResponseModel>
}