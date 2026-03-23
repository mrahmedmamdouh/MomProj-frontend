package infrastructure

import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import com.evelolvetech.momproj.shared.auth.domain.repositories.IAuthRepository
import io.ktor.client.plugins.auth.providers.BearerTokens

class MockAuthRepository : IAuthRepository {
    var token: String? = null
    var refreshToken: String? = null
    var userType: UserType? = null
    var userId: String? = null
    var hasSession = false

    override suspend fun saveAuthSession(
        token: String,
        userType: UserType,
        userId: String
    ): Result<Unit> {
        this.token = token
        this.userType = userType
        this.userId = userId
        this.hasSession = true
        return Result.success(Unit)
    }

    override suspend fun saveAuthSessionWithRefreshToken(
        token: String,
        refreshToken: String,
        userType: UserType,
        userId: String
    ): Result<Unit> {
        this.token = token
        this.refreshToken = refreshToken
        this.userType = userType
        this.userId = userId
        this.hasSession = true
        return Result.success(Unit)
    }

    override suspend fun getAuthToken(): Result<String?> = Result.success(token)
    override suspend fun getRefreshToken(): Result<String?> = Result.success(refreshToken)
    override suspend fun getUserType(): Result<UserType?> = Result.success(userType)
    override suspend fun getUserId(): Result<String?> = Result.success(userId)
    override suspend fun isLoggedIn(): Result<Boolean> = Result.success(hasSession && token != null)

    override suspend fun refreshAuthToken(): Result<BearerTokens?> {
        return Result.success(BearerTokens(accessToken = "new_token", "refresh_token"))
    }

    override suspend fun logout(): Result<Unit> {
        token = null
        refreshToken = null
        userType = null
        userId = null
        hasSession = false
        return Result.success(Unit)
    }

    override suspend fun clearAuthSession(): Result<Unit> {
        token = null
        refreshToken = null
        userType = null
        userId = null
        hasSession = false
        return Result.success(Unit)
    }

    fun reset() {
        token = null
        refreshToken = null
        userType = null
        userId = null
        hasSession = false
    }
}
