package com.evelolvetech.momproj.features.shared.settings.di

import com.evelolvetech.momproj.features.shared.settings.data.repositories.HttpClientRepositoryImpl
import com.evelolvetech.momproj.features.shared.settings.data.repositories.LanguageRepositoryImpl
import com.evelolvetech.momproj.features.shared.settings.domain.repositories.IHttpClientRepository
import com.evelolvetech.momproj.features.shared.settings.domain.repositories.ILanguageRepository
import com.evelolvetech.momproj.features.shared.settings.domain.usecases.GetCurrentLanguageUseCase
import com.evelolvetech.momproj.features.shared.settings.domain.usecases.RefreshHttpClientUseCase
import com.evelolvetech.momproj.features.shared.settings.domain.usecases.SetLanguageUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val settingsModule = module {
    factory<ILanguageRepository> { LanguageRepositoryImpl(get()) }
    factory<IHttpClientRepository> { HttpClientRepositoryImpl(get()) }
    factoryOf(::GetCurrentLanguageUseCase)
    factoryOf(::SetLanguageUseCase)
    factoryOf(::RefreshHttpClientUseCase)
}