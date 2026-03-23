package com.evelolvetech.momproj.presentation.base

import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.error.presentation.RetryContext
import com.evelolvetech.momproj.shared.presentation.error.GlobalErrorManager
import com.evelolvetech.momproj.shared.utils.LoggingHelper
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCodeException

fun <TUiState : UiState, TEffect : Effect, TEvent : Event> BaseViewModel<TUiState, TEffect, TEvent>.handleApiError(
    error: Throwable,
    operationName: String,
    onRetry: (suspend () -> Unit)? = null
) {
    val globalErrorManager: GlobalErrorManager by (this as KoinComponent).inject()
    LoggingHelper.logException(this::class.simpleName ?: "BaseViewModel", operationName, error)
    val errorCode = extractErrorCode(error)
    val retryContext = onRetry?.let {
        RetryContext(
            operation = it,
            operationName = operationName
        )
    }

    globalErrorManager.showError(
        errorCode = errorCode,
        retryContext = retryContext
    )
}

fun <TUiState : UiState, TEffect : Effect, TEvent : Event> BaseViewModel<TUiState, TEffect, TEvent>.handleApiErrorFromResponse(
    response: BaseResponse<*>,
    operationName: String,
    onRetry: (suspend () -> Unit)? = null
) {
    val globalErrorManager: GlobalErrorManager by (this as KoinComponent).inject()
    LoggingHelper.logError(
        this::class.simpleName ?: "BaseViewModel",
        "API Error Response: ${response.errorCode} - ${response.message}"
    )
    val retryContext = onRetry?.let {
        RetryContext(
            operation = it,
            operationName = operationName
        )
    }

    globalErrorManager.showErrorFromResponse(response, retryContext)
}

private fun extractErrorCode(error: Throwable): String {
    return when (error) {
        is ErrorCodeException -> error.errorCode.code
        else -> when {
            error.message?.contains("timeout", ignoreCase = true) == true -> ErrorCode.SYS_004.code
            error.message?.contains("network", ignoreCase = true) == true -> ErrorCode.SYS_002.code
            error.message?.contains("connection", ignoreCase = true) == true -> ErrorCode.SYS_002.code
            else -> ErrorCode.SYS_010.code
        }
    }
}