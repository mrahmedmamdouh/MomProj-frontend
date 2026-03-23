package com.evelolvetech.momproj.features.mom.shared.data.models

import kotlinx.serialization.Serializable

@Serializable
data class MomDto(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val maritalStatus: String,
    val photoUrl: String? = null,
    val nidFront: String? = null,
    val nidBack: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
