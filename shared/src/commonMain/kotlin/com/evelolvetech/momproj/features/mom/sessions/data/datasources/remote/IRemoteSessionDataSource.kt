package com.evelolvetech.momproj.features.mom.sessions.data.datasources.remote

import com.evelolvetech.momproj.features.mom.sessions.data.models.*

interface IRemoteSessionDataSource {
    suspend fun getUpcomingSessions(city: String? = null, page: Int = 0, size: Int = 20): Result<List<GroupSessionResponseModel>>
    suspend fun getSessionById(id: String): Result<GroupSessionResponseModel>
    suspend fun searchSessions(query: String, page: Int = 0, size: Int = 20): Result<List<GroupSessionResponseModel>>
    suspend fun bookSession(sessionId: String): Result<SessionBookingResponseModel>
    suspend fun cancelBooking(bookingId: String): Result<Unit>
    suspend fun getMyBookings(page: Int = 0, size: Int = 20): Result<List<SessionBookingResponseModel>>
    suspend fun getMySessionSummary(): Result<MomSessionSummaryModel>
    suspend fun submitFeedback(bookingId: String, rating: Int, comment: String): Result<SessionBookingResponseModel>
}
