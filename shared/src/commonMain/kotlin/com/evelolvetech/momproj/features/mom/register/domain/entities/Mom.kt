package com.evelolvetech.momproj.features.mom.register.domain.entities

data class Mom(
    val id: String,
    val authUid: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val maritalStatus: String,
    val profilePhotoUrl: String,
    val nidFrontPhotoUrl: String,
    val nidBackPhotoUrl: String,
    val isVerified: Boolean,
    val createdAt: String
)
