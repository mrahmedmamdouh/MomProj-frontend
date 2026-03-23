package com.evelolvetech.momproj.features.auth.login.presentation

import infrastructure.BaseTest
import shared.error.domain.ErrorCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LoginContractTest : BaseTest() {

    @Test
    fun `LoginUiState should have correct default values`() {
        val initialState = LoginUiState()
        
        assertEquals("", initialState.email)
        assertEquals("", initialState.password)
        assertFalse(initialState.isLoading)
        assertFalse(initialState.isFormValid)
        
    }

    @Test
    fun `LoginUiState should update email correctly`() {
        val initialState = LoginUiState()
        val updatedState = initialState.copy(email = "test@example.com")
        
        assertEquals("test@example.com", updatedState.email)
        assertEquals("", updatedState.password)
    }

    @Test
    fun `LoginUiState should update password correctly`() {
        val initialState = LoginUiState()
        val updatedState = initialState.copy(password = "password123")
        
        assertEquals("", updatedState.email)
        assertEquals("password123", updatedState.password)
    }

    @Test
    fun `LoginUiState should update loading state correctly`() {
        val initialState = LoginUiState()
        val loadingState = initialState.copy(isLoading = true)
        
        assertTrue(loadingState.isLoading)
    }

    @Test
    fun `LoginUiState should update form validity correctly`() {
        val initialState = LoginUiState()
        val validState = initialState.copy(isFormValid = true)
        
        assertTrue(validState.isFormValid)
    }

    @Test
    fun `LoginUiState should handle form validation correctly`() {
        val initialState = LoginUiState()
        val validState = initialState.copy(isFormValid = true)
        
        assertTrue(validState.isFormValid)
    }

    @Test
    fun `LoginEvent EmailChanged should have correct email value`() {
        val event = LoginEvent.EmailChanged("test@example.com")
        assertEquals("test@example.com", event.email)
    }

    @Test
    fun `LoginEvent PasswordChanged should have correct password value`() {
        val event = LoginEvent.PasswordChanged("password123")
        assertEquals("password123", event.password)
    }

    @Test
    fun `LoginEffect NavigateToMomDashboard should be correct type`() {
        val effect = LoginEffect.NavigateToMomDashboard
        assertTrue(effect is LoginEffect.NavigateToMomDashboard)
    }
}