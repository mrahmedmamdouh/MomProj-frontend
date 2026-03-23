package com.evelolvetech.momproj.features.auth.login.data.repositories

import com.evelolvetech.momproj.features.auth.login.data.datasources.local.ILocalLoginDataSource
import com.evelolvetech.momproj.features.auth.login.data.datasources.remote.IRemoteLoginDataSource
import com.evelolvetech.momproj.features.auth.login.data.models.LoginRequest
import com.evelolvetech.momproj.features.auth.login.data.models.LoginResponse
import com.evelolvetech.momproj.features.auth.login.domain.repositories.ILoginRepository
import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import com.evelolvetech.momproj.shared.auth.domain.repositories.IAuthRepository
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCodeException

class LoginRepositoryImpl(
    private val remoteDataSource: IRemoteLoginDataSource,
    private val localDataSource: ILocalLoginDataSource,
    private val authRepository: IAuthRepository
) : ILoginRepository {

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val loginRequest = LoginRequest(email, password)
            val result = remoteDataSource.login(loginRequest)

            result.fold(
                onSuccess = { baseResponse ->
                    if (baseResponse.success && baseResponse.data != null) {
                        val loginResponse = baseResponse.data

                        val userType = try {
                            UserType.valueOf(loginResponse.userType.uppercase())
                        } catch (e: IllegalArgumentException) {
                            return Result.failure(ErrorCodeException(
                                errorCode = ErrorCode.AUTH_008,
                                message = "Unknown user type: ${loginResponse.userType}"
                            ))
                        }

                        authRepository.saveAuthSessionWithRefreshToken(
                            token = loginResponse.token,
                            refreshToken = loginResponse.refreshToken,
                            userType = userType,
                            userId = loginResponse.userId
                        ).getOrThrow()

                        localDataSource.saveAuthToken(loginResponse.token)

                        Result.success(loginResponse)
                    } else {
                        Result.failure(ErrorCodeException(
                            errorCodeString = baseResponse.errorCode ?: ErrorCode.AUTH_002.code,
                            message = baseResponse.message ?: "Login failed"
                        ))
                    }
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
