package com.evelolvetech.momproj.features.mom.register.presentation

import com.evelolvetech.momproj.features.mom.register.domain.usecases.RegisterMomUseCase
import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.presentation.base.handleApiError
import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import shared.localization.LocalizedString
import com.evelolvetech.momproj.shared.utils.LoggingHelper

class MomRegistrationViewModel(
    private val registerMomUseCase: RegisterMomUseCase,
    private val appStateManager: AppStateManager
) : BaseViewModel<MomRegistrationUiState, MomRegistrationEffect, MomRegistrationEvent>(
    MomRegistrationUiState()
) {

    companion object {
        private const val TAG = "MomRegistrationVM"
    }

    override fun handleEvent(event: MomRegistrationEvent) {
        when (event) {
            is MomRegistrationEvent.EmailChanged -> {
                updateState(currentState.copy(email = event.email))
                validateForm()
            }

            is MomRegistrationEvent.PasswordChanged -> {
                updateState(currentState.copy(password = event.password))
                validateForm()
            }

            is MomRegistrationEvent.ConfirmPasswordChanged -> {
                updateState(currentState.copy(confirmPassword = event.confirmPassword))
                validateForm()
            }

            is MomRegistrationEvent.FullNameChanged -> {
                updateState(currentState.copy(fullName = event.fullName))
                validateForm()
            }

            is MomRegistrationEvent.PhoneChanged -> {
                val filteredPhone = event.phone.filter { it.isDigit() || it in "+- ()" }
                updateState(currentState.copy(phone = filteredPhone))
                validateForm()
            }

            is MomRegistrationEvent.MaritalStatusChanged -> {
                updateState(currentState.copy(maritalStatus = event.maritalStatus))
                validateForm()
            }

            is MomRegistrationEvent.MomPhotoSelected -> {
                updateState(currentState.copy(
                    momPhotoUrl = event.photoUrl,
                    isMomPhotoSelected = event.photoUrl.isNotBlank()
                ))
                validateForm()
            }

            is MomRegistrationEvent.NidFrontPhotoSelected -> {
                updateState(currentState.copy(
                    nidFrontPhotoUrl = event.photoUrl,
                    isNidFrontPhotoSelected = event.photoUrl.isNotBlank()
                ))
                validateForm()
            }

            is MomRegistrationEvent.NidBackPhotoSelected -> {
                updateState(currentState.copy(
                    nidBackPhotoUrl = event.photoUrl,
                    isNidBackPhotoSelected = event.photoUrl.isNotBlank()
                ))
                validateForm()
            }

            is MomRegistrationEvent.SubmitRegistration -> {
                submitRegistration()
            }
        }
    }

    private fun validateForm() {
        val state = currentState
        val isValid = state.email.isNotBlank() &&
                state.password.isNotBlank() &&
                state.confirmPassword.isNotBlank() &&
                state.fullName.isNotBlank() &&
                state.phone.isNotBlank() &&
                state.password == state.confirmPassword &&
                state.momPhotoUrl.isNotBlank() &&
                state.nidFrontPhotoUrl.isNotBlank() &&
                state.nidBackPhotoUrl.isNotBlank()

        updateState(currentState.copy(isFormValid = isValid))
    }

    private fun submitRegistration() {
        if (!currentState.isFormValid) {
            handleApiError(
                error = Exception(LocalizedString.VALIDATION_FIELD_REQUIRED.key),
                operationName = "Form validation",
                onRetry = null
            )
            return
        }

        updateState(currentState.copy(isLoading = true))

        launchCoroutine {
            try {
                val result = registerMomUseCase.execute(
                    fullName = currentState.fullName,
                    email = currentState.email,
                    password = currentState.password,
                    phone = currentState.phone,
                    maritalStatus = currentState.maritalStatus,
                    photoUrl = currentState.momPhotoUrl,
                    nidFrontPhotoUrl = currentState.nidFrontPhotoUrl,
                    nidBackPhotoUrl = currentState.nidBackPhotoUrl
                )

                result.onSuccess { registrationResponse ->
                    appStateManager.saveAuthSession(
                        token = registrationResponse.token,
                        userType = UserType.valueOf(registrationResponse.userType.uppercase()),
                        userId = registrationResponse.userId,
                        refreshToken = registrationResponse.refreshToken
                    )
                    
                    updateState(currentState.copy(isLoading = false))
                    sendEffect(MomRegistrationEffect.NavigateToMomHome(registrationResponse.userId))
                }.onFailure { error ->
                    updateState(currentState.copy(isLoading = false))
                    handleApiError(
                        error = error,
                        operationName = "Submit registration",
                        onRetry = { submitRegistration() }
                    )
                }
            } catch (e: Exception) {
                updateState(currentState.copy(isLoading = false))
                handleApiError(
                    error = e,
                    operationName = "Submit registration",
                    onRetry = { submitRegistration() }
                )
            }
        }
    }
}
