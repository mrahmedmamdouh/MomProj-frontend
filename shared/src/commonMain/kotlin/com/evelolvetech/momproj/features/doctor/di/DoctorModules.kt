package com.evelolvetech.momproj.features.doctor.di

import com.evelolvetech.momproj.features.doctor.dashboard.di.doctorDashboardDataModule
import com.evelolvetech.momproj.features.doctor.dashboard.di.doctorDashboardDomainModule
import com.evelolvetech.momproj.features.doctor.dashboard.di.doctorDashboardPresentationModule
import com.evelolvetech.momproj.features.doctor.profile.di.doctorProfileDataModule
import com.evelolvetech.momproj.features.doctor.profile.di.doctorProfileDomainModule
import com.evelolvetech.momproj.features.doctor.profile.di.doctorProfilePresentationModule
import com.evelolvetech.momproj.features.doctor.register.di.doctorRegisterDataModule
import com.evelolvetech.momproj.features.doctor.register.di.doctorRegisterDomainModule
import com.evelolvetech.momproj.features.doctor.register.di.doctorRegisterPresentationModule
import com.evelolvetech.momproj.features.doctor.sessions.di.doctorSessionsDataModule
import com.evelolvetech.momproj.features.doctor.sessions.di.doctorSessionsPresentationModule
import org.koin.core.module.Module

val doctorModule: List<Module> = listOf(
    doctorRegisterDataModule,
    doctorRegisterDomainModule,
    doctorRegisterPresentationModule,
    doctorProfileDataModule,
    doctorProfileDomainModule,
    doctorProfilePresentationModule,
    doctorDashboardDataModule,
    doctorDashboardDomainModule,
    doctorDashboardPresentationModule,
    doctorSessionsDataModule,
    doctorSessionsPresentationModule
)
