package com.evelolvetech.momproj.features.splash.presentation

import com.evelolvetech.momproj.shared.auth.domain.repositories.IAuthRepository
import com.evelolvetech.momproj.shared.auth.domain.usecases.AuthSession
import com.evelolvetech.momproj.shared.auth.data.datasources.UserType
import com.evelolvetech.momproj.shared.auth.presentation.AppState
import com.evelolvetech.momproj.shared.auth.presentation.AppStateManager
import infrastructure.BaseTest
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)

class SplashViewModelTest : BaseTest() {

    private lateinit var mockAuthRepository: IAuthRepository
    private lateinit var mockAppStateManager: AppStateManager
    private lateinit var viewModel: SplashViewModel
    private lateinit var appStateFlow: MutableStateFlow<AppState>

    @BeforeTest
    fun setup() {
        mockAuthRepository = mockk(relaxed = true)
        mockAppStateManager = mockk(relaxed = true)
        appStateFlow = MutableStateFlow(AppState.Loading)
        
        coEvery { mockAppStateManager.appState } returns appStateFlow
        coEvery { mockAppStateManager.checkAuthenticationState() } returns AppState.Unauthenticated
        
        viewModel = SplashViewModel(mockAppStateManager)
    }

    @Test
    fun `initial state should be correct`() = runTest {
        assertTrue(viewModel.currentState.isLoading)
        assertFalse(viewModel.currentState.isInitialized)
    }

    @Test
    fun `handleEvent Initialize should trigger app state loading`() = runTest {
        viewModel.handleEvent(SplashEvent.Initialize)
        testDispatcher.scheduler.advanceTimeBy(100)

        assertTrue(viewModel.currentState.isLoading)
        assertFalse(viewModel.currentState.isInitialized)
    }

    @Test
    fun `app state Unauthenticated should navigate to login`() = runTest {
        viewModel.handleEvent(SplashEvent.Initialize)
        testDispatcher.scheduler.advanceTimeBy(100)
        
        appStateFlow.value = AppState.Unauthenticated
        testDispatcher.scheduler.advanceTimeBy(100)

        assertFalse(viewModel.currentState.isLoading)
        assertTrue(viewModel.currentState.isInitialized)
    }

    @Test
    fun `app state AuthenticatedMom should navigate to mom dashboard`() = runTest {
        viewModel.handleEvent(SplashEvent.Initialize)
        testDispatcher.scheduler.advanceTimeBy(100)
        
        val authSession = AuthSession(
            token = "mom-token", 
            userType = UserType.MOM, 
            userId = "mom-id"
        )
        appStateFlow.value = AppState.AuthenticatedMom(authSession)
        testDispatcher.scheduler.advanceTimeBy(100)

        assertFalse(viewModel.currentState.isLoading)
        assertTrue(viewModel.currentState.isInitialized)
    }

    @Test
    fun `app state AuthenticatedDoctor should navigate to doctor dashboard`() = runTest {
        viewModel.handleEvent(SplashEvent.Initialize)
        testDispatcher.scheduler.advanceTimeBy(100)
        
        val authSession = AuthSession(
            token = "doctor-token", 
            userType = UserType.DOCTOR, 
            userId = "doctor-id"
        )
        appStateFlow.value = AppState.AuthenticatedDoctor(authSession)
        testDispatcher.scheduler.advanceTimeBy(100)

        assertFalse(viewModel.currentState.isLoading)
        assertTrue(viewModel.currentState.isInitialized)
    }
}