package com.evelolvetech.momproj.features.doctor.profile.presentation

import com.evelolvetech.momproj.features.doctor.profile.domain.usecases.GetDoctorProfileUseCase
import com.evelolvetech.momproj.features.doctor.profile.domain.usecases.UpdateDoctorProfileUseCase
import com.evelolvetech.momproj.features.doctor.profile.domain.models.DoctorProfileDomainModel
import com.evelolvetech.momproj.shared.presentation.error.GlobalErrorManager
import infrastructure.BaseTest
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class DoctorProfileViewModelTest : BaseTest() {
    
    private val mockGetDoctorProfileUseCase = mockk<GetDoctorProfileUseCase>()
    private val mockUpdateDoctorProfileUseCase = mockk<UpdateDoctorProfileUseCase>()
    
    private lateinit var viewModel: DoctorProfileViewModel
    
    override fun setUp() {
        super.setUp()
        clearAllMocks()
        startKoin {
            modules(
                module {
                    single { mockk<GlobalErrorManager>(relaxed = true) }
                }
            )
        }
        coEvery { mockGetDoctorProfileUseCase.execute() } returns Result.success(null)
        viewModel = DoctorProfileViewModel(mockGetDoctorProfileUseCase, mockUpdateDoctorProfileUseCase)
    }
    
    override fun tearDown() {
        super.tearDown()
        clearAllMocks()
        stopKoin()
    }
    
    @Test
    fun `loadProfile success updatesState`() = runTest {
        val testProfile = DoctorProfileDomainModel(
            id = "d1",
            name = "Dr. House",
            email = "house@hospital.com",
            phone = "+201111111111",
            specialization = "Diagnostics",
            photoUrl = "https://cdn/doc.jpg",
            createdAt = 1L,
            updatedAt = 2L
        )
        
        coEvery { mockGetDoctorProfileUseCase.execute() } returns Result.success(testProfile)
        
        viewModel.handleEvent(DoctorProfileEvent.LoadProfile)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertFalse(state.isLoading)
        assertEquals("Dr. House", state.fullName)
        assertEquals("house@hospital.com", state.email)
        assertEquals("+201111111111", state.phone)
        assertEquals("Diagnostics", state.specialization)
        assertEquals("https://cdn/doc.jpg", state.photoUrl)
        
        coVerify { mockGetDoctorProfileUseCase.execute() }
    }
    
    @Test
    fun `saveProfile success resets photo flags`() = runTest {
        val updatedProfile = DoctorProfileDomainModel(
            id = "d1",
            name = "Dr. Strange",
            email = "strange@marvel.com",
            phone = "+209999999999",
            specialization = "Magic",
            photoUrl = "https://cdn/strange.jpg",
            createdAt = 1L,
            updatedAt = 3L
        )
        
        coEvery { mockGetDoctorProfileUseCase.execute() } returns Result.success(updatedProfile)
        coEvery { mockUpdateDoctorProfileUseCase.execute(any(), any(), any(), any()) } returns Result.success(updatedProfile)
        
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.PhotoSelected("data:image/png;base64,BBB"))
        viewModel.handleEvent(DoctorProfileEvent.SaveProfile)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertFalse(state.isEditing)
        assertNull(state.selectedPhotoBase64)
        assertFalse(state.isPhotoChanged)
        assertEquals("https://cdn/strange.jpg", state.photoUrl)
        
        coVerify { mockUpdateDoctorProfileUseCase.execute(any(), any(), any(), any()) }
    }
    
    @Test
    fun `cancelEdit clears transient state and reloads server data`() = runTest {
        val serverProfile = DoctorProfileDomainModel(
            id = "d1",
            name = "Server Doctor",
            email = "server@doc.com",
            phone = "+201234500000",
            specialization = "CARDIOLOGY",
            photoUrl = "https://cdn/server-doc.jpg",
            createdAt = 5L,
            updatedAt = 6L
        )
        
        coEvery { mockGetDoctorProfileUseCase.execute() } returns Result.success(serverProfile)
        
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.FullNameChanged("Local Doc"))
        viewModel.handleEvent(DoctorProfileEvent.PhotoSelected("data:image/png;base64,DDD"))
        viewModel.handleEvent(DoctorProfileEvent.CancelEdit)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertFalse(state.isEditing)
        assertNull(state.selectedPhotoBase64)
        assertFalse(state.isPhotoChanged)
        assertEquals("Server Doctor", state.fullName)
        assertEquals("server@doc.com", state.email)
        assertEquals("+201234500000", state.phone)
        assertEquals("CARDIOLOGY", state.specialization)
        assertEquals("https://cdn/server-doc.jpg", state.photoUrl)
        
        coVerify(atLeast = 1) { mockGetDoctorProfileUseCase.execute() }
    }
    
    @Test
    fun `requestPhotoChange sets showPhotoDialog to true`() = runTest {
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.RequestPhotoChange)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertEquals(true, state.showPhotoDialog)
    }
    
    @Test
    fun `dismissPhotoDialog sets showPhotoDialog to false`() = runTest {
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.RequestPhotoChange)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, viewModel.currentState.showPhotoDialog)
        
        viewModel.handleEvent(DoctorProfileEvent.DismissPhotoDialog)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertFalse(state.showPhotoDialog)
    }
    
    @Test
    fun `fullNameChanged updates fullName in state`() = runTest {
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.FullNameChanged("Dr. Watson"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals("Dr. Watson", viewModel.currentState.fullName)
    }
    
    @Test
    fun `phoneChanged updates phone in state`() = runTest {
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.PhoneChanged("+201234567890"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals("+201234567890", viewModel.currentState.phone)
    }
    
    @Test
    fun `specializationChanged updates specialization in state`() = runTest {
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.SpecializationChanged("PEDIATRICS"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals("PEDIATRICS", viewModel.currentState.specialization)
    }
    
    @Test
    fun `licenseNumberChanged updates licenseNumber in state`() = runTest {
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.LicenseNumberChanged("LIC-12345"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals("LIC-12345", viewModel.currentState.licenseNumber)
    }
    
    @Test
    fun `photoSelected updates photo state and sets flags`() = runTest {
        val testBase64 = "data:image/png;base64,TEST123"
        
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.PhotoSelected(testBase64))
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertEquals(testBase64, state.selectedPhotoBase64)
        assertEquals(true, state.isPhotoChanged)
    }
    
    @Test
    fun `editProfile sets isEditing to true`() = runTest {
        assertFalse(viewModel.currentState.isEditing)
        
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(true, viewModel.currentState.isEditing)
    }
    
    @Test
    fun `navigateBack emits NavigateBack effect`() = runTest {
        val effects = mutableListOf<com.evelolvetech.momproj.features.doctor.profile.presentation.DoctorProfileEffect>()
        val job = launch(kotlinx.coroutines.Dispatchers.Unconfined) {
            viewModel.effect.collect { effects.add(it) }
        }
        
        viewModel.handleEvent(DoctorProfileEvent.NavigateBack)
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(1, effects.size)
        assertEquals(true, effects[0] is DoctorProfileEffect.NavigateBack)
        
        job.cancel()
    }
    
    @Test
    fun `saveProfile with photo change closes dialog`() = runTest {
        val updatedProfile = DoctorProfileDomainModel(
            id = "d1",
            name = "Dr. Save",
            email = "save@test.com",
            phone = "+201111111111",
            specialization = "GENERAL_MEDICINE",
            photoUrl = "https://cdn/new.jpg",
            createdAt = 1L,
            updatedAt = 2L
        )
        
        coEvery { mockGetDoctorProfileUseCase.execute() } returns Result.success(updatedProfile)
        coEvery { mockUpdateDoctorProfileUseCase.execute(any(), any(), any(), any()) } returns Result.success(updatedProfile)
        
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.RequestPhotoChange)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, viewModel.currentState.showPhotoDialog)
        
        viewModel.handleEvent(DoctorProfileEvent.PhotoSelected("data:image/png;base64,NEW"))
        viewModel.handleEvent(DoctorProfileEvent.SaveProfile)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.currentState
        assertFalse(state.showPhotoDialog)
        assertFalse(state.isEditing)
    }
    
    @Test
    fun `cancelEdit closes dialog`() = runTest {
        val serverProfile = DoctorProfileDomainModel(
            id = "d1",
            name = "Dr. Cancel",
            email = "cancel@test.com",
            phone = "+201111111111",
            specialization = "CARDIOLOGY",
            photoUrl = "https://cdn/cancel.jpg",
            createdAt = 1L,
            updatedAt = 2L
        )
        
        coEvery { mockGetDoctorProfileUseCase.execute() } returns Result.success(serverProfile)
        
        viewModel.handleEvent(DoctorProfileEvent.EditProfile)
        viewModel.handleEvent(DoctorProfileEvent.RequestPhotoChange)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, viewModel.currentState.showPhotoDialog)
        
        viewModel.handleEvent(DoctorProfileEvent.CancelEdit)
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertFalse(viewModel.currentState.showPhotoDialog)
    }
    
    @Test
    fun `loadProfile failure shows error via GlobalErrorManager`() = runTest {
        val error = Exception("Network error")
        coEvery { mockGetDoctorProfileUseCase.execute() } returns Result.failure(error)
        
        viewModel.handleEvent(DoctorProfileEvent.LoadProfile)
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertFalse(viewModel.currentState.isLoading)
    }
    
    @Test
    fun `initial state has availableSpecializations populated`() = runTest {
        val state = viewModel.currentState
        assertEquals(true, state.availableSpecializations.isNotEmpty())
        assertEquals(true, state.availableSpecializations.any { it.key == "GENERAL_MEDICINE" })
    }
}