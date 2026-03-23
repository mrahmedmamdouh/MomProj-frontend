package com.evelolvetech.momproj.features.mom.streaming.di

import com.evelolvetech.momproj.features.mom.streaming.data.datasources.remote.IRemoteStreamingDataSource
import com.evelolvetech.momproj.features.mom.streaming.data.datasources.remote.KtorRemoteStreamingDataSource
import com.evelolvetech.momproj.features.mom.streaming.presentation.StreamingViewModel
import org.koin.dsl.module

val streamingDataModule = module {
    single<IRemoteStreamingDataSource> { KtorRemoteStreamingDataSource(get()) }
}

val streamingPresentationModule = module {
    factory { StreamingViewModel(get()) }
}
