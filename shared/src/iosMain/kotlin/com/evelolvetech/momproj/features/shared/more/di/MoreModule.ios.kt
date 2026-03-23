package com.evelolvetech.momproj.features.shared.more.di

import com.evelolvetech.momproj.features.shared.more.presentation.MoreViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

actual fun platformMorePresentationModule(): Module = module {
    factoryOf(::MoreViewModel)
}