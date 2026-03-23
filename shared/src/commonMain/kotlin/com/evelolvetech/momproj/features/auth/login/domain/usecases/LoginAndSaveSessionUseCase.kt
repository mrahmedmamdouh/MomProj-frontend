package com.evelolvetech.momproj.features.auth.login.domain.usecases

import com.evelolvetech.momproj.features.auth.login.data.models.LoginResponse
import com.evelolvetech.momproj.features.auth.login.domain.repositories.ILoginRepository
import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager

class LoginAndSaveSessionUseCase(
    private val loginRepository: ILoginRepository,
    private val appStateManager: AppStateManager
) {
    suspend fun execute(email: String, password: String): Result<LoginResponse> {
        return try {
            val loginResult = loginRepository.login(email, password)

            loginResult.fold(
                onSuccess = { loginResponse ->
                    val userType = try {
                        UserType.valueOf(loginResponse.userType.uppercase())
                    } catch (e: IllegalArgumentException) {
                        return Result.failure(Exception("Unknown user type: ${loginResponse.userType}"))
                    }

                    appStateManager.saveAuthSession(
                        token = loginResponse.token,
                        userType = userType,
                        userId = loginResponse.userId
                    )

                    Result.success(loginResponse)
                },
                onFailure = { error ->
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
