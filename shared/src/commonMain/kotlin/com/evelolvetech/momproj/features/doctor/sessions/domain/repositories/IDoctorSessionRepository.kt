package com.evelolvetech.momproj.features.doctor.sessions.domain.repositories

import com.evelolvetech.momproj.features.doctor.sessions.domain.models.*

interface IDoctorSessionRepository {
    suspend fun getMySessions(): Result<List<DoctorSessionDomainModel>>
    suspend fun createSession(
        title: String, description: String, sessionType: String,
        maxCapacity: Int, scheduledAt: Long, durationMinutes: Int,
        meetingUrl: String?, venueName: String?, venueAddress: String?,
        venueCity: String?, venueType: String?, venueNotes: String?,
        targetInterests: List<String>,
        targetPregnancyStages: List<String>, language: String
    ): Result<DoctorSessionDomainModel>
    suspend fun getSessionBookings(sessionId: String): Result<List<DoctorBookingDomainModel>>
    suspend fun completeSession(sessionId: String, attendanceRecords: List<AttendanceEntry>): Result<Unit>
    suspend fun cancelSession(sessionId: String): Result<Unit>
}
