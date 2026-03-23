package com.evelolvetech.momproj.features.auth.login.domain.usecases

import com.evelolvetech.momproj.features.auth.login.data.models.LoginResponse
import com.evelolvetech.momproj.features.auth.login.domain.repositories.ILoginRepository

class LoginUseCase(
    private val loginRepository: ILoginRepository
) {
    suspend fun execute(email: String, password: String): Result<LoginResponse> {
        return try {
            if (email.isBlank() || password.isBlank()) {
                Result.failure(Exception("Email and password are required"))
            } else {
                loginRepository.login(email, password)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
