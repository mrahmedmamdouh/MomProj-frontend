package com.evelolvetech.momproj.features.doctor.profile.di

import com.evelolvetech.momproj.features.doctor.profile.data.datasources.local.ILocalDoctorProfileDataSource
import com.evelolvetech.momproj.features.doctor.profile.data.datasources.local.LocalDoctorProfileDataSource
import com.evelolvetech.momproj.features.doctor.profile.data.datasources.remote.IRemoteDoctorProfileDataSource
import com.evelolvetech.momproj.features.doctor.profile.data.repositories.DoctorProfileRepositoryImpl
import com.evelolvetech.momproj.features.doctor.profile.domain.repositories.IDoctorProfileRepository
import com.evelolvetech.momproj.features.doctor.profile.domain.usecases.GetDoctorProfileUseCase
import com.evelolvetech.momproj.features.doctor.profile.domain.usecases.UpdateDoctorProfileUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

expect fun createRemoteDoctorProfileDataSource(): IRemoteDoctorProfileDataSource

val doctorProfileDataModule = module {
    single<IRemoteDoctorProfileDataSource> { createRemoteDoctorProfileDataSource() }
    single<ILocalDoctorProfileDataSource> { LocalDoctorProfileDataSource() }
    factory<IDoctorProfileRepository> { DoctorProfileRepositoryImpl(get()) }
}

val doctorProfileDomainModule = module {
    factory<GetDoctorProfileUseCase> { GetDoctorProfileUseCase(get()) }
    factory<UpdateDoctorProfileUseCase> { UpdateDoctorProfileUseCase(get()) }
}

val doctorProfilePresentationModule = module {
    includes(platformDoctorProfilePresentationModule())
}

expect fun platformDoctorProfilePresentationModule(): Module
