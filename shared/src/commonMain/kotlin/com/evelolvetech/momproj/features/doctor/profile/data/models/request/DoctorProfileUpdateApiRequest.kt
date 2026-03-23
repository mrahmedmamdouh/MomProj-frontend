package com.evelolvetech.momproj.features.doctor.profile.data.models.request

import kotlinx.serialization.Serializable

@Serializable
data class DoctorProfileUpdateApiRequest(
    val fullName: String,
    val phone: String,
    val specialization: String
)
