package com.evelolvetech.momproj.features.mom.register.di

import com.evelolvetech.momproj.features.mom.register.data.datasources.remote.IRemoteMomRegisterDataSource
import com.evelolvetech.momproj.features.mom.register.data.datasources.remote.KtorRemoteMomRegisterDataSource
import com.evelolvetech.momproj.features.mom.register.presentation.MomRegistrationViewModel
import io.ktor.client.HttpClient
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

actual fun createRemoteMomRegisterDataSource(): IRemoteMomRegisterDataSource {
    return IosMomRegisterDataSourceFactory().create()
}

actual fun platformMomRegisterPresentationModule(): org.koin.core.module.Module = module {
    factoryOf(::MomRegistrationViewModel)
}

class IosMomRegisterDataSourceFactory : KoinComponent {
    private val httpClient: HttpClient by inject()

    fun create(): IRemoteMomRegisterDataSource {
        return KtorRemoteMomRegisterDataSource(httpClient)
    }
}
