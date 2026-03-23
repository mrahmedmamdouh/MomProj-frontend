package com.evelolvetech.momproj.features.splash.presentation

import com.evelolvetech.momproj.shared.auth.domain.usecases.AuthSession
import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class SplashUiState(
    val isLoading: Boolean = true,
    val isInitialized: Boolean = false
) : UiState()

sealed class SplashEvent : Event() {
    object Initialize : SplashEvent()
}

sealed class SplashEffect : Effect() {
    object NavigateToLogin : SplashEffect()
    data class NavigateToMomDashboard(val authSession: AuthSession) : SplashEffect()
    data class NavigateToDoctorDashboard(val authSession: AuthSession) : SplashEffect()
}