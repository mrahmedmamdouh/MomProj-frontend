package com.evelolvetech.momproj.features.doctor.shared.domain.entities

data class Doctor(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val specialization: String,
    val photoUrl: String? = null,
    val nidFront: String? = null,
    val nidBack: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

enum class Specialization {
    GENERAL_MEDICINE,
    PEDIATRICS,
    GYNECOLOGY,
    CARDIOLOGY,
    ORTHOPEDICS,
    DERMATOLOGY,
    PSYCHIATRY,
    EMERGENCY_MEDICINE,
    FAMILY_MEDICINE,
    INTERNAL_MEDICINE
}
