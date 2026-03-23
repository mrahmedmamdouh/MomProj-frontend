package com.evelolvetech.momproj.presentation.base

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

expect abstract class BaseViewModel<TUiState : UiState, TEffect : Effect, TEvent : Event>(
    initialState: TUiState
) {
    val uiState: StateFlow<TUiState>
    val effect: Flow<TEffect>
    val currentState: TUiState

    abstract fun handleEvent(event: TEvent)
    protected fun updateState(newState: TUiState)
    protected fun updateState(reducer: TUiState.() -> TUiState)
    protected fun sendEffect(effect: TEffect)
    protected fun launchCoroutine(block: suspend () -> Unit)
}
