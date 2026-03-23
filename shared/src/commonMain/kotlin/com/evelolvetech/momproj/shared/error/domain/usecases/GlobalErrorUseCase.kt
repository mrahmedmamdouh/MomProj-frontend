package com.evelolvetech.momproj.shared.error.domain.usecases

import shared.error.domain.ErrorCategory
import shared.error.domain.ErrorCode
import com.evelolvetech.momproj.shared.design.text.DeferredText
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import com.evelolvetech.momproj.shared.design.icon.DeferredIcon
import shared.localization.LocalizedString
import shared.localization.LocalizedIcon
import shared.localization.LocalizedColor

class GlobalErrorUseCase : IGlobalErrorUseCase {
    
    override suspend fun mapErrorCodeToKeys(errorCode: String): ErrorMappingResult {
        val errorCodeEnum = ErrorCode.fromCode(errorCode) ?: ErrorCode.SYS_010
        val category = errorCodeEnum.category
        val isRetriable = isRetriableError(errorCodeEnum)
        
        return ErrorMappingResult(
            category = category,
            title = mapCategoryToTitle(category),
            message = mapErrorCodeToMessage(errorCodeEnum),
            icon = mapCategoryToIcon(category),
            iconColor = mapCategoryToColor(category),
            isRetriable = isRetriable
        )
    }
    
    override suspend fun getErrorCategory(errorCode: String): ErrorCategory {
        val errorCodeEnum = ErrorCode.fromCode(errorCode) ?: ErrorCode.SYS_010
        return errorCodeEnum.category
    }

    override suspend fun isRetriableError(errorCode: ErrorCode): Boolean {
        return when (errorCode) {
            ErrorCode.SYS_001, ErrorCode.SYS_002, ErrorCode.SYS_003, ErrorCode.SYS_004 -> true
            ErrorCode.AUTH_009 -> true
            ErrorCode.PAY_004 -> true
            ErrorCode.ECOM_001, ErrorCode.ECOM_002, ErrorCode.ECOM_003, ErrorCode.ECOM_004, ErrorCode.ECOM_005 -> true
            ErrorCode.CART_001, ErrorCode.CART_002, ErrorCode.CART_003, ErrorCode.CART_004 -> true
            ErrorCode.ORDER_001, ErrorCode.ORDER_002, ErrorCode.ORDER_003 -> true
            else -> false
        }
    }
    
    private fun mapCategoryToTitle(category: ErrorCategory): DeferredText {
        return when (category) {
            ErrorCategory.SYSTEM -> DeferredText.resource(LocalizedString.ERROR_CATEGORY_SYSTEM.key)
            ErrorCategory.AUTHENTICATION -> DeferredText.resource(LocalizedString.ERROR_CATEGORY_AUTH.key)
            ErrorCategory.USER_MANAGEMENT -> DeferredText.resource(LocalizedString.ERROR_CATEGORY_USER.key)
            ErrorCategory.VALIDATION -> DeferredText.resource(LocalizedString.ERROR_CATEGORY_VALIDATION.key)
            ErrorCategory.ECOMMERCE -> DeferredText.resource(LocalizedString.ERROR_CATEGORY_ECOMMERCE.key)
            ErrorCategory.SHOPPING_CART -> DeferredText.resource(LocalizedString.ERROR_CATEGORY_CART.key)
            ErrorCategory.ORDER_MANAGEMENT -> DeferredText.resource(LocalizedString.ERROR_CATEGORY_ORDER.key)
            ErrorCategory.PAYMENT -> DeferredText.resource(LocalizedString.ERROR_CATEGORY_PAYMENT.key)
        }
    }
    
    private fun mapErrorCodeToMessage(errorCode: ErrorCode): DeferredText {
        return when (errorCode) {
            ErrorCode.SYS_001 -> DeferredText.resource(LocalizedString.ERROR_SYS_001.key)
            ErrorCode.SYS_002 -> DeferredText.resource(LocalizedString.ERROR_SYS_002.key)
            ErrorCode.SYS_003 -> DeferredText.resource(LocalizedString.ERROR_SYS_003.key)
            ErrorCode.SYS_004 -> DeferredText.resource(LocalizedString.ERROR_SYS_004.key)
            ErrorCode.SYS_010 -> DeferredText.resource(LocalizedString.ERROR_SYS_010.key)
            
            ErrorCode.AUTH_001 -> DeferredText.resource(LocalizedString.ERROR_AUTH_001.key)
            ErrorCode.AUTH_002 -> DeferredText.resource(LocalizedString.ERROR_AUTH_002.key)
            ErrorCode.AUTH_003 -> DeferredText.resource(LocalizedString.ERROR_AUTH_003.key)
            ErrorCode.AUTH_004 -> DeferredText.resource(LocalizedString.ERROR_AUTH_004.key)
            ErrorCode.AUTH_005 -> DeferredText.resource(LocalizedString.ERROR_AUTH_005.key)
            ErrorCode.AUTH_006 -> DeferredText.resource(LocalizedString.ERROR_AUTH_006.key)
            ErrorCode.AUTH_007 -> DeferredText.resource(LocalizedString.ERROR_AUTH_007.key)
            ErrorCode.AUTH_008 -> DeferredText.resource(LocalizedString.ERROR_AUTH_008.key)
            ErrorCode.AUTH_009 -> DeferredText.resource(LocalizedString.ERROR_AUTH_009.key)
            ErrorCode.AUTH_010 -> DeferredText.resource(LocalizedString.ERROR_AUTH_010.key)
            
            ErrorCode.USER_001 -> DeferredText.resource(LocalizedString.ERROR_USER_001.key)
            ErrorCode.USER_002 -> DeferredText.resource(LocalizedString.ERROR_USER_002.key)
            ErrorCode.USER_003 -> DeferredText.resource(LocalizedString.ERROR_USER_003.key)
            ErrorCode.USER_004 -> DeferredText.resource(LocalizedString.ERROR_USER_004.key)
            ErrorCode.USER_005 -> DeferredText.resource(LocalizedString.ERROR_USER_005.key)
            ErrorCode.USER_006 -> DeferredText.resource(LocalizedString.ERROR_USER_006.key)
            ErrorCode.USER_007 -> DeferredText.resource(LocalizedString.ERROR_USER_007.key)
            ErrorCode.USER_008 -> DeferredText.resource(LocalizedString.ERROR_USER_008.key)
            ErrorCode.USER_009 -> DeferredText.resource(LocalizedString.ERROR_USER_009.key)
            ErrorCode.USER_010 -> DeferredText.resource(LocalizedString.ERROR_USER_010.key)
            
            ErrorCode.VAL_001 -> DeferredText.resource(LocalizedString.ERROR_VAL_001.key)
            ErrorCode.VAL_002 -> DeferredText.resource(LocalizedString.ERROR_VAL_002.key)
            ErrorCode.VAL_003 -> DeferredText.resource(LocalizedString.ERROR_VAL_003.key)
            ErrorCode.VAL_004 -> DeferredText.resource(LocalizedString.ERROR_VAL_004.key)
            ErrorCode.VAL_005 -> DeferredText.resource(LocalizedString.ERROR_VAL_005.key)
            ErrorCode.VAL_006 -> DeferredText.resource(LocalizedString.ERROR_VAL_006.key)
            ErrorCode.VAL_007 -> DeferredText.resource(LocalizedString.ERROR_VAL_007.key)
            
            ErrorCode.ECOM_001 -> DeferredText.resource(LocalizedString.ERROR_ECOM_001.key)
            ErrorCode.ECOM_002 -> DeferredText.resource(LocalizedString.ERROR_ECOM_002.key)
            ErrorCode.ECOM_003 -> DeferredText.resource(LocalizedString.ERROR_ECOM_003.key)
            ErrorCode.ECOM_004 -> DeferredText.resource(LocalizedString.ERROR_ECOM_004.key)
            ErrorCode.ECOM_005 -> DeferredText.resource(LocalizedString.ERROR_ECOM_005.key)
            ErrorCode.ECOM_006 -> DeferredText.resource(LocalizedString.ERROR_ECOM_006.key)
            ErrorCode.ECOM_007 -> DeferredText.resource(LocalizedString.ERROR_ECOM_007.key)
            ErrorCode.ECOM_008 -> DeferredText.resource(LocalizedString.ERROR_ECOM_008.key)
            ErrorCode.ECOM_009 -> DeferredText.resource(LocalizedString.ERROR_ECOM_009.key)
            
            ErrorCode.CART_001 -> DeferredText.resource(LocalizedString.ERROR_CART_001.key)
            ErrorCode.CART_002 -> DeferredText.resource(LocalizedString.ERROR_CART_002.key)
            ErrorCode.CART_003 -> DeferredText.resource(LocalizedString.ERROR_CART_003.key)
            ErrorCode.CART_004 -> DeferredText.resource(LocalizedString.ERROR_CART_004.key)
            ErrorCode.CART_005 -> DeferredText.resource(LocalizedString.ERROR_CART_005.key)
            ErrorCode.CART_006 -> DeferredText.resource(LocalizedString.ERROR_CART_006.key)
            
            ErrorCode.ORDER_001 -> DeferredText.resource(LocalizedString.ERROR_ORDER_001.key)
            ErrorCode.ORDER_002 -> DeferredText.resource(LocalizedString.ERROR_ORDER_002.key)
            ErrorCode.ORDER_003 -> DeferredText.resource(LocalizedString.ERROR_ORDER_003.key)
            ErrorCode.ORDER_004 -> DeferredText.resource(LocalizedString.ERROR_ORDER_004.key)
            ErrorCode.ORDER_005 -> DeferredText.resource(LocalizedString.ERROR_ORDER_005.key)
            
            ErrorCode.PAY_001 -> DeferredText.resource(LocalizedString.ERROR_PAY_001.key)
            ErrorCode.PAY_002 -> DeferredText.resource(LocalizedString.ERROR_PAY_002.key)
            ErrorCode.PAY_003 -> DeferredText.resource(LocalizedString.ERROR_PAY_003.key)
            ErrorCode.PAY_004 -> DeferredText.resource(LocalizedString.ERROR_PAY_004.key)
            ErrorCode.PAY_005 -> DeferredText.resource(LocalizedString.ERROR_PAY_005.key)
        }
    }
    
    private fun mapCategoryToIcon(category: ErrorCategory): DeferredIcon {
        return when (category) {
            ErrorCategory.SYSTEM -> DeferredIcon.resource(LocalizedIcon.SYSTEM_ERROR.key)
            ErrorCategory.AUTHENTICATION -> DeferredIcon.resource(LocalizedIcon.AUTH_ERROR.key)
            ErrorCategory.USER_MANAGEMENT -> DeferredIcon.resource(LocalizedIcon.USER_ERROR.key)
            ErrorCategory.VALIDATION -> DeferredIcon.resource(LocalizedIcon.VALIDATION_ERROR.key)
            ErrorCategory.ECOMMERCE -> DeferredIcon.resource(LocalizedIcon.ECOMMERCE_ERROR.key)
            ErrorCategory.SHOPPING_CART -> DeferredIcon.resource(LocalizedIcon.CART_ERROR.key)
            ErrorCategory.ORDER_MANAGEMENT -> DeferredIcon.resource(LocalizedIcon.ORDER_ERROR.key)
            ErrorCategory.PAYMENT -> DeferredIcon.resource(LocalizedIcon.PAYMENT_ERROR.key)
        }
    }
    
    private fun mapCategoryToColor(category: ErrorCategory): DeferredColor {
        return when (category) {
            ErrorCategory.SYSTEM -> DeferredColor.resource(LocalizedColor.ERROR_SYSTEM_COLOR.key)
            ErrorCategory.AUTHENTICATION -> DeferredColor.resource(LocalizedColor.ERROR_AUTH_COLOR.key)
            ErrorCategory.USER_MANAGEMENT -> DeferredColor.resource(LocalizedColor.ERROR_USER_COLOR.key)
            ErrorCategory.VALIDATION -> DeferredColor.resource(LocalizedColor.ERROR_VALIDATION_COLOR.key)
            ErrorCategory.ECOMMERCE -> DeferredColor.resource(LocalizedColor.ERROR_ECOMMERCE_COLOR.key)
            ErrorCategory.SHOPPING_CART -> DeferredColor.resource(LocalizedColor.ERROR_CART_COLOR.key)
            ErrorCategory.ORDER_MANAGEMENT -> DeferredColor.resource(LocalizedColor.ERROR_ORDER_COLOR.key)
            ErrorCategory.PAYMENT -> DeferredColor.resource(LocalizedColor.ERROR_PAYMENT_COLOR.key)
        }
    }
}