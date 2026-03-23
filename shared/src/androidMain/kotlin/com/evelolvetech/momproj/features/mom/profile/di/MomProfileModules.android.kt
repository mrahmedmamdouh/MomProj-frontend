package com.evelolvetech.momproj.features.mom.profile.di

import com.evelolvetech.momproj.features.mom.profile.data.datasources.remote.IRemoteMomProfileDataSource
import com.evelolvetech.momproj.features.mom.profile.data.datasources.remote.KtorRemoteMomProfileDataSource
import com.evelolvetech.momproj.features.mom.profile.presentation.MomProfileViewModel
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

actual fun createRemoteMomProfileDataSource(): IRemoteMomProfileDataSource {
    return AndroidMomProfileDataSourceFactory().create()
}

actual fun platformMomProfilePresentationModule(): Module = module {
    viewModelOf(::MomProfileViewModel)
}

class AndroidMomProfileDataSourceFactory : KoinComponent {
    private val authenticatedClientProvider: AuthenticatedHttpClientProvider by inject()

    fun create(): IRemoteMomProfileDataSource {
        return KtorRemoteMomProfileDataSource(authenticatedClientProvider)
    }
}
