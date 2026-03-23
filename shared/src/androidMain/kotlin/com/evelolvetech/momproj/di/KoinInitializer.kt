package com.evelolvetech.momproj.di

import android.content.Context
import com.evelolvetech.momproj.features.auth.di.loginFeatureModules
import com.evelolvetech.momproj.features.doctor.di.doctorModule
import com.evelolvetech.momproj.features.mom.di.momModule
import com.evelolvetech.momproj.features.more.di.moreModule
import com.evelolvetech.momproj.features.splash.di.splashFeatureModules
import com.evelolvetech.momproj.shared.auth.di.globalAuthModules
import org.koin.core.context.startKoin

fun initKoin(context: Context) {
    startKoin {
        modules(
            listOf(
                *globalAuthModules.toTypedArray(),
                *loginFeatureModules.toTypedArray(),
                *splashFeatureModules.toTypedArray(),
                *doctorModule.toTypedArray(),
                *momModule.toTypedArray(),
                *coreModule.toTypedArray(),
                moreModule,
                androidPlatformModule(context)
            )
        )
    }
}

fun initKoinWithMocks(context: Context) {
    startKoin {
        modules(
            listOf(
                *globalAuthModules.toTypedArray(),
                *loginFeatureModules.toTypedArray(),
                *doctorModule.toTypedArray(),
                *momModule.toTypedArray(),
                mockDataModule,
                domainModule,
                presentationModule,
                moreModule,
                androidPlatformModule(context)
            )
        )
    }
}
