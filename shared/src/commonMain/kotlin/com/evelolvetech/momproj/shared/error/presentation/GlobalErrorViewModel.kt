package com.evelolvetech.momproj.shared.error.presentation

import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.shared.error.domain.usecases.IGlobalErrorUseCase

class GlobalErrorViewModel(
    private val globalErrorUseCase: IGlobalErrorUseCase
) : BaseViewModel<GlobalErrorUiState, GlobalErrorEffect, GlobalErrorEvent>(
    initialState = GlobalErrorUiState()
) {
    
    override fun handleEvent(event: GlobalErrorEvent) {
        when (event) {
            is GlobalErrorEvent.ShowError -> {
                launchCoroutine {
                    val mappingResult = globalErrorUseCase.mapErrorCodeToKeys(event.errorCode)
                    
                    updateState(
                        currentState.copy(
                            isVisible = true,
                            errorCode = event.errorCode,
                            category = mappingResult.category,
                            title = mappingResult.title,
                            message = mappingResult.message,
                            icon = mappingResult.icon,
                            iconColor = mappingResult.iconColor,
                            isRetriable = mappingResult.isRetriable,
                            retryContext = event.retryContext
                        )
                    )
                    println("GlobalErrorViewModel: State updated - isVisible=${currentState.isVisible}, errorCode=${event.errorCode}")
                }
            }
            
            is GlobalErrorEvent.DismissClicked -> {
                updateState(currentState.copy(isVisible = false, retryContext = null))
            }
            
            is GlobalErrorEvent.RetryClicked -> {
                currentState.retryContext?.let { retryContext ->
                    updateState(currentState.copy(isVisible = false))
                    sendEffect(GlobalErrorEffect.RetryRequested(retryContext))
                }
            }
        }
    }
    
    fun showError(errorCode: String, retryContext: RetryContext? = null) {
        handleEvent(
            GlobalErrorEvent.ShowError(
                errorCode = errorCode,
                retryContext = retryContext
            )
        )
    }
}