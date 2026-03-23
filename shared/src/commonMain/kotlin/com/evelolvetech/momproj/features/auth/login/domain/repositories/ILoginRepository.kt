package com.evelolvetech.momproj.features.auth.login.domain.repositories

import com.evelolvetech.momproj.features.auth.login.data.models.LoginResponse

interface ILoginRepository {
    suspend fun login(email: String, password: String): Result<LoginResponse>
}
