package com.evelolvetech.momproj.features.mom.profile.data.models.request

import kotlinx.serialization.Serializable

@Serializable
data class MomProfileUpdateApiRequest(
    val fullName: String,
    val phone: String,
    val maritalStatus: String
)
