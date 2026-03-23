package com.evelolvetech.momproj.shared.cache.data.datasources

import android.content.SharedPreferences
import androidx.core.content.edit

class AndroidAppDataDataSource(
    private val sharedPreferences: SharedPreferences
) : IAppDataDataSource {
    
    override suspend fun clearAllAppData(): Result<Unit> {
        return try {
            val preservedLanguage = sharedPreferences.getString("app_language", null)
            sharedPreferences.edit {
                clear()
            }
            if (preservedLanguage != null) {
                sharedPreferences.edit {
                    putString("app_language", preservedLanguage)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}