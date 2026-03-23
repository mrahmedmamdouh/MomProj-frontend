package com.evelolvetech.momproj.features.mom.sessions.domain.models

data class GroupSessionDomainModel(
    val id: String,
    val doctorId: String,
    val doctorName: String,
    val title: String,
    val description: String,
    val sessionType: String,
    val maxCapacity: Int,
    val currentBookings: Int,
    val availableSpots: Int,
    val scheduledAt: Long,
    val durationMinutes: Int,
    val status: String,
    val meetingUrl: String?,
    val venueName: String?,
    val venueCity: String?,
    val venueAddress: String?,
    val venueType: String?,
    val venueNotes: String?,
    val circleId: String?,
    val targetInterests: List<String>,
    val language: String
)

data class SessionBookingDomainModel(
    val id: String,
    val sessionId: String,
    val momId: String,
    val momName: String,
    val status: String,
    val feedbackRating: Int?,
    val feedbackComment: String?,
    val createdAt: Long
)

data class SessionSummaryDomainModel(
    val totalBookings: Int,
    val completedSessions: Int,
    val upcomingBookings: Int,
    val isEligibleForEcommerce: Boolean,
    val sessionsUntilEcommerce: Int
)
