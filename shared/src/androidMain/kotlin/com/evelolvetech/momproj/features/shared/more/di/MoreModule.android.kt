package com.evelolvetech.momproj.features.shared.more.di

import com.evelolvetech.momproj.features.shared.more.presentation.MoreViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

actual fun platformMorePresentationModule(): Module = module {
    viewModelOf(::MoreViewModel)
}