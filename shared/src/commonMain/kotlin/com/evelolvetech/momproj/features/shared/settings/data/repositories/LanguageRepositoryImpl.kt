package com.evelolvetech.momproj.features.shared.settings.data.repositories

import com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences
import com.evelolvetech.momproj.features.shared.settings.domain.repositories.ILanguageRepository
import com.evelolvetech.momproj.shared.language.domain.Language

class LanguageRepositoryImpl(
    private val languagePreferences: ILanguagePreferences
) : ILanguageRepository {
    
    override suspend fun getCurrentLanguage(): Language {
        return languagePreferences.getLanguage()
    }
    
    override suspend fun setLanguage(language: Language) {
        languagePreferences.setLanguage(language)
    }
}