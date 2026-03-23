package com.evelolvetech.momproj.di

import com.evelolvetech.momproj.presentation.viewmodels.SuccessViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

actual fun platformPresentationModule(): Module = module {
    factoryOf(::SuccessViewModel)
}