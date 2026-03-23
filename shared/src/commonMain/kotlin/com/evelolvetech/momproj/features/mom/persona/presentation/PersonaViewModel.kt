package com.evelolvetech.momproj.features.mom.persona.presentation

import com.evelolvetech.momproj.features.mom.persona.domain.usecases.*
import com.evelolvetech.momproj.presentation.base.BaseViewModel

class PersonaViewModel(
    private val getPersonaStatusUseCase: GetPersonaStatusUseCase,
    private val updatePersonaFieldUseCase: UpdatePersonaFieldUseCase,
    private val extractPersonaFromMessageUseCase: ExtractPersonaFromMessageUseCase,
    private val assignToClusterUseCase: AssignToClusterUseCase,
    private val getMyCirclesUseCase: GetMyCirclesUseCase,
    private val getCircleRecommendationsUseCase: GetCircleRecommendationsUseCase,
    private val joinCircleUseCase: JoinCircleUseCase,
    private val leaveCircleUseCase: LeaveCircleUseCase
) : BaseViewModel<PersonaUiState, PersonaEffect, PersonaEvent>(
    initialState = PersonaUiState()
) {

    override fun handleEvent(event: PersonaEvent) {
        when (event) {
            is PersonaEvent.LoadPersonaStatus -> loadPersonaStatus()
            is PersonaEvent.LoadMyCircles -> loadMyCircles()
            is PersonaEvent.LoadRecommendations -> loadRecommendations()
            is PersonaEvent.AnswerTextChanged -> updateState(currentState.copy(answerText = event.text))
            is PersonaEvent.SubmitAnswer -> submitAnswer()
            is PersonaEvent.UpdateField -> updateField(event.field, event.value)
            is PersonaEvent.JoinCircle -> joinCircle(event.circleId)
            is PersonaEvent.LeaveCircle -> leaveCircle(event.circleId)
            is PersonaEvent.AssignToCluster -> assignToCluster()
            is PersonaEvent.TabSelected -> {
                updateState(currentState.copy(selectedTab = event.tab))
                when (event.tab) {
                    PersonaTab.PROFILE -> loadPersonaStatus()
                    PersonaTab.MY_CIRCLES -> loadMyCircles()
                    PersonaTab.DISCOVER -> loadRecommendations()
                }
            }
            is PersonaEvent.DismissSnackbar -> updateState(currentState.copy(snackbarMessage = null))
        }
    }

    private fun loadPersonaStatus() {
        updateState(currentState.copy(isLoading = true, error = null))
        launchCoroutine {
            getPersonaStatusUseCase.execute()
                .onSuccess { status ->
                    updateState(currentState.copy(isLoading = false, personaStatus = status))
                    if (status.isComplete && status.clusterId == null) {
                        assignToCluster()
                    }
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, error = error.message))
                }
        }
    }

    private fun submitAnswer() {
        val answer = currentState.answerText.trim()
        if (answer.isBlank()) return

        updateState(currentState.copy(isLoading = true, answerText = ""))
        launchCoroutine {
            extractPersonaFromMessageUseCase.execute(answer)
                .onSuccess { status ->
                    updateState(currentState.copy(isLoading = false, personaStatus = status))
                    if (status.isComplete) {
                        sendEffect(PersonaEffect.PersonaCompleted)
                        if (status.clusterId == null) assignToCluster()
                    }
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, snackbarMessage = error.message))
                }
        }
    }

    private fun updateField(field: String, value: String) {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            updatePersonaFieldUseCase.execute(field, value)
                .onSuccess { status ->
                    updateState(currentState.copy(isLoading = false, personaStatus = status))
                    if (status.isComplete) {
                        sendEffect(PersonaEffect.PersonaCompleted)
                        if (status.clusterId == null) assignToCluster()
                    }
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, snackbarMessage = error.message))
                }
        }
    }

    private fun assignToCluster() {
        launchCoroutine {
            assignToClusterUseCase.execute()
                .onSuccess { status ->
                    updateState(currentState.copy(personaStatus = status))
                    sendEffect(PersonaEffect.ClusterAssigned)
                    loadRecommendations()
                }
                .onFailure { }
        }
    }

    private fun loadMyCircles() {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            getMyCirclesUseCase.execute()
                .onSuccess { circles ->
                    updateState(currentState.copy(isLoading = false, myCircles = circles))
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, error = error.message))
                }
        }
    }

    private fun loadRecommendations() {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            getCircleRecommendationsUseCase.execute()
                .onSuccess { recs ->
                    updateState(currentState.copy(isLoading = false, recommendations = recs))
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, error = error.message))
                }
        }
    }

    private fun joinCircle(circleId: String) {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            joinCircleUseCase.execute(circleId)
                .onSuccess { circle ->
                    updateState(currentState.copy(
                        isLoading = false,
                        snackbarMessage = "Joined ${circle.name}!"
                    ))
                    sendEffect(PersonaEffect.CircleJoined(circle.name))
                    loadMyCircles()
                    loadRecommendations()
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, snackbarMessage = error.message))
                }
        }
    }

    private fun leaveCircle(circleId: String) {
        updateState(currentState.copy(isLoading = true))
        launchCoroutine {
            leaveCircleUseCase.execute(circleId)
                .onSuccess {
                    updateState(currentState.copy(isLoading = false, snackbarMessage = "Left circle"))
                    loadMyCircles()
                }
                .onFailure { error ->
                    updateState(currentState.copy(isLoading = false, snackbarMessage = error.message))
                }
        }
    }
}
