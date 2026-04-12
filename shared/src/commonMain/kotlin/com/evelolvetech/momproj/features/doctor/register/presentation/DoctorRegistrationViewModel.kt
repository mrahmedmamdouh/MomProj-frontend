package com.evelolvetech.momproj.features.doctor.register.presentation

import com.evelolvetech.momproj.features.doctor.register.domain.usecases.RegisterDoctorUseCase
import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.presentation.base.handleApiError
import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import shared.localization.LocalizedString
import com.evelolvetech.momproj.shared.utils.LoggingHelper
import shared.error.domain.ErrorCode

class DoctorRegistrationViewModel(
    private val registerDoctorUseCase: RegisterDoctorUseCase,
    private val appStateManager: AppStateManager
) : BaseViewModel<DoctorRegistrationUiState, DoctorRegistrationEffect, DoctorRegistrationEvent>(
    DoctorRegistrationUiState()
) {

    companion object {
        private const val TAG = "DoctorRegistrationVM"
    }

    override fun handleEvent(event: DoctorRegistrationEvent) {
        when (event) {
            is DoctorRegistrationEvent.LoadData -> loadData()
            is DoctorRegistrationEvent.FullNameChanged -> handleFullNameChanged(event.fullName)
            is DoctorRegistrationEvent.EmailChanged -> handleEmailChanged(event.email)
            is DoctorRegistrationEvent.PasswordChanged -> handlePasswordChanged(event.password)
            is DoctorRegistrationEvent.ConfirmPasswordChanged -> handleConfirmPasswordChanged(event.confirmPassword)
            is DoctorRegistrationEvent.PhoneChanged -> handlePhoneChanged(event.phone)
            is DoctorRegistrationEvent.SpecializationChanged -> handleSpecializationChanged(event.specialization)
            is DoctorRegistrationEvent.DoctorPhotoSelected -> handleDoctorPhotoSelected(event.photoUrl)
            is DoctorRegistrationEvent.NidFrontPhotoSelected -> handleNidFrontPhotoSelected(event.photoUrl)
            is DoctorRegistrationEvent.NidBackPhotoSelected -> handleNidBackPhotoSelected(event.photoUrl)
            is DoctorRegistrationEvent.TogglePasswordVisibility -> togglePasswordVisibility()
            is DoctorRegistrationEvent.ToggleConfirmPasswordVisibility -> toggleConfirmPasswordVisibility()
            is DoctorRegistrationEvent.SubmitRegistration -> submitRegistration()
            is DoctorRegistrationEvent.TakeDoctorPhoto -> takeDoctorPhoto()
            is DoctorRegistrationEvent.TakeNidFrontPhoto -> takeNidFrontPhoto()
            is DoctorRegistrationEvent.TakeNidBackPhoto -> takeNidBackPhoto()
            is DoctorRegistrationEvent.SelectDoctorPhotoFromGallery -> selectDoctorPhotoFromGallery()
            is DoctorRegistrationEvent.SelectNidFrontPhotoFromGallery -> selectNidFrontPhotoFromGallery()
            is DoctorRegistrationEvent.SelectNidBackPhotoFromGallery -> selectNidBackPhotoFromGallery()
        }
    }

    private fun loadData() {
        updateState(currentState.copy(isLoading = false))
    }

    private fun handleFullNameChanged(fullName: String) {
        val nameError = if (fullName.isBlank()) LocalizedString.VALIDATION_FIELD_REQUIRED.key else null
        updateState(
            currentState.copy(
                fullName = fullName,
                nameError = nameError
            )
        )
        validateForm()
    }

    private fun handleEmailChanged(email: String) {
        val emailError = when {
            email.isBlank() -> LocalizedString.VALIDATION_FIELD_REQUIRED.key
            !isValidEmail(email) -> LocalizedString.VALIDATION_EMAIL_INVALID.key
            else -> null
        }
        updateState(
            currentState.copy(
                email = email,
                emailError = emailError
            )
        )
        validateForm()
    }

    private fun handlePasswordChanged(password: String) {
        val passwordError = when {
            password.isBlank() -> LocalizedString.VALIDATION_FIELD_REQUIRED.key
            password.length < 6 -> LocalizedString.VALIDATION_PASSWORD_SHORT.key
            else -> null
        }
        updateState(
            currentState.copy(
                password = password,
                passwordError = passwordError
            )
        )
        validateForm()
    }

    private fun handleConfirmPasswordChanged(confirmPassword: String) {
        updateState(currentState.copy(confirmPassword = confirmPassword))
        validateForm()
    }

    private fun handlePhoneChanged(phone: String) {
        val filteredPhone = phone.filter { it.isDigit() || it in "+- ()" }
        val phoneError = if (filteredPhone.isBlank()) LocalizedString.VALIDATION_FIELD_REQUIRED.key else null
        updateState(
            currentState.copy(
                phone = filteredPhone,
                phoneError = phoneError
            )
        )
        validateForm()
    }

    private fun handleSpecializationChanged(specialization: String) {
        updateState(currentState.copy(selectedSpecialization = specialization))
        validateForm()
    }

    private fun handleDoctorPhotoSelected(photoUrl: String) {
        updateState(currentState.copy(
            doctorPhotoUrl = photoUrl,
            isDoctorPhotoSelected = photoUrl.isNotBlank()
        ))
        validateForm()
    }

    private fun handleNidFrontPhotoSelected(photoUrl: String) {
        updateState(currentState.copy(
            nidFrontPhotoUrl = photoUrl,
            isNidFrontPhotoSelected = photoUrl.isNotBlank()
        ))
        validateForm()
    }

    private fun handleNidBackPhotoSelected(photoUrl: String) {
        updateState(currentState.copy(
            nidBackPhotoUrl = photoUrl,
            isNidBackPhotoSelected = photoUrl.isNotBlank()
        ))
        validateForm()
    }

    private fun togglePasswordVisibility() {
        updateState(currentState.copy(isPasswordVisible = !currentState.isPasswordVisible))
    }

    private fun toggleConfirmPasswordVisibility() {
        updateState(currentState.copy(isConfirmPasswordVisible = !currentState.isConfirmPasswordVisible))
    }

    private fun submitRegistration() {
        if (!currentState.isFormValid) {
            handleApiError(
                error = Exception("Please fill in all required fields correctly"),
                operationName = "validateRegistrationForm"
            )
            return
        }

        updateState(currentState.copy(isLoading = true, error = null))

        launchCoroutine {
            try {
                val result = registerDoctorUseCase.execute(
                    fullName = currentState.fullName,
                    email = currentState.email,
                    password = currentState.password,
                    phone = currentState.phone,
                    specialization = currentState.selectedSpecialization,
                    doctorPhotoBase64 = currentState.doctorPhotoUrl,
                    nidFrontPhotoBase64 = currentState.nidFrontPhotoUrl,
                    nidBackPhotoBase64 = currentState.nidBackPhotoUrl
                )

                result.fold(
                    onSuccess = { response ->
                        updateState(currentState.copy(isLoading = false))
                        appStateManager.saveAuthSession(
                            token = response.token,
                            userId = response.userId,
                            userType = UserType.DOCTOR,
                            refreshToken = response.refreshToken
                        )
                        sendEffect(DoctorRegistrationEffect.NavigateToDoctorHome(response.userId))
                    },
                    onFailure = { error ->
                        updateState(currentState.copy(isLoading = false))
                        handleApiError(
                            error = error,
                            operationName = "registerDoctor",
                            onRetry = { submitRegistration() }
                        )
                    }
                )
            } catch (e: Exception) {
                updateState(currentState.copy(isLoading = false))
                handleApiError(
                    error = e,
                    operationName = "registerDoctor",
                    onRetry = { submitRegistration() }
                )
            }
        }
    }

    private fun takeDoctorPhoto() {
        sendEffect(DoctorRegistrationEffect.OpenCamera)
    }

    private fun takeNidFrontPhoto() {
        sendEffect(DoctorRegistrationEffect.OpenCamera)
    }

    private fun takeNidBackPhoto() {
        sendEffect(DoctorRegistrationEffect.OpenCamera)
    }

    private fun selectDoctorPhotoFromGallery() {
        sendEffect(DoctorRegistrationEffect.OpenGallery)
    }

    private fun selectNidFrontPhotoFromGallery() {
        sendEffect(DoctorRegistrationEffect.OpenGallery)
    }

    private fun selectNidBackPhotoFromGallery() {
        sendEffect(DoctorRegistrationEffect.OpenGallery)
    }

    private fun validateForm() {
        val state = currentState
        val isValid = state.fullName.isNotBlank() &&
                state.email.isNotBlank() &&
                state.password.isNotBlank() &&
                state.confirmPassword.isNotBlank() &&
                state.phone.isNotBlank() &&
                state.selectedSpecialization.isNotBlank() &&
                state.selectedSpecialization != "NONE" &&
                state.password == state.confirmPassword &&
                state.password.length >= 6 &&
                isValidEmail(state.email) &&
                !state.doctorPhotoUrl.isNullOrBlank() &&
                !state.nidFrontPhotoUrl.isNullOrBlank() &&
                !state.nidBackPhotoUrl.isNullOrBlank() &&
                state.nameError == null &&
                state.emailError == null &&
                state.passwordError == null &&
                state.phoneError == null

        updateState(currentState.copy(isFormValid = isValid))
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return email.matches(emailRegex)
    }
}
