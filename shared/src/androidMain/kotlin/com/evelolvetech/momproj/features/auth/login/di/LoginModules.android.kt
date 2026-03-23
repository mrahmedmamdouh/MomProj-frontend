package com.evelolvetech.momproj.features.auth.login.di

import com.evelolvetech.momproj.features.auth.login.data.datasources.remote.IRemoteLoginDataSource
import com.evelolvetech.momproj.features.auth.login.data.datasources.remote.KtorRemoteLoginDataSource
import com.evelolvetech.momproj.features.auth.login.presentation.LoginViewModel
import io.ktor.client.HttpClient
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

actual fun createRemoteLoginDataSource(): IRemoteLoginDataSource {
    return AndroidLoginDataSourceFactory().create()
}

actual fun platformLoginPresentationModule(): Module = module {
    viewModelOf(::LoginViewModel)
}

class AndroidLoginDataSourceFactory : KoinComponent {
    private val httpClient: HttpClient by inject()

    fun create(): IRemoteLoginDataSource {
        return KtorRemoteLoginDataSource(httpClient)
    }
}
