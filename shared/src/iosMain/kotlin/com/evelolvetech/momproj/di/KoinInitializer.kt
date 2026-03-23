package com.evelolvetech.momproj.di

import com.evelolvetech.momproj.features.auth.di.loginFeatureModules
import com.evelolvetech.momproj.features.doctor.di.doctorModule
import com.evelolvetech.momproj.features.mom.di.momModule
import com.evelolvetech.momproj.features.more.di.iosMoreModule
import com.evelolvetech.momproj.features.splash.di.splashFeatureModules
import com.evelolvetech.momproj.shared.auth.di.globalAuthModules
import org.koin.core.context.startKoin
import org.koin.core.error.KoinApplicationAlreadyStartedException
import org.koin.core.logger.Level
import org.koin.core.logger.PrintLogger

fun initKoin() {
    try {
        startKoin {
            logger(PrintLogger(Level.ERROR))
            modules(
                listOf(
                    *globalAuthModules.toTypedArray(),
                    *loginFeatureModules.toTypedArray(),
                    *splashFeatureModules.toTypedArray(),
                    *doctorModule.toTypedArray(),
                    *momModule.toTypedArray(),
                    *coreModule.toTypedArray(),
                    *iosMoreModule.toTypedArray(),
                    iosPlatformModule
                )
            )
        }
    } catch (e: KoinApplicationAlreadyStartedException) {
    }
}

fun initKoinWithMocks() {
    try {
        startKoin {
            logger(PrintLogger(Level.DEBUG))
            modules(
                listOf(
                    *globalAuthModules.toTypedArray(),
                    *loginFeatureModules.toTypedArray(),
                    *doctorModule.toTypedArray(),
                    *momModule.toTypedArray(),
                    *iosMoreModule.toTypedArray(),
                    *coreModule.toTypedArray(),
                    mockDataModule,
                    domainModule,
                    presentationModule,
                    iosPlatformModule
                )
            )
        }
    } catch (e: KoinApplicationAlreadyStartedException) {
    }
}

fun doInitKoinForIos() {
    initKoin()
}

fun doInitKoinWithMocksForIos() {
    initKoinWithMocks()
}

fun stopKoinIfNeeded() {
    org.koin.core.context.stopKoin()
}
