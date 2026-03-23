package com.evelolvetech.momproj.features.doctor.register.data.datasources.remote

import com.evelolvetech.momproj.features.doctor.register.data.models.request.DoctorRegisterApiRequest
import com.evelolvetech.momproj.features.doctor.register.data.models.response.DoctorRegisterResponseModel
import com.evelolvetech.momproj.shared.data.models.BaseResponse

interface IRemoteDoctorRegisterDataSource {
    suspend fun registerDoctor(request: DoctorRegisterApiRequest): Result<BaseResponse<DoctorRegisterResponseModel>>
}
