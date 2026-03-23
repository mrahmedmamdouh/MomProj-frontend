package com.evelolvetech.momproj.features.doctor.sessions.data.repositories

import com.evelolvetech.momproj.features.doctor.sessions.data.datasources.remote.IRemoteDoctorSessionDataSource
import com.evelolvetech.momproj.features.doctor.sessions.data.models.*
import com.evelolvetech.momproj.features.doctor.sessions.domain.models.*
import com.evelolvetech.momproj.features.doctor.sessions.domain.repositories.IDoctorSessionRepository

class DoctorSessionRepositoryImpl(
    private val remoteDataSource: IRemoteDoctorSessionDataSource
) : IDoctorSessionRepository {

    override suspend fun getMySessions() =
        remoteDataSource.getMySessions().map { list -> list.map { it.toDomain() } }

    override suspend fun createSession(
        title: String, description: String, sessionType: String,
        maxCapacity: Int, scheduledAt: Long, durationMinutes: Int,
        meetingUrl: String?, venueName: String?, venueAddress: String?,
        venueCity: String?, venueType: String?, venueNotes: String?,
        targetInterests: List<String>,
        targetPregnancyStages: List<String>, language: String
    ): Result<DoctorSessionDomainModel> {
        val venue = if (sessionType == "PHYSICAL_MEETING" && venueName != null && venueCity != null) {
            CreateVenueRequestModel(
                name = venueName, address = venueAddress ?: "", city = venueCity,
                venueType = venueType ?: "CAFE", notes = venueNotes ?: ""
            )
        } else null

        val request = CreateSessionRequestModel(
            title = title, description = description, sessionType = sessionType,
            maxCapacity = maxCapacity, scheduledAt = scheduledAt,
            durationMinutes = durationMinutes, meetingUrl = meetingUrl,
            venue = venue, targetInterests = targetInterests,
            targetPregnancyStages = targetPregnancyStages, language = language
        )
        return remoteDataSource.createSession(request).map { it.toDomain() }
    }

    override suspend fun getSessionBookings(sessionId: String) =
        remoteDataSource.getSessionBookings(sessionId).map { list -> list.map { it.toDomain() } }

    override suspend fun completeSession(sessionId: String, attendanceRecords: List<AttendanceEntry>): Result<Unit> {
        val request = CompleteSessionRequestModel(
            attendanceRecords = attendanceRecords.map { AttendanceRecordModel(it.bookingId, it.attended) }
        )
        return remoteDataSource.completeSession(sessionId, request)
    }

    override suspend fun cancelSession(sessionId: String) =
        remoteDataSource.cancelSession(sessionId)
}

private fun DoctorSessionResponseModel.toDomain() = DoctorSessionDomainModel(
    id = id, title = title, description = description, sessionType = sessionType,
    maxCapacity = maxCapacity, currentBookings = currentBookings,
    availableSpots = availableSpots, scheduledAt = scheduledAt,
    durationMinutes = durationMinutes, status = status, meetingUrl = meetingUrl,
    venueName = venue?.name, venueCity = venue?.city, venueAddress = venue?.address,
    venueType = venue?.venueType, venueNotes = venue?.notes,
    targetInterests = targetInterests, language = language, createdAt = createdAt
)

private fun DoctorBookingResponseModel.toDomain() = DoctorBookingDomainModel(
    id = id, sessionId = sessionId, momId = momId, momName = momName,
    status = status, attendanceMarked = attendanceMarked,
    feedbackRating = feedbackRating, feedbackComment = feedbackComment
)
