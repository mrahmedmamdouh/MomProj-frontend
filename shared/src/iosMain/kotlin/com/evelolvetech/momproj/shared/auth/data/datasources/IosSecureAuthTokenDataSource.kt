package com.evelolvetech.momproj.shared.auth.data.datasources

import kotlinx.cinterop.*
import platform.CoreFoundation.*
import platform.Foundation.*
import platform.Security.*
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class IosSecureAuthTokenDataSource : IAuthTokenDataSource {

    companion object {
        private const val SERVICE_NAME = "com.evelolvetech.momproj.auth"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token" 
        private const val KEY_USER_TYPE = "user_type"
        private const val KEY_USER_ID = "user_id"
    }
    
    private fun saveSecurely(key: String, value: String): Boolean {
        return try {
            val fullKey = "$SERVICE_NAME.$key"
            val data = value.encodeToByteArray().toNSData()
            
            deleteSecurely(key)
            
            val query = NSMutableDictionary()
            query.setObject(kSecClassGenericPassword, forKey = kSecClass as NSString)
            query.setObject(SERVICE_NAME, forKey = kSecAttrService as NSString)
            query.setObject(fullKey, forKey = kSecAttrAccount as NSString)
            query.setObject(data, forKey = kSecValueData as NSString)
            query.setObject(kSecAttrAccessibleWhenUnlockedThisDeviceOnly, forKey = kSecAttrAccessible as NSString)
            
            val status = SecItemAdd(query as CFDictionaryRef, null)
            if (status == errSecSuccess) {
                true
            } else {
                val userDefaults = NSUserDefaults.standardUserDefaults
                userDefaults.setObject(value, forKey = fullKey)
                userDefaults.synchronize()
            }
        } catch (e: Exception) {
            try {
                val fullKey = "$SERVICE_NAME.$key"
                val userDefaults = NSUserDefaults.standardUserDefaults
                userDefaults.setObject(value, forKey = fullKey)
                userDefaults.synchronize()
            } catch (_: Exception) {
                false
            }
        }
    }
    
    private fun readSecurely(key: String): String? {
        return try {
            val fullKey = "$SERVICE_NAME.$key"
            
            val query = NSMutableDictionary()
            query.setObject(kSecClassGenericPassword, forKey = kSecClass as NSString)
            query.setObject(SERVICE_NAME, forKey = kSecAttrService as NSString)
            query.setObject(fullKey, forKey = kSecAttrAccount as NSString)
            query.setObject(kCFBooleanTrue, forKey = kSecReturnData as NSString)
            query.setObject(kSecMatchLimitOne, forKey = kSecMatchLimit as NSString)
            
            memScoped {
                val result = alloc<CFTypeRefVar>()
                val status = SecItemCopyMatching(query as CFDictionaryRef, result.ptr)
                
                if (status == errSecSuccess && result.value != null) {
                    val data = result.value?.let { CFBridgingRelease(it) as? NSData }
                    return data?.toByteArray()?.decodeToString()
                } else {
                    val userDefaults = NSUserDefaults.standardUserDefaults
                    return userDefaults.stringForKey(fullKey)
                }
            }
        } catch (_: Exception) {
            try {
                val fullKey = "$SERVICE_NAME.$key"
                val userDefaults = NSUserDefaults.standardUserDefaults
                userDefaults.stringForKey(fullKey)
            } catch (_: Exception) {
                null
            }
        }
    }
    
    private fun deleteSecurely(key: String): Boolean {
        return try {
            val fullKey = "$SERVICE_NAME.$key"
            
            val query = NSMutableDictionary()
            query.setObject(kSecClassGenericPassword, forKey = kSecClass as NSString)
            query.setObject(SERVICE_NAME, forKey = kSecAttrService as NSString)
            query.setObject(fullKey, forKey = kSecAttrAccount as NSString)
            
            val status = SecItemDelete(query as CFDictionaryRef)
            val keychainSuccess = status == errSecSuccess || status == errSecItemNotFound
            
            try {
                val userDefaults = NSUserDefaults.standardUserDefaults
                userDefaults.removeObjectForKey(fullKey)
                userDefaults.synchronize()
            } catch (_: Exception) {
            }
            
            keychainSuccess
        } catch (_: Exception) {
            try {
                val fullKey = "$SERVICE_NAME.$key"
                val userDefaults = NSUserDefaults.standardUserDefaults
                userDefaults.removeObjectForKey(fullKey)
                userDefaults.synchronize()
            } catch (_: Exception) {
                false
            }
        }
    }
    
    private fun clearAll(): Boolean {
        return try {
            val query = NSMutableDictionary()
            query.setObject(kSecClassGenericPassword, forKey = kSecClass as NSString)
            query.setObject(SERVICE_NAME, forKey = kSecAttrService as NSString)
            
            val status = SecItemDelete(query as CFDictionaryRef)
            val keychainSuccess = status == errSecSuccess || status == errSecItemNotFound
            
            try {
                val userDefaults = NSUserDefaults.standardUserDefaults
                val keysToRemove = listOf(
                    "$SERVICE_NAME.$KEY_AUTH_TOKEN",
                    "$SERVICE_NAME.$KEY_REFRESH_TOKEN", 
                    "$SERVICE_NAME.$KEY_USER_TYPE",
                    "$SERVICE_NAME.$KEY_USER_ID"
                )
                keysToRemove.forEach { key ->
                    userDefaults.removeObjectForKey(key)
                }
                userDefaults.synchronize()
            } catch (e: Exception) {
            }
            
            keychainSuccess
        } catch (e: Exception) {
            try {
                val userDefaults = NSUserDefaults.standardUserDefaults
                val keysToRemove = listOf(
                    "$SERVICE_NAME.$KEY_AUTH_TOKEN",
                    "$SERVICE_NAME.$KEY_REFRESH_TOKEN", 
                    "$SERVICE_NAME.$KEY_USER_TYPE",
                    "$SERVICE_NAME.$KEY_USER_ID"
                )
                keysToRemove.forEach { key ->
                    userDefaults.removeObjectForKey(key)
                }
                userDefaults.synchronize()
            } catch (fallbackError: Exception) {
                false
            }
        }
    }
    
    private fun ByteArray.toNSData(): NSData {
        return this.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = this.size.toULong())
        }
    }

    override suspend fun saveAuthToken(token: String): Result<Unit> {
        return if (saveSecurely(KEY_AUTH_TOKEN, token)) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Failed to save auth token"))
        }
    }

    override suspend fun getAuthToken(): Result<String?> {
        return try {
            val token = readSecurely(KEY_AUTH_TOKEN)
            Result.success(token)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearAuthToken(): Result<Unit> {
        return if (deleteSecurely(KEY_AUTH_TOKEN)) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Failed to clear auth token"))
        }
    }

    override suspend fun saveRefreshToken(refreshToken: String): Result<Unit> {
        return if (saveSecurely(KEY_REFRESH_TOKEN, refreshToken)) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Failed to save refresh token"))
        }
    }

    override suspend fun getRefreshToken(): Result<String?> {
        return try {
            val refreshToken = readSecurely(KEY_REFRESH_TOKEN)
            Result.success(refreshToken)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearRefreshToken(): Result<Unit> {
        return if (deleteSecurely(KEY_REFRESH_TOKEN)) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Failed to clear refresh token"))
        }
    }

    override suspend fun saveUserType(userType: UserType): Result<Unit> {
        return if (saveSecurely(KEY_USER_TYPE, userType.name)) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Failed to save user type"))
        }
    }

    override suspend fun getUserType(): Result<UserType?> {
        return try {
            val userTypeString = readSecurely(KEY_USER_TYPE)
            val userType = userTypeString?.let { UserType.valueOf(it) }
            Result.success(userType)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearUserType(): Result<Unit> {
        return if (deleteSecurely(KEY_USER_TYPE)) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Failed to clear user type"))
        }
    }

    override suspend fun saveUserId(userId: String): Result<Unit> {
        return if (saveSecurely(KEY_USER_ID, userId)) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Failed to save user ID"))
        }
    }

    override suspend fun getUserId(): Result<String?> {
        return try {
            val userId = readSecurely(KEY_USER_ID)
            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearUserId(): Result<Unit> {
        return if (deleteSecurely(KEY_USER_ID)) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Failed to clear user ID"))
        }
    }

    override suspend fun clearAllAuthData(): Result<Unit> {
        return try {
            if (clearAll()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to clear all auth data"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun NSData.toByteArray(): ByteArray {
    return ByteArray(this.length.toInt()).apply {
        usePinned { pinned ->
            memcpy(pinned.addressOf(0), this@toByteArray.bytes, this@toByteArray.length)
        }
    }
}
