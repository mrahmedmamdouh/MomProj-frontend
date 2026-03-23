package com.evelolvetech.momproj.features.mom.profile.data.datasources.remote

import com.evelolvetech.momproj.features.mom.profile.data.models.response.MomProfileResponseModel
import com.evelolvetech.momproj.shared.data.models.BaseResponse

interface IRemoteMomProfileDataSource {
    suspend fun getMomProfile(): Result<BaseResponse<MomProfileResponseModel>>
    suspend fun updateMomProfile(
        fullName: String,
        phone: String,
        maritalStatus: String,
        momPhotoBase64: String? = null
    ): Result<BaseResponse<MomProfileResponseModel>>
}
