package com.evelolvetech.momproj.features.mom.register.di

import com.evelolvetech.momproj.features.mom.register.data.datasources.remote.IRemoteMomRegisterDataSource
import com.evelolvetech.momproj.features.mom.register.data.datasources.remote.KtorRemoteMomRegisterDataSource
import com.evelolvetech.momproj.features.mom.register.presentation.MomRegistrationViewModel
import io.ktor.client.HttpClient
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

actual fun createRemoteMomRegisterDataSource(): IRemoteMomRegisterDataSource {
    return AndroidMomRegisterDataSourceFactory().create()
}

actual fun platformMomRegisterPresentationModule(): Module = module {
    viewModelOf(::MomRegistrationViewModel)
}

class AndroidMomRegisterDataSourceFactory : KoinComponent {
    private val httpClient: HttpClient by inject()

    fun create(): IRemoteMomRegisterDataSource {
        return KtorRemoteMomRegisterDataSource(httpClient)
    }
}
