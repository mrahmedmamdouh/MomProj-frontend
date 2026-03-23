package com.evelolvetech.momproj.features.doctor.profile.presentation.models

data class DoctorProfileUiModel(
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