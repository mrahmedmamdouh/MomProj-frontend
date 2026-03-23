package com.evelolvetech.momproj.shared.preferences.domain

import com.evelolvetech.momproj.shared.language.domain.Language
import kotlinx.coroutines.flow.Flow

interface ILanguagePreferences {
    suspend fun getLanguage(): Language
    suspend fun setLanguage(language: Language)
    fun getLanguageSync(): Language
    fun observeLanguage(): Flow<Language>
}