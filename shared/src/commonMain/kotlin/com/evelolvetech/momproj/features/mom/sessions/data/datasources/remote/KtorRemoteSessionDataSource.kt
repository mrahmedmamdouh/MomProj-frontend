package com.evelolvetech.momproj.features.mom.sessions.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.mom.sessions.data.models.*
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType

class KtorRemoteSessionDataSource(
    private val httpClientProvider: AuthenticatedHttpClientProvider
) : IRemoteSessionDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    override suspend fun getUpcomingSessions(city: String?, page: Int, size: Int): Result<List<GroupSessionResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val url = if (city != null) {
                "$baseUrl${ApiEndpoints.GroupSessions.upcomingByCity(city)}&page=$page&size=$size"
            } else {
                "$baseUrl${ApiEndpoints.GroupSessions.UPCOMING}?page=$page&size=$size"
            }
            val response = client.get(url)
            val baseResponse = response.body<BaseResponse<List<GroupSessionResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load sessions")
        }

    override suspend fun getSessionById(id: String): Result<GroupSessionResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.GroupSessions.byId(id)}")
            val baseResponse = response.body<BaseResponse<GroupSessionResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Session not found")
        }

    override suspend fun searchSessions(query: String, page: Int, size: Int): Result<List<GroupSessionResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.GroupSessions.SEARCH}?q=$query&page=$page&size=$size")
            val baseResponse = response.body<BaseResponse<List<GroupSessionResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Search failed")
        }

    override suspend fun bookSession(sessionId: String): Result<SessionBookingResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.GroupSessions.BOOK}") {
                contentType(ContentType.Application.Json)
                setBody(BookSessionRequestModel(sessionId = sessionId))
            }
            val baseResponse = response.body<BaseResponse<SessionBookingResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Booking failed")
        }

    override suspend fun cancelBooking(bookingId: String): Result<Unit> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.delete("$baseUrl${ApiEndpoints.GroupSessions.cancelBooking(bookingId)}")
            val baseResponse = response.body<BaseResponse<Unit>>()
            if (!baseResponse.success) throw Exception(baseResponse.message ?: "Cancel failed")
        }

    override suspend fun getMyBookings(page: Int, size: Int): Result<List<SessionBookingResponseModel>> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.GroupSessions.MY_BOOKINGS}?page=$page&size=$size")
            val baseResponse = response.body<BaseResponse<List<SessionBookingResponseModel>>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load bookings")
        }

    override suspend fun getMySessionSummary(): Result<MomSessionSummaryModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.GroupSessions.MY_SUMMARY}")
            val baseResponse = response.body<BaseResponse<MomSessionSummaryModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Failed to load summary")
        }

    override suspend fun submitFeedback(bookingId: String, rating: Int, comment: String): Result<SessionBookingResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.post("$baseUrl${ApiEndpoints.GroupSessions.bookingFeedback(bookingId)}") {
                contentType(ContentType.Application.Json)
                setBody(SessionFeedbackRequestModel(rating = rating, comment = comment))
            }
            val baseResponse = response.body<BaseResponse<SessionBookingResponseModel>>()
            if (baseResponse.success && baseResponse.data != null) baseResponse.data
            else throw Exception(baseResponse.message ?: "Feedback failed")
        }
}
