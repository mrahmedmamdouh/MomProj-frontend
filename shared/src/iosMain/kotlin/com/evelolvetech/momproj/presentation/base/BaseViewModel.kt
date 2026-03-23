package com.evelolvetech.momproj.presentation.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

actual abstract class BaseViewModel<TUiState : UiState, TEffect : Effect, TEvent : Event> actual constructor(
    initialState: TUiState
) : KoinComponent {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _uiState = MutableStateFlow(initialState)
    actual val uiState: StateFlow<TUiState> = _uiState.asStateFlow()

    private val _effect = Channel<TEffect>(Channel.BUFFERED)
    actual val effect = _effect.receiveAsFlow()

    actual val currentState: TUiState
        get() = _uiState.value

    actual abstract fun handleEvent(event: TEvent)

    actual protected fun updateState(newState: TUiState) {
        _uiState.value = newState
    }

    actual protected fun updateState(reducer: TUiState.() -> TUiState) {
        _uiState.value = currentState.reducer()
    }

    actual protected fun sendEffect(effect: TEffect) {
        scope.launch {
            _effect.send(effect)
        }
    }

    actual protected fun launchCoroutine(block: suspend () -> Unit) {
        scope.launch {
            block()
        }
    }

    fun clear() {
        scope.cancel()
    }
}
