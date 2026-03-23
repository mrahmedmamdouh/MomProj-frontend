package com.evelolvetech.momproj.features.mom.profile.di

import com.evelolvetech.momproj.features.mom.profile.data.datasources.remote.IRemoteMomProfileDataSource
import com.evelolvetech.momproj.features.mom.profile.data.repositories.MomProfileRepositoryImpl
import com.evelolvetech.momproj.features.mom.profile.domain.repositories.IMomProfileRepository
import com.evelolvetech.momproj.features.mom.profile.domain.usecases.GetMomProfileUseCase
import com.evelolvetech.momproj.features.mom.profile.domain.usecases.UpdateMomProfileUseCase
import org.koin.dsl.module

expect fun createRemoteMomProfileDataSource(): IRemoteMomProfileDataSource

val momProfileDataModule = module {
    single<IRemoteMomProfileDataSource> { createRemoteMomProfileDataSource() }
    factory<IMomProfileRepository> { MomProfileRepositoryImpl(get()) }
}

val momProfileDomainModule = module {
    factory<GetMomProfileUseCase> { GetMomProfileUseCase(get()) }
    factory<UpdateMomProfileUseCase> { UpdateMomProfileUseCase(get()) }
}

val momProfilePresentationModule = module {
    includes(platformMomProfilePresentationModule())
}

expect fun platformMomProfilePresentationModule(): org.koin.core.module.Module
