package com.evelolvetech.momproj.features.mom.register.presentation.models

data class MomRegisterUiModel(
    val token: String,
    val refreshToken: String = "",
    val userId: String,
    val userType: String
)
