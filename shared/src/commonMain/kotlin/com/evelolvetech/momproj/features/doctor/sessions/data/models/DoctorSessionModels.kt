package com.evelolvetech.momproj.features.doctor.sessions.data.models

import kotlinx.serialization.Serializable

@Serializable
data class DoctorSessionResponseModel(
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
    val venue: DoctorSessionVenueModel? = null,
    val circleId: String? = null,
    val targetInterests: List<String> = emptyList(),
    val targetPregnancyStages: List<String> = emptyList(),
    val language: String = "ar",
    val createdAt: Long = 0
)

@Serializable
data class DoctorSessionVenueModel(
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
data class DoctorBookingResponseModel(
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
data class CreateSessionRequestModel(
    val title: String,
    val description: String,
    val sessionType: String,
    val maxCapacity: Int = 7,
    val scheduledAt: Long,
    val durationMinutes: Int = 60,
    val meetingUrl: String? = null,
    val venue: CreateVenueRequestModel? = null,
    val targetInterests: List<String> = emptyList(),
    val targetPregnancyStages: List<String> = emptyList(),
    val language: String = "ar"
)

@Serializable
data class CreateVenueRequestModel(
    val name: String,
    val address: String,
    val city: String,
    val country: String = "EG",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val venueType: String = "CAFE",
    val notes: String = ""
)

@Serializable
data class CompleteSessionRequestModel(
    val attendanceRecords: List<AttendanceRecordModel>
)

@Serializable
data class AttendanceRecordModel(
    val bookingId: String,
    val attended: Boolean
)
