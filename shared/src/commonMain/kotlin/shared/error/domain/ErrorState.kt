package shared.error.domain

import com.evelolvetech.momproj.shared.design.text.DeferredText
import com.evelolvetech.momproj.shared.data.models.BaseResponse
import shared.error.data.ErrorCodeMapper
import kotlinx.datetime.Clock

data class ErrorState(
    val errorCode: ErrorCode,
    val message: DeferredText,
    val title: DeferredText,
    val isRetriable: Boolean = false,
    val details: String? = null,
    val timestamp: Long = Clock.System.now().toEpochMilliseconds()
) {
    companion object {
        fun fromBaseResponse(baseResponse: BaseResponse<*>): ErrorState? {
            val errorCode = baseResponse.errorCode ?: return null
            val code = ErrorCode.fromCode(errorCode) ?: return null
            
            return ErrorState(
                errorCode = code,
                message = DeferredText.resource(getErrorMessageKey(code)),
                title = DeferredText.resource(getCategoryTitleKey(code.category)),
                isRetriable = ErrorCodeMapper.isRetriable(code),
                details = baseResponse.message,
                timestamp = baseResponse.timestamp ?: Clock.System.now().toEpochMilliseconds()
            )
        }
        
        fun fromErrorCode(errorCode: ErrorCode): ErrorState {
            return ErrorState(
                errorCode = errorCode,
                message = DeferredText.resource(getErrorMessageKey(errorCode)),
                title = DeferredText.resource(getCategoryTitleKey(errorCode.category)),
                isRetriable = ErrorCodeMapper.isRetriable(errorCode),
                details = null,
                timestamp = Clock.System.now().toEpochMilliseconds()
            )
        }
        
        private fun getErrorMessageKey(errorCode: ErrorCode): String {
            return "error.${errorCode.code.lowercase().replace("_", ".")}"
        }
        
        private fun getCategoryTitleKey(category: ErrorCategory): String {
            return when (category) {
                ErrorCategory.SYSTEM -> "error.category.system"
                ErrorCategory.AUTHENTICATION -> "error.category.auth"
                ErrorCategory.USER_MANAGEMENT -> "error.category.user"
                ErrorCategory.VALIDATION -> "error.category.validation"
                ErrorCategory.ECOMMERCE -> "error.category.ecommerce"
                ErrorCategory.SHOPPING_CART -> "error.category.cart"
                ErrorCategory.ORDER_MANAGEMENT -> "error.category.order"
                ErrorCategory.PAYMENT -> "error.category.payment"
            }
        }
    }
}