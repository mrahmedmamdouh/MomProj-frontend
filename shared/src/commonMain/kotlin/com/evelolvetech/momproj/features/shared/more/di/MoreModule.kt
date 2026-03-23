package com.evelolvetech.momproj.features.shared.more.di

import com.evelolvetech.momproj.features.shared.more.presentation.MoreViewModel
import org.koin.dsl.module

val moreModule = module {
    includes(platformMorePresentationModule())
}

expect fun platformMorePresentationModule(): org.koin.core.module.Module