package com.evelolvetech.momproj.shared.cache.di

import com.evelolvetech.momproj.shared.cache.data.datasources.IAppDataDataSource
import com.evelolvetech.momproj.shared.cache.data.datasources.IosAppDataDataSource

actual fun createAppDataDataSource(): IAppDataDataSource {
    return IosAppDataDataSource()
}