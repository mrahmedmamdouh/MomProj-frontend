package com.evelolvetech.momproj.features.mom.register.data.datasources.remote

import com.evelolvetech.momproj.di.BuildConfig
import com.evelolvetech.momproj.features.mom.register.data.models.request.MomRegisterApiRequest
import com.evelolvetech.momproj.features.mom.register.data.models.response.MomRegisterResponseModel
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.network.ApiEndpoints
import com.evelolvetech.momproj.shared.utils.Base64Utils
import com.evelolvetech.momproj.shared.utils.ContentTypeUtils
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.io.encoding.ExperimentalEncodingApi

class KtorRemoteMomRegisterDataSource(
    private val httpClient: HttpClient
) : IRemoteMomRegisterDataSource {

    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    @OptIn(ExperimentalEncodingApi::class)
    override suspend fun registerMom(request: MomRegisterApiRequest): Result<BaseResponse<MomRegisterResponseModel>> =
        runCatching {
            val response = httpClient.submitFormWithBinaryData(
                url = "$baseUrl${ApiEndpoints.Auth.REGISTER_MOM}",
                formData = formData {
                    append("data", Json.encodeToString(request), Headers.build {
                        append(HttpHeaders.ContentType, "application/json")
                    })

                    val profilePhotoData = request.profilePhotoUrl
                    if (profilePhotoData.isNotBlank()) {
                        val photoBytes = Base64Utils.extractAndDecode(profilePhotoData).getOrThrow()
                        val contentType = ContentTypeUtils.detectContentType(profilePhotoData, "profile.jpg")
                        append("photo", photoBytes, Headers.build {
                            append(HttpHeaders.ContentType, contentType)
                            append(HttpHeaders.ContentDisposition, "filename=\"profile.jpg\"")
                        })
                    }

                    val nidFrontData = request.nidFrontPhotoUrl
                    if (nidFrontData.isNotBlank()) {
                        val nidBytes = Base64Utils.extractAndDecode(nidFrontData).getOrThrow()
                        val contentType = ContentTypeUtils.detectContentType(nidFrontData, "nid_front.jpg")
                        append("nidFront", nidBytes, Headers.build {
                            append(HttpHeaders.ContentType, contentType)
                            append(HttpHeaders.ContentDisposition, "filename=\"nid_front.jpg\"")
                        })
                    }

                    val nidBackData = request.nidBackPhotoUrl
                    if (nidBackData.isNotBlank()) {
                        val nidBytes = Base64Utils.extractAndDecode(nidBackData).getOrThrow()
                        val contentType = ContentTypeUtils.detectContentType(nidBackData, "nid_back.jpg")
                        append("nidBack", nidBytes, Headers.build {
                            append(HttpHeaders.ContentType, contentType)
                            append(HttpHeaders.ContentDisposition, "filename=\"nid_back.jpg\"")
                        })
                    }
                }
            )

            response.body<BaseResponse<MomRegisterResponseModel>>()
        }
}
