package com.evelolvetech.momproj.features.auth.login.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.auth.login.data.models.LoginRequest
import com.evelolvetech.momproj.features.auth.login.data.models.LoginResponse
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class KtorRemoteLoginDataSource(
    private val httpClient: HttpClient
) : IRemoteLoginDataSource {
    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    override suspend fun login(loginRequest: LoginRequest): Result<BaseResponse<LoginResponse>> =
        runCatching {
            val response = httpClient.post("$baseUrl${ApiEndpoints.Auth.LOGIN}") {
                contentType(ContentType.Application.Json)
                setBody(loginRequest)
            }

            val baseResponse = response.body<BaseResponse<LoginResponse>>()
            baseResponse
        }
}
