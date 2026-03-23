package com.evelolvetech.momproj.features.splash.presentation

import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.shared.auth.presentation.AppState
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import com.evelolvetech.momproj.shared.utils.LoggingHelper

class SplashViewModel(
    private val appStateManager: AppStateManager
) : BaseViewModel<SplashUiState, SplashEffect, SplashEvent>(
    initialState = SplashUiState()
) {
    
    private companion object {
        const val TAG = "SplashViewModel"
    }
    
    override fun handleEvent(event: SplashEvent) {
        when (event) {
            is SplashEvent.Initialize -> initializeApp()
        }
    }
    
    private fun initializeApp() {
        launchCoroutine {
            try {
                updateState(currentState.copy(isLoading = true))
                
                appStateManager.checkAuthenticationState()
                
                val appState = appStateManager.appState.value
                when (appState) {
                    is AppState.Loading -> {
                        kotlinx.coroutines.delay(100)
                        val finalState = appStateManager.appState.value
                        handleAppState(finalState)
                    }
                    else -> {
                        handleAppState(appState)
                    }
                }
            } catch (e: Exception) {
                LoggingHelper.logException(TAG, "initializeApp", e)
                updateState(currentState.copy(isLoading = false, isInitialized = true))
                sendEffect(SplashEffect.NavigateToLogin)
            }
        }
    }
    
    private fun handleAppState(appState: AppState) {
        when (appState) {
            is AppState.Unauthenticated -> {
                updateState(currentState.copy(isLoading = false, isInitialized = true))
                sendEffect(SplashEffect.NavigateToLogin)
            }
            is AppState.AuthenticatedMom -> {
                updateState(currentState.copy(isLoading = false, isInitialized = true))
                sendEffect(SplashEffect.NavigateToMomDashboard(appState.authSession))
            }
            is AppState.AuthenticatedDoctor -> {
                updateState(currentState.copy(isLoading = false, isInitialized = true))
                sendEffect(SplashEffect.NavigateToDoctorDashboard(appState.authSession))
            }
            is AppState.Loading -> {
                updateState(currentState.copy(isLoading = false, isInitialized = true))
                sendEffect(SplashEffect.NavigateToLogin)
            }
        }
    }
}