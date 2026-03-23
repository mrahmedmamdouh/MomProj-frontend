package shared.error.presentation

import com.evelolvetech.momproj.shared.design.text.DeferredText
import com.evelolvetech.momproj.shared.design.icon.DeferredIcon
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCategory
import shared.error.data.ErrorCodeMapper

object ErrorResourceHelper {
    
    fun getErrorMessage(errorCode: ErrorCode): DeferredText {
        val stringKey = ErrorCodeMapper.mapErrorCodeToStringKey(errorCode)
        return DeferredText.resource(stringKey)
    }
    
    fun getErrorCategoryTitle(category: ErrorCategory): DeferredText {
        val stringKey = ErrorCodeMapper.getErrorCategoryTitleKey(category)
        return DeferredText.resource(stringKey)
    }
    
    fun getErrorIcon(category: ErrorCategory): DeferredIcon {
        val iconKey = ErrorCodeMapper.getErrorIcon(category)
        return DeferredIcon.resource("icon.$iconKey")
    }
    
    fun getDismissButtonText(): DeferredText {
        val stringKey = ErrorCodeMapper.getDismissButtonKey()
        return DeferredText.resource(stringKey)
    }
    
    fun getRetryButtonText(): DeferredText {
        val stringKey = ErrorCodeMapper.getRetryButtonKey()
        return DeferredText.resource(stringKey)
    }
    
    fun isRetriableError(errorCode: ErrorCode): Boolean {
        return ErrorCodeMapper.isRetriable(errorCode)
    }
    
    fun parseErrorCode(errorCodeString: String): ErrorCode? {
        return ErrorCode.fromCode(errorCodeString)
    }
}