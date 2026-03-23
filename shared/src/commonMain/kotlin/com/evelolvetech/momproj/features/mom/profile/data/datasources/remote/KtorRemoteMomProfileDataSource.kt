package com.evelolvetech.momproj.features.mom.profile.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.mom.profile.data.models.response.MomProfileResponseModel
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import com.evelolvetech.momproj.shared.utils.Base64Utils
import com.evelolvetech.momproj.shared.utils.ContentTypeUtils
import io.ktor.client.call.body
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalEncodingApi::class)
class KtorRemoteMomProfileDataSource(
    private val authenticatedClientProvider: AuthenticatedHttpClientProvider
) : IRemoteMomProfileDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getMomProfile(): Result<BaseResponse<MomProfileResponseModel>> = runCatching {
        val httpClient = authenticatedClientProvider.getAuthenticatedClient()
        val response = httpClient.get("$baseUrl${ApiEndpoints.Moms.PROFILE}")
        response.body<BaseResponse<MomProfileResponseModel>>()
    }

    override suspend fun updateMomProfile(
        fullName: String,
        phone: String,
        maritalStatus: String,
        momPhotoBase64: String?
    ): Result<BaseResponse<MomProfileResponseModel>> = runCatching {
        val httpClient = authenticatedClientProvider.getAuthenticatedClient()
        
        if (momPhotoBase64 != null) {
            val updateData = mapOf(
                "fullName" to fullName,
                "phone" to phone,
                "maritalStatus" to maritalStatus,
                "photo" to "updated_photo.jpg"
            )
            
            val response = httpClient.submitFormWithBinaryData(
                url = "$baseUrl${ApiEndpoints.Moms.PROFILE}",
                formData = formData {
                    append("data", json.encodeToString(kotlinx.serialization.serializer<Map<String, String>>(), updateData))
                    val bytes = Base64Utils.extractAndDecode(momPhotoBase64).getOrThrow()
                    val contentType = ContentTypeUtils.detectContentType(momPhotoBase64, "profile_photo.jpg")
                    append("photo", bytes, Headers.build {
                        append(HttpHeaders.ContentType, contentType)
                        append(HttpHeaders.ContentDisposition, "filename=\"profile_photo.jpg\"")
                    })
                }
            ) {
                method = io.ktor.http.HttpMethod.Put
            }
            response.body<BaseResponse<MomProfileResponseModel>>()
        } else {
            val updateData = mapOf(
                "fullName" to fullName,
                "phone" to phone,
                "maritalStatus" to maritalStatus
            )
            
            val response = httpClient.put("$baseUrl${ApiEndpoints.Moms.PROFILE}") {
                contentType(ContentType.Application.Json)
                setBody(updateData)
            }
            response.body<BaseResponse<MomProfileResponseModel>>()
        }
    }
}
