package com.evelolvetech.momproj.features.shared.more.presentation

import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState
import com.evelolvetech.momproj.shared.language.domain.Language

data class MoreUiState(
    val currentLanguage: Language = Language.ENGLISH,
    val isLoading: Boolean = false,
    val showLanguageSelector: Boolean = false
) : UiState()

sealed class MoreEvent : Event() {
    data class LanguageChanged(val language: Language) : MoreEvent()
    data object ShowLanguageSelector : MoreEvent()
    data object HideLanguageSelector : MoreEvent()
}

sealed class MoreEffect : Effect() {
    object LanguageChanged : MoreEffect()
}