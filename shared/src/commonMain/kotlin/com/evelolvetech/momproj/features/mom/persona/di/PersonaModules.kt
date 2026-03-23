package com.evelolvetech.momproj.features.mom.persona.di

import com.evelolvetech.momproj.features.mom.persona.data.datasources.remote.IRemotePersonaDataSource
import com.evelolvetech.momproj.features.mom.persona.data.datasources.remote.KtorRemotePersonaDataSource
import com.evelolvetech.momproj.features.mom.persona.data.repositories.PersonaRepositoryImpl
import com.evelolvetech.momproj.features.mom.persona.domain.repositories.IPersonaRepository
import com.evelolvetech.momproj.features.mom.persona.domain.usecases.*
import com.evelolvetech.momproj.features.mom.persona.presentation.PersonaViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val personaDataModule = module {
    single<IRemotePersonaDataSource> { KtorRemotePersonaDataSource(get()) }
    factory<IPersonaRepository> { PersonaRepositoryImpl(get()) }
}

val personaDomainModule = module {
    factoryOf(::GetPersonaStatusUseCase)
    factoryOf(::UpdatePersonaFieldUseCase)
    factoryOf(::ExtractPersonaFromMessageUseCase)
    factoryOf(::AssignToClusterUseCase)
    factoryOf(::GetMyCirclesUseCase)
    factoryOf(::GetCircleRecommendationsUseCase)
    factoryOf(::JoinCircleUseCase)
    factoryOf(::LeaveCircleUseCase)
}

val personaPresentationModule = module {
    factory {
        PersonaViewModel(get(), get(), get(), get(), get(), get(), get(), get())
    }
}
