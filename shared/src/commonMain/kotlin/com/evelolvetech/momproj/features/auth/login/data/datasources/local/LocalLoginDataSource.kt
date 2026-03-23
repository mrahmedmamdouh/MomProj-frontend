package com.evelolvetech.momproj.features.auth.login.data.datasources.local

class LocalLoginDataSource : ILocalLoginDataSource {
    private var authToken: String? = null

    override suspend fun saveAuthToken(token: String) {
        authToken = token
    }

    override suspend fun getAuthToken(): String? {
        return authToken
    }

    override suspend fun clearAuthToken() {
        authToken = null
    }
}
