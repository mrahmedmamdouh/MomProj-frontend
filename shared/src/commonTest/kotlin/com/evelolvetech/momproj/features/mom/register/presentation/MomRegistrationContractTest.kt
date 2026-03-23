package com.evelolvetech.momproj.features.mom.register.presentation

import infrastructure.BaseTest
import com.evelolvetech.momproj.features.mom.shared.domain.entities.MaritalStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MomRegistrationContractTest : BaseTest() {

    @Test
    fun `MomRegistrationUiState should have correct default values`() {
        val initialState = MomRegistrationUiState()
        
        assertEquals("", initialState.email)
        assertEquals("", initialState.password)
        assertEquals("", initialState.confirmPassword)
        assertEquals("", initialState.fullName)
        assertEquals("", initialState.phone)
        assertEquals(MaritalStatus.SINGLE, initialState.maritalStatus)
        assertEquals("", initialState.momPhotoUrl)
        assertEquals("", initialState.nidFrontPhotoUrl)
        assertEquals("", initialState.nidBackPhotoUrl)
        assertFalse(initialState.isMomPhotoSelected)
        assertFalse(initialState.isNidFrontPhotoSelected)
        assertFalse(initialState.isNidBackPhotoSelected)
        assertFalse(initialState.isLoading)
        assertFalse(initialState.isFormValid)
    }

    @Test
    fun `MomRegistrationUiState should update email correctly`() {
        val initialState = MomRegistrationUiState()
        val updatedState = initialState.copy(email = "mom@example.com")
        
        assertEquals("mom@example.com", updatedState.email)
    }

    @Test
    fun `MomRegistrationUiState should update marital status correctly`() {
        val initialState = MomRegistrationUiState()
        val updatedState = initialState.copy(maritalStatus = MaritalStatus.MARRIED)
        
        assertEquals(MaritalStatus.MARRIED, updatedState.maritalStatus)
    }

    @Test
    fun `MomRegistrationUiState should update photo selection states correctly`() {
        val initialState = MomRegistrationUiState()
        val updatedState = initialState.copy(
            isMomPhotoSelected = true,
            isNidFrontPhotoSelected = true,
            isNidBackPhotoSelected = true
        )
        
        assertTrue(updatedState.isMomPhotoSelected)
        assertTrue(updatedState.isNidFrontPhotoSelected)
        assertTrue(updatedState.isNidBackPhotoSelected)
    }

    @Test
    fun `MomRegistrationEvent EmailChanged should have correct email value`() {
        val event = MomRegistrationEvent.EmailChanged("mom@example.com")
        assertEquals("mom@example.com", event.email)
    }

    @Test
    fun `MomRegistrationEvent MaritalStatusChanged should have correct value`() {
        val event = MomRegistrationEvent.MaritalStatusChanged(MaritalStatus.DIVORCED)
        assertEquals(MaritalStatus.DIVORCED, event.maritalStatus)
    }

    @Test
    fun `MomRegistrationEvent MomPhotoSelected should have correct photoUrl`() {
        val event = MomRegistrationEvent.MomPhotoSelected("photo_url.jpg")
        assertEquals("photo_url.jpg", event.photoUrl)
    }

    @Test
    fun `MomRegistrationEffect NavigateToMomHome should have correct userId`() {
        val effect = MomRegistrationEffect.NavigateToMomHome("user123")
        assertEquals("user123", effect.userId)
    }
}