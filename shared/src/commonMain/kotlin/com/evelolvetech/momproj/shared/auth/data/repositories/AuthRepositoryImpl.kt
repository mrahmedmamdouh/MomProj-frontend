package com.evelolvetech.momproj.shared.auth.data.repositories

import com.evelolvetech.momproj.features.auth.login.data.models.RefreshTokenRequest
import com.evelolvetech.momproj.shared.auth.data.datasources.IAuthTokenDataSource
import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import com.evelolvetech.momproj.shared.auth.data.datasources.remote.IRemoteAuthDataSource
import com.evelolvetech.momproj.shared.auth.domain.repositories.IAuthRepository
import io.ktor.client.plugins.auth.providers.BearerTokens
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCodeException

class AuthRepositoryImpl(
    private val authTokenDataSource: IAuthTokenDataSource,
    private val remoteAuthDataSource: IRemoteAuthDataSource
) : IAuthRepository {

    override suspend fun saveAuthSession(
        token: String,
        userType: UserType,
        userId: String
    ): Result<Unit> {
        return try {
            authTokenDataSource.saveAuthToken(token).getOrThrow()
            authTokenDataSource.saveUserType(userType).getOrThrow()
            authTokenDataSource.saveUserId(userId).getOrThrow()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveAuthSessionWithRefreshToken(
        token: String,
        refreshToken: String,
        userType: UserType,
        userId: String
    ): Result<Unit> {
        return try {
            authTokenDataSource.saveAuthToken(token).getOrThrow()
            authTokenDataSource.saveRefreshToken(refreshToken).getOrThrow()
            authTokenDataSource.saveUserType(userType).getOrThrow()
            authTokenDataSource.saveUserId(userId).getOrThrow()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAuthToken(): Result<String?> {
        return authTokenDataSource.getAuthToken()
    }

    override suspend fun getRefreshToken(): Result<String?> {
        return authTokenDataSource.getRefreshToken()
    }

    override suspend fun getUserType(): Result<UserType?> {
        return authTokenDataSource.getUserType()
    }

    override suspend fun getUserId(): Result<String?> {
        return authTokenDataSource.getUserId()
    }

    override suspend fun isLoggedIn(): Result<Boolean> {
        return try {
            val token = authTokenDataSource.getAuthToken().getOrNull()
            val userType = authTokenDataSource.getUserType().getOrNull()
            val userId = authTokenDataSource.getUserId().getOrNull()

            val isLoggedIn = !token.isNullOrBlank() &&
                    userType != null &&
                    !userId.isNullOrBlank()

            Result.success(isLoggedIn)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun refreshAuthToken(): Result<BearerTokens?> {
        return try {
            val refreshToken = authTokenDataSource.getRefreshToken().getOrNull()
            if (refreshToken.isNullOrBlank()) {
                return Result.failure(ErrorCodeException(
                    errorCode = ErrorCode.AUTH_005,
                    message = "No refresh token available"
                ))
            }

            val refreshRequest = RefreshTokenRequest(refreshToken)
            val result = remoteAuthDataSource.refreshToken(refreshRequest)

            result.fold(
                onSuccess = { baseResponse ->
                    if (baseResponse.success && baseResponse.data != null) {
                        val authResponse = baseResponse.data

                        val userType = try {
                            UserType.valueOf(authResponse.userType.uppercase())
                        } catch (e: IllegalArgumentException) {
                            return Result.failure(ErrorCodeException(
                                errorCode = ErrorCode.AUTH_008,
                                message = "Unknown user type: ${authResponse.userType}"
                            ))
                        }

                        saveAuthSessionWithRefreshToken(
                            token = authResponse.token,
                            refreshToken = authResponse.refreshToken,
                            userType = userType,
                            userId = authResponse.userId
                        ).getOrThrow()
                        Result.success(
                            BearerTokens(
                                accessToken = authResponse.token,
                                refreshToken = authResponse.refreshToken
                            )
                        )
                    } else {
                        Result.failure(ErrorCodeException(
                            errorCodeString = baseResponse.errorCode ?: ErrorCode.AUTH_006.code,
                            message = baseResponse.message ?: "Token refresh failed"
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

    override suspend fun logout(): Result<Unit> {
        return try {
            val refreshToken = authTokenDataSource.getRefreshToken().getOrNull()
            if (!refreshToken.isNullOrBlank()) {
                val logoutRequest = RefreshTokenRequest(refreshToken)
                remoteAuthDataSource.logout(logoutRequest).onFailure {
                }
            }

            authTokenDataSource.clearAllAuthData().getOrThrow()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearAuthSession(): Result<Unit> {
        return authTokenDataSource.clearAllAuthData()
    }
}
