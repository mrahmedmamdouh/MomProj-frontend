package com.evelolvetech.momproj.features.doctor.register.domain.models

import com.evelolvetech.momproj.features.doctor.register.presentation.models.DoctorRegisterUiModel

data class  DoctorRegisterDomainModel(
    val token: String,
    val userId: String,
    val userType: String
)

fun DoctorRegisterDomainModel.toUiModel(): DoctorRegisterUiModel {
    return DoctorRegisterUiModel(
        token = token,
        userId = userId,
        userType = userType
    )
}
