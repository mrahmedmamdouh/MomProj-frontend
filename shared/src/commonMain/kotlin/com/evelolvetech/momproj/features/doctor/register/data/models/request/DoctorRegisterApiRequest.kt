package com.evelolvetech.momproj.features.doctor.register.data.models.request

import kotlinx.serialization.Serializable

@Serializable
data class DoctorRegisterApiRequest(
    val name: String,
    val email: String,
    val password: String,
    val phone: String,
    val specialization: String,
    val doctorPhotoUrl: String,
    val nidFrontPhotoUrl: String,
    val nidBackPhotoUrl: String
)
