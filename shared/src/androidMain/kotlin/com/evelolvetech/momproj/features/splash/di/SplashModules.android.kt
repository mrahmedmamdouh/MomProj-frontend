package com.evelolvetech.momproj.features.splash.di

import com.evelolvetech.momproj.features.splash.presentation.SplashViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

actual fun platformSplashPresentationModule(): Module = module {
    viewModelOf(::SplashViewModel)
}