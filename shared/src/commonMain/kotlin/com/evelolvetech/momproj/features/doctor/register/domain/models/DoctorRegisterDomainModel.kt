package com.evelolvetech.momproj.features.doctor.register.domain.models

import com.evelolvetech.momproj.features.doctor.register.presentation.models.DoctorRegisterUiModel

data class  DoctorRegisterDomainModel(
    val token: String,
    val refreshToken: String = "",
    val userId: String,
    val userType: String
)

fun DoctorRegisterDomainModel.toUiModel(): DoctorRegisterUiModel {
    return DoctorRegisterUiModel(
        token = token,
        refreshToken = refreshToken,
        userId = userId,
        userType = userType
    )
}
