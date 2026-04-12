package com.evelolvetech.momproj.features.doctor.register.presentation.models

data class DoctorRegisterUiModel(
    val token: String,
    val refreshToken: String = "",
    val userId: String,
    val userType: String
)
