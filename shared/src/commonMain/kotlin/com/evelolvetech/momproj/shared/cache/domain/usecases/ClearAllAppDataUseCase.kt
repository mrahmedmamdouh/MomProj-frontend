package com.evelolvetech.momproj.shared.cache.domain.usecases

import com.evelolvetech.momproj.shared.auth.domain.repositories.IAuthRepository
import com.evelolvetech.momproj.shared.cache.domain.repositories.IAppDataRepository

class ClearAllAppDataUseCase(
    private val authRepository: IAuthRepository,
    private val appDataRepository: IAppDataRepository
) {
    suspend fun execute(): Result<Unit> {
        return try {
            authRepository.clearAuthSession().getOrThrow()
            appDataRepository.clearAllAppData().getOrThrow()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}