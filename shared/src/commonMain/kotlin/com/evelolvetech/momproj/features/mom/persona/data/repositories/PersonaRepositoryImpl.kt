package com.evelolvetech.momproj.features.mom.persona.data.repositories

import com.evelolvetech.momproj.features.mom.persona.data.datasources.remote.IRemotePersonaDataSource
import com.evelolvetech.momproj.features.mom.persona.data.models.*
import com.evelolvetech.momproj.features.mom.persona.domain.models.*
import com.evelolvetech.momproj.features.mom.persona.domain.repositories.IPersonaRepository

class PersonaRepositoryImpl(
    private val remoteDataSource: IRemotePersonaDataSource
) : IPersonaRepository {

    override suspend fun getPersonaStatus(): Result<PersonaStatusDomainModel> =
        remoteDataSource.getPersonaStatus().map { it.toDomain() }

    override suspend fun updatePersonaField(field: String, value: String): Result<PersonaStatusDomainModel> =
        remoteDataSource.updatePersonaField(field, value).map { it.toDomain() }

    override suspend fun extractFromMessage(message: String): Result<PersonaStatusDomainModel> =
        remoteDataSource.extractFromMessage(message).map { it.toDomain() }

    override suspend fun assignToCluster(): Result<PersonaStatusDomainModel> =
        remoteDataSource.assignToCluster().map { it.toDomain() }

    override suspend fun getMyCircles(): Result<List<CircleDomainModel>> =
        remoteDataSource.getMyCircles().map { list -> list.map { it.toDomain() } }

    override suspend fun getRecommendedCircles(max: Int): Result<List<CircleRecommendationDomainModel>> =
        remoteDataSource.getRecommendedCircles(max).map { list -> list.map { it.toDomain() } }

    override suspend fun joinCircle(circleId: String): Result<CircleDomainModel> =
        remoteDataSource.joinCircle(circleId).map { it.toDomain() }

    override suspend fun leaveCircle(circleId: String): Result<Unit> =
        remoteDataSource.leaveCircle(circleId)
}

private fun PersonaStatusResponseModel.toDomain() = PersonaStatusDomainModel(
    momId = momId, fields = fields.map { PersonaFieldDomainModel(it.field, it.filled, it.currentValue) },
    completedFields = completedFields, totalFields = totalFields,
    completionPercentage = completionPercentage, isComplete = isComplete,
    nextQuestion = nextQuestion, clusterId = clusterId
)

private fun CircleResponseModel.toDomain() = CircleDomainModel(
    id = id, name = name, description = description, memberCount = memberCount,
    maxSize = maxSize, commonInterests = commonInterests, commonPregnancyStages = commonPregnancyStages,
    city = city, status = status, overallScore = qualityMetrics.overallScore, createdAt = createdAt
)

private fun CircleRecommendationModel.toDomain() = CircleRecommendationDomainModel(
    circle = circle.toDomain(), compatibilityScore = compatibilityScore, matchReasons = matchReasons
)
