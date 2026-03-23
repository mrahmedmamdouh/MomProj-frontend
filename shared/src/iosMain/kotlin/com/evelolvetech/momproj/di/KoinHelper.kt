package com.evelolvetech.momproj.di

import com.evelolvetech.momproj.features.auth.login.presentation.LoginViewModel
import com.evelolvetech.momproj.features.doctor.dashboard.presentation.DoctorDashboardViewModel
import com.evelolvetech.momproj.features.doctor.profile.presentation.DoctorProfileViewModel
import com.evelolvetech.momproj.features.doctor.register.presentation.DoctorRegistrationViewModel
import com.evelolvetech.momproj.features.mom.dashboard.presentation.MomDashboardViewModel
import com.evelolvetech.momproj.features.mom.profile.presentation.MomProfileViewModel
import com.evelolvetech.momproj.features.mom.register.presentation.MomRegistrationViewModel
import com.evelolvetech.momproj.features.splash.presentation.SplashViewModel
import com.evelolvetech.momproj.shared.error.domain.usecases.GlobalErrorUseCase
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorViewModel

import com.evelolvetech.momproj.presentation.viewmodels.SuccessViewModel
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import com.evelolvetech.momproj.shared.error.domain.usecases.IGlobalErrorUseCase
import com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject

abstract class KoinInjector : KoinComponent

class HomeInjector : KoinInjector() {

}

class RegistrationInjector : KoinInjector() {
    val momRegistrationViewModel: MomRegistrationViewModel by inject()
}

class DoctorRegistrationInjector : KoinInjector() {
    val doctorRegistrationViewModel: DoctorRegistrationViewModel by inject()
}

class MomProfileInjector : KoinInjector() {
    val momProfileViewModel: MomProfileViewModel by inject()
}

class DoctorProfileInjector : KoinInjector() {
    val doctorProfileViewModel: DoctorProfileViewModel by inject()
}

class MomDashboardInjector : KoinInjector() {
    val momDashboardViewModel: MomDashboardViewModel by inject()
}

class SuccessInjector : KoinInjector() {
    val successViewModel: SuccessViewModel by inject()
}

class KoinHelper : KoinComponent {
    companion object {
        val shared = KoinHelper()
    }

    fun getLoginViewModel(): LoginViewModel = get()
    fun getSplashViewModel(): SplashViewModel = get()

    fun getMomRegistrationViewModel(): MomRegistrationViewModel = get()
    fun getDoctorRegistrationViewModel(): DoctorRegistrationViewModel = get()
    fun getMomProfileViewModel(): MomProfileViewModel = get()
    fun getDoctorProfileViewModel(): DoctorProfileViewModel = get()
    fun getMomDashboardViewModel(): MomDashboardViewModel = get()
    fun getDoctorDashboardViewModel(): DoctorDashboardViewModel = get()
    fun getSuccessViewModel(): SuccessViewModel = get()
    fun getAppStateManager(): AppStateManager = get()
    fun getGlobalErrorViewModel(): GlobalErrorViewModel = get()
    fun getGlobalErrorUseCase(): IGlobalErrorUseCase = get()
    fun getLanguagePreferences(): ILanguagePreferences = get()
    fun getAuthenticatedHttpClientProvider(): AuthenticatedHttpClientProvider = get()
}
