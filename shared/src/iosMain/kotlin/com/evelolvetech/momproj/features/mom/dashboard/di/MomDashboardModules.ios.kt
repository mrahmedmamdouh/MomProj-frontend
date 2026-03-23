package com.evelolvetech.momproj.features.mom.dashboard.di

import com.evelolvetech.momproj.features.mom.dashboard.data.datasources.local.IMomAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.mom.dashboard.data.datasources.local.IosMomAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

actual fun createMomAuthorizationLocalDataSource(): IMomAuthorizationLocalDataSource {
    return IosMomAuthorizationDataSourceFactory().create()
}

actual fun platformMomDashboardPresentationModule(): Module = module {
    factoryOf(::MomDashboardViewModel)
}

class IosMomAuthorizationDataSourceFactory : KoinComponent {
    private val userDefaults: NSUserDefaults by inject()

    fun create(): IMomAuthorizationLocalDataSource {
        return IosMomAuthorizationLocalDataSource(userDefaults)
    }
}