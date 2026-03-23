package com.evelolvetech.momproj.shared.cache.di

import com.evelolvetech.momproj.shared.cache.data.datasources.IAppDataDataSource
import com.evelolvetech.momproj.shared.cache.data.repositories.AppDataRepositoryImpl
import com.evelolvetech.momproj.shared.cache.domain.repositories.IAppDataRepository
import com.evelolvetech.momproj.shared.cache.domain.usecases.ClearAllAppDataUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

expect fun createAppDataDataSource(): IAppDataDataSource

val cacheDataModule = module {
    single<IAppDataDataSource> { createAppDataDataSource() }
    single<IAppDataRepository> { AppDataRepositoryImpl(get()) }
}

val cacheDomainModule = module {
    factoryOf(::ClearAllAppDataUseCase)
}

val cacheModules = listOf(
    cacheDataModule,
    cacheDomainModule
)