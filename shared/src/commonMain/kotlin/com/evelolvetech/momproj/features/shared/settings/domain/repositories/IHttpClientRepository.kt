package com.evelolvetech.momproj.features.shared.settings.domain.repositories

interface IHttpClientRepository {
    suspend fun refreshClient()
}