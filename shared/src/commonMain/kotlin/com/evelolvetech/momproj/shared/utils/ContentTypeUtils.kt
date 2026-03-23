package com.evelolvetech.momproj.shared.utils

object ContentTypeUtils {

    fun detectContentType(base64Image: String, path: String): String {
        return when {
            base64Image.startsWith("data:image/png") -> "image/png"
            base64Image.startsWith("data:image/jpg") -> "image/jpeg"
            base64Image.startsWith("data:image/jpeg") -> "image/jpeg"

            path.endsWith(".png", ignoreCase = true) -> "image/png"
            path.endsWith(".jpg", ignoreCase = true) -> "image/jpeg"
            path.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"

            base64Image.startsWith("iVBOR") -> "image/png"
            base64Image.startsWith("/9j/") -> "image/jpeg"

            else -> "image/jpeg"
        }
    }
}
