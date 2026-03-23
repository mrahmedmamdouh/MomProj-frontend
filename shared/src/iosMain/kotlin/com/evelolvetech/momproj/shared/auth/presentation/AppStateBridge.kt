package com.evelolvetech.momproj.shared.auth.presentation

import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class AppStateCloseable(private val onClose: () -> Unit) {
    fun close() = onClose()
}

private val appStateScope = MainScope()

fun watchAppState(manager: AppStateManager, block: (String) -> Unit): AppStateCloseable {
    val job = manager.appState.onEach { state ->
        block(mapAppState(state))
    }.launchIn(appStateScope)
    return AppStateCloseable { job.cancel() }
}

fun mapAppState(state: AppState): String = when (state) {
    is AppState.Loading -> "loading"
    is AppState.Unauthenticated -> "unauthenticated"
    is AppState.AuthenticatedMom -> "mom"
    is AppState.AuthenticatedDoctor -> "doctor"
}
