package com.evelolvetech.momproj.features.mom.dashboard.di

import android.content.SharedPreferences
import com.evelolvetech.momproj.features.mom.dashboard.data.datasources.local.AndroidMomAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.mom.dashboard.data.datasources.local.IMomAuthorizationLocalDataSource
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

actual fun createMomAuthorizationLocalDataSource(): IMomAuthorizationLocalDataSource {
    return AndroidMomAuthorizationDataSourceFactory().create()
}

actual fun platformMomDashboardPresentationModule(): Module = module {
    viewModelOf(::MomDashboardViewModel)
}

class AndroidMomAuthorizationDataSourceFactory : KoinComponent {
    private val sharedPreferences: SharedPreferences by inject()

    fun create(): IMomAuthorizationLocalDataSource {
        return AndroidMomAuthorizationLocalDataSource(sharedPreferences)
    }
}