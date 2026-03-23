package com.evelolvetech.momproj.features.mom.dashboard.data.datasources.local

import android.content.SharedPreferences
import androidx.core.content.edit

class AndroidMomAuthorizationLocalDataSource(
    private val sharedPreferences: SharedPreferences
) : IMomAuthorizationLocalDataSource {

    companion object {
        private const val KEY_IS_AUTHORIZED = "mom_is_authorized"
        private const val KEY_SESSIONS_COUNT = "mom_sessions_count"
        private const val KEY_CACHE_TIMESTAMP = "mom_cache_timestamp"
    }

    override suspend fun saveAuthorizationStatus(isAuthorized: Boolean): Result<Unit> {
        return try {
            sharedPreferences.edit {
                putBoolean(KEY_IS_AUTHORIZED, isAuthorized)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAuthorizationStatus(): Result<Boolean?> {
        return try {
            val hasKey = sharedPreferences.contains(KEY_IS_AUTHORIZED)
            if (hasKey) {
                val isAuthorized = sharedPreferences.getBoolean(KEY_IS_AUTHORIZED, false)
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
            sharedPreferences.edit {
                remove(KEY_IS_AUTHORIZED)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveSessionsCount(sessions: Int): Result<Unit> {
        return try {
            sharedPreferences.edit {
                putInt(KEY_SESSIONS_COUNT, sessions)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSessionsCount(): Result<Int?> {
        return try {
            val hasKey = sharedPreferences.contains(KEY_SESSIONS_COUNT)
            if (hasKey) {
                val sessions = sharedPreferences.getInt(KEY_SESSIONS_COUNT, 0)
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
            sharedPreferences.edit {
                remove(KEY_SESSIONS_COUNT)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveCacheTimestamp(timestamp: Long): Result<Unit> {
        return try {
            sharedPreferences.edit {
                putLong(KEY_CACHE_TIMESTAMP, timestamp)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCacheTimestamp(): Result<Long?> {
        return try {
            val hasKey = sharedPreferences.contains(KEY_CACHE_TIMESTAMP)
            if (hasKey) {
                val timestamp = sharedPreferences.getLong(KEY_CACHE_TIMESTAMP, 0L)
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
            sharedPreferences.edit {
                remove(KEY_CACHE_TIMESTAMP)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearAllCache(): Result<Unit> {
        return try {
            sharedPreferences.edit {
                remove(KEY_IS_AUTHORIZED)
                remove(KEY_SESSIONS_COUNT)
                remove(KEY_CACHE_TIMESTAMP)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}