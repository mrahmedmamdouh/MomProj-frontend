package com.evelolvetech.momproj.shared.utils

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

object Base64Utils {

    fun extractBase64Data(data: String): String {
        if (data.isBlank()) return data
        
        return when {
            data.startsWith("data:") && data.contains("base64,") -> {
                val base64Index = data.indexOf("base64,")
                if (base64Index != -1 && base64Index + 7 < data.length) {
                    data.substring(base64Index + 7)
                } else {
                    data
                }
            }
            data.startsWith("data:") && data.contains(",") -> {
                val commaIndex = data.indexOf(",")
                if (commaIndex != -1 && commaIndex + 1 < data.length) {
                    data.substring(commaIndex + 1)
                } else {
                    data
                }
            }
            else -> data
        }
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun safeDecodeBase64(base64Data: String): Result<ByteArray> {
        return runCatching {
            if (base64Data.isBlank()) {
                throw IllegalArgumentException("Base64 data cannot be blank")
            }
            
            val cleanedData = base64Data.trim().replace(Regex("\\s+"), "")
            
            if (!isValidBase64Format(cleanedData)) {
                throw IllegalArgumentException("Invalid base64 format")
            }
            
            Base64.decode(cleanedData)
        }
    }

    private fun isValidBase64Format(data: String): Boolean {
        if (data.isEmpty()) return false
        
        val base64Regex = Regex("^[A-Za-z0-9+/]*={0,2}$")
        
        return base64Regex.matches(data) && (data.length % 4 == 0 || data.endsWith("="))
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun extractAndDecode(data: String): Result<ByteArray> {
        return runCatching {
            val base64Data = extractBase64Data(data)
            safeDecodeBase64(base64Data).getOrThrow()
        }
    }
}
