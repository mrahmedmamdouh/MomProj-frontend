package com.evelolvetech.momproj.features.doctor.register.domain.entities

data class Doctor(
    val id: String,
    val authUid: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val specialization: String,
    val isAuthorized: Boolean,
    val photoUrl: String,
    val nidFrontPhotoUrl: String,
    val nidBackPhotoUrl: String,
    val rating: Double,
    val createdAt: String
)
