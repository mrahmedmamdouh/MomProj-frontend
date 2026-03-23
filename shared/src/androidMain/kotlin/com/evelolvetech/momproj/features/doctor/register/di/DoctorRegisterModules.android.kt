package com.evelolvetech.momproj.features.doctor.register.di

import com.evelolvetech.momproj.features.doctor.register.data.datasources.remote.IRemoteDoctorRegisterDataSource
import com.evelolvetech.momproj.features.doctor.register.data.datasources.remote.KtorRemoteDoctorRegisterDataSource
import com.evelolvetech.momproj.features.doctor.register.presentation.DoctorRegistrationViewModel
import io.ktor.client.HttpClient
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

actual fun createRemoteDoctorRegisterDataSource(): IRemoteDoctorRegisterDataSource {
    return AndroidDoctorRegisterDataSourceFactory().create()
}

actual fun platformDoctorRegisterPresentationModule(): Module = module {
    viewModelOf(::DoctorRegistrationViewModel)
}

class AndroidDoctorRegisterDataSourceFactory : KoinComponent {
    private val httpClient: HttpClient by inject()

    fun create(): IRemoteDoctorRegisterDataSource {
        return KtorRemoteDoctorRegisterDataSource(httpClient)
    }
}
