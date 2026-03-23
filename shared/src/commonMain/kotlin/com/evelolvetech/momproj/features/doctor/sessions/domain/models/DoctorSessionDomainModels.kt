package com.evelolvetech.momproj.features.doctor.sessions.domain.models

data class DoctorSessionDomainModel(
    val id: String, val title: String, val description: String,
    val sessionType: String, val maxCapacity: Int, val currentBookings: Int,
    val availableSpots: Int, val scheduledAt: Long, val durationMinutes: Int,
    val status: String, val meetingUrl: String?, val venueName: String?,
    val venueCity: String?, val venueAddress: String?, val venueType: String?,
    val venueNotes: String?,
    val targetInterests: List<String>, val language: String, val createdAt: Long
)

data class DoctorBookingDomainModel(
    val id: String, val sessionId: String, val momId: String, val momName: String,
    val status: String, val attendanceMarked: Boolean,
    val feedbackRating: Int?, val feedbackComment: String?
)

data class AttendanceEntry(
    val bookingId: String, val momName: String, val attended: Boolean
)
