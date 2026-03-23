package com.evelolvetech.momproj.features.shared.settings.domain.usecases

import com.evelolvetech.momproj.features.shared.settings.domain.repositories.IHttpClientRepository

class RefreshHttpClientUseCase(
    private val httpClientRepository: IHttpClientRepository
) {
    suspend fun execute(): Result<Unit> {
        return try {
            httpClientRepository.refreshClient()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}