package com.evelolvetech.momproj.features.mom.profile.presentation

import com.evelolvetech.momproj.features.mom.profile.domain.usecases.GetMomProfileUseCase
import com.evelolvetech.momproj.features.mom.profile.domain.usecases.UpdateMomProfileUseCase
import com.evelolvetech.momproj.features.mom.shared.domain.entities.MaritalStatus
import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.presentation.base.handleApiError


class MomProfileViewModel(
    private val getMomProfileUseCase: GetMomProfileUseCase,
    private val updateMomProfileUseCase: UpdateMomProfileUseCase
) : BaseViewModel<MomProfileUiState, MomProfileEffect, MomProfileEvent>(
    MomProfileUiState(
        availableMaritalStatusOptions = MomProfileViewModel.createMaritalStatusOptions()
    )
) {

    companion object {
        fun createMaritalStatusOptions(): List<MaritalStatusOption> {
            return listOf(
                MaritalStatusOption(MaritalStatus.SINGLE, "Single"),
                MaritalStatusOption(MaritalStatus.MARRIED, "Married"),
                MaritalStatusOption(MaritalStatus.DIVORCED, "Divorced"),
                MaritalStatusOption(MaritalStatus.WIDOWED, "Widowed")
            )
        }
    }

    init {
        loadProfile()
    }

    override fun handleEvent(event: MomProfileEvent) {
        when (event) {
            is MomProfileEvent.LoadProfile -> loadProfile()
            is MomProfileEvent.EditProfile -> enableEditMode()
            is MomProfileEvent.SaveProfile -> handleSaveProfile()
            is MomProfileEvent.CancelEdit -> cancelEdit()
            is MomProfileEvent.NavigateBack -> {
                sendEffect(MomProfileEffect.NavigateBack)
            }

            is MomProfileEvent.RequestPhotoChange -> {
                updateState(currentState.copy(showPhotoDialog = true))
            }

            is MomProfileEvent.DismissPhotoDialog -> {
                updateState(currentState.copy(showPhotoDialog = false))
            }

            is MomProfileEvent.PhotoUriReceived -> {
                updateState(currentState.copy(showPhotoDialog = false))
                sendEffect(MomProfileEffect.OpenGallery)
            }

            is MomProfileEvent.PhotoSelected -> {
                updateState(
                    currentState.copy(
                        selectedPhotoBase64 = event.base64Data,
                        isPhotoChanged = true
                    )
                )
            }

            is MomProfileEvent.FullNameChanged -> {
                updateState(currentState.copy(fullName = event.name))
            }

            is MomProfileEvent.EmailChanged -> {
                updateState(currentState.copy(email = event.email))
            }

            is MomProfileEvent.PhoneChanged -> {
                val filteredPhone = event.phone.filter { it.isDigit() || it in "+- ()" }
                updateState(currentState.copy(phone = filteredPhone))
            }

            is MomProfileEvent.MaritalStatusChanged -> {
                updateState(currentState.copy(maritalStatus = event.status))
            }

            is MomProfileEvent.PhotoUrlChanged -> {
                updateState(currentState.copy(photoUrl = event.url))
            }


        }
    }

    private fun loadProfile() {
        updateState(currentState.copy(isLoading = true))

        launchCoroutine {
            try {
                val result = getMomProfileUseCase.execute()
                result.onSuccess { profileModel ->
                    profileModel?.let { profile ->
                        updateState(
                            currentState.copy(
                                isLoading = false,
                                fullName = profile.fullName,
                                email = profile.email,
                                phone = profile.phone,
                                maritalStatus = MaritalStatus.valueOf(profile.maritalStatus),
                                photoUrl = profile.photoUrl ?: "",
                                profileResult = "Profile loaded successfully"
                            )
                        )
                    } ?: run {
                        updateState(currentState.copy(isLoading = false))
                        handleApiError(
                            error = Exception("Profile not found"),
                            operationName = "loadProfile",
                            onRetry = { loadProfile() }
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

    private fun handleSaveProfile() {
        updateState(currentState.copy(isLoading = true))
        
        launchCoroutine {
            try {
                val photoToUpload = if (currentState.isPhotoChanged) {
                    currentState.selectedPhotoBase64
                } else {
                    null
                }
                
                val result = updateMomProfileUseCase.execute(
                    fullName = currentState.fullName,
                    phone = currentState.phone,
                    maritalStatus = currentState.maritalStatus.name,
                    momPhotoBase64 = photoToUpload
                )
                
                result.fold(
                    onSuccess = { updatedProfile ->
                        updateState(currentState.copy(
                            isLoading = false,
                            isEditing = false,
                            selectedPhotoBase64 = null,
                            isPhotoChanged = false,
                            showPhotoDialog = false,
                            photoUrl = updatedProfile.photoUrl ?: currentState.photoUrl
                        ))
                        sendEffect(MomProfileEffect.ShowToast("Profile updated successfully"))
                    },
                    onFailure = { error ->
                        updateState(currentState.copy(isLoading = false))
                        handleApiError(
                            error = error,
                            operationName = "saveProfile",
                            onRetry = { handleSaveProfile() }
                        )
                    }
                )
            } catch (e: Exception) {
                updateState(currentState.copy(isLoading = false))
                handleApiError(
                    error = e,
                    operationName = "saveProfile",
                    onRetry = { handleSaveProfile() }
                )
            }
        }
    }
}
