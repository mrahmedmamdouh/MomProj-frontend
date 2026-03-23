package com.evelolvetech.momproj.features.doctor.profile.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.doctor.profile.data.models.response.DoctorProfileResponseModel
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
class KtorRemoteDoctorProfileDataSource(
    private val authenticatedClientProvider: AuthenticatedHttpClientProvider
) : IRemoteDoctorProfileDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getDoctorProfile(): Result<BaseResponse<DoctorProfileResponseModel>> = runCatching {
        val authenticatedClient = authenticatedClientProvider.getAuthenticatedClient()
        val response = authenticatedClient.get("$baseUrl${ApiEndpoints.Doctors.PROFILE}")
        response.body<BaseResponse<DoctorProfileResponseModel>>()
    }

    override suspend fun updateDoctorProfile(
        name: String,
        phone: String,
        specialization: String,
        doctorPhotoBase64: String?
    ): Result<BaseResponse<DoctorProfileResponseModel>> = runCatching {
        val authenticatedClient = authenticatedClientProvider.getAuthenticatedClient()
        
        if (doctorPhotoBase64 != null) {
            val updateData = mapOf(
                "name" to name,
                "phone" to phone,
                "specialization" to specialization,
                "photo" to "updated_photo.jpg"
            )
            
            val response = authenticatedClient.submitFormWithBinaryData(
                url = "$baseUrl${ApiEndpoints.Doctors.PROFILE}",
                formData = formData {
                    append("data", json.encodeToString(kotlinx.serialization.serializer<Map<String, String>>(), updateData))
                    val bytes = Base64Utils.extractAndDecode(doctorPhotoBase64).getOrThrow()
                    val contentType = ContentTypeUtils.detectContentType(doctorPhotoBase64, "profile_photo.jpg")
                    append("photo", bytes, Headers.build {
                        append(HttpHeaders.ContentType, contentType)
                        append(HttpHeaders.ContentDisposition, "filename=\"profile_photo.jpg\"")
                    })
                }
            ) {
                method = io.ktor.http.HttpMethod.Put
            }
            response.body<BaseResponse<DoctorProfileResponseModel>>()
        } else {
            val updateData = mapOf(
                "name" to name,
                "phone" to phone,
                "specialization" to specialization
            )
            
            val response = authenticatedClient.put("$baseUrl${ApiEndpoints.Doctors.PROFILE}") {
                contentType(ContentType.Application.Json)
                setBody(updateData)
            }
            response.body<BaseResponse<DoctorProfileResponseModel>>()
        }
    }
}
