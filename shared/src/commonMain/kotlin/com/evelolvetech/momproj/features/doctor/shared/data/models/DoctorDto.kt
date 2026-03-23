package com.evelolvetech.momproj.features.doctor.shared.data.models

import kotlinx.serialization.Serializable

@Serializable
data class DoctorDto(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val specialization: String,
    val photoUrl: String? = null,
    val nidFront: String? = null,
    val nidBack: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class DoctorRegistrationRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String,
    val specialization: String,
    val doctorPhotoBase64: String,
    val nidFrontPhotoBase64: String,
    val nidBackPhotoBase64: String
)

@Serializable
data class DoctorPasswordChangeRequest(
    val currentPassword: String,
    val newPassword: String
)
