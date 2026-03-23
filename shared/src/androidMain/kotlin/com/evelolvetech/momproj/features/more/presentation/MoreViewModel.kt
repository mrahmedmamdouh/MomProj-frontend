package com.evelolvetech.momproj.features.more.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences
import com.evelolvetech.momproj.shared.network.AuthenticatedHttpClientProvider
import com.evelolvetech.momproj.shared.language.domain.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MoreViewModel(
    private val languagePreferences: ILanguagePreferences,
    private val httpClientProvider: AuthenticatedHttpClientProvider
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MoreUiState())
    val uiState: StateFlow<MoreUiState> = _uiState.asStateFlow()
    
    init {
        loadCurrentLanguage()
    }
    
    fun onEvent(event: MoreEvent) {
        when (event) {
            is MoreEvent.LanguageChanged -> {
                changeLanguage(event.language)
            }
            MoreEvent.ShowLanguageSelector -> {
                _uiState.value = _uiState.value.copy(showLanguageSelector = true)
            }
            MoreEvent.HideLanguageSelector -> {
                _uiState.value = _uiState.value.copy(showLanguageSelector = false)
            }
        }
    }
    
    private fun loadCurrentLanguage() {
        viewModelScope.launch {
            val currentLanguage = languagePreferences.getLanguage()
            _uiState.value = _uiState.value.copy(currentLanguage = currentLanguage)
        }
    }
    
    private fun changeLanguage(language: Language) {
        viewModelScope.launch {
            languagePreferences.setLanguage(language)
            httpClientProvider.refreshClient()
            _uiState.value = _uiState.value.copy(
                currentLanguage = language,
                showLanguageSelector = false
            )
        }
    }
}

data class MoreUiState(
    val currentLanguage: Language = Language.ENGLISH,
    val showLanguageSelector: Boolean = false
)

sealed class MoreEvent {
    data class LanguageChanged(val language: Language) : MoreEvent()
    object ShowLanguageSelector : MoreEvent()
    object HideLanguageSelector : MoreEvent()
}