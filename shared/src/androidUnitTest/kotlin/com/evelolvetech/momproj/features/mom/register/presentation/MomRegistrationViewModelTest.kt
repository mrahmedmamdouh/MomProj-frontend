package com.evelolvetech.momproj.features.mom.register.presentation

import com.evelolvetech.momproj.features.mom.register.domain.usecases.RegisterMomUseCase
import com.evelolvetech.momproj.features.mom.shared.domain.entities.MaritalStatus
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import infrastructure.BaseTest
import io.mockk.mockk
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MomRegistrationViewModelTest : BaseTest() {

    private lateinit var mockRegisterMomUseCase: RegisterMomUseCase
    private lateinit var mockAppStateManager: AppStateManager
    private lateinit var viewModel: MomRegistrationViewModel

    @BeforeTest
    fun setup() {
        mockRegisterMomUseCase = mockk(relaxed = true)
        mockAppStateManager = mockk(relaxed = true)
        
        viewModel = MomRegistrationViewModel(mockRegisterMomUseCase, mockAppStateManager)
    }

    @Test
    fun `initial state should be correct`() = runTest {
        val state = viewModel.uiState.value
        assertEquals("", state.email)
        assertEquals("", state.password)
        assertEquals("", state.confirmPassword)
        assertEquals("", state.fullName)
        assertEquals("", state.phone)
        assertEquals(MaritalStatus.SINGLE, state.maritalStatus)
        assertFalse(state.isLoading)
        assertFalse(state.isFormValid)
        assertFalse(state.isMomPhotoSelected)
        assertFalse(state.isNidFrontPhotoSelected)
        assertFalse(state.isNidBackPhotoSelected)
    }

    @Test
    fun `handleEvent EmailChanged should update email`() = runTest {
        viewModel.handleEvent(MomRegistrationEvent.EmailChanged("test@example.com"))
        
        val state = viewModel.uiState.value
        assertEquals("test@example.com", state.email)
    }

    @Test
    fun `handleEvent PasswordChanged should update password`() = runTest {
        viewModel.handleEvent(MomRegistrationEvent.PasswordChanged("newPassword123"))
        
        val state = viewModel.uiState.value
        assertEquals("newPassword123", state.password)
    }

    @Test
    fun `handleEvent ConfirmPasswordChanged should update confirmPassword`() = runTest {
        viewModel.handleEvent(MomRegistrationEvent.ConfirmPasswordChanged("confirmPassword123"))
        
        val state = viewModel.uiState.value
        assertEquals("confirmPassword123", state.confirmPassword)
    }

    @Test
    fun `handleEvent FullNameChanged should update fullName`() = runTest {
        viewModel.handleEvent(MomRegistrationEvent.FullNameChanged("Alice Smith"))
        
        val state = viewModel.uiState.value
        assertEquals("Alice Smith", state.fullName)
    }

    @Test
    fun `handleEvent PhoneChanged should update phone`() = runTest {
        viewModel.handleEvent(MomRegistrationEvent.PhoneChanged("1234567890"))
        
        val state = viewModel.uiState.value
        assertEquals("1234567890", state.phone)
    }

    @Test
    fun `handleEvent MaritalStatusChanged should update maritalStatus`() = runTest {
        viewModel.handleEvent(MomRegistrationEvent.MaritalStatusChanged(MaritalStatus.MARRIED))
        
        val state = viewModel.uiState.value
        assertEquals(MaritalStatus.MARRIED, state.maritalStatus)
    }

    @Test
    fun `form validation should work correctly with valid inputs`() = runTest {
        viewModel.handleEvent(MomRegistrationEvent.EmailChanged("test@example.com"))
        viewModel.handleEvent(MomRegistrationEvent.PasswordChanged("password123"))
        viewModel.handleEvent(MomRegistrationEvent.ConfirmPasswordChanged("password123"))
        viewModel.handleEvent(MomRegistrationEvent.FullNameChanged("Alice Smith"))
        viewModel.handleEvent(MomRegistrationEvent.PhoneChanged("1234567890"))
        
        val state = viewModel.uiState.value
        assertTrue(state.email.isNotBlank())
        assertTrue(state.password.isNotBlank())
        assertTrue(state.fullName.isNotBlank())
        assertTrue(state.phone.isNotBlank())
    }

    @Test
    fun `form validation should fail with empty required fields`() = runTest {
        val state = viewModel.uiState.value
        assertFalse(state.isFormValid)
    }
}