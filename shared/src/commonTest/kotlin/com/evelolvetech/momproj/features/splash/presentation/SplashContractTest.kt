package com.evelolvetech.momproj.features.splash.presentation

import infrastructure.BaseTest
import com.evelolvetech.momproj.shared.auth.domain.usecases.AuthSession
import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SplashContractTest : BaseTest() {

    @Test
    fun `SplashUiState should have correct default values`() {
        val initialState = SplashUiState()
        
        assertTrue(initialState.isLoading)
        assertFalse(initialState.isInitialized)
    }

    @Test
    fun `SplashUiState should update loading state correctly`() {
        val initialState = SplashUiState()
        val updatedState = initialState.copy(isLoading = false)
        
        assertFalse(updatedState.isLoading)
        assertFalse(updatedState.isInitialized)
    }

    @Test
    fun `SplashUiState should update initialized state correctly`() {
        val initialState = SplashUiState()
        val updatedState = initialState.copy(isInitialized = true)
        
        assertTrue(updatedState.isLoading)
        assertTrue(updatedState.isInitialized)
    }

    @Test
    fun `SplashEffect NavigateToMomDashboard should have correct authSession`() {
        val authSession = AuthSession(
            token = "test-token",
            userType = UserType.MOM,
            userId = "test-id"
        )
        val effect = SplashEffect.NavigateToMomDashboard(authSession)
        
        assertEquals(authSession, effect.authSession)
        assertEquals("test-token", effect.authSession.token)
        assertEquals("test-id", effect.authSession.userId)
        assertEquals(UserType.MOM, effect.authSession.userType)
    }

    @Test
    fun `SplashEffect NavigateToDoctorDashboard should have correct authSession`() {
        val authSession = AuthSession(
            token = "doctor-token",
            userType = UserType.DOCTOR,
            userId = "doctor-id"
        )
        val effect = SplashEffect.NavigateToDoctorDashboard(authSession)
        
        assertEquals(authSession, effect.authSession)
        assertEquals("doctor-token", effect.authSession.token)
        assertEquals("doctor-id", effect.authSession.userId)
        assertEquals(UserType.DOCTOR, effect.authSession.userType)
    }
}