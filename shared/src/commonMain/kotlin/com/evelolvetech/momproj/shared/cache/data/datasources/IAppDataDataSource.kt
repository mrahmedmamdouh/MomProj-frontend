package com.evelolvetech.momproj.shared.cache.data.datasources

interface IAppDataDataSource {
    suspend fun clearAllAppData(): Result<Unit>
}