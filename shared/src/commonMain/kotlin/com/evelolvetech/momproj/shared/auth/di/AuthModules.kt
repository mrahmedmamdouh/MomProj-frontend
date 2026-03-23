package com.evelolvetech.momproj.shared.auth.di

import com.evelolvetech.momproj.shared.auth.data.datasources.remote.IRemoteAuthDataSource
import com.evelolvetech.momproj.shared.auth.data.datasources.remote.KtorRemoteAuthDataSource
import com.evelolvetech.momproj.shared.auth.data.repositories.AuthRepositoryImpl
import com.evelolvetech.momproj.shared.auth.domain.repositories.IAuthRepository
import com.evelolvetech.momproj.shared.auth.domain.usecases.GetAuthSessionUseCase
import com.evelolvetech.momproj.shared.auth.domain.usecases.SaveAuthSessionUseCase
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import com.evelolvetech.momproj.shared.cache.domain.usecases.ClearAllAppDataUseCase
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val authDataModule = module {
    single<IRemoteAuthDataSource> { KtorRemoteAuthDataSource(get()) }
    single<IAuthRepository> { AuthRepositoryImpl(get(), get()) }
}

val authDomainModule = module {
    factoryOf(::SaveAuthSessionUseCase)
    factoryOf(::GetAuthSessionUseCase)
}

val authPresentationModule = module {
    singleOf(::AppStateManager)
}

val networkModule = module {
    singleOf(::AuthenticatedHttpClientProvider)
}

val globalAuthModules = listOf(
    authDataModule,
    authDomainModule,
    authPresentationModule,
    networkModule
)
