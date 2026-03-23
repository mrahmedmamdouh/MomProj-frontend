package com.evelolvetech.momproj.features.auth.login.data.datasources.remote

import com.evelolvetech.momproj.features.auth.login.data.models.LoginRequest
import com.evelolvetech.momproj.features.auth.login.data.models.LoginResponse
import com.evelolvetech.momproj.shared.data.models.BaseResponse

interface IRemoteLoginDataSource {
    suspend fun login(loginRequest: LoginRequest): Result<BaseResponse<LoginResponse>>
}
