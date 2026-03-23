package com.evelolvetech.momproj.features.auth.di

import com.evelolvetech.momproj.features.auth.login.di.loginDataModule
import com.evelolvetech.momproj.features.auth.login.di.loginDomainModule
import com.evelolvetech.momproj.features.auth.login.di.loginPresentationModule
import org.koin.core.module.Module

val loginFeatureModules: List<Module> = listOf(
    loginDataModule,
    loginDomainModule,
    loginPresentationModule
)
