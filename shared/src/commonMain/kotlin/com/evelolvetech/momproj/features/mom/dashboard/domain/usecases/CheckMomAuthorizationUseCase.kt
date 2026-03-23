package com.evelolvetech.momproj.features.mom.dashboard.domain.usecases

import com.evelolvetech.momproj.features.mom.dashboard.domain.models.MomAuthorizationDomainModel
import com.evelolvetech.momproj.features.mom.dashboard.domain.repositories.IMomDashboardRepository

class CheckMomAuthorizationUseCase(
    private val repository: IMomDashboardRepository
) {
    suspend fun execute(): Result<MomAuthorizationDomainModel> {
        return repository.checkMomAuthorization()
    }
}