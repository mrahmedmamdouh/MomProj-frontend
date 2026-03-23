package com.evelolvetech.momproj.features.mom.dashboard.di

import com.evelolvetech.momproj.features.mom.dashboard.data.datasources.local.IMomAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.mom.dashboard.data.datasources.remote.IRemoteMomDashboardDataSource
import com.evelolvetech.momproj.features.mom.dashboard.data.datasources.remote.KtorRemoteMomDashboardDataSource
import com.evelolvetech.momproj.features.mom.dashboard.data.repositories.MomDashboardRepositoryImpl
import com.evelolvetech.momproj.features.mom.dashboard.data.repositories.MomCacheRepositoryImpl
import com.evelolvetech.momproj.features.mom.dashboard.domain.repositories.IMomDashboardRepository
import com.evelolvetech.momproj.features.mom.dashboard.domain.repositories.IMomCacheRepository
import com.evelolvetech.momproj.features.mom.dashboard.domain.usecases.CheckMomAuthorizationUseCase
import com.evelolvetech.momproj.features.mom.dashboard.domain.usecases.GetMomProfileUseCase
import com.evelolvetech.momproj.features.mom.dashboard.domain.usecases.GetCachedMomAuthorizationUseCase
import com.evelolvetech.momproj.features.mom.dashboard.domain.usecases.SaveMomAuthorizationUseCase
import com.evelolvetech.momproj.features.mom.dashboard.domain.usecases.ClearMomCacheUseCase
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

expect fun createMomAuthorizationLocalDataSource(): IMomAuthorizationLocalDataSource

val momDashboardDataModule = module {
    single<IMomAuthorizationLocalDataSource> { createMomAuthorizationLocalDataSource() }
    single<IRemoteMomDashboardDataSource> { KtorRemoteMomDashboardDataSource(get()) }
    factory<IMomDashboardRepository> { MomDashboardRepositoryImpl(get()) }
    factory<IMomCacheRepository> { MomCacheRepositoryImpl(get()) }
}

val momDashboardDomainModule = module {
    factoryOf(::GetMomProfileUseCase)
    factoryOf(::CheckMomAuthorizationUseCase)
    factoryOf(::GetCachedMomAuthorizationUseCase)
    factoryOf(::SaveMomAuthorizationUseCase)
    factoryOf(::ClearMomCacheUseCase)
}

val momDashboardPresentationModule = module {
    includes(platformMomDashboardPresentationModule())
}

expect fun platformMomDashboardPresentationModule(): org.koin.core.module.Module