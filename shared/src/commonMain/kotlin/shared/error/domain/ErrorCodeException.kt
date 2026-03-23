package shared.error.domain

class ErrorCodeException(
    val errorCode: ErrorCode,
    message: String? = null
) : Exception(message ?: errorCode.code) {
    
    constructor(errorCodeString: String, message: String? = null) : this(
        errorCode = ErrorCode.fromCode(errorCodeString) ?: ErrorCode.SYS_010,
        message = message
    )
    
    override val message: String
        get() = errorCode.code
}