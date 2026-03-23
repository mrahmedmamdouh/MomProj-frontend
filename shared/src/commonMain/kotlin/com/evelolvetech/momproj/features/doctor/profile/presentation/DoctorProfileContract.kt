package com.evelolvetech.momproj.features.doctor.profile.presentation

import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class DoctorProfileUiState(
    val profileResult: String = "",
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val isPhotoChanged: Boolean = false,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val specialization: String = "",
    val availableSpecializations: List<SpecializationOption> = emptyList(),
    val licenseNumber: String = "",
    val photoUrl: String = "",
    val selectedPhotoBase64: String? = null,
    val showPhotoDialog: Boolean = false
) : UiState()

data class SpecializationOption(
    val key: String,
    val displayNameKey: String
)

sealed class DoctorProfileEffect : Effect() {
    data object NavigateBack : DoctorProfileEffect()
    data object RequestPhotoChange : DoctorProfileEffect()
    data object OpenGallery : DoctorProfileEffect()
    data class OpenCamera(val tempUri: String) : DoctorProfileEffect()
    data class ShowToast(val message: String) : DoctorProfileEffect()
}

sealed class DoctorProfileEvent : Event() {
    data object LoadProfile : DoctorProfileEvent()
    data object EditProfile : DoctorProfileEvent()
    data object SaveProfile : DoctorProfileEvent()
    data object CancelEdit : DoctorProfileEvent()
    data object NavigateBack : DoctorProfileEvent()
    data object RequestPhotoChange : DoctorProfileEvent()
    data object DismissPhotoDialog : DoctorProfileEvent()
    data class PhotoSelected(val base64Data: String) : DoctorProfileEvent()
    data class PhotoUriReceived(val uri: String) : DoctorProfileEvent()
    data class FullNameChanged(val name: String) : DoctorProfileEvent()
    data class EmailChanged(val email: String) : DoctorProfileEvent()
    data class PhoneChanged(val phone: String) : DoctorProfileEvent()
    data class SpecializationChanged(val specialization: String) : DoctorProfileEvent()
    data class LicenseNumberChanged(val licenseNumber: String) : DoctorProfileEvent()
    data class PhotoUrlChanged(val url: String) : DoctorProfileEvent()
}