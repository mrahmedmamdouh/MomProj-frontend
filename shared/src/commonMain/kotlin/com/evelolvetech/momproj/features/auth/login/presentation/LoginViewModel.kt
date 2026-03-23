package com.evelolvetech.momproj.features.auth.login.presentation

import com.evelolvetech.momproj.features.auth.login.domain.usecases.LoginUseCase
import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.presentation.base.handleApiError
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val appStateManager: AppStateManager
) : BaseViewModel<LoginUiState, LoginEffect, LoginEvent>(
    initialState = LoginUiState()
) {

    override fun handleEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged -> {
                updateState(currentState.copy(email = event.email))
                validateForm()
            }

            is LoginEvent.PasswordChanged -> {
                updateState(currentState.copy(password = event.password))
                validateForm()
            }

            is LoginEvent.NavigateToMomRegistration -> {
                sendEffect(LoginEffect.NavigateToMomRegistration)
            }

            is LoginEvent.NavigateToDoctorRegistration -> {
                sendEffect(LoginEffect.NavigateToDoctorRegistration)
            }

            is LoginEvent.Login -> {
                performLogin()
            }
        }
    }

    private fun validateForm() {
        val state = currentState
        val isValid = state.email.isNotBlank() &&
                state.password.isNotBlank() &&
                isValidEmail(state.email)

        updateState(currentState.copy(isFormValid = isValid))
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return email.matches(emailRegex)
    }

    private fun performLogin() {
        if (!currentState.isFormValid) {
            handleApiError(
                error = Exception("Please enter valid email and password"),
                operationName = "validateForm"
            )
            return
        }

        updateState(currentState.copy(isLoading = true))

        launchCoroutine {
            val result = loginUseCase.execute(
                email = currentState.email,
                password = currentState.password
            )

            result.onSuccess { loginResponse ->
                updateState(currentState.copy(isLoading = false))
                val userType = loginResponse.userType.uppercase()
                when (userType) {
                    "MOM" -> sendEffect(LoginEffect.NavigateToMomDashboard)
                    "DOCTOR" -> sendEffect(LoginEffect.NavigateToDoctorDashboard)
                    else -> {
                        handleApiError(
                            error = Exception("Authentication failed"),
                            operationName = "login"
                        )
                    }
                }
                appStateManager.checkAuthenticationState()
            }.onFailure { error ->
                updateState(currentState.copy(isLoading = false))
                handleApiError(
                    error = error,
                    operationName = "login",
                    onRetry = { performLogin() }
                )
            }
        }
    }
}
