package com.evelolvetech.momproj.shared.presentation.error

import com.evelolvetech.momproj.shared.data.models.BaseResponse
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorEvent.DismissClicked
import com.evelolvetech.momproj.shared.error.presentation.GlobalErrorViewModel
import com.evelolvetech.momproj.shared.error.presentation.RetryContext
import shared.localization.LocalizedString
import shared.error.domain.ErrorCode

class GlobalErrorManager(
    private val globalErrorViewModel: GlobalErrorViewModel,
) {
    fun showError(
        errorCode: String,
        retryContext: RetryContext? = null
    ) {
        globalErrorViewModel.showError(
            errorCode = errorCode,
            retryContext = retryContext
        )
    }

    fun showErrorFromResponse(
        response: BaseResponse<*>,
        retryContext: RetryContext? = null
    ) {
        val errorCode = response.errorCode ?: ErrorCode.SYS_010.code
        showError(errorCode, retryContext)
    }

    fun showGenericError(
        message: String = LocalizedString.ERROR_SYS_010.key,
        retryContext: RetryContext? = null
    ) {
        showError(ErrorCode.SYS_010.code, retryContext)
    }

    fun dismissError() {
        globalErrorViewModel.handleEvent(
            DismissClicked
        )
    }
}