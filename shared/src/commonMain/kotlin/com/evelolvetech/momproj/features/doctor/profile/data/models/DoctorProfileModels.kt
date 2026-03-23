package com.evelolvetech.momproj.features.doctor.profile.data.models

import kotlinx.serialization.Serializable

@Serializable
data class DoctorProfileUpdateRequest(
    val fullName: String? = null,
    val phone: String? = null,
    val specialization: String? = null,
    val doctorPhotoBase64: String? = null
)
