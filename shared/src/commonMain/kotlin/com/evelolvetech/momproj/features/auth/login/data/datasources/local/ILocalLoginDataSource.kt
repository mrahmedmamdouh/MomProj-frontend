package com.evelolvetech.momproj.features.auth.login.data.datasources.local

interface ILocalLoginDataSource {
    suspend fun saveAuthToken(token: String)
    suspend fun getAuthToken(): String?
    suspend fun clearAuthToken()
}
