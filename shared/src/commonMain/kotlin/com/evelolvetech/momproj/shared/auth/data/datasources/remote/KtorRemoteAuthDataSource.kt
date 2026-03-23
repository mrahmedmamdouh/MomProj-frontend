package com.evelolvetech.momproj.shared.auth.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.auth.login.data.models.AuthResponse
import com.evelolvetech.momproj.features.auth.login.data.models.RefreshTokenRequest
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class KtorRemoteAuthDataSource(
    private val httpClient: HttpClient
) : IRemoteAuthDataSource {
    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    override suspend fun refreshToken(refreshTokenRequest: RefreshTokenRequest): Result<BaseResponse<AuthResponse>> =
        runCatching {
            val response = httpClient.post("$baseUrl${ApiEndpoints.Auth.REFRESH}") {
                contentType(ContentType.Application.Json)
                setBody(refreshTokenRequest)
            }

            val baseResponse = response.body<BaseResponse<AuthResponse>>()
            baseResponse
        }

    override suspend fun logout(refreshTokenRequest: RefreshTokenRequest): Result<BaseResponse<Unit>> =
        runCatching {
            val response = httpClient.post("$baseUrl${ApiEndpoints.Auth.LOGOUT}") {
                contentType(ContentType.Application.Json)
                setBody(refreshTokenRequest)
            }

            val baseResponse = response.body<BaseResponse<Unit>>()
            baseResponse
        }
}
