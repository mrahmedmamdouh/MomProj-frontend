package com.evelolvetech.momproj.shared.auth.domain.usecases

import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import com.evelolvetech.momproj.shared.auth.domain.repositories.IAuthRepository

class SaveAuthSessionUseCase(
    private val authRepository: IAuthRepository
) {
    suspend fun execute(token: String, userType: UserType, userId: String, refreshToken: String = ""): Result<Unit> {
        return if (refreshToken.isNotBlank()) {
            authRepository.saveAuthSessionWithRefreshToken(token, refreshToken, userType, userId)
        } else {
            authRepository.saveAuthSession(token, userType, userId)
        }
    }
}

class GetAuthSessionUseCase(
    private val authRepository: IAuthRepository
) {
    suspend fun execute(): Result<AuthSession?> {
        return try {
            val isLoggedIn = authRepository.isLoggedIn().getOrThrow()

            if (!isLoggedIn) {
                Result.success(null)
            } else {
                val token = authRepository.getAuthToken().getOrThrow()
                val userType = authRepository.getUserType().getOrThrow()
                val userId = authRepository.getUserId().getOrThrow()

                if (token != null && userType != null && userId != null) {
                    Result.success(AuthSession(token, userType, userId))
                } else {
                    Result.success(null)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class ClearAuthSessionUseCase(
    private val authRepository: IAuthRepository
) {
    suspend fun execute(): Result<Unit> {
        return authRepository.clearAuthSession()
    }
}

data class AuthSession(
    val token: String,
    val userType: UserType,
    val userId: String
)
