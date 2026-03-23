package com.evelolvetech.momproj.features.mom.persona.domain.repositories

import com.evelolvetech.momproj.features.mom.persona.domain.models.*

interface IPersonaRepository {
    suspend fun getPersonaStatus(): Result<PersonaStatusDomainModel>
    suspend fun updatePersonaField(field: String, value: String): Result<PersonaStatusDomainModel>
    suspend fun extractFromMessage(message: String): Result<PersonaStatusDomainModel>
    suspend fun assignToCluster(): Result<PersonaStatusDomainModel>
    suspend fun getMyCircles(): Result<List<CircleDomainModel>>
    suspend fun getRecommendedCircles(max: Int = 5): Result<List<CircleRecommendationDomainModel>>
    suspend fun joinCircle(circleId: String): Result<CircleDomainModel>
    suspend fun leaveCircle(circleId: String): Result<Unit>
}
