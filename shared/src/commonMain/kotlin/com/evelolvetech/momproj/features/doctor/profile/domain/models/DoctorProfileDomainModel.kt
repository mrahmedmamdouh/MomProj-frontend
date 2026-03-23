package com.evelolvetech.momproj.features.doctor.profile.domain.models

import com.evelolvetech.momproj.features.doctor.profile.presentation.models.DoctorProfileUiModel

data class DoctorProfileDomainModel(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val specialization: String,
    val photoUrl: String? = null,
    val nidFront: String? = null,
    val nidBack: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

fun DoctorProfileDomainModel.toUiModel(): DoctorProfileUiModel {
    return DoctorProfileUiModel(
        id = id,
        name = name,
        email = email,
        phone = phone,
        specialization = specialization,
        photoUrl = photoUrl,
        nidFront = nidFront,
        nidBack = nidBack,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}