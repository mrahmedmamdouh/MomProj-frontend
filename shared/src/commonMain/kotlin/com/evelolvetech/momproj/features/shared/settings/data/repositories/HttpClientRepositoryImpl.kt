package com.evelolvetech.momproj.features.shared.settings.data.repositories

import com.evelolvetech.momproj.features.shared.settings.domain.repositories.IHttpClientRepository
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider

class HttpClientRepositoryImpl(
    private val httpClientProvider: AuthenticatedHttpClientProvider
) : IHttpClientRepository {
    
    override suspend fun refreshClient() {
        httpClientProvider.refreshClient()
    }
}