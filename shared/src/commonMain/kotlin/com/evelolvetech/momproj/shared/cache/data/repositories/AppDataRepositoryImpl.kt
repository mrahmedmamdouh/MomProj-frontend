package com.evelolvetech.momproj.shared.cache.data.repositories

import com.evelolvetech.momproj.shared.cache.data.datasources.IAppDataDataSource
import com.evelolvetech.momproj.shared.cache.domain.repositories.IAppDataRepository

class AppDataRepositoryImpl(
    private val appDataDataSource: IAppDataDataSource
) : IAppDataRepository {
    
    override suspend fun clearAllAppData(): Result<Unit> {
        return appDataDataSource.clearAllAppData()
    }
}