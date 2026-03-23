package com.evelolvetech.momproj.features.mom.sessions.data.models

import kotlinx.serialization.Serializable

@Serializable
data class GroupSessionResponseModel(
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
    val meetingUrl: String? = null,
    val venue: SessionVenueModel? = null,
    val circleId: String? = null,
    val targetInterests: List<String> = emptyList(),
    val targetPregnancyStages: List<String> = emptyList(),
    val language: String = "ar",
    val createdAt: Long = 0
)

@Serializable
data class SessionVenueModel(
    val name: String,
    val address: String,
    val city: String,
    val country: String = "EG",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val venueType: String = "PUBLIC",
    val notes: String = ""
)

@Serializable
data class SessionBookingResponseModel(
    val id: String,
    val sessionId: String,
    val momId: String,
    val momName: String,
    val status: String,
    val attendanceMarked: Boolean = false,
    val feedbackRating: Int? = null,
    val feedbackComment: String? = null,
    val createdAt: Long = 0
)

@Serializable
data class MomSessionSummaryModel(
    val totalBookings: Int,
    val completedSessions: Int,
    val upcomingBookings: Int,
    val isEligibleForEcommerce: Boolean,
    val sessionsUntilEcommerce: Int
)

@Serializable
data class BookSessionRequestModel(
    val sessionId: String
)

@Serializable
data class SessionFeedbackRequestModel(
    val rating: Int,
    val comment: String = ""
)
