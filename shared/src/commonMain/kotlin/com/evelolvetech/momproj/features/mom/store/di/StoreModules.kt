package com.evelolvetech.momproj.features.mom.store.di

import com.evelolvetech.momproj.features.mom.store.data.datasources.remote.IRemoteStoreDataSource
import com.evelolvetech.momproj.features.mom.store.data.datasources.remote.KtorRemoteStoreDataSource
import com.evelolvetech.momproj.features.mom.store.data.repositories.StoreRepositoryImpl
import com.evelolvetech.momproj.features.mom.store.domain.repositories.IStoreRepository
import com.evelolvetech.momproj.features.mom.store.presentation.StoreViewModel
import com.evelolvetech.momproj.features.mom.store.presentation.CartViewModel
import org.koin.dsl.module

val storeDataModule = module {
    single<IRemoteStoreDataSource> { KtorRemoteStoreDataSource(get()) }
    factory<IStoreRepository> { StoreRepositoryImpl(get()) }
}

val storePresentationModule = module {
    factory { StoreViewModel(get()) }
    factory { CartViewModel(get()) }
}
