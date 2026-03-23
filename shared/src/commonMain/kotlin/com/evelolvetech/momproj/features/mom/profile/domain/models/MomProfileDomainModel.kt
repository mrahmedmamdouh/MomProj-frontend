package com.evelolvetech.momproj.features.mom.profile.domain.models

import com.evelolvetech.momproj.features.mom.profile.presentation.models.MomProfileUiModel

data class MomProfileDomainModel(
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

fun MomProfileDomainModel.toUiModel(): MomProfileUiModel {
    return MomProfileUiModel(
        id = id,
        fullName = fullName,
        email = email,
        phone = phone,
        maritalStatus = maritalStatus,
        photoUrl = photoUrl,
        nidFront = nidFront,
        nidBack = nidBack,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
