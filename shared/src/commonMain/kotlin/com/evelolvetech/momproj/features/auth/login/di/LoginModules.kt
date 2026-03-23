package com.evelolvetech.momproj.features.auth.login.di

import com.evelolvetech.momproj.features.auth.login.data.datasources.local.ILocalLoginDataSource
import com.evelolvetech.momproj.features.auth.login.data.datasources.local.LocalLoginDataSource
import com.evelolvetech.momproj.features.auth.login.data.datasources.remote.IRemoteLoginDataSource
import com.evelolvetech.momproj.features.auth.login.data.repositories.LoginRepositoryImpl
import com.evelolvetech.momproj.features.auth.login.domain.repositories.ILoginRepository
import com.evelolvetech.momproj.features.auth.login.domain.usecases.LoginAndSaveSessionUseCase
import com.evelolvetech.momproj.features.auth.login.domain.usecases.LoginUseCase
import com.evelolvetech.momproj.features.auth.login.presentation.LoginViewModel
import org.koin.dsl.module

expect fun createRemoteLoginDataSource(): IRemoteLoginDataSource

val loginDataModule = module {
    single<IRemoteLoginDataSource> { createRemoteLoginDataSource() }
    single<ILocalLoginDataSource> { LocalLoginDataSource() }
    factory<ILoginRepository> { LoginRepositoryImpl(get(), get(), get()) }
}

val loginDomainModule = module {
    factory<LoginUseCase> { LoginUseCase(get()) }
    factory<LoginAndSaveSessionUseCase> { LoginAndSaveSessionUseCase(get(), get()) }
}

val loginPresentationModule = module {
    includes(platformLoginPresentationModule())
}

expect fun platformLoginPresentationModule(): org.koin.core.module.Module
