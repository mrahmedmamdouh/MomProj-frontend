package com.evelolvetech.momproj.features.doctor.register.data.models.response

import com.evelolvetech.momproj.features.doctor.register.domain.models.DoctorRegisterDomainModel
import kotlinx.serialization.Serializable

@Serializable
data class DoctorRegisterResponseModel(
    val token: String,
    val refreshToken: String = "",
    val userId: String,
    val userType: String,
    val expiresIn: Long = 0,
    val refreshExpiresIn: Long = 0
)

fun DoctorRegisterResponseModel.toDomain(): DoctorRegisterDomainModel {
    return DoctorRegisterDomainModel(
        token = token,
        refreshToken = refreshToken,
        userId = userId,
        userType = userType
    )
}
