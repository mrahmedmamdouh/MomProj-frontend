package com.evelolvetech.momproj.shared.cache.domain.repositories

interface IAppDataRepository {
    suspend fun clearAllAppData(): Result<Unit>
}