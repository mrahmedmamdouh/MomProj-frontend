package com.evelolvetech.momproj.features.auth.shared.domain.entities

data class User(
    val id: String,
    val email: String,
    val authUid: String,
    val userType: UserType,
    val createdAt: String
)

enum class UserType {
    MOM,
    DOCTOR
}
