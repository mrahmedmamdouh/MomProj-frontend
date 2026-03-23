package com.evelolvetech.momproj.features.auth.shared.data.models

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String = "",
    val email: String = "",
    val authUid: String = "",
    val userType: String = "",
    val createdAt: String = ""
)
