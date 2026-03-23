package com.evelolvetech.momproj.presentation.contracts

import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState

data class SuccessUiState(
    val isShowingCelebration: Boolean = true,
    val successMessage: String = "Registration completed successfully!",
    val canNavigateToHome: Boolean = false
) : UiState()

sealed class SuccessEffect : Effect() {
    data object NavigateToHome : SuccessEffect()
    data object ShowCelebration : SuccessEffect()
}

sealed class SuccessEvent : Event() {
    data object CelebrationShown : SuccessEvent()
    data object ContinueToHome : SuccessEvent()
}
