package com.evelolvetech.momproj.features.mom.persona.data.datasources.remote

import com.evelolvetech.momproj.features.mom.persona.data.models.*

interface IRemotePersonaDataSource {
    suspend fun getPersonaStatus(): Result<PersonaStatusResponseModel>
    suspend fun updatePersonaField(field: String, value: String): Result<PersonaStatusResponseModel>
    suspend fun extractFromMessage(message: String): Result<PersonaStatusResponseModel>
    suspend fun assignToCluster(): Result<PersonaStatusResponseModel>
    suspend fun getMyCircles(): Result<List<CircleResponseModel>>
    suspend fun getRecommendedCircles(max: Int = 5): Result<List<CircleRecommendationModel>>
    suspend fun joinCircle(circleId: String): Result<CircleResponseModel>
    suspend fun leaveCircle(circleId: String): Result<Unit>
}
