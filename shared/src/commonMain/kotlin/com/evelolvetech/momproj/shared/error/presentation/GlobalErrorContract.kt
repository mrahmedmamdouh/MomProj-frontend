package com.evelolvetech.momproj.shared.error.presentation

import com.evelolvetech.momproj.presentation.base.Effect
import com.evelolvetech.momproj.presentation.base.Event
import com.evelolvetech.momproj.presentation.base.UiState
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import com.evelolvetech.momproj.shared.design.icon.DeferredIcon
import com.evelolvetech.momproj.shared.design.text.DeferredText
import shared.localization.LocalizedString
import shared.error.domain.ErrorCategory

data class GlobalErrorUiState(
    val isVisible: Boolean = false,
    val errorCode: String = "",
    val category: ErrorCategory = ErrorCategory.SYSTEM,
    val title: DeferredText = DeferredText.text(""),
    val message: DeferredText = DeferredText.text(""),
    val icon: DeferredIcon = DeferredIcon.resource(shared.localization.LocalizedIcon.ERROR.key),
    val iconColor: DeferredColor = DeferredColor.resource(shared.localization.LocalizedColor.ERROR_SYSTEM_COLOR.key),
    val isRetriable: Boolean = false,
    val dismissButtonText: DeferredText = DeferredText.resource(LocalizedString.ERROR_BUTTON_DISMISS.key),
    val retryButtonText: DeferredText = DeferredText.resource(LocalizedString.ERROR_BUTTON_RETRY.key),
    val retryContext: RetryContext? = null
) : UiState()

sealed class GlobalErrorEvent : Event() {
    data object DismissClicked : GlobalErrorEvent()
    data object RetryClicked : GlobalErrorEvent()
    data class ShowError(
        val errorCode: String,
        val retryContext: RetryContext? = null
    ) : GlobalErrorEvent()
}

sealed class GlobalErrorEffect : Effect() {
    data class RetryRequested(val retryContext: RetryContext) : GlobalErrorEffect()
}

data class RetryContext(
    val operation: suspend () -> Unit,
    val operationName: String
)