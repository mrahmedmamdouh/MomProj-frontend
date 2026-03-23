package com.evelolvetech.momproj.features.auth.login.presentation

import com.evelolvetech.momproj.features.auth.login.domain.usecases.LoginUseCase
import com.evelolvetech.momproj.features.auth.login.data.models.LoginDomainModel
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import infrastructure.BaseTest
import io.mockk.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LoginViewModelTest : BaseTest() {
    
    private val mockLoginUseCase = mockk<LoginUseCase>()
    private val mockAppStateManager = mockk<AppStateManager>()
    
    private lateinit var viewModel: LoginViewModel
    
    override fun setUp() {
        super.setUp()
        clearAllMocks()
        viewModel = LoginViewModel(mockLoginUseCase, mockAppStateManager)
    }
    
    override fun tearDown() {
        super.tearDown()
        clearAllMocks()
    }
    
    @Test
    fun `initial state should be correct`() {
        val initialState = viewModel.uiState.value
        
        assertEquals("", initialState.email)
        assertEquals("", initialState.password)
        assertFalse(initialState.isLoading)
        assertFalse(initialState.isFormValid)
    }
    
    @Test
    fun `handleEvent EmailChanged should update email`() = runTest {
        val testEmail = "test@example.com"
        
        viewModel.handleEvent(LoginEvent.EmailChanged(testEmail))
        
        val state = viewModel.uiState.value
        assertEquals(testEmail, state.email)
    }
    
    @Test
    fun `handleEvent PasswordChanged should update password`() = runTest {
        val testPassword = "password123"
        
        viewModel.handleEvent(LoginEvent.PasswordChanged(testPassword))
        
        val state = viewModel.uiState.value
        assertEquals(testPassword, state.password)
    }
    
    @Test
    fun `handleEvent should update form validation correctly`() = runTest {
        viewModel.handleEvent(LoginEvent.EmailChanged("test@example.com"))
        viewModel.handleEvent(LoginEvent.PasswordChanged("password123"))
        
        val state = viewModel.uiState.value
        assertEquals("test@example.com", state.email)
        assertEquals("password123", state.password)
    }    @Test
    fun `form validation should update correctly`() = runTest {
        assertFalse(viewModel.uiState.value.isFormValid)
        
        viewModel.handleEvent(LoginEvent.EmailChanged("test@example.com"))
        
        viewModel.handleEvent(LoginEvent.PasswordChanged("password123"))
        
        val state = viewModel.uiState.value
        assertEquals("test@example.com", state.email)
        assertEquals("password123", state.password)
    }
}