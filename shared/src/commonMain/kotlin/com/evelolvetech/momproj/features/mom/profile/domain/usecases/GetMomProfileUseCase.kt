package com.evelolvetech.momproj.features.mom.profile.domain.usecases

import com.evelolvetech.momproj.features.mom.profile.domain.models.MomProfileDomainModel
import com.evelolvetech.momproj.features.mom.profile.domain.repositories.IMomProfileRepository

class GetMomProfileUseCase(
    private val repository: IMomProfileRepository
) {
    suspend fun execute(): Result<MomProfileDomainModel?> {
        return repository.getMomProfile()
    }
}
