package com.evelolvetech.momproj.features.mom.profile.presentation

import com.evelolvetech.momproj.features.mom.profile.domain.models.MomProfileDomainModel
import com.evelolvetech.momproj.features.mom.profile.domain.usecases.GetMomProfileUseCase
import com.evelolvetech.momproj.features.mom.profile.domain.usecases.UpdateMomProfileUseCase
import com.evelolvetech.momproj.features.mom.shared.domain.entities.MaritalStatus
import com.evelolvetech.momproj.shared.presentation.error.GlobalErrorManager
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import infrastructure.BaseTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MomProfileViewModelTest : BaseTest() {
    @MockK(relaxed = true) lateinit var getMomProfileUseCase: GetMomProfileUseCase
    @MockK(relaxed = true) lateinit var updateMomProfileUseCase: UpdateMomProfileUseCase
    private lateinit var viewModel: MomProfileViewModel

    override fun setUp() {
        super.setUp()
        MockKAnnotations.init(this)
        startKoin {
            modules(
                module {
                    single { mockk<GlobalErrorManager>(relaxed = true) }
                }
            )
        }
        coEvery { getMomProfileUseCase.execute() } returns Result.success(null)
        viewModel = MomProfileViewModel(getMomProfileUseCase, updateMomProfileUseCase)
    }

    override fun tearDown() {
        super.tearDown()
        stopKoin()
    }

    @Test
    fun initial_state_defaults() = runTest {
        val state = viewModel.uiState.first()
        assertFalse(state.isLoading)
        assertFalse(state.isEditing)
        assertEquals("", state.fullName)
        assertEquals("", state.email)
        assertEquals("", state.phone)
        assertTrue(state.availableMaritalStatusOptions.isNotEmpty())
    }
    
    @Test
    fun `loadProfile success updatesState`() = runTest {
        val testProfile = MomProfileDomainModel(
            id = "m1",
            fullName = "Sarah Mom",
            email = "sarah@test.com",
            phone = "+201234567890",
            maritalStatus = "MARRIED",
            photoUrl = "https://cdn/mom.jpg",
            createdAt = 1L,
            updatedAt = 2L
        )
        
        coEvery { getMomProfileUseCase.execute() } returns Result.success(testProfile)
        
        viewModel.handleEvent(MomProfileEvent.LoadProfile)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertFalse(state.isLoading)
        assertEquals("Sarah Mom", state.fullName)
        assertEquals("sarah@test.com", state.email)
        assertEquals("+201234567890", state.phone)
        assertEquals(MaritalStatus.MARRIED, state.maritalStatus)
        assertEquals("https://cdn/mom.jpg", state.photoUrl)
    }
    
    @Test
    fun `requestPhotoChange sets showPhotoDialog to true`() = runTest {
        viewModel.handleEvent(MomProfileEvent.EditProfile)
        viewModel.handleEvent(MomProfileEvent.RequestPhotoChange)
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(true, viewModel.currentState.showPhotoDialog)
    }
    
    @Test
    fun `dismissPhotoDialog sets showPhotoDialog to false`() = runTest {
        viewModel.handleEvent(MomProfileEvent.EditProfile)
        viewModel.handleEvent(MomProfileEvent.RequestPhotoChange)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, viewModel.currentState.showPhotoDialog)
        
        viewModel.handleEvent(MomProfileEvent.DismissPhotoDialog)
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertFalse(viewModel.currentState.showPhotoDialog)
    }
    
    @Test
    fun `fullNameChanged updates fullName in state`() = runTest {
        viewModel.handleEvent(MomProfileEvent.EditProfile)
        viewModel.handleEvent(MomProfileEvent.FullNameChanged(name = "Jane Mom"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals("Jane Mom", viewModel.currentState.fullName)
    }
    
    @Test
    fun `phoneChanged updates phone in state`() = runTest {
        viewModel.handleEvent(MomProfileEvent.EditProfile)
        viewModel.handleEvent(MomProfileEvent.PhoneChanged(phone = "+201234500000"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals("+201234500000", viewModel.currentState.phone)
    }
    
    @Test
    fun `maritalStatusChanged updates maritalStatus in state`() = runTest {
        viewModel.handleEvent(MomProfileEvent.EditProfile)
        viewModel.handleEvent(MomProfileEvent.MaritalStatusChanged(status = MaritalStatus.SINGLE))
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(MaritalStatus.SINGLE, viewModel.currentState.maritalStatus)
    }
    
    @Test
    fun `photoSelected updates photo state and sets flags`() = runTest {
        viewModel.handleEvent(MomProfileEvent.EditProfile)
        viewModel.handleEvent(MomProfileEvent.PhotoSelected(base64Data = "data:image/jpeg;base64,ABC123"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertEquals("data:image/jpeg;base64,ABC123", state.selectedPhotoBase64)
        assertEquals(true, state.isPhotoChanged)
    }
    
    @Test
    fun `editProfile sets isEditing to true`() = runTest {
        assertFalse(viewModel.currentState.isEditing)
        
        viewModel.handleEvent(MomProfileEvent.EditProfile)
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(true, viewModel.currentState.isEditing)
    }
    
    @Test
    fun `saveProfile success resets photo flags and closes dialog`() = runTest {
        val updatedProfile = MomProfileDomainModel(
            id = "m1",
            fullName = "Sarah Mom Updated",
            email = "sarah@test.com",
            phone = "+201234567890",
            maritalStatus = "MARRIED",
            photoUrl = "https://cdn/mom_new.jpg",
            createdAt = 1L,
            updatedAt = 3L
        )
        
        coEvery { 
            updateMomProfileUseCase.execute(
                fullName = any(),
                phone = any(),
                maritalStatus = any(),
                momPhotoBase64 = any()
            )
        } returns Result.success(updatedProfile)
        
        viewModel.handleEvent(MomProfileEvent.EditProfile)
        viewModel.handleEvent(MomProfileEvent.RequestPhotoChange)
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertTrue(viewModel.currentState.showPhotoDialog)
        
        viewModel.handleEvent(MomProfileEvent.SaveProfile)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertFalse(state.isPhotoChanged)
        assertNull(state.selectedPhotoBase64)
        assertFalse(state.showPhotoDialog)
    }
    
    @Test
    fun `cancelEdit clears transient state closes dialog and reloads`() = runTest {
        val serverProfile = MomProfileDomainModel(
            id = "m1",
            fullName = "Server Mom",
            email = "server@mom.com",
            phone = "+201234500000",
            maritalStatus = "SINGLE",
            photoUrl = "https://cdn/server-mom.jpg",
            createdAt = 5L,
            updatedAt = 6L
        )
        
        coEvery { getMomProfileUseCase.execute() } returns Result.success(serverProfile)
        
        viewModel.handleEvent(MomProfileEvent.EditProfile)
        viewModel.handleEvent(MomProfileEvent.RequestPhotoChange)
        viewModel.handleEvent(MomProfileEvent.FullNameChanged(name = "Local Mom"))
        viewModel.handleEvent(MomProfileEvent.PhotoSelected(base64Data = "data:image/jpeg;base64,LOCAL"))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, viewModel.currentState.showPhotoDialog)
        
        viewModel.handleEvent(MomProfileEvent.CancelEdit)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertFalse(state.isEditing)
        assertFalse(state.isPhotoChanged)
        assertFalse(state.showPhotoDialog)
        assertEquals("Server Mom", state.fullName)
        assertEquals("server@mom.com", state.email)
        assertEquals("+201234500000", state.phone)
        assertEquals(MaritalStatus.SINGLE, state.maritalStatus)
    }
    
    @Test
    fun `navigateBack emits NavigateBack effect`() = runTest {
        val effects = mutableListOf<MomProfileEffect>()
        val job = launch(Dispatchers.Unconfined) {
            viewModel.effect.collect { effects.add(it) }
        }
        
        viewModel.handleEvent(MomProfileEvent.NavigateBack)
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(1, effects.size)
        assertEquals(true, effects[0] is MomProfileEffect.NavigateBack)
        
        job.cancel()
    }
    
    @Test
    fun `initial state has availableMaritalStatusOptions populated`() = runTest {
        val state = viewModel.currentState
        assertEquals(true, state.availableMaritalStatusOptions.isNotEmpty())
        assertEquals(true, state.availableMaritalStatusOptions.any { it.value == MaritalStatus.SINGLE })
        assertEquals(true, state.availableMaritalStatusOptions.any { it.value == MaritalStatus.MARRIED })
    }
}
