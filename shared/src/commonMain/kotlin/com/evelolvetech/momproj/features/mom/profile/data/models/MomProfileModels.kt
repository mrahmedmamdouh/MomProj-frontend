package com.evelolvetech.momproj.features.mom.profile.data.models

import kotlinx.serialization.Serializable

@Serializable
data class MomProfileUpdateRequest(
    val fullName: String? = null,
    val phone: String? = null,
    val maritalStatus: String? = null,
    val momPhotoBase64: String? = null
)
