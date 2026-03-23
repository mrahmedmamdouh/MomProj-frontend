package com.evelolvetech.momproj.features.mom.register.presentation

import com.evelolvetech.momproj.features.mom.shared.domain.entities.MaritalStatus
import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class MomRegistrationUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val fullName: String = "",
    val phone: String = "",
    val maritalStatus: MaritalStatus = MaritalStatus.SINGLE,
    val availableMaritalStatuses: List<MaritalStatus> = MaritalStatus.entries,
    val momPhotoUrl: String = "",
    val nidFrontPhotoUrl: String = "",
    val nidBackPhotoUrl: String = "",
    val isMomPhotoSelected: Boolean = false,
    val isNidFrontPhotoSelected: Boolean = false,
    val isNidBackPhotoSelected: Boolean = false,
    val isLoading: Boolean = false,
    val isFormValid: Boolean = false
) : UiState()

sealed class MomRegistrationEffect : Effect() {
    data object NavigateToSuccess : MomRegistrationEffect()
    data class NavigateToMomHome(val userId: String) : MomRegistrationEffect()
}

sealed class MomRegistrationEvent : Event() {
    data class EmailChanged(val email: String) : MomRegistrationEvent()
    data class PasswordChanged(val password: String) : MomRegistrationEvent()
    data class ConfirmPasswordChanged(val confirmPassword: String) : MomRegistrationEvent()
    data class FullNameChanged(val fullName: String) : MomRegistrationEvent()
    data class PhoneChanged(val phone: String) : MomRegistrationEvent()
    data class MaritalStatusChanged(val maritalStatus: MaritalStatus) : MomRegistrationEvent()
    data class MomPhotoSelected(val photoUrl: String) : MomRegistrationEvent()
    data class NidFrontPhotoSelected(val photoUrl: String) : MomRegistrationEvent()
    data class NidBackPhotoSelected(val photoUrl: String) : MomRegistrationEvent()
    data object SubmitRegistration : MomRegistrationEvent()
}
