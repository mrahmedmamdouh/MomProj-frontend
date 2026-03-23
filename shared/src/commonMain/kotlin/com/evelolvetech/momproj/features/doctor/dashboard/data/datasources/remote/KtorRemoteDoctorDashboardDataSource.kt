package com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.doctor.dashboard.data.models.DoctorAuthorizationResponseModel
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import io.ktor.client.call.body
import io.ktor.client.request.get

class KtorRemoteDoctorDashboardDataSource(
    private val httpClientProvider: AuthenticatedHttpClientProvider
) : IRemoteDoctorDashboardDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    override suspend fun checkDoctorAuthorization(): Result<DoctorAuthorizationResponseModel> =
        runCatching {
            val client = httpClientProvider.getAuthenticatedClient()
            val response = client.get("$baseUrl${ApiEndpoints.Doctors.CHECK_AUTHORIZATION}")
            
            val baseResponse = response.body<BaseResponse<DoctorAuthorizationResponseModel>>()
            
            if (baseResponse.success && baseResponse.data != null) {
                baseResponse.data
            } else {
                throw Exception(baseResponse.message ?: "Authorization check failed")
            }
        }
}