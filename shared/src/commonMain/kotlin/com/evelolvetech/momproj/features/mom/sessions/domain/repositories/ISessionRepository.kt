package com.evelolvetech.momproj.features.mom.sessions.domain.repositories

import com.evelolvetech.momproj.features.mom.sessions.domain.models.*

interface ISessionRepository {
    suspend fun getUpcomingSessions(city: String? = null, page: Int = 0, size: Int = 20): Result<List<GroupSessionDomainModel>>
    suspend fun getSessionById(id: String): Result<GroupSessionDomainModel>
    suspend fun searchSessions(query: String): Result<List<GroupSessionDomainModel>>
    suspend fun bookSession(sessionId: String): Result<SessionBookingDomainModel>
    suspend fun cancelBooking(bookingId: String): Result<Unit>
    suspend fun getMyBookings(page: Int = 0, size: Int = 20): Result<List<SessionBookingDomainModel>>
    suspend fun getMySessionSummary(): Result<SessionSummaryDomainModel>
    suspend fun submitFeedback(bookingId: String, rating: Int, comment: String): Result<SessionBookingDomainModel>
}
