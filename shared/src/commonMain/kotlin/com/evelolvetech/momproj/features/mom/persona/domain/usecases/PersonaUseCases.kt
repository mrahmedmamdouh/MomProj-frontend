package com.evelolvetech.momproj.features.mom.persona.domain.usecases

import com.evelolvetech.momproj.features.mom.persona.domain.models.*
import com.evelolvetech.momproj.features.mom.persona.domain.repositories.IPersonaRepository

class GetPersonaStatusUseCase(private val repository: IPersonaRepository) {
    suspend fun execute(): Result<PersonaStatusDomainModel> = repository.getPersonaStatus()
}

class UpdatePersonaFieldUseCase(private val repository: IPersonaRepository) {
    suspend fun execute(field: String, value: String): Result<PersonaStatusDomainModel> =
        repository.updatePersonaField(field, value)
}

class ExtractPersonaFromMessageUseCase(private val repository: IPersonaRepository) {
    suspend fun execute(message: String): Result<PersonaStatusDomainModel> =
        repository.extractFromMessage(message)
}

class AssignToClusterUseCase(private val repository: IPersonaRepository) {
    suspend fun execute(): Result<PersonaStatusDomainModel> = repository.assignToCluster()
}

class GetMyCirclesUseCase(private val repository: IPersonaRepository) {
    suspend fun execute(): Result<List<CircleDomainModel>> = repository.getMyCircles()
}

class GetCircleRecommendationsUseCase(private val repository: IPersonaRepository) {
    suspend fun execute(max: Int = 5): Result<List<CircleRecommendationDomainModel>> =
        repository.getRecommendedCircles(max)
}

class JoinCircleUseCase(private val repository: IPersonaRepository) {
    suspend fun execute(circleId: String): Result<CircleDomainModel> = repository.joinCircle(circleId)
}

class LeaveCircleUseCase(private val repository: IPersonaRepository) {
    suspend fun execute(circleId: String): Result<Unit> = repository.leaveCircle(circleId)
}
