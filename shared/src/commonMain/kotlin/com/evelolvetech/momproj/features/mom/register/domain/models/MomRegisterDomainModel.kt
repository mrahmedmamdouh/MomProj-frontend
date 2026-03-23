package com.evelolvetech.momproj.features.mom.register.domain.models

import com.evelolvetech.momproj.features.mom.register.presentation.models.MomRegisterUiModel

data class MomRegisterDomainModel(
    val token: String,
    val userId: String,
    val userType: String
)

fun MomRegisterDomainModel.toUiModel(): MomRegisterUiModel {
    return MomRegisterUiModel(
        token = token,
        userId = userId,
        userType = userType
    )
}
