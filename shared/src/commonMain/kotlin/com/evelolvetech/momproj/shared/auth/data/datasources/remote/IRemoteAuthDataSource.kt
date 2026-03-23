package com.evelolvetech.momproj.shared.auth.data.datasources.remote

import com.evelolvetech.momproj.features.auth.login.data.models.AuthResponse
import com.evelolvetech.momproj.features.auth.login.data.models.RefreshTokenRequest
import com.evelolvetech.momproj.shared.data.models.BaseResponse

interface IRemoteAuthDataSource {
    suspend fun refreshToken(refreshTokenRequest: RefreshTokenRequest): Result<BaseResponse<AuthResponse>>
    suspend fun logout(refreshTokenRequest: RefreshTokenRequest): Result<BaseResponse<Unit>>
}
