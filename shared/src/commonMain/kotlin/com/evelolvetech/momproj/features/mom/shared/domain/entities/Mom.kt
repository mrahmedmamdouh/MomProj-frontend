package com.evelolvetech.momproj.features.mom.shared.domain.entities

data class Mom(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val maritalStatus: MaritalStatus,
    val photoUrl: String? = null,
    val nidFront: String? = null,
    val nidBack: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

enum class MaritalStatus {
    SINGLE, MARRIED, DIVORCED, WIDOWED
}
