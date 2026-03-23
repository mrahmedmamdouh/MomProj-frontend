package com.evelolvetech.momproj.features.shared.more.presentation

import com.evelolvetech.momproj.features.shared.settings.domain.usecases.GetCurrentLanguageUseCase
import com.evelolvetech.momproj.features.shared.settings.domain.usecases.RefreshHttpClientUseCase
import com.evelolvetech.momproj.features.shared.settings.domain.usecases.SetLanguageUseCase
import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.shared.utils.LoggingHelper
import com.evelolvetech.momproj.shared.language.domain.Language

class MoreViewModel(
    private val getCurrentLanguageUseCase: GetCurrentLanguageUseCase,
    private val setLanguageUseCase: SetLanguageUseCase,
    private val refreshHttpClientUseCase: RefreshHttpClientUseCase
) : BaseViewModel<MoreUiState, MoreEffect, MoreEvent>(
    MoreUiState()
) {

    companion object {
        private const val TAG = "MoreViewModel"
    }

    init {
        loadCurrentLanguage()
    }

    override fun handleEvent(event: MoreEvent) {
        when (event) {
            is MoreEvent.LanguageChanged -> {
                changeLanguage(event.language)
            }
            is MoreEvent.ShowLanguageSelector -> {
                updateState(currentState.copy(showLanguageSelector = true))
            }
            is MoreEvent.HideLanguageSelector -> {
                updateState(currentState.copy(showLanguageSelector = false))
            }
        }
    }

    private fun loadCurrentLanguage() {
        launchCoroutine {
            try {
                val result = getCurrentLanguageUseCase.execute()
                result.onSuccess { currentLanguage ->
                    updateState(currentState.copy(currentLanguage = currentLanguage))
                }.onFailure { error ->
                    LoggingHelper.logException(TAG, "loadCurrentLanguage", error)
                }
            } catch (e: Exception) {
                LoggingHelper.logException(TAG, "loadCurrentLanguage", e)
            }
        }
    }

    private fun changeLanguage(language: Language) {
        updateState(currentState.copy(isLoading = true))
        
        launchCoroutine {
            try {
                val setLanguageResult = setLanguageUseCase.execute(language)
                setLanguageResult.onSuccess {
                    val refreshResult = refreshHttpClientUseCase.execute()
                    refreshResult.onSuccess {
                        updateState(
                            currentState.copy(
                                currentLanguage = language,
                                isLoading = false
                            )
                        )
                        sendEffect(MoreEffect.LanguageChanged)
                    }.onFailure { error ->
                        LoggingHelper.logException(TAG, "refreshHttpClient", error)
                        updateState(currentState.copy(isLoading = false))
                    }
                }.onFailure { error ->
                    LoggingHelper.logException(TAG, "setLanguage", error)
                    updateState(currentState.copy(isLoading = false))
                }
            } catch (e: Exception) {
                LoggingHelper.logException(TAG, "changeLanguage", e)
                updateState(currentState.copy(isLoading = false))
            }
        }
    }
}