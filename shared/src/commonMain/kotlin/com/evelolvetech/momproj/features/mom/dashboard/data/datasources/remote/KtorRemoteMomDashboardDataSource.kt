package com.evelolvetech.momproj.features.mom.dashboard.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.mom.dashboard.data.models.MomAuthorizationResponseModel
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import io.ktor.client.call.body
import io.ktor.client.request.get

class KtorRemoteMomDashboardDataSource(
    private val httpClientProvider: AuthenticatedHttpClientProvider
) : IRemoteMomDashboardDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    override suspend fun checkMomAuthorization(): Result<MomAuthorizationResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Moms.CHECK_AUTHORIZATION}")
            
            val baseResponse = response.body<BaseResponse<MomAuthorizationResponseModel>>()
            
            if (baseResponse.success && baseResponse.data != null) {
                baseResponse.data
            } else {
                throw Exception(baseResponse.message ?: "Authorization check failed")
            }
        }
}