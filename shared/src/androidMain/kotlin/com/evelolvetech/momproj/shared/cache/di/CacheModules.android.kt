package com.evelolvetech.momproj.shared.cache.di

import com.evelolvetech.momproj.shared.cache.data.datasources.AndroidAppDataDataSource
import com.evelolvetech.momproj.shared.cache.data.datasources.IAppDataDataSource
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

actual fun createAppDataDataSource(): IAppDataDataSource {
    return AndroidAppDataDataSourceFactory().create()
}

class AndroidAppDataDataSourceFactory : KoinComponent {
    private val sharedPreferences by inject<android.content.SharedPreferences>()

    fun create(): IAppDataDataSource {
        return AndroidAppDataDataSource(sharedPreferences)
    }
}