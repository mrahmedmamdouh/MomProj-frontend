package com.evelolvetech.momproj.features.mom.streaming.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.mom.streaming.data.models.*
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import io.ktor.client.call.body
import io.ktor.client.request.*

interface IRemoteStreamingDataSource {
    suspend fun doctorStartSession(sessionId: String): Result<RoomTokenResponseModel>
    suspend fun doctorEndSession(sessionId: String): Result<Unit>
    suspend fun momJoinSession(sessionId: String): Result<RoomTokenResponseModel>
    suspend fun getRoomInfo(sessionId: String): Result<RoomInfoResponseModel>
}

class KtorRemoteStreamingDataSource(
    private val httpClientProvider: AuthenticatedHttpClientProvider
) : IRemoteStreamingDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    override suspend fun doctorStartSession(sessionId: String): Result<RoomTokenResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.Streaming.doctorStart(sessionId)}")
            val baseResponse = response.body<BaseResponse<RoomTokenResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to start session")
        }

    override suspend fun doctorEndSession(sessionId: String): Result<Unit> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.Streaming.doctorEnd(sessionId)}")
            val baseResponse = response.body<BaseResponse<Unit>>()
            if (!baseResponse.success) throw Exception(baseResponse.message ?: "Failed to end session")
        }

    override suspend fun momJoinSession(sessionId: String): Result<RoomTokenResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.Streaming.momJoin(sessionId)}")
            val baseResponse = response.body<BaseResponse<RoomTokenResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to join session")
        }

    override suspend fun getRoomInfo(sessionId: String): Result<RoomInfoResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Streaming.roomInfo(sessionId)}")
            val baseResponse = response.body<BaseResponse<RoomInfoResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to get room info")
        }
}
