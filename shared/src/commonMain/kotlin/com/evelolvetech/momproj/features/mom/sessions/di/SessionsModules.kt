package com.evelolvetech.momproj.features.mom.sessions.di

import com.evelolvetech.momproj.features.mom.sessions.data.datasources.remote.IRemoteSessionDataSource
import com.evelolvetech.momproj.features.mom.sessions.data.datasources.remote.KtorRemoteSessionDataSource
import com.evelolvetech.momproj.features.mom.sessions.data.repositories.SessionRepositoryImpl
import com.evelolvetech.momproj.features.mom.sessions.domain.repositories.ISessionRepository
import com.evelolvetech.momproj.features.mom.sessions.domain.usecases.*
import com.evelolvetech.momproj.features.mom.sessions.presentation.SessionsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val sessionsDataModule = module {
    single<IRemoteSessionDataSource> { KtorRemoteSessionDataSource(get()) }
    factory<ISessionRepository> { SessionRepositoryImpl(get()) }
}

val sessionsDomainModule = module {
    factoryOf(::GetUpcomingSessionsUseCase)
    factoryOf(::SearchSessionsUseCase)
    factoryOf(::BookSessionUseCase)
    factoryOf(::CancelBookingUseCase)
    factoryOf(::GetMyBookingsUseCase)
    factoryOf(::GetSessionSummaryUseCase)
    factoryOf(::SubmitSessionFeedbackUseCase)
}

val sessionsPresentationModule = module {
    factory {
        SessionsViewModel(get(), get(), get(), get(), get(), get(), get())
    }
}
