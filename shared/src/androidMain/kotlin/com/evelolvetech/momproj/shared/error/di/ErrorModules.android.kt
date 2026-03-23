package com.evelolvetech.momproj.shared.error.di

import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual fun platformErrorPresentationModule(): Module = module {
    singleOf(::GlobalErrorViewModel)
}