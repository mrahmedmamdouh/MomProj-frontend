package com.evelolvetech.momproj.features.doctor.dashboard.di

import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.local.IDoctorAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.local.IosDoctorAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.remote.IRemoteDoctorDashboardDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.remote.KtorRemoteDoctorDashboardDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardViewModel
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

actual fun createDoctorAuthorizationLocalDataSource(): IDoctorAuthorizationLocalDataSource {
    return DoctorAuthorizationDataSourceFactory().create()
}

actual fun createRemoteDoctorDashboardDataSource(): IRemoteDoctorDashboardDataSource {
    return DoctorDashboardRemoteDataSourceFactory().create()
}

actual fun platformDoctorDashboardPresentationModule(): Module = module {
    factoryOf(::DoctorDashboardViewModel)
}

private class DoctorAuthorizationDataSourceFactory : KoinComponent {
    private val userDefaults by inject<NSUserDefaults>()
    
    fun create(): IDoctorAuthorizationLocalDataSource {
        return IosDoctorAuthorizationLocalDataSource(userDefaults)
    }
}

private class DoctorDashboardRemoteDataSourceFactory : KoinComponent {
    private val authenticatedClientProvider by inject<AuthenticatedHttpClientProvider>()
    
    fun create(): IRemoteDoctorDashboardDataSource {
        return KtorRemoteDoctorDashboardDataSource(authenticatedClientProvider)
    }
}