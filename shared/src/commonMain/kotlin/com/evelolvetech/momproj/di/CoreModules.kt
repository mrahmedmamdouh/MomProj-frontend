package com.evelolvetech.momproj.di

import com.evelolvetech.momproj.shared.cache.di.cacheModules
import com.evelolvetech.momproj.shared.error.di.errorModules
import org.koin.core.module.Module

val coreModule: List<Module> = listOf(
    dataModule,
    domainModule,
    presentationModule,
    *cacheModules.toTypedArray(),
    *errorModules.toTypedArray()
)
