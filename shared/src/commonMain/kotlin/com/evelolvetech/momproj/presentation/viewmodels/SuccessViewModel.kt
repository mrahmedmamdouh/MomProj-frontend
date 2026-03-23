package com.evelolvetech.momproj.presentation.viewmodels

import com.evelolvetech.momproj.presentation.base.BaseViewModel
import com.evelolvetech.momproj.presentation.contracts.SuccessEffect
import com.evelolvetech.momproj.presentation.contracts.SuccessEvent
import com.evelolvetech.momproj.presentation.contracts.SuccessUiState

class SuccessViewModel : BaseViewModel<SuccessUiState, SuccessEffect, SuccessEvent>(
    SuccessUiState()
) {

    init {
        startCelebration()
    }

    override fun handleEvent(event: SuccessEvent) {
        when (event) {
            is SuccessEvent.CelebrationShown -> {
                updateState(
                    currentState.copy(
                        isShowingCelebration = false,
                        canNavigateToHome = true
                    )
                )
            }

            is SuccessEvent.ContinueToHome -> {
                sendEffect(SuccessEffect.NavigateToHome)
            }
        }
    }

    private fun startCelebration() {
        sendEffect(SuccessEffect.ShowCelebration)

        launchCoroutine {
            kotlinx.coroutines.delay(3000)
            handleEvent(SuccessEvent.CelebrationShown)
        }
    }
}
