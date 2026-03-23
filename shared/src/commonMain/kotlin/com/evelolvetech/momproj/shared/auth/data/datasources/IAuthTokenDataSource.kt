package com.evelolvetech.momproj.shared.auth.data.datasources

interface IAuthTokenDataSource {
    suspend fun saveAuthToken(token: String): Result<Unit>
    suspend fun getAuthToken(): Result<String?>
    suspend fun clearAuthToken(): Result<Unit>

    suspend fun saveRefreshToken(refreshToken: String): Result<Unit>
    suspend fun getRefreshToken(): Result<String?>
    suspend fun clearRefreshToken(): Result<Unit>

    suspend fun saveUserType(userType: UserType): Result<Unit>
    suspend fun getUserType(): Result<UserType?>
    suspend fun clearUserType(): Result<Unit>

    suspend fun saveUserId(userId: String): Result<Unit>
    suspend fun getUserId(): Result<String?>
    suspend fun clearUserId(): Result<Unit>

    suspend fun clearAllAuthData(): Result<Unit>
}

enum class UserType {
    MOM, DOCTOR
}
