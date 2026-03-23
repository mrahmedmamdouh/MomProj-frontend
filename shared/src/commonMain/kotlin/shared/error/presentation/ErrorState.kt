package shared.error.presentation

import com.evelolvetech.momproj.shared.design.text.DeferredText
import com.evelolvetech.momproj.shared.design.icon.DeferredIcon
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCategory

data class ErrorState(
    val errorCode: ErrorCode,
    val message: DeferredText,
    val categoryTitle: DeferredText,
    val icon: DeferredIcon,
    val isRetriable: Boolean,
    val dismissButtonText: DeferredText,
    val retryButtonText: DeferredText? = null
) {
    companion object {
        fun fromErrorCode(errorCode: ErrorCode): ErrorState {
            return ErrorState(
                errorCode = errorCode,
                message = ErrorResourceHelper.getErrorMessage(errorCode),
                categoryTitle = ErrorResourceHelper.getErrorCategoryTitle(errorCode.category),
                icon = ErrorResourceHelper.getErrorIcon(errorCode.category),
                isRetriable = ErrorResourceHelper.isRetriableError(errorCode),
                dismissButtonText = ErrorResourceHelper.getDismissButtonText(),
                retryButtonText = if (ErrorResourceHelper.isRetriableError(errorCode)) {
                    ErrorResourceHelper.getRetryButtonText()
                } else null
            )
        }
        
        fun fromErrorCodeString(errorCodeString: String): ErrorState? {
            val errorCode = ErrorResourceHelper.parseErrorCode(errorCodeString)
            return errorCode?.let { fromErrorCode(it) }
        }
    }
}