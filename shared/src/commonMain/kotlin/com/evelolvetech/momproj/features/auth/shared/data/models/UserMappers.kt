package com.evelolvetech.momproj.features.auth.shared.data.models

import com.evelolvetech.momproj.features.auth.shared.domain.entities.User
import com.evelolvetech.momproj.features.auth.shared.domain.entities.UserType

fun UserDto.toDomain(): User {
    return User(
        id = id,
        email = email,
        authUid = authUid,
        userType = UserType.valueOf(userType),
        createdAt = createdAt
    )
}

fun User.toDto(): UserDto {
    return UserDto(
        id = id,
        email = email,
        authUid = authUid,
        userType = userType.name,
        createdAt = createdAt
    )
}
