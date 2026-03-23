package com.evelolvetech.momproj.features.mom.sessions.data.repositories

import com.evelolvetech.momproj.features.mom.sessions.data.datasources.remote.IRemoteSessionDataSource
import com.evelolvetech.momproj.features.mom.sessions.data.models.GroupSessionResponseModel
import com.evelolvetech.momproj.features.mom.sessions.data.models.MomSessionSummaryModel
import com.evelolvetech.momproj.features.mom.sessions.data.models.SessionBookingResponseModel
import com.evelolvetech.momproj.features.mom.sessions.domain.models.*
import com.evelolvetech.momproj.features.mom.sessions.domain.repositories.ISessionRepository

class SessionRepositoryImpl(
    private val remoteDataSource: IRemoteSessionDataSource
) : ISessionRepository {

    override suspend fun getUpcomingSessions(city: String?, page: Int, size: Int): Result<List<GroupSessionDomainModel>> =
        remoteDataSource.getUpcomingSessions(city, page, size).map { list -> list.map { it.toDomain() } }

    override suspend fun getSessionById(id: String): Result<GroupSessionDomainModel> =
        remoteDataSource.getSessionById(id).map { it.toDomain() }

    override suspend fun searchSessions(query: String): Result<List<GroupSessionDomainModel>> =
        remoteDataSource.searchSessions(query).map { list -> list.map { it.toDomain() } }

    override suspend fun bookSession(sessionId: String): Result<SessionBookingDomainModel> =
        remoteDataSource.bookSession(sessionId).map { it.toDomain() }

    override suspend fun cancelBooking(bookingId: String): Result<Unit> =
        remoteDataSource.cancelBooking(bookingId)

    override suspend fun getMyBookings(page: Int, size: Int): Result<List<SessionBookingDomainModel>> =
        remoteDataSource.getMyBookings(page, size).map { list -> list.map { it.toDomain() } }

    override suspend fun getMySessionSummary(): Result<SessionSummaryDomainModel> =
        remoteDataSource.getMySessionSummary().map { it.toDomain() }

    override suspend fun submitFeedback(bookingId: String, rating: Int, comment: String): Result<SessionBookingDomainModel> =
        remoteDataSource.submitFeedback(bookingId, rating, comment).map { it.toDomain() }
}

private fun GroupSessionResponseModel.toDomain() = GroupSessionDomainModel(
    id = id, doctorId = doctorId, doctorName = doctorName, title = title,
    description = description, sessionType = sessionType, maxCapacity = maxCapacity,
    currentBookings = currentBookings, availableSpots = availableSpots,
    scheduledAt = scheduledAt, durationMinutes = durationMinutes, status = status,
    meetingUrl = meetingUrl, venueName = venue?.name, venueCity = venue?.city,
    venueAddress = venue?.address, venueType = venue?.venueType, venueNotes = venue?.notes,
    circleId = circleId,
    targetInterests = targetInterests, language = language
)

private fun SessionBookingResponseModel.toDomain() = SessionBookingDomainModel(
    id = id, sessionId = sessionId, momId = momId, momName = momName,
    status = status, feedbackRating = feedbackRating, feedbackComment = feedbackComment,
    createdAt = createdAt
)

private fun MomSessionSummaryModel.toDomain() = SessionSummaryDomainModel(
    totalBookings = totalBookings, completedSessions = completedSessions,
    upcomingBookings = upcomingBookings, isEligibleForEcommerce = isEligibleForEcommerce,
    sessionsUntilEcommerce = sessionsUntilEcommerce
)
