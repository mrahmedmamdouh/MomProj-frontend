package com.evelolvetech.momproj.features.doctor.profile.presentation

import com.evelolvetech.momproj.features.doctor.profile.domain.usecases.GetDoctorProfileUseCase
import com.evelolvetech.momproj.features.doctor.profile.domain.usecases.UpdateDoctorProfileUseCase
import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.presentation.base.handleApiError


class DoctorProfileViewModel(
    private val getDoctorProfileUseCase: GetDoctorProfileUseCase,
    private val updateDoctorProfileUseCase: UpdateDoctorProfileUseCase
) : BaseViewModel<DoctorProfileUiState, DoctorProfileEffect, DoctorProfileEvent>(
    DoctorProfileUiState(availableSpecializations = getLocalizedSpecializations())
) {

    companion object {
        private fun getLocalizedSpecializations(): List<SpecializationOption> {
            return listOf(
                SpecializationOption("GENERAL_MEDICINE", "doctor_registration_general"),
                SpecializationOption("PEDIATRICS", "doctor_registration_pediatrics"),
                SpecializationOption("GYNECOLOGY", "doctor_registration_obstetrics"),
                SpecializationOption("CARDIOLOGY", "doctor_registration_cardiology"),
                SpecializationOption("ORTHOPEDICS", "doctor_registration_orthopedics")
            )
        }
    }

    init {
        loadProfile()
    }

    override fun handleEvent(event: DoctorProfileEvent) {
        when (event) {
            is DoctorProfileEvent.LoadProfile -> loadProfile()
            is DoctorProfileEvent.EditProfile -> enableEditMode()
            is DoctorProfileEvent.SaveProfile -> saveProfile()
            is DoctorProfileEvent.CancelEdit -> cancelEdit()
            is DoctorProfileEvent.NavigateBack -> {
                sendEffect(DoctorProfileEffect.NavigateBack)
            }

            is DoctorProfileEvent.RequestPhotoChange -> {
                updateState(currentState.copy(showPhotoDialog = true))
            }

            is DoctorProfileEvent.DismissPhotoDialog -> {
                updateState(currentState.copy(showPhotoDialog = false))
            }

            is DoctorProfileEvent.PhotoUriReceived -> {
                updateState(currentState.copy(showPhotoDialog = false))
                sendEffect(DoctorProfileEffect.OpenGallery)
            }

            is DoctorProfileEvent.PhotoSelected -> {
                updateState(
                    currentState.copy(
                        selectedPhotoBase64 = event.base64Data,
                        isPhotoChanged = true
                    )
                )
            }

            is DoctorProfileEvent.FullNameChanged -> {
                updateState(currentState.copy(fullName = event.name))
            }

            is DoctorProfileEvent.EmailChanged -> {
                updateState(currentState.copy(email = event.email))
            }

            is DoctorProfileEvent.PhoneChanged -> {
                val filteredPhone = event.phone.filter { it.isDigit() || it in "+- ()" }
                updateState(currentState.copy(phone = filteredPhone))
            }

            is DoctorProfileEvent.SpecializationChanged -> {
                updateState(currentState.copy(specialization = event.specialization))
            }

            is DoctorProfileEvent.LicenseNumberChanged -> {
                updateState(currentState.copy(licenseNumber = event.licenseNumber))
            }

            is DoctorProfileEvent.PhotoUrlChanged -> {
                updateState(currentState.copy(photoUrl = event.url))
            }
        }
    }

    private fun loadProfile() {
        updateState(currentState.copy(isLoading = true))

        launchCoroutine {
            try {
                val result = getDoctorProfileUseCase.execute()
                result.onSuccess { doctor ->
                    if (doctor != null) {
                        updateState(
                            currentState.copy(
                                isLoading = false,
                                profileResult = "Profile loaded: ${doctor.name}",
                                fullName = doctor.name,
                                email = doctor.email,
                                phone = doctor.phone,
                                specialization = doctor.specialization,
                                photoUrl = doctor.photoUrl ?: ""
                            )
                        )
                    } else {
                        updateState(
                            currentState.copy(
                                isLoading = false,
                                profileResult = "No profile data"
                            )
                        )
                    }
                }.onFailure { error ->
                    updateState(currentState.copy(isLoading = false))
                    handleApiError(
                        error = error,
                        operationName = "loadProfile",
                        onRetry = { loadProfile() }
                    )
                }
            } catch (e: Exception) {
                updateState(currentState.copy(isLoading = false))
                handleApiError(
                    error = e,
                    operationName = "loadProfile",
                    onRetry = { loadProfile() }
                )
            }
        }
    }

    private fun enableEditMode() {
        updateState(currentState.copy(isEditing = true))
    }

    private fun cancelEdit() {
        updateState(
            currentState.copy(
                isEditing = false,
                selectedPhotoBase64 = null,
                isPhotoChanged = false,
                showPhotoDialog = false
            )
        )
        loadProfile()
    }

    private fun saveProfile() {
        updateState(currentState.copy(isLoading = true))

        launchCoroutine {
            try {
                val photoToUpload = if (currentState.isPhotoChanged) {
                    currentState.selectedPhotoBase64
                } else {
                    null
                }
                
                val result = updateDoctorProfileUseCase.execute(
                    name = currentState.fullName,
                    phone = currentState.phone,
                    specialization = currentState.specialization,
                    doctorPhotoBase64 = photoToUpload
                )

                result.onSuccess { doctor ->
                    updateState(
                        currentState.copy(
                            isLoading = false,
                            isEditing = false,
                            profileResult = "Profile updated: ${doctor.name}",
                            selectedPhotoBase64 = null,
                            isPhotoChanged = false,
                            showPhotoDialog = false,
                            photoUrl = doctor.photoUrl ?: currentState.photoUrl
                        )
                    )
                }.onFailure { error ->
                    updateState(currentState.copy(isLoading = false))
                    handleApiError(
                        error = error,
                        operationName = "saveProfile",
                        onRetry = { saveProfile() }
                    )
                }
            } catch (e: Exception) {
                updateState(currentState.copy(isLoading = false))
                handleApiError(
                    error = e,
                    operationName = "saveProfile",
                    onRetry = { saveProfile() }
                )
            }
        }
    }
}