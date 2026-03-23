package com.evelolvetech.momproj.shared.network

import com.evelolvetech.momproj.shared.utils.LoggingHelper
import io.ktor.client.plugins.logging.Logger

class HttpLogger : Logger {

    companion object {
        private const val TAG = "HttpClient"
        private const val MAX_BODY_LENGTH = 1000
    }

    override fun log(message: String) {
        when {
            message.startsWith("REQUEST:") -> {
                handleRequestLog(message)
            }

            message.startsWith("RESPONSE:") -> {
                handleResponseLog(message)
            }

            message.startsWith("BODY Content-Type:") -> {
                LoggingHelper.logDebug(TAG, "📋 $message")
            }

            message.startsWith("BODY START") -> {
                LoggingHelper.logDebug(TAG, "📨 Body Content:")
            }

            message.startsWith("BODY END") -> {
                LoggingHelper.logDebug(TAG, "📨 Body End")
            }

            message.startsWith("METHOD:") -> {
                LoggingHelper.logInfo(TAG, "🔗 $message")
            }

            message.contains("Content-Length:") ||
                    message.contains("Content-Type:") ||
                    message.contains("Authorization:") -> {
                val sanitized = sanitizeAuthHeader(message)
                LoggingHelper.logDebug(TAG, "📋 Header: $sanitized")
            }

            else -> {
                if (message.isNotBlank() && !isBodyContent(message)) {
                    LoggingHelper.logDebug(TAG, message)
                } else if (isBodyContent(message)) {
                    val truncated = truncateBodyIfNeeded(message)
                    LoggingHelper.logDebug(TAG, "📝 $truncated")
                }
            }
        }
    }

    private fun handleRequestLog(message: String) {
        val parts = message.substringAfter("REQUEST: ").split(" ")
        if (parts.size >= 2) {
            val method = parts[0]
            val url = parts[1]
            LoggingHelper.logInfo(TAG, "🚀 HTTP Request: $method $url")
        }
    }

    private fun handleResponseLog(message: String) {
        val statusInfo = message.substringAfter("RESPONSE: ")
        LoggingHelper.logInfo(TAG, "📨 HTTP Response: $statusInfo")
    }

    private fun sanitizeAuthHeader(message: String): String {
        return if (message.contains("Authorization:", ignoreCase = true)) {
            val parts = message.split(":")
            if (parts.size >= 2) {
                "${parts[0]}: Bearer ***TOKEN_HIDDEN***"
            } else {
                message
            }
        } else {
            message
        }
    }

    private fun isBodyContent(message: String): Boolean {
        return !message.startsWith("REQUEST:") &&
                !message.startsWith("RESPONSE:") &&
                !message.startsWith("METHOD:") &&
                !message.contains("Content-Type:") &&
                !message.contains("Content-Length:") &&
                !message.contains("Authorization:") &&
                !message.startsWith("BODY") &&
                message.trim().isNotEmpty()
    }

    private fun truncateBodyIfNeeded(body: String): String {
        return if (body.length > MAX_BODY_LENGTH) {
            "${body.take(MAX_BODY_LENGTH)}... [TRUNCATED - ${body.length} total chars]"
        } else {
            body
        }
    }
}
