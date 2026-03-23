package com.evelolvetech.momproj.features.mom.register.data.models.response

import com.evelolvetech.momproj.features.mom.register.domain.models.MomRegisterDomainModel
import kotlinx.serialization.Serializable

@Serializable
data class MomRegisterResponseModel(
    val token: String,
    val userId: String,
    val userType: String
)

fun MomRegisterResponseModel.toDomain(): MomRegisterDomainModel {
    return MomRegisterDomainModel(
        token = token,
        userId = userId,
        userType = userType
    )
}
