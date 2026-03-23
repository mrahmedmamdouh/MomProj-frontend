package com.evelolvetech.momproj.features.mom.persona.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.mom.persona.data.models.*
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType

class KtorRemotePersonaDataSource(
    private val httpClientProvider: AuthenticatedHttpClientProvider
) : IRemotePersonaDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    override suspend fun getPersonaStatus(): Result<PersonaStatusResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Persona.STATUS}")
            val baseResponse = response.body<BaseResponse<PersonaStatusResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load persona")
        }

    override suspend fun updatePersonaField(field: String, value: String): Result<PersonaStatusResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.Persona.UPDATE}") {
                contentType(ContentType.Application.Json)
                setBody(UpdatePersonaFieldRequestModel(field = field, value = value))
            }
            val baseResponse = response.body<BaseResponse<PersonaStatusResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Update failed")
        }

    override suspend fun extractFromMessage(message: String): Result<PersonaStatusResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.Persona.EXTRACT}") {
                contentType(ContentType.Application.Json)
                setBody(ExtractPersonaRequestModel(message = message))
            }
            val baseResponse = response.body<BaseResponse<PersonaStatusResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Extraction failed")
        }

    override suspend fun assignToCluster(): Result<PersonaStatusResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.Persona.CLUSTER}")
            val baseResponse = response.body<BaseResponse<PersonaStatusResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Clustering failed")
        }

    override suspend fun getMyCircles(): Result<List<CircleResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Circles.MINE}")
            val baseResponse = response.body<BaseResponse<List<CircleResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load circles")
        }

    override suspend fun getRecommendedCircles(max: Int): Result<List<CircleRecommendationModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Circles.RECOMMENDATIONS}?max=$max")
            val baseResponse = response.body<BaseResponse<List<CircleRecommendationModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load recommendations")
        }

    override suspend fun joinCircle(circleId: String): Result<CircleResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.Circles.join(circleId)}")
            val baseResponse = response.body<BaseResponse<CircleResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Join failed")
        }

    override suspend fun leaveCircle(circleId: String): Result<Unit> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.delete("$baseUrl${ApiEndpoints.Circles.leave(circleId)}")
            val baseResponse = response.body<BaseResponse<Unit>>()
            if (!baseResponse.success) throw Exception(baseResponse.message ?: "Leave failed")
        }
}
