package com.evelolvetech.momproj.di

import org.koin.core.module.Module
import org.koin.dsl.module

val presentationModule = module {
    includes(platformPresentationModule())
}

expect fun platformPresentationModule(): Module
