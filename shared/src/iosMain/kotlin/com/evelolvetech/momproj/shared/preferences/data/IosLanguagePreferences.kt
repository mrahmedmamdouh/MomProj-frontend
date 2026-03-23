package com.evelolvetech.momproj.shared.preferences.data

import com.evelolvetech.momproj.shared.preferences.domain.ILanguagePreferences
import com.evelolvetech.momproj.shared.language.domain.Language
import platform.Foundation.NSUserDefaults
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class IosLanguagePreferences : ILanguagePreferences {
    
    companion object {
        private const val LANGUAGE_KEY = "app_language"
        private val DEFAULT_LANGUAGE = Language.ENGLISH
    }
    
    private val userDefaults = NSUserDefaults.standardUserDefaults
    private val _languageFlow = MutableStateFlow(getLanguageSync())
    
    override suspend fun getLanguage(): Language {
        return getLanguageSync()
    }
    
    override fun getLanguageSync(): Language {
        val languageCode = userDefaults.stringForKey(LANGUAGE_KEY) ?: DEFAULT_LANGUAGE.code
        return Language.fromCode(languageCode)
    }
    
    override fun observeLanguage(): Flow<Language> {
        return _languageFlow.asStateFlow()
    }
    
    override suspend fun setLanguage(language: Language) {
        userDefaults.setObject(language.code, LANGUAGE_KEY)
        userDefaults.synchronize()
        _languageFlow.value = language
    }
}