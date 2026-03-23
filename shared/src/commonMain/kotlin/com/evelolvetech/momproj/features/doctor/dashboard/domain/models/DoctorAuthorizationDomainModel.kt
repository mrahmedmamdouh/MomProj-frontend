package com.evelolvetech.momproj.features.doctor.dashboard.domain.models

import com.evelolvetech.momproj.features.doctor.dashboard.presentation.models.DoctorAuthorizationUiModel

data class DoctorAuthorizationDomainModel(
    val isAuthorized: Boolean,
    val doctorId: String
)

fun DoctorAuthorizationDomainModel.toUiModel(): DoctorAuthorizationUiModel {
    return DoctorAuthorizationUiModel(
        isAuthorized = isAuthorized,
        doctorId = doctorId
    )
}