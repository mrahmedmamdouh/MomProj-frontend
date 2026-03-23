package com.evelolvetech.momproj.features.doctor.dashboard.di

import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.local.IDoctorAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.remote.IRemoteDoctorDashboardDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.data.repositories.DoctorDashboardRepositoryImpl
import com.evelolvetech.momproj.features.doctor.dashboard.data.repositories.DoctorCacheRepositoryImpl
import com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories.IDoctorDashboardRepository
import com.evelolvetech.momproj.features.doctor.dashboard.domain.repositories.IDoctorCacheRepository
import com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases.CheckDoctorAuthorizationUseCase
import com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases.GetCachedDoctorAuthorizationUseCase
import com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases.SaveDoctorAuthorizationUseCase
import com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases.ClearDoctorCacheUseCase
import com.evelolvetech.momproj.features.doctor.dashboard.domain.usecases.GetDoctorProfileUseCase
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardViewModel
import org.koin.dsl.module

expect fun createDoctorAuthorizationLocalDataSource(): IDoctorAuthorizationLocalDataSource
expect fun createRemoteDoctorDashboardDataSource(): IRemoteDoctorDashboardDataSource

val doctorDashboardDataModule = module {
    single<IDoctorAuthorizationLocalDataSource> { createDoctorAuthorizationLocalDataSource() }
    single<IRemoteDoctorDashboardDataSource> { createRemoteDoctorDashboardDataSource() }
    factory<IDoctorDashboardRepository> { DoctorDashboardRepositoryImpl(get()) }
    factory<IDoctorCacheRepository> { DoctorCacheRepositoryImpl(get()) }
}

val doctorDashboardDomainModule = module {
    factory<CheckDoctorAuthorizationUseCase> { CheckDoctorAuthorizationUseCase(get()) }
    factory<GetCachedDoctorAuthorizationUseCase> { GetCachedDoctorAuthorizationUseCase(get()) }
    factory<SaveDoctorAuthorizationUseCase> { SaveDoctorAuthorizationUseCase(get()) }
    factory<ClearDoctorCacheUseCase> { ClearDoctorCacheUseCase(get()) }
    factory<GetDoctorProfileUseCase> { GetDoctorProfileUseCase(get()) }
}

val doctorDashboardPresentationModule = module {
    includes(platformDoctorDashboardPresentationModule())
}

expect fun platformDoctorDashboardPresentationModule(): org.koin.core.module.Module