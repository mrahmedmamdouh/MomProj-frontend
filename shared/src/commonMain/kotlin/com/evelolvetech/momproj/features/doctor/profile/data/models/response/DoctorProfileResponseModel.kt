package com.evelolvetech.momproj.features.doctor.profile.data.models.response

import com.evelolvetech.momproj.features.doctor.profile.domain.models.DoctorProfileDomainModel
import com.evelolvetech.momproj.features.doctor.shared.domain.entities.Doctor
import kotlinx.serialization.Serializable

@Serializable
data class DoctorProfileResponseModel(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val specialization: String,
    val photoUrl: String? = null,
    val nidFront: String? = null,
    val nidBack: String? = null,
    val createdAt: Long,
    val updatedAt: Long? = null
)

fun DoctorProfileResponseModel.toDomain(): DoctorProfileDomainModel {
    return DoctorProfileDomainModel(
        id = id,
        name = name,
        email = email,
        phone = phone,
        specialization = specialization,
        photoUrl = photoUrl,
        nidFront = nidFront,
        nidBack = nidBack,
        createdAt = createdAt,
        updatedAt = updatedAt ?: createdAt
    )
}

fun DoctorProfileResponseModel.toEntity(): Doctor {
    return Doctor(
        id = id,
        fullName = name,
        email = email,
        phone = phone,
        specialization = specialization,
        photoUrl = photoUrl,
        nidFront = nidFront,
        nidBack = nidBack,
        createdAt = createdAt,
        updatedAt = updatedAt ?: createdAt
    )
}