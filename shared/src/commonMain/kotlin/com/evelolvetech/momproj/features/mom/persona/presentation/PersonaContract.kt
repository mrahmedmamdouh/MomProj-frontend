package com.evelolvetech.momproj.features.mom.persona.presentation

import com.evelolvetech.momproj.features.mom.persona.domain.models.*
import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class PersonaUiState(
    val isLoading: Boolean = false,
    val personaStatus: PersonaStatusDomainModel? = null,
    val myCircles: List<CircleDomainModel> = emptyList(),
    val recommendations: List<CircleRecommendationDomainModel> = emptyList(),
    val answerText: String = "",
    val selectedTab: PersonaTab = PersonaTab.PROFILE,
    val error: String? = null,
    val snackbarMessage: String? = null
) : UiState()

enum class PersonaTab {
    PROFILE,
    MY_CIRCLES,
    DISCOVER
}

sealed class PersonaEvent : Event() {
    data object LoadPersonaStatus : PersonaEvent()
    data object LoadMyCircles : PersonaEvent()
    data object LoadRecommendations : PersonaEvent()
    data class AnswerTextChanged(val text: String) : PersonaEvent()
    data object SubmitAnswer : PersonaEvent()
    data class UpdateField(val field: String, val value: String) : PersonaEvent()
    data class JoinCircle(val circleId: String) : PersonaEvent()
    data class LeaveCircle(val circleId: String) : PersonaEvent()
    data object AssignToCluster : PersonaEvent()
    data class TabSelected(val tab: PersonaTab) : PersonaEvent()
    data object DismissSnackbar : PersonaEvent()
}

sealed class PersonaEffect : Effect() {
    data object PersonaCompleted : PersonaEffect()
    data class CircleJoined(val circleName: String) : PersonaEffect()
    data object ClusterAssigned : PersonaEffect()
}
