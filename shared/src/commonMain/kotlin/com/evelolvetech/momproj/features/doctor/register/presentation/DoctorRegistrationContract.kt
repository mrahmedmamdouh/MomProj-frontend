package com.evelolvetech.momproj.features.doctor.register.presentation

import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class DoctorRegistrationUiState(
    val isLoading: Boolean = false,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val phone: String = "",
    val selectedSpecialization: String = "NONE",
    val availableSpecializations: List<String> = listOf(
        "NONE",
        "GENERAL_MEDICINE",
        "PEDIATRICS",
        "CARDIOLOGY",
        "DERMATOLOGY",
        "ORTHOPEDICS",
        "GYNECOLOGY",
        "PSYCHIATRY",
        "NEUROLOGY",
        "ONCOLOGY",
        "OPHTHALMOLOGY"
    ),
    val doctorPhotoUrl: String = "",
    val nidFrontPhotoUrl: String = "",
    val nidBackPhotoUrl: String = "",
    val isDoctorPhotoSelected: Boolean = false,
    val isNidFrontPhotoSelected: Boolean = false,
    val isNidBackPhotoSelected: Boolean = false,
    val isFormValid: Boolean = false,
    val error: String? = null,
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val passwordError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val nameError: String? = null
) : UiState()

sealed class DoctorRegistrationEffect : Effect() {
    data object NavigateToSuccess : DoctorRegistrationEffect()
    data class NavigateToDoctorHome(val userId: String) : DoctorRegistrationEffect()
    data object OpenCamera : DoctorRegistrationEffect()
    data object OpenGallery : DoctorRegistrationEffect()
}

sealed class DoctorRegistrationEvent : Event() {
    data object LoadData : DoctorRegistrationEvent()
    data class FullNameChanged(val fullName: String) : DoctorRegistrationEvent()
    data class EmailChanged(val email: String) : DoctorRegistrationEvent()
    data class PasswordChanged(val password: String) : DoctorRegistrationEvent()
    data class ConfirmPasswordChanged(val confirmPassword: String) : DoctorRegistrationEvent()
    data class PhoneChanged(val phone: String) : DoctorRegistrationEvent()
    data class SpecializationChanged(val specialization: String) : DoctorRegistrationEvent()
    data class DoctorPhotoSelected(val photoUrl: String) : DoctorRegistrationEvent()
    data class NidFrontPhotoSelected(val photoUrl: String) : DoctorRegistrationEvent()
    data class NidBackPhotoSelected(val photoUrl: String) : DoctorRegistrationEvent()
    data object TogglePasswordVisibility : DoctorRegistrationEvent()
    data object ToggleConfirmPasswordVisibility : DoctorRegistrationEvent()
    data object SubmitRegistration : DoctorRegistrationEvent()
    data object TakeDoctorPhoto : DoctorRegistrationEvent()
    data object TakeNidFrontPhoto : DoctorRegistrationEvent()
    data object TakeNidBackPhoto : DoctorRegistrationEvent()
    data object SelectDoctorPhotoFromGallery : DoctorRegistrationEvent()
    data object SelectNidFrontPhotoFromGallery : DoctorRegistrationEvent()
    data object SelectNidBackPhotoFromGallery : DoctorRegistrationEvent()
}
