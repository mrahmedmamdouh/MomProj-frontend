package shared.error.domain

enum class ErrorCode(val code: String, val category: ErrorCategory) {
    
    SYS_001("SYS_001", ErrorCategory.SYSTEM),
    SYS_002("SYS_002", ErrorCategory.SYSTEM),
    SYS_003("SYS_003", ErrorCategory.SYSTEM),
    SYS_004("SYS_004", ErrorCategory.SYSTEM),
    SYS_010("SYS_010", ErrorCategory.SYSTEM),
    
    AUTH_001("AUTH_001", ErrorCategory.AUTHENTICATION),
    AUTH_002("AUTH_002", ErrorCategory.AUTHENTICATION),
    AUTH_003("AUTH_003", ErrorCategory.AUTHENTICATION),
    AUTH_004("AUTH_004", ErrorCategory.AUTHENTICATION),
    AUTH_005("AUTH_005", ErrorCategory.AUTHENTICATION),
    AUTH_006("AUTH_006", ErrorCategory.AUTHENTICATION),
    AUTH_007("AUTH_007", ErrorCategory.AUTHENTICATION),
    AUTH_008("AUTH_008", ErrorCategory.AUTHENTICATION),
    AUTH_009("AUTH_009", ErrorCategory.AUTHENTICATION),
    AUTH_010("AUTH_010", ErrorCategory.AUTHENTICATION),
    
    USER_001("USER_001", ErrorCategory.USER_MANAGEMENT),
    USER_002("USER_002", ErrorCategory.USER_MANAGEMENT),
    USER_003("USER_003", ErrorCategory.USER_MANAGEMENT),
    USER_004("USER_004", ErrorCategory.USER_MANAGEMENT),
    USER_005("USER_005", ErrorCategory.USER_MANAGEMENT),
    USER_006("USER_006", ErrorCategory.USER_MANAGEMENT),
    USER_007("USER_007", ErrorCategory.USER_MANAGEMENT),
    USER_008("USER_008", ErrorCategory.USER_MANAGEMENT),
    USER_009("USER_009", ErrorCategory.USER_MANAGEMENT),
    USER_010("USER_010", ErrorCategory.USER_MANAGEMENT),
    
    VAL_001("VAL_001", ErrorCategory.VALIDATION),
    VAL_002("VAL_002", ErrorCategory.VALIDATION),
    VAL_003("VAL_003", ErrorCategory.VALIDATION),
    VAL_004("VAL_004", ErrorCategory.VALIDATION),
    VAL_005("VAL_005", ErrorCategory.VALIDATION),
    VAL_006("VAL_006", ErrorCategory.VALIDATION),
    VAL_007("VAL_007", ErrorCategory.VALIDATION),
    
    ECOM_001("ECOM_001", ErrorCategory.ECOMMERCE),
    ECOM_002("ECOM_002", ErrorCategory.ECOMMERCE),
    ECOM_003("ECOM_003", ErrorCategory.ECOMMERCE),
    ECOM_004("ECOM_004", ErrorCategory.ECOMMERCE),
    ECOM_005("ECOM_005", ErrorCategory.ECOMMERCE),
    ECOM_006("ECOM_006", ErrorCategory.ECOMMERCE),
    ECOM_007("ECOM_007", ErrorCategory.ECOMMERCE),
    ECOM_008("ECOM_008", ErrorCategory.ECOMMERCE),
    ECOM_009("ECOM_009", ErrorCategory.ECOMMERCE),
    
    CART_001("CART_001", ErrorCategory.SHOPPING_CART),
    CART_002("CART_002", ErrorCategory.SHOPPING_CART),
    CART_003("CART_003", ErrorCategory.SHOPPING_CART),
    CART_004("CART_004", ErrorCategory.SHOPPING_CART),
    CART_005("CART_005", ErrorCategory.SHOPPING_CART),
    CART_006("CART_006", ErrorCategory.SHOPPING_CART),
    
    ORDER_001("ORDER_001", ErrorCategory.ORDER_MANAGEMENT),
    ORDER_002("ORDER_002", ErrorCategory.ORDER_MANAGEMENT),
    ORDER_003("ORDER_003", ErrorCategory.ORDER_MANAGEMENT),
    ORDER_004("ORDER_004", ErrorCategory.ORDER_MANAGEMENT),
    ORDER_005("ORDER_005", ErrorCategory.ORDER_MANAGEMENT),
    
    PAY_001("PAY_001", ErrorCategory.PAYMENT),
    PAY_002("PAY_002", ErrorCategory.PAYMENT),
    PAY_003("PAY_003", ErrorCategory.PAYMENT),
    PAY_004("PAY_004", ErrorCategory.PAYMENT),
    PAY_005("PAY_005", ErrorCategory.PAYMENT);
    
    companion object {
        fun fromCode(code: String): ErrorCode? {
            return values().find { it.code == code }
        }
    }
}