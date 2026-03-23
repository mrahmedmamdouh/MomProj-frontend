package com.evelolvetech.momproj.features.mom.register.di

import com.evelolvetech.momproj.features.mom.register.data.datasources.remote.IRemoteMomRegisterDataSource
import com.evelolvetech.momproj.features.mom.register.data.repositories.MomRegisterRepositoryImpl
import com.evelolvetech.momproj.features.mom.register.domain.repositories.IMomRegisterRepository
import com.evelolvetech.momproj.features.mom.register.domain.usecases.ChangeMomPasswordUseCase
import com.evelolvetech.momproj.features.mom.register.domain.usecases.RegisterMomUseCase
import com.evelolvetech.momproj.features.mom.register.presentation.MomRegistrationViewModel
import org.koin.dsl.module

expect fun createRemoteMomRegisterDataSource(): IRemoteMomRegisterDataSource

val momRegisterDataModule = module {
    single<IRemoteMomRegisterDataSource> { createRemoteMomRegisterDataSource() }
    factory<IMomRegisterRepository> { MomRegisterRepositoryImpl(get()) }
}

val momRegisterDomainModule = module {
    factory<RegisterMomUseCase> { RegisterMomUseCase(get()) }
    factory<ChangeMomPasswordUseCase> { ChangeMomPasswordUseCase() }
}

val momRegisterPresentationModule = module {
    includes(platformMomRegisterPresentationModule())
}

expect fun platformMomRegisterPresentationModule(): org.koin.core.module.Module
