package com.evelolvetech.momproj.features.doctor.dashboard.di

import android.content.SharedPreferences
import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.local.AndroidDoctorAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.local.IDoctorAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.remote.IRemoteDoctorDashboardDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.data.datasources.remote.KtorRemoteDoctorDashboardDataSource
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardViewModel
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

actual fun createDoctorAuthorizationLocalDataSource(): IDoctorAuthorizationLocalDataSource {
    return DoctorAuthorizationDataSourceFactory().create()
}

actual fun createRemoteDoctorDashboardDataSource(): IRemoteDoctorDashboardDataSource {
    return AndroidDoctorDashboardDataSourceFactory().create()
}

actual fun platformDoctorDashboardPresentationModule(): Module = module {
    viewModelOf(::DoctorDashboardViewModel)
}

private class DoctorAuthorizationDataSourceFactory : KoinComponent {
    private val sharedPreferences by inject<SharedPreferences>()
    
    fun create(): IDoctorAuthorizationLocalDataSource {
        return AndroidDoctorAuthorizationLocalDataSource(sharedPreferences)
    }
}

class AndroidDoctorDashboardDataSourceFactory : KoinComponent {
    private val authenticatedClientProvider: AuthenticatedHttpClientProvider by inject()

    fun create(): IRemoteDoctorDashboardDataSource {
        return KtorRemoteDoctorDashboardDataSource(authenticatedClientProvider)
    }
}