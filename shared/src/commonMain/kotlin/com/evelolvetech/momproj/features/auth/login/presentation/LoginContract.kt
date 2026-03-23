package com.evelolvetech.momproj.features.auth.login.presentation

import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isFormValid: Boolean = false,
) : UiState()

sealed class LoginEffect : Effect() {
    data object NavigateToMomRegistration : LoginEffect()
    data object NavigateToDoctorRegistration : LoginEffect()
    data object NavigateToMomDashboard : LoginEffect()
    data object NavigateToDoctorDashboard : LoginEffect()
}

sealed class LoginEvent : Event() {
    data class EmailChanged(val email: String) : LoginEvent()
    data class PasswordChanged(val password: String) : LoginEvent()
    data object NavigateToMomRegistration : LoginEvent()
    data object NavigateToDoctorRegistration : LoginEvent()
    data object Login : LoginEvent()
}
