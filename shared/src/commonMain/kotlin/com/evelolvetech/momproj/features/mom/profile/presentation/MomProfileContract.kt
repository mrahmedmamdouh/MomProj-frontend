package com.evelolvetech.momproj.features.mom.profile.presentation

import com.evelolvetech.momproj.features.mom.shared.domain.entities.MaritalStatus
import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class MaritalStatusOption(
    val value: MaritalStatus,
    val displayName: String
)

data class MomProfileUiState(
    val profileResult: String = "",
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val isPhotoChanged: Boolean = false,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val maritalStatus: MaritalStatus = MaritalStatus.SINGLE,
    val availableMaritalStatusOptions: List<MaritalStatusOption> = emptyList(),
    val photoUrl: String = "",
    val selectedPhotoBase64: String? = null,
    val showPhotoDialog: Boolean = false
) : UiState()

sealed class MomProfileEffect : Effect() {
    data object NavigateBack : MomProfileEffect()
    data object RequestPhotoChange : MomProfileEffect()
    data object OpenGallery : MomProfileEffect()
    data class OpenCamera(val tempUri: String) : MomProfileEffect()
    data class ShowToast(val message: String) : MomProfileEffect()
}

sealed class MomProfileEvent : Event() {
    data object LoadProfile : MomProfileEvent()
    data object EditProfile : MomProfileEvent()
    data object SaveProfile : MomProfileEvent()
    data object CancelEdit : MomProfileEvent()
    data object NavigateBack : MomProfileEvent()
    data object RequestPhotoChange : MomProfileEvent()
    data object DismissPhotoDialog : MomProfileEvent()
    data class PhotoSelected(val base64Data: String) : MomProfileEvent()
    data class PhotoUriReceived(val uri: String) : MomProfileEvent()
    data class FullNameChanged(val name: String) : MomProfileEvent()
    data class EmailChanged(val email: String) : MomProfileEvent()
    data class PhoneChanged(val phone: String) : MomProfileEvent()
    data class MaritalStatusChanged(val status: MaritalStatus) : MomProfileEvent()
    data class PhotoUrlChanged(val url: String) : MomProfileEvent()
}
