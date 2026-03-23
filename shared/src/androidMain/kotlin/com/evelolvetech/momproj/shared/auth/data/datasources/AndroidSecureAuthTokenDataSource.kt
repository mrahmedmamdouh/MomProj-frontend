package com.evelolvetech.momproj.shared.auth.data.datasources

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import androidx.core.content.edit

class AndroidSecureAuthTokenDataSource(
    context: Context
) : IAuthTokenDataSource {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "auth_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_TYPE = "user_type"
        private const val KEY_USER_ID = "user_id"
    }

    override suspend fun saveAuthToken(token: String): Result<Unit> {
        return try {
            sharedPreferences.edit {
                putString(KEY_AUTH_TOKEN, token)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAuthToken(): Result<String?> {
        return try {
            val token = sharedPreferences.getString(KEY_AUTH_TOKEN, null)
            Result.success(token)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearAuthToken(): Result<Unit> {
        return try {
            sharedPreferences.edit {
                remove(KEY_AUTH_TOKEN)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveRefreshToken(refreshToken: String): Result<Unit> {
        return try {
            sharedPreferences.edit {
                putString(KEY_REFRESH_TOKEN, refreshToken)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getRefreshToken(): Result<String?> {
        return try {
            val refreshToken = sharedPreferences.getString(KEY_REFRESH_TOKEN, null)
            Result.success(refreshToken)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearRefreshToken(): Result<Unit> {
        return try {
            sharedPreferences.edit {
                remove(KEY_REFRESH_TOKEN)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveUserType(userType: UserType): Result<Unit> {
        return try {
            sharedPreferences.edit {
                putString(KEY_USER_TYPE, userType.name)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserType(): Result<UserType?> {
        return try {
            val userTypeString = sharedPreferences.getString(KEY_USER_TYPE, null)
            val userType = userTypeString?.let { UserType.valueOf(it) }
            Result.success(userType)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearUserType(): Result<Unit> {
        return try {
            sharedPreferences.edit {
                remove(KEY_USER_TYPE)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveUserId(userId: String): Result<Unit> {
        return try {
            sharedPreferences.edit {
                putString(KEY_USER_ID, userId)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserId(): Result<String?> {
        return try {
            val userId = sharedPreferences.getString(KEY_USER_ID, null)
            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearUserId(): Result<Unit> {
        return try {
            sharedPreferences.edit {
                remove(KEY_USER_ID)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearAllAuthData(): Result<Unit> {
        return try {
            sharedPreferences.edit {
                remove(KEY_AUTH_TOKEN)
                remove(KEY_REFRESH_TOKEN)
                remove(KEY_USER_TYPE)
                remove(KEY_USER_ID)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
