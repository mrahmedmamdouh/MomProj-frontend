package com.evelolvetech.momproj.shared.error.di

import com.evelolvetech.momproj.shared.error.domain.usecases.GlobalErrorUseCase
import com.evelolvetech.momproj.shared.error.domain.usecases.IGlobalErrorUseCase
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorViewModel
import com.evelolvetech.momproj.shared.presentation.error.GlobalErrorManager
import org.koin.core.module.Module
import org.koin.dsl.module

expect fun platformErrorPresentationModule(): Module

val errorDataModule = module {
    single { GlobalErrorManager(globalErrorViewModel = get()) }
}

val errorDomainModule = module {
    factory<IGlobalErrorUseCase> { GlobalErrorUseCase() }
}

val errorPresentationModule = module {
    single { GlobalErrorViewModel(globalErrorUseCase = get()) }
}

val errorModules: List<Module> = listOf(
    errorDataModule,
    errorDomainModule,
    errorPresentationModule
)