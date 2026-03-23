package com.evelolvetech.momproj.features.mom.dashboard.data.datasources.local

import platform.Foundation.NSUserDefaults

class IosMomAuthorizationLocalDataSource(
    private val userDefaults: NSUserDefaults
) : IMomAuthorizationLocalDataSource {

    private companion object {
        const val KEY_IS_AUTHORIZED = "mom_is_authorized"
        const val KEY_SESSIONS_COUNT = "mom_sessions_count"
        const val KEY_CACHE_TIMESTAMP = "mom_cache_timestamp"
    }

    override suspend fun saveAuthorizationStatus(isAuthorized: Boolean): Result<Unit> {
        return try {
            userDefaults.setBool(isAuthorized, KEY_IS_AUTHORIZED)
            userDefaults.synchronize()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAuthorizationStatus(): Result<Boolean?> {
        return try {
            val hasKey = userDefaults.objectForKey(KEY_IS_AUTHORIZED) != null
            if (hasKey) {
                val isAuthorized = userDefaults.boolForKey(KEY_IS_AUTHORIZED)
                Result.success(isAuthorized)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearAuthorizationStatus(): Result<Unit> {
        return try {
            userDefaults.removeObjectForKey(KEY_IS_AUTHORIZED)
            userDefaults.synchronize()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveSessionsCount(sessions: Int): Result<Unit> {
        return try {
            userDefaults.setInteger(sessions.toLong(), KEY_SESSIONS_COUNT)
            userDefaults.synchronize()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSessionsCount(): Result<Int?> {
        return try {
            val hasKey = userDefaults.objectForKey(KEY_SESSIONS_COUNT) != null
            if (hasKey) {
                val sessions = userDefaults.integerForKey(KEY_SESSIONS_COUNT).toInt()
                Result.success(sessions)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearSessionsCount(): Result<Unit> {
        return try {
            userDefaults.removeObjectForKey(KEY_SESSIONS_COUNT)
            userDefaults.synchronize()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveCacheTimestamp(timestamp: Long): Result<Unit> {
        return try {
            userDefaults.setDouble(timestamp.toDouble(), KEY_CACHE_TIMESTAMP)
            userDefaults.synchronize()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCacheTimestamp(): Result<Long?> {
        return try {
            val hasKey = userDefaults.objectForKey(KEY_CACHE_TIMESTAMP) != null
            if (hasKey) {
                val timestamp = userDefaults.doubleForKey(KEY_CACHE_TIMESTAMP).toLong()
                Result.success(timestamp)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearCacheTimestamp(): Result<Unit> {
        return try {
            userDefaults.removeObjectForKey(KEY_CACHE_TIMESTAMP)
            userDefaults.synchronize()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearAllCache(): Result<Unit> {
        return try {
            userDefaults.removeObjectForKey(KEY_IS_AUTHORIZED)
            userDefaults.removeObjectForKey(KEY_SESSIONS_COUNT)
            userDefaults.removeObjectForKey(KEY_CACHE_TIMESTAMP)
            userDefaults.synchronize()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}