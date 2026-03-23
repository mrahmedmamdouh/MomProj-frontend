package com.evelolvetech.momproj.shared.language.domain

enum class Language(val code: String, val localeIdentifier: String) {
    ENGLISH("en", "en"),
    ARABIC("ar", "ar");

    companion object {
        fun fromCode(code: String): Language = when (code) {
            ARABIC.code -> ARABIC
            ENGLISH.code -> ENGLISH
            else -> ENGLISH
        }

        fun default(): Language = ENGLISH
    }
}