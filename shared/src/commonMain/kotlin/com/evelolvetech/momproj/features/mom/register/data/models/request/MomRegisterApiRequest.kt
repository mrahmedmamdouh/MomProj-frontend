package com.evelolvetech.momproj.features.mom.register.data.models.request

import kotlinx.serialization.Serializable

@Serializable
data class MomRegisterApiRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String,
    val maritalStatus: String,
    val profilePhotoUrl: String,
    val nidFrontPhotoUrl: String,
    val nidBackPhotoUrl: String
)
