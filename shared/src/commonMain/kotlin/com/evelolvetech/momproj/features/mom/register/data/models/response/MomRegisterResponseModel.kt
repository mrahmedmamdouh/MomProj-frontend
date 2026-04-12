package com.evelolvetech.momproj.features.mom.register.data.models.response

import com.evelolvetech.momproj.features.mom.register.domain.models.MomRegisterDomainModel
import kotlinx.serialization.Serializable

@Serializable
data class MomRegisterResponseModel(
    val token: String,
    val refreshToken: String = "",
    val userId: String,
    val userType: String,
    val expiresIn: Long = 0,
    val refreshExpiresIn: Long = 0
)

fun MomRegisterResponseModel.toDomain(): MomRegisterDomainModel {
    return MomRegisterDomainModel(
        token = token,
        refreshToken = refreshToken,
        userId = userId,
        userType = userType
    )
}
