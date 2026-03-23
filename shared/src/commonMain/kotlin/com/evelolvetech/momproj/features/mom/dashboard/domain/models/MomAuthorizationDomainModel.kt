package com.evelolvetech.momproj.features.mom.dashboard.domain.models

import com.evelolvetech.momproj.features.mom.dashboard.presentation.models.MomAuthorizationUiModel

data class MomAuthorizationDomainModel(
    val isAuthorized: Boolean,
    val momId: String
)

fun MomAuthorizationDomainModel.toUiModel(): MomAuthorizationUiModel {
    return MomAuthorizationUiModel(
        isAuthorized = isAuthorized,
        momId = momId
    )
}