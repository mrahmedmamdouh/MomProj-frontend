package com.evelolvetech.momproj.shared.auth.data.datasources

import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IosSecureAuthTokenDataSourceTest {

    private lateinit var dataSource: IosSecureAuthTokenDataSource

    @BeforeTest
    fun setup() {
        dataSource = IosSecureAuthTokenDataSource()
        runTest {
            dataSource.clearAllAuthData()
        }
    }

    @Test
    fun `saveAuthToken should store token securely`() = runTest {
        val token = "test_auth_token_123"
        
        val result = dataSource.saveAuthToken(token)
        
        assertTrue(result.isSuccess)
    }

    @Test
    fun `getAuthToken should retrieve stored token`() = runTest {
        val token = "test_auth_token_456"
        
        dataSource.saveAuthToken(token)
        val result = dataSource.getAuthToken()
        
        assertTrue(result.isSuccess)
        assertEquals(token, result.getOrNull())
    }

    @Test
    fun `getAuthToken should return null when no token stored`() = runTest {
        val result = dataSource.getAuthToken()
        
        assertTrue(result.isSuccess)
        assertNull(result.getOrNull())
    }

    @Test
    fun `clearAuthToken should remove stored token`() = runTest {
        val token = "test_auth_token_789"
        
        dataSource.saveAuthToken(token)
        val clearResult = dataSource.clearAuthToken()
        val getResult = dataSource.getAuthToken()
        
        assertTrue(clearResult.isSuccess)
        assertTrue(getResult.isSuccess)
        assertNull(getResult.getOrNull())
    }

    @Test
    fun `saveUserType should store user type securely`() = runTest {
        val userType = UserType.MOM
        
        val result = dataSource.saveUserType(userType)
        
        assertTrue(result.isSuccess)
    }

    @Test
    fun `getUserType should retrieve stored user type`() = runTest {
        val userType = UserType.DOCTOR
        
        dataSource.saveUserType(userType)
        val result = dataSource.getUserType()
        
        assertTrue(result.isSuccess)
        assertEquals(userType, result.getOrNull())
    }

    @Test
    fun `getUserType should return null when no user type stored`() = runTest {
        val result = dataSource.getUserType()
        
        assertTrue(result.isSuccess)
        assertNull(result.getOrNull())
    }

    @Test
    fun `clearUserType should remove stored user type`() = runTest {
        val userType = UserType.MOM
        
        dataSource.saveUserType(userType)
        val clearResult = dataSource.clearUserType()
        val getResult = dataSource.getUserType()
        
        assertTrue(clearResult.isSuccess)
        assertTrue(getResult.isSuccess)
        assertNull(getResult.getOrNull())
    }

    @Test
    fun `saveUserId should store user ID securely`() = runTest {
        val userId = "user_123_test"
        
        val result = dataSource.saveUserId(userId)
        
        assertTrue(result.isSuccess)
    }

    @Test
    fun `getUserId should retrieve stored user ID`() = runTest {
        val userId = "user_456_test"
        
        dataSource.saveUserId(userId)
        val result = dataSource.getUserId()
        
        assertTrue(result.isSuccess)
        assertEquals(userId, result.getOrNull())
    }

    @Test
    fun `getUserId should return null when no user ID stored`() = runTest {
        val result = dataSource.getUserId()
        
        assertTrue(result.isSuccess)
        assertNull(result.getOrNull())
    }

    @Test
    fun `clearUserId should remove stored user ID`() = runTest {
        val userId = "user_789_test"
        
        dataSource.saveUserId(userId)
        val clearResult = dataSource.clearUserId()
        val getResult = dataSource.getUserId()
        
        assertTrue(clearResult.isSuccess)
        assertTrue(getResult.isSuccess)
        assertNull(getResult.getOrNull())
    }

    @Test
    fun `clearAllAuthData should remove all stored data`() = runTest {
        val token = "test_token"
        val userType = UserType.MOM
        val userId = "test_user_id"
        
        dataSource.saveAuthToken(token)
        dataSource.saveUserType(userType)
        dataSource.saveUserId(userId)
        
        val clearResult = dataSource.clearAllAuthData()
        
        assertTrue(clearResult.isSuccess)
        
        val tokenResult = dataSource.getAuthToken()
        val userTypeResult = dataSource.getUserType()
        val userIdResult = dataSource.getUserId()
        
        assertTrue(tokenResult.isSuccess)
        assertTrue(userTypeResult.isSuccess)
        assertTrue(userIdResult.isSuccess)
        
        assertNull(tokenResult.getOrNull())
        assertNull(userTypeResult.getOrNull())
        assertNull(userIdResult.getOrNull())
    }

    @Test
    fun `saveAuthToken should overwrite existing token`() = runTest {
        val firstToken = "first_token"
        val secondToken = "second_token"
        
        dataSource.saveAuthToken(firstToken)
        dataSource.saveAuthToken(secondToken)
        
        val result = dataSource.getAuthToken()
        
        assertTrue(result.isSuccess)
        assertEquals(secondToken, result.getOrNull())
    }

    @Test
    fun `data should persist across multiple operations`() = runTest {
        val token = "persistent_token"
        val userType = UserType.DOCTOR
        val userId = "persistent_user_id"
        
        dataSource.saveAuthToken(token)
        dataSource.saveUserType(userType)
        dataSource.saveUserId(userId)
        
        val tokenResult = dataSource.getAuthToken()
        val userTypeResult = dataSource.getUserType()
        val userIdResult = dataSource.getUserId()
        
        assertTrue(tokenResult.isSuccess)
        assertTrue(userTypeResult.isSuccess)
        assertTrue(userIdResult.isSuccess)
        
        assertEquals(token, tokenResult.getOrNull())
        assertEquals(userType, userTypeResult.getOrNull())
        assertEquals(userId, userIdResult.getOrNull())
    }

    @Test
    fun `should handle special characters in data`() = runTest {
        val specialToken = "token_with_!@#$%^&*()_+-=[]{}|;:,.<>?"
        val specialUserId = "user_id_with_émojis_🔐_and_中文"
        
        dataSource.saveAuthToken(specialToken)
        dataSource.saveUserId(specialUserId)
        
        val tokenResult = dataSource.getAuthToken()
        val userIdResult = dataSource.getUserId()
        
        assertTrue(tokenResult.isSuccess)
        assertTrue(userIdResult.isSuccess)
        
        assertEquals(specialToken, tokenResult.getOrNull())
        assertEquals(specialUserId, userIdResult.getOrNull())
    }

    @Test
    fun `should handle empty strings`() = runTest {
        val emptyToken = ""
        val emptyUserId = ""
        
        dataSource.saveAuthToken(emptyToken)
        dataSource.saveUserId(emptyUserId)
        
        val tokenResult = dataSource.getAuthToken()
        val userIdResult = dataSource.getUserId()
        
        assertTrue(tokenResult.isSuccess)
        assertTrue(userIdResult.isSuccess)
        
        assertEquals(emptyToken, tokenResult.getOrNull())
        assertEquals(emptyUserId, userIdResult.getOrNull())
    }
}