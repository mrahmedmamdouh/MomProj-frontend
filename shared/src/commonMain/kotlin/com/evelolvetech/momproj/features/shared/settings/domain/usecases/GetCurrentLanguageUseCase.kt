package com.evelolvetech.momproj.features.shared.settings.domain.usecases

import com.evelolvetech.momproj.features.shared.settings.domain.repositories.ILanguageRepository
import com.evelolvetech.momproj.shared.language.domain.Language

class GetCurrentLanguageUseCase(
    private val languageRepository: ILanguageRepository
) {
    suspend fun execute(): Result<Language> {
        return try {
            val currentLanguage = languageRepository.getCurrentLanguage()
            Result.success(currentLanguage)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}