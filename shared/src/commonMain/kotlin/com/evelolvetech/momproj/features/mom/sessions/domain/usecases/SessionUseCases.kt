package com.evelolvetech.momproj.features.mom.sessions.domain.usecases

import com.evelolvetech.momproj.features.mom.sessions.domain.models.*
import com.evelolvetech.momproj.features.mom.sessions.domain.repositories.ISessionRepository

class GetUpcomingSessionsUseCase(private val repository: ISessionRepository) {
    suspend fun execute(city: String? = null, page: Int = 0): Result<List<GroupSessionDomainModel>> =
        repository.getUpcomingSessions(city, page)
}

class GetSessionByIdUseCase(private val repository: ISessionRepository) {
    suspend fun execute(id: String): Result<GroupSessionDomainModel> =
        repository.getSessionById(id)
}

class SearchSessionsUseCase(private val repository: ISessionRepository) {
    suspend fun execute(query: String): Result<List<GroupSessionDomainModel>> =
        repository.searchSessions(query)
}

class BookSessionUseCase(private val repository: ISessionRepository) {
    suspend fun execute(sessionId: String): Result<SessionBookingDomainModel> =
        repository.bookSession(sessionId)
}

class CancelBookingUseCase(private val repository: ISessionRepository) {
    suspend fun execute(bookingId: String): Result<Unit> =
        repository.cancelBooking(bookingId)
}

class GetMyBookingsUseCase(private val repository: ISessionRepository) {
    suspend fun execute(page: Int = 0): Result<List<SessionBookingDomainModel>> =
        repository.getMyBookings(page)
}

class GetSessionSummaryUseCase(private val repository: ISessionRepository) {
    suspend fun execute(): Result<SessionSummaryDomainModel> =
        repository.getMySessionSummary()
}

class SubmitSessionFeedbackUseCase(private val repository: ISessionRepository) {
    suspend fun execute(bookingId: String, rating: Int, comment: String): Result<SessionBookingDomainModel> =
        repository.submitFeedback(bookingId, rating, comment)
}
