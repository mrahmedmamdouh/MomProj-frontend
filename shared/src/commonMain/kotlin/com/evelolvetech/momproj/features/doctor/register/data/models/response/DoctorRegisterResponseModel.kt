package com.evelolvetech.momproj.features.doctor.register.data.models.response

import com.evelolvetech.momproj.features.doctor.register.domain.models.DoctorRegisterDomainModel
import kotlinx.serialization.Serializable

@Serializable
data class DoctorRegisterResponseModel(
    val token: String,
    val userId: String,
    val userType: String
)

fun DoctorRegisterResponseModel.toDomain(): DoctorRegisterDomainModel {
    return DoctorRegisterDomainModel(
        token = token,
        userId = userId,
        userType = userType
    )
}
