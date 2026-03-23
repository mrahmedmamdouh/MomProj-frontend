package com.evelolvetech.momproj.features.doctor.dashboard.data.models

import com.evelolvetech.momproj.features.doctor.dashboard.domain.models.DoctorAuthorizationDomainModel
import kotlinx.serialization.Serializable

@Serializable
data class DoctorAuthorizationResponseModel(
    val isAuthorized: Boolean,
    val doctorId: String
)

fun DoctorAuthorizationResponseModel.toDomain(): DoctorAuthorizationDomainModel {
    return DoctorAuthorizationDomainModel(
        isAuthorized = isAuthorized,
        doctorId = doctorId
    )
}