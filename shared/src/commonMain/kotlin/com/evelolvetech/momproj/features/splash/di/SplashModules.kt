package com.evelolvetech.momproj.features.splash.di

import com.evelolvetech.momproj.features.splash.presentation.SplashViewModel
import org.koin.dsl.module

val splashPresentationModule = module {
    includes(platformSplashPresentationModule())
}

expect fun platformSplashPresentationModule(): org.koin.core.module.Module

val splashFeatureModules = listOf(
    splashPresentationModule
)