package com.evelolvetech.momproj.features.doctor.register.di

import com.evelolvetech.momproj.features.doctor.register.data.datasources.remote.IRemoteDoctorRegisterDataSource
import com.evelolvetech.momproj.features.doctor.register.data.repositories.DoctorRegisterRepositoryImpl
import com.evelolvetech.momproj.features.doctor.register.domain.repositories.IDoctorRegisterRepository
import com.evelolvetech.momproj.features.doctor.register.domain.usecases.RegisterDoctorUseCase
import org.koin.dsl.module

expect fun createRemoteDoctorRegisterDataSource(): IRemoteDoctorRegisterDataSource

val doctorRegisterDataModule = module {
    single<IRemoteDoctorRegisterDataSource> { createRemoteDoctorRegisterDataSource() }
    factory<IDoctorRegisterRepository> { DoctorRegisterRepositoryImpl(get()) }
}

val doctorRegisterDomainModule = module {
    factory<RegisterDoctorUseCase> { RegisterDoctorUseCase(get()) }
}

val doctorRegisterPresentationModule = module {
    includes(platformDoctorRegisterPresentationModule())
}

expect fun platformDoctorRegisterPresentationModule(): org.koin.core.module.Module
