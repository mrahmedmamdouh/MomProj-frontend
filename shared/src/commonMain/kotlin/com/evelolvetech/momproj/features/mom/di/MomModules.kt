package com.evelolvetech.momproj.features.mom.di

import com.evelolvetech.momproj.features.mom.dashboard.di.momDashboardDataModule
import com.evelolvetech.momproj.features.mom.dashboard.di.momDashboardDomainModule
import com.evelolvetech.momproj.features.mom.dashboard.di.momDashboardPresentationModule
import com.evelolvetech.momproj.features.mom.profile.di.momProfileDataModule
import com.evelolvetech.momproj.features.mom.profile.di.momProfileDomainModule
import com.evelolvetech.momproj.features.mom.profile.di.momProfilePresentationModule
import com.evelolvetech.momproj.features.mom.register.di.momRegisterDataModule
import com.evelolvetech.momproj.features.mom.register.di.momRegisterDomainModule
import com.evelolvetech.momproj.features.mom.register.di.momRegisterPresentationModule
import com.evelolvetech.momproj.features.mom.sessions.di.sessionsDataModule
import com.evelolvetech.momproj.features.mom.sessions.di.sessionsDomainModule
import com.evelolvetech.momproj.features.mom.sessions.di.sessionsPresentationModule
import com.evelolvetech.momproj.features.mom.persona.di.personaDataModule
import com.evelolvetech.momproj.features.mom.persona.di.personaDomainModule
import com.evelolvetech.momproj.features.mom.persona.di.personaPresentationModule
import com.evelolvetech.momproj.features.mom.store.di.storeDataModule
import com.evelolvetech.momproj.features.mom.store.di.storePresentationModule
import com.evelolvetech.momproj.features.mom.streaming.di.streamingDataModule
import com.evelolvetech.momproj.features.mom.streaming.di.streamingPresentationModule
import org.koin.core.module.Module

val momModule: List<Module> = listOf(
    momRegisterDataModule,
    momRegisterDomainModule,
    momRegisterPresentationModule,
    momProfileDataModule,
    momProfileDomainModule,
    momProfilePresentationModule,
    momDashboardDataModule,
    momDashboardDomainModule,
    momDashboardPresentationModule,
    sessionsDataModule,
    sessionsDomainModule,
    sessionsPresentationModule,
    personaDataModule,
    personaDomainModule,
    personaPresentationModule,
    storeDataModule,
    storePresentationModule,
    streamingDataModule,
    streamingPresentationModule
)
