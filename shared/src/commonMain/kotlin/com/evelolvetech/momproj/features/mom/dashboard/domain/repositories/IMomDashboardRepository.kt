package com.evelolvetech.momproj.features.mom.dashboard.domain.repositories

import com.evelolvetech.momproj.features.mom.dashboard.domain.models.MomAuthorizationDomainModel

interface IMomDashboardRepository {
    suspend fun checkMomAuthorization(): Result<MomAuthorizationDomainModel>
}