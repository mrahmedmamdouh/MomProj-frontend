package com.evelolvetech.momproj.features.mom.register.domain.usecases

class ChangeMomPasswordUseCase {
    suspend fun execute(
        momId: String,
        currentPassword: String,
        newPassword: String
    ): Result<Unit> {
        return Result.success(Unit)
    }
}
