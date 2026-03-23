package com.evelolvetech.momproj.features.mom.register.data.models

import kotlinx.serialization.Serializable

@Serializable
data class MomRegistrationRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String,
    val maritalStatus: String,
    val momPhotoBase64: String,
    val nidFrontPhotoBase64: String,
    val nidBackPhotoBase64: String
)

@Serializable
data class MomLoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class MomPasswordChangeRequest(
    val currentPassword: String,
    val newPassword: String
)
