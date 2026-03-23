package com.evelolvetech.momproj.features.shared.settings.domain.repositories

import com.evelolvetech.momproj.shared.language.domain.Language

interface ILanguageRepository {
    suspend fun getCurrentLanguage(): Language
    suspend fun setLanguage(language: Language)
}