package com.evelolvetech.momproj.features.doctor.sessions.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.doctor.sessions.data.models.*
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType

interface IRemoteDoctorSessionDataSource {
    suspend fun getMySessions(): Result<List<DoctorSessionResponseModel>>
    suspend fun createSession(request: CreateSessionRequestModel): Result<DoctorSessionResponseModel>
    suspend fun getSessionBookings(sessionId: String): Result<List<DoctorBookingResponseModel>>
    suspend fun completeSession(sessionId: String, request: CompleteSessionRequestModel): Result<Unit>
    suspend fun cancelSession(sessionId: String): Result<Unit>
}

class KtorRemoteDoctorSessionDataSource(
    private val httpClientProvider: AuthenticatedHttpClientProvider
) : IRemoteDoctorSessionDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    override suspend fun getMySessions(): Result<List<DoctorSessionResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.DoctorSessions.MY_SESSIONS}")
            val baseResponse = response.body<BaseResponse<List<DoctorSessionResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load sessions")
        }

    override suspend fun createSession(request: CreateSessionRequestModel): Result<DoctorSessionResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.DoctorSessions.CREATE}") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            val baseResponse = response.body<BaseResponse<DoctorSessionResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Session creation failed")
        }

    override suspend fun getSessionBookings(sessionId: String): Result<List<DoctorBookingResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.DoctorSessions.bookings(sessionId)}")
            val baseResponse = response.body<BaseResponse<List<DoctorBookingResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load bookings")
        }

    override suspend fun completeSession(sessionId: String, request: CompleteSessionRequestModel): Result<Unit> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.DoctorSessions.complete(sessionId)}") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            val baseResponse = response.body<BaseResponse<Unit>>()
            if (!baseResponse.success) throw Exception(baseResponse.message ?: "Complete failed")
        }

    override suspend fun cancelSession(sessionId: String): Result<Unit> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.delete("$baseUrl${ApiEndpoints.DoctorSessions.cancel(sessionId)}")
            val baseResponse = response.body<BaseResponse<Unit>>()
            if (!baseResponse.success) throw Exception(baseResponse.message ?: "Cancel failed")
        }
}
