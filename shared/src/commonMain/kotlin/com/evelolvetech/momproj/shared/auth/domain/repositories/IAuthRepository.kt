package com.evelolvetech.momproj.shared.auth.domain.repositories

import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import io.ktor.client.plugins.auth.providers.BearerTokens

interface IAuthRepository {
    suspend fun saveAuthSession(token: String, userType: UserType, userId: String): Result<Unit>
    suspend fun saveAuthSessionWithRefreshToken(
        token: String, 
        refreshToken: String, 
        userType: UserType, 
        userId: String
    ): Result<Unit>
    suspend fun getAuthToken(): Result<String?>
    suspend fun getRefreshToken(): Result<String?>
    suspend fun getUserType(): Result<UserType?>
    suspend fun getUserId(): Result<String?>
    suspend fun isLoggedIn(): Result<Boolean>
    suspend fun refreshAuthToken(): Result<BearerTokens?>
    suspend fun logout(): Result<Unit>
    suspend fun clearAuthSession(): Result<Unit>
}
