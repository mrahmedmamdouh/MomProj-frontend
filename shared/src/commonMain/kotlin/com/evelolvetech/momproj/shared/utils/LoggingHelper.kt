package com.evelolvetech.momproj.shared.utils

import com.evelolvetech.momproj.di.BuildConfig

expect fun platformLog(level: String, message: String)

object LoggingHelper {

    private const val MAX_LOG_LENGTH = 4000

    fun logDebug(tag: String, message: String) {
        if (BuildConfig.IS_DEBUG) {
            val chunks = message.chunked(MAX_LOG_LENGTH)
            chunks.forEach { chunk ->
                platformLog("DEBUG", "[$tag] $chunk")
            }
        }
    }

    fun logInfo(tag: String, message: String) {
        if (BuildConfig.IS_DEBUG) {
            val chunks = message.chunked(MAX_LOG_LENGTH)
            chunks.forEach { chunk ->
                platformLog("INFO", "[$tag] $chunk")
            }
        }
    }

    fun logWarning(tag: String, message: String) {
        if (BuildConfig.IS_DEBUG) {
            val chunks = message.chunked(MAX_LOG_LENGTH)
            chunks.forEach { chunk ->
                platformLog("WARNING", "[$tag] $chunk")
            }
        }
    }

    fun logError(tag: String, message: String) {
        if (BuildConfig.IS_DEBUG) {
            val chunks = message.chunked(MAX_LOG_LENGTH)
            chunks.forEach { chunk ->
                platformLog("ERROR", "[$tag] $chunk")
            }
        }
    }

    fun logException(tag: String, operation: String, exception: Throwable) {
        if (BuildConfig.IS_DEBUG) {
            logError(tag, "Exception in $operation: ${exception.message}")
            exception.printStackTrace()
        }
    }

    fun tryWithLogging(tag: String, operation: String, action: () -> Unit) {
        try {
            action()
        } catch (e: Exception) {
            logException(tag, operation, e)
            throw e
        }
    }

    fun logApiError(tag: String, operation: String, error: String) {
        if (BuildConfig.IS_DEBUG) {
            logError(tag, "API Error in $operation: $error")
        }
    }

    fun logNetworkError(tag: String, operation: String, statusCode: Int?, message: String?) {
        if (BuildConfig.IS_DEBUG) {
            val errorMsg = "Network Error in $operation: Status=$statusCode, Message=$message"
            logError(tag, errorMsg)
        }
    }

    fun logValidationError(tag: String, field: String, message: String) {
        if (BuildConfig.IS_DEBUG) {
            logError(tag, "Validation Error in field '$field': $message")
        }
    }

    fun logBusinessLogicError(tag: String, operation: String, reason: String) {
        if (BuildConfig.IS_DEBUG) {
            logError(tag, "Business Logic Error in $operation: $reason")
        }
    }

    fun logDatabaseError(tag: String, operation: String, query: String?, error: String) {
        if (BuildConfig.IS_DEBUG) {
            val queryInfo = query?.let { " Query: $it" } ?: ""
            logError(tag, "Database Error in $operation:$queryInfo Error: $error")
        }
    }

    fun logAuthenticationError(tag: String, operation: String, error: String) {
        if (BuildConfig.IS_DEBUG) {
            logError(tag, "Authentication Error in $operation: $error")
        }
    }

    fun logPermissionError(tag: String, operation: String, permission: String) {
        if (BuildConfig.IS_DEBUG) {
            logError(tag, "Permission Error in $operation: Missing permission '$permission'")
        }
    }

    fun logPerformanceWarning(tag: String, operation: String, duration: Long, threshold: Long) {
        if (BuildConfig.IS_DEBUG && duration > threshold) {
            logWarning(
                tag,
                "Performance Warning in $operation: took ${duration}ms (threshold: ${threshold}ms)"
            )
        }
    }

    fun logStateTransition(tag: String, from: String, to: String) {
        if (BuildConfig.IS_DEBUG) {
            logInfo(tag, "State transition: $from -> $to")
        }
    }

    fun logUserAction(tag: String, action: String, details: String? = null) {
        if (BuildConfig.IS_DEBUG) {
            val message =
                if (details != null) "User action: $action - $details" else "User action: $action"
            logInfo(tag, message)
        }
    }

    fun logHttpRequest(
        tag: String,
        method: String,
        url: String,
        headers: Map<String, String>? = null
    ) {
        if (BuildConfig.IS_DEBUG) {
            logInfo(tag, "🚀 HTTP $method: $url")
            headers?.forEach { (key, value) ->
                val sanitizedValue = if (key.equals("Authorization", ignoreCase = true)) {
                    "Bearer ***TOKEN_HIDDEN***"
                } else {
                    value
                }
                logDebug(tag, "📋 Header: $key: $sanitizedValue")
            }
        }
    }

    fun logHttpResponse(
        tag: String,
        method: String,
        url: String,
        statusCode: Int,
        responseTime: Long? = null
    ) {
        if (BuildConfig.IS_DEBUG) {
            val timeInfo = responseTime?.let { " (${it}ms)" } ?: ""
            logInfo(tag, "📨 HTTP $method $url: $statusCode$timeInfo")
        }
    }

    fun logHttpRequestBody(tag: String, contentType: String?, body: String) {
        if (BuildConfig.IS_DEBUG) {
            val type = contentType ?: "unknown"
            val truncatedBody = if (body.length > 1000) {
                "${body.take(1000)}... [TRUNCATED - ${body.length} total chars]"
            } else {
                body
            }
            logDebug(tag, "📝 Request Body ($type): $truncatedBody")
        }
    }

    fun logHttpResponseBody(tag: String, contentType: String?, body: String) {
        if (BuildConfig.IS_DEBUG) {
            val type = contentType ?: "unknown"
            val truncatedBody = if (body.length > 1000) {
                "${body.take(1000)}... [TRUNCATED - ${body.length} total chars]"
            } else {
                body
            }
            logDebug(tag, "📨 Response Body ($type): $truncatedBody")
        }
    }

    fun logHttpError(
        tag: String,
        method: String,
        url: String,
        statusCode: Int,
        errorBody: String?
    ) {
        if (BuildConfig.IS_DEBUG) {
            logError(tag, "❌ HTTP $method $url failed: $statusCode")
            errorBody?.let { body ->
                val truncatedBody = if (body.length > 500) {
                    "${body.take(500)}... [TRUNCATED]"
                } else {
                    body
                }
                logError(tag, "❌ Error Body: $truncatedBody")
            }
        }
    }
}