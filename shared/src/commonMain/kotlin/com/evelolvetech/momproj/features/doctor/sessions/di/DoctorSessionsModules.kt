package com.evelolvetech.momproj.features.doctor.sessions.di

import com.evelolvetech.momproj.features.doctor.sessions.data.datasources.remote.IRemoteDoctorSessionDataSource
import com.evelolvetech.momproj.features.doctor.sessions.data.datasources.remote.KtorRemoteDoctorSessionDataSource
import com.evelolvetech.momproj.features.doctor.sessions.data.repositories.DoctorSessionRepositoryImpl
import com.evelolvetech.momproj.features.doctor.sessions.domain.repositories.IDoctorSessionRepository
import com.evelolvetech.momproj.features.doctor.sessions.presentation.DoctorSessionsViewModel
import org.koin.dsl.module

val doctorSessionsDataModule = module {
    single<IRemoteDoctorSessionDataSource> { KtorRemoteDoctorSessionDataSource(get()) }
    factory<IDoctorSessionRepository> { DoctorSessionRepositoryImpl(get()) }
}

val doctorSessionsPresentationModule = module {
    factory { DoctorSessionsViewModel(get()) }
}
