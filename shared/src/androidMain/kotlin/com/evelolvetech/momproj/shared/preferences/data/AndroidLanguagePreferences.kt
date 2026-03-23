package com.evelolvetech.momproj.shared.preferences.data

import com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences
import com.evelolvetech.momproj.shared.language.domain.Language
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.core.content.edit

class AndroidLanguagePreferences(
    private val sharedPreferences: SharedPreferences
) : ILanguagePreferences {
    
    companion object {
        private const val LANGUAGE_KEY = "app_language"
        private val DEFAULT_LANGUAGE = Language.ENGLISH
    }
    
    private val _languageFlow = MutableStateFlow(getLanguageSync())
    
    override suspend fun getLanguage(): Language {
        return getLanguageSync()
    }
    
    override fun getLanguageSync(): Language {
        val languageCode = sharedPreferences.getString(LANGUAGE_KEY, DEFAULT_LANGUAGE.code) ?: DEFAULT_LANGUAGE.code
        return Language.fromCode(languageCode)
    }
    
    override fun observeLanguage(): Flow<Language> {
        return _languageFlow.asStateFlow()
    }
    
    override suspend fun setLanguage(language: Language) {
        sharedPreferences.edit {
            putString(LANGUAGE_KEY, language.code)
        }
        _languageFlow.value = language
    }
}