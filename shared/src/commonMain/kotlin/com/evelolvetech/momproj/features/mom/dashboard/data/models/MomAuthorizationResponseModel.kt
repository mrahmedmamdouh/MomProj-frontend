package com.evelolvetech.momproj.features.mom.dashboard.data.models

import com.evelolvetech.momproj.features.mom.dashboard.domain.models.MomAuthorizationDomainModel
import kotlinx.serialization.Serializable

@Serializable
data class MomAuthorizationResponseModel(
    val isAuthorized: Boolean,
    val momId: String
)

fun MomAuthorizationResponseModel.toDomain(): MomAuthorizationDomainModel {
    return MomAuthorizationDomainModel(
        isAuthorized = isAuthorized,
        momId = momId
    )
}