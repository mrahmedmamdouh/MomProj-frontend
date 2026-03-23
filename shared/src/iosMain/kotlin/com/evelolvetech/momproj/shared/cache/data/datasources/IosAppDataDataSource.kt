package com.evelolvetech.momproj.shared.cache.data.datasources

import platform.Foundation.NSUserDefaults

class IosAppDataDataSource : IAppDataDataSource {
    
    override suspend fun clearAllAppData(): Result<Unit> {
        return try {
            val userDefaults = NSUserDefaults.standardUserDefaults
            
            val specificKeys = listOf(
                "com.evelolvetech.momproj.auth.auth_token",
                "com.evelolvetech.momproj.auth.refresh_token",
                "com.evelolvetech.momproj.auth.user_type", 
                "com.evelolvetech.momproj.auth.user_id",
                "mom_is_authorized",
                "mom_sessions_count",
                "mom_cache_timestamp",
                "doctor_is_authorized", 
                "doctor_cache_timestamp"
            )
            
            specificKeys.forEach { key ->
                userDefaults.removeObjectForKey(key)
            }
            
            val allKeys = userDefaults.dictionaryRepresentation().keys.map { it.toString() }
            allKeys.forEach { key ->
                if (key.startsWith("com.evelolvetech.momproj") || 
                    key.contains("mom_") || 
                    key.contains("doctor_") ||
                    key.contains("auth_")) {
                    userDefaults.removeObjectForKey(key)
                }
            }
            
            userDefaults.synchronize()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}