package com.evelolvetech.momproj.features.mom.profile.data.models.response

import com.evelolvetech.momproj.features.mom.profile.domain.models.MomProfileDomainModel
import com.evelolvetech.momproj.features.mom.shared.domain.entities.Mom
import com.evelolvetech.momproj.features.mom.shared.domain.entities.MaritalStatus
import kotlinx.serialization.Serializable

@Serializable
data class MomProfileResponseModel(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val maritalStatus: String,
    val photoUrl: String? = null,
    val nidFront: String? = null,
    val nidBack: String? = null,
    val createdAt: Long,
    val updatedAt: Long? = null
)

fun MomProfileResponseModel.toDomain(): MomProfileDomainModel {
    return MomProfileDomainModel(
        id = id,
        fullName = fullName,
        email = email,
        phone = phone,
        maritalStatus = maritalStatus,
        photoUrl = photoUrl,
        nidFront = nidFront,
        nidBack = nidBack,
        createdAt = createdAt,
        updatedAt = updatedAt ?: createdAt
    )
}

fun MomProfileResponseModel.toEntity(): Mom {
    return Mom(
        id = id,
        fullName = fullName,
        email = email,
        phone = phone,
        maritalStatus = when (maritalStatus.uppercase()) {
            "SINGLE" -> MaritalStatus.SINGLE
            "MARRIED" -> MaritalStatus.MARRIED
            "DIVORCED" -> MaritalStatus.DIVORCED
            "WIDOWED" -> MaritalStatus.WIDOWED
            else -> MaritalStatus.SINGLE
        },
        photoUrl = photoUrl,
        nidFront = nidFront,
        nidBack = nidBack,
        createdAt = createdAt,
        updatedAt = updatedAt ?: createdAt
    )
}
