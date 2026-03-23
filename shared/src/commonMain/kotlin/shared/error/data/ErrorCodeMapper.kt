package shared.error.data

import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCategory

object ErrorCodeMapper {
    
    fun mapErrorCodeToStringKey(errorCode: ErrorCode): String {
        return "error.${errorCode.code.lowercase()}"
    }
    
    fun mapErrorCodeToCategory(errorCode: ErrorCode): ErrorCategory {
        return when (errorCode) {
            ErrorCode.SYS_001, ErrorCode.SYS_002, ErrorCode.SYS_003, ErrorCode.SYS_004, ErrorCode.SYS_010 -> ErrorCategory.SYSTEM
            
            ErrorCode.AUTH_001, ErrorCode.AUTH_002, ErrorCode.AUTH_003, ErrorCode.AUTH_004, ErrorCode.AUTH_005,
            ErrorCode.AUTH_006, ErrorCode.AUTH_007, ErrorCode.AUTH_008, ErrorCode.AUTH_009, ErrorCode.AUTH_010 -> ErrorCategory.AUTHENTICATION
            
            ErrorCode.USER_001, ErrorCode.USER_002, ErrorCode.USER_003, ErrorCode.USER_004, ErrorCode.USER_005,
            ErrorCode.USER_006, ErrorCode.USER_007, ErrorCode.USER_008, ErrorCode.USER_009, ErrorCode.USER_010 -> ErrorCategory.USER_MANAGEMENT
            
            ErrorCode.VAL_001, ErrorCode.VAL_002, ErrorCode.VAL_003, ErrorCode.VAL_004, ErrorCode.VAL_005,
            ErrorCode.VAL_006, ErrorCode.VAL_007 -> ErrorCategory.VALIDATION
            
            ErrorCode.ECOM_001, ErrorCode.ECOM_002, ErrorCode.ECOM_003, ErrorCode.ECOM_004, ErrorCode.ECOM_005,
            ErrorCode.ECOM_006, ErrorCode.ECOM_007, ErrorCode.ECOM_008, ErrorCode.ECOM_009 -> ErrorCategory.ECOMMERCE
            
            ErrorCode.CART_001, ErrorCode.CART_002, ErrorCode.CART_003, ErrorCode.CART_004, ErrorCode.CART_005,
            ErrorCode.CART_006 -> ErrorCategory.SHOPPING_CART
            
            ErrorCode.ORDER_001, ErrorCode.ORDER_002, ErrorCode.ORDER_003, ErrorCode.ORDER_004, ErrorCode.ORDER_005 -> ErrorCategory.ORDER_MANAGEMENT
            
            ErrorCode.PAY_001, ErrorCode.PAY_002, ErrorCode.PAY_003, ErrorCode.PAY_004, ErrorCode.PAY_005 -> ErrorCategory.PAYMENT
        }
    }
    
    fun getCategoryDisplayName(category: ErrorCategory): String {
        return when (category) {
            ErrorCategory.SYSTEM -> "error.category.system"
            ErrorCategory.AUTHENTICATION -> "error.category.authentication"
            ErrorCategory.USER_MANAGEMENT -> "error.category.user"
            ErrorCategory.VALIDATION -> "error.category.validation"
            ErrorCategory.ECOMMERCE -> "error.category.ecommerce"
            ErrorCategory.SHOPPING_CART -> "error.category.cart"
            ErrorCategory.ORDER_MANAGEMENT -> "error.category.order"
            ErrorCategory.PAYMENT -> "error.category.payment"
        }
    }
    
    fun isRetriable(errorCode: ErrorCode): Boolean {
        return when (errorCode.category) {
            ErrorCategory.SYSTEM -> true
            ErrorCategory.AUTHENTICATION -> false
            ErrorCategory.USER_MANAGEMENT -> false
            ErrorCategory.VALIDATION -> false
            ErrorCategory.ECOMMERCE -> true
            ErrorCategory.SHOPPING_CART -> true
            ErrorCategory.ORDER_MANAGEMENT -> true
            ErrorCategory.PAYMENT -> true
        }
    }
    
    fun getErrorCategoryTitleKey(category: ErrorCategory): String {
        return when (category) {
            ErrorCategory.SYSTEM -> "error.title.system"
            ErrorCategory.AUTHENTICATION -> "error.title.authentication"
            ErrorCategory.USER_MANAGEMENT -> "error.title.user"
            ErrorCategory.VALIDATION -> "error.title.validation"
            ErrorCategory.ECOMMERCE -> "error.title.ecommerce"
            ErrorCategory.SHOPPING_CART -> "error.title.cart"
            ErrorCategory.ORDER_MANAGEMENT -> "error.title.order"
            ErrorCategory.PAYMENT -> "error.title.payment"
        }
    }
    
    fun getErrorIcon(errorCode: ErrorCode): String {
        return when (errorCode.category) {
            ErrorCategory.SYSTEM -> "ic_system_error"
            ErrorCategory.AUTHENTICATION -> "ic_auth_error"
            ErrorCategory.USER_MANAGEMENT -> "ic_user_error"
            ErrorCategory.VALIDATION -> "ic_validation_error"
            ErrorCategory.ECOMMERCE -> "ic_ecommerce_error"
            ErrorCategory.SHOPPING_CART -> "ic_cart_error"
            ErrorCategory.ORDER_MANAGEMENT -> "ic_order_error"
            ErrorCategory.PAYMENT -> "ic_payment_error"
        }
    }
    
    fun getErrorIcon(category: ErrorCategory): String {
        return when (category) {
            ErrorCategory.SYSTEM -> "ic_system_error"
            ErrorCategory.AUTHENTICATION -> "ic_auth_error"
            ErrorCategory.USER_MANAGEMENT -> "ic_user_error"
            ErrorCategory.VALIDATION -> "ic_validation_error"
            ErrorCategory.ECOMMERCE -> "ic_ecommerce_error"
            ErrorCategory.SHOPPING_CART -> "ic_cart_error"
            ErrorCategory.ORDER_MANAGEMENT -> "ic_order_error"
            ErrorCategory.PAYMENT -> "ic_payment_error"
        }
    }
    
    fun getDismissButtonKey(): String {
        return "error.button.dismiss"
    }
    
    fun getRetryButtonKey(): String {
        return "error.button.retry"
    }
}