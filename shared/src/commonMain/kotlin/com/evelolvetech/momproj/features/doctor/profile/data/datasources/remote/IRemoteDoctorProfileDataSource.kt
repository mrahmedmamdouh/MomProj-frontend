package com.evelolvetech.momproj.features.doctor.profile.data.datasources.remote

import com.evelolvetech.momproj.features.doctor.profile.data.models.response.DoctorProfileResponseModel
import com.evelolvetech.momproj.shared.data.models.BaseResponse

interface IRemoteDoctorProfileDataSource {
    suspend fun getDoctorProfile(): Result<BaseResponse<DoctorProfileResponseModel>>
    suspend fun updateDoctorProfile(
        name: String,
        phone: String,
        specialization: String,
        doctorPhotoBase64: String? = null
    ): Result<BaseResponse<DoctorProfileResponseModel>>
}
