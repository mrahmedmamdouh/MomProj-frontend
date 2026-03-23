package com.evelolvetech.momproj.features.more.di

import com.evelolvetech.momproj.features.shared.more.di.moreModule as commonMoreModule
import com.evelolvetech.momproj.features.shared.settings.di.settingsModule
import org.koin.dsl.module

val moreModule = module {
    includes(
        settingsModule,
        commonMoreModule
    )
}