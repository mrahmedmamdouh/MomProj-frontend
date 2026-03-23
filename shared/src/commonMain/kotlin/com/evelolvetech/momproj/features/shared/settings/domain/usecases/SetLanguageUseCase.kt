package com.evelolvetech.momproj.features.shared.settings.domain.usecases

import com.evelolvetech.momproj.features.shared.settings.domain.repositories.ILanguageRepository
import com.evelolvetech.momproj.shared.language.domain.Language

class SetLanguageUseCase(
    private val languageRepository: ILanguageRepository
) {
    suspend fun execute(language: Language): Result<Unit> {
        return try {
            languageRepository.setLanguage(language)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}