package com.evelolvetech.momproj.features.mom.register.data.datasources.remote

import com.evelolvetech.momproj.features.mom.register.data.models.request.MomRegisterApiRequest
import com.evelolvetech.momproj.features.mom.register.data.models.response.MomRegisterResponseModel
import com.evelolvetech.momproj.shared.data.models.BaseResponse

interface IRemoteMomRegisterDataSource {
    suspend fun registerMom(request: MomRegisterApiRequest): Result<BaseResponse<MomRegisterResponseModel>>
}
