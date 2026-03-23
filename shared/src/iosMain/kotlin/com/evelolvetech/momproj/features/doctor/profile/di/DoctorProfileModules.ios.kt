package com.evelolvetech.momproj.features.doctor.profile.di

import com.evelolvetech.momproj.features.doctor.profile.data.datasources.remote.IRemoteDoctorProfileDataSource
import com.evelolvetech.momproj.features.doctor.profile.data.datasources.remote.KtorRemoteDoctorProfileDataSource
import com.evelolvetech.momproj.features.doctor.profile.presentation.DoctorProfileViewModel
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

actual fun createRemoteDoctorProfileDataSource(): IRemoteDoctorProfileDataSource {
    return IosDoctorProfileDataSourceFactory().create()
}

actual fun platformDoctorProfilePresentationModule(): org.koin.core.module.Module = module {
    factoryOf(::DoctorProfileViewModel)
}

class IosDoctorProfileDataSourceFactory : KoinComponent {
    private val authenticatedClientProvider: AuthenticatedHttpClientProvider by inject()

    fun create(): IRemoteDoctorProfileDataSource {
        return KtorRemoteDoctorProfileDataSource(authenticatedClientProvider)
    }
}
