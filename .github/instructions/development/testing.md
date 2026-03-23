# Testing Instructions

## **🧪 Testing Strategy**

### **Testing Pyramid**
1. **Unit Tests**: Business logic, use cases, repositories
2. **Integration Tests**: Feature workflows, data flow
3. **UI Tests**: Platform-specific user interactions (optional)

### **Test Coverage Requirements**
- **Use Cases**: 100% coverage with success and failure scenarios
- **Repositories**: Test all CRUD operations and error handling
- **ViewModels**: Test state changes and side effects
- **Data Sources**: Test API integration and data mapping

## **🎯 Unit Testing Patterns**

### **Use Case Testing**
```kotlin
class RegisterMomUseCaseTest {
    
    @Mock
    private lateinit var mockRepository: IMomRepository
    
    private lateinit var useCase: RegisterMomUseCase
    
    @BeforeEach
    fun setup() {
        MockKAnnotations.init(this)
        useCase = RegisterMomUseCase(mockRepository)
    }
    
    @Test
    fun `execute should return success when registration succeeds`() = runTest {
        // Given
        val expectedMom = Mom(
            id = "mom_123",
            fullName = "Alice Mom",
            email = "alice@example.com",
            phone = "+1-555-0001",
            maritalStatus = MaritalStatus.SINGLE
        )
        
        coEvery { 
            mockRepository.registerMom(
                fullName = "Alice Mom",
                email = "alice@example.com", 
                password = "securePassword123",
                phone = "+1-555-0001",
                maritalStatus = "SINGLE"
            )
        } returns Result.success(expectedMom)
        
        // When
        val result = useCase.execute(
            fullName = "Alice Mom",
            email = "alice@example.com",
            password = "securePassword123", 
            phone = "+1-555-0001",
            maritalStatus = "SINGLE"
        )
        
        // Then
        assertTrue(result.isSuccess)
        assertEquals(expectedMom, result.getOrNull())
        
        coVerify {
            mockRepository.registerMom(
                fullName = "Alice Mom",
                email = "alice@example.com",
                password = "securePassword123",
                phone = "+1-555-0001", 
                maritalStatus = "SINGLE"
            )
        }
    }
    
    @Test
    fun `execute should return failure when registration fails`() = runTest {
        // Given
        val expectedError = Exception("Registration failed")
        
        coEvery {
            mockRepository.registerMom(any(), any(), any(), any(), any())
        } returns Result.failure(expectedError)
        
        // When
        val result = useCase.execute(
            fullName = "Alice Mom",
            email = "alice@example.com",
            password = "securePassword123",
            phone = "+1-555-0001",
            maritalStatus = "SINGLE"
        )
        
        // Then
        assertTrue(result.isFailure)
        assertEquals(expectedError, result.exceptionOrNull())
    }
}
```

### **Repository Testing**
```kotlin
class MomRepositoryImplTest {
    
    @Mock
    private lateinit var mockRemoteDataSource: IRemoteMomDataSource
    
    @Mock
    private lateinit var mockLocalDataSource: ILocalMomDataSource
    
    private lateinit var repository: MomRepositoryImpl
    
    @BeforeEach
    fun setup() {
        MockKAnnotations.init(this)
        repository = MomRepositoryImpl(mockRemoteDataSource, mockLocalDataSource)
    }
    
    @Test
    fun `registerMom should return success when remote registration succeeds`() = runTest {
        // Given
        val expectedMom = Mom(
            id = "mom_123",
            fullName = "Alice Mom",
            email = "alice@example.com",
            phone = "+1-555-0001",
            maritalStatus = MaritalStatus.SINGLE
        )
        
        coEvery { 
            mockRemoteDataSource.registerMom(any()) 
        } returns Result.success(expectedMom)
        
        // When
        val result = repository.registerMom(
            fullName = "Alice Mom",
            email = "alice@example.com",
            password = "securePassword123",
            phone = "+1-555-0001", 
            maritalStatus = "SINGLE"
        )
        
        // Then
        assertTrue(result.isSuccess)
        assertEquals(expectedMom, result.getOrNull())
        
        coVerify {
            mockRemoteDataSource.registerMom(
                match<MomRegistrationRequest> { request ->
                    request.fullName == "Alice Mom" &&
                    request.email == "alice@example.com" &&
                    request.password == "securePassword123" &&
                    request.phone == "+1-555-0001" &&
                    request.maritalStatus == "SINGLE"
                }
            )
        }
    }
}
```

### **ViewModel Testing**
```kotlin
class MomRegistrationViewModelTest {
    
    @Mock
    private lateinit var mockRegisterMomUseCase: RegisterMomUseCase
    
    private lateinit var viewModel: MomRegistrationViewModel
    private lateinit var testDispatcher: TestDispatcher
    
    @BeforeEach
    fun setup() {
        MockKAnnotations.init(this)
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        
        viewModel = MomRegistrationViewModel(mockRegisterMomUseCase)
    }
    
    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `handleEvent FullNameChanged should update state`() {
        // When
        viewModel.handleEvent(MomRegistrationEvent.FullNameChanged("Alice Mom"))
        
        // Then
        assertEquals("Alice Mom", viewModel.currentState.fullName)
    }
    
    @Test
    fun `handleEvent Register should trigger registration flow`() = runTest {
        // Given
        val expectedMom = Mom(
            id = "mom_123",
            fullName = "Alice Mom", 
            email = "alice@example.com",
            phone = "+1-555-0001",
            maritalStatus = MaritalStatus.SINGLE
        )
        
        coEvery {
            mockRegisterMomUseCase.execute(any(), any(), any(), any(), any())
        } returns Result.success(expectedMom)
        
        // Setup form state
        viewModel.handleEvent(MomRegistrationEvent.FullNameChanged("Alice Mom"))
        viewModel.handleEvent(MomRegistrationEvent.EmailChanged("alice@example.com"))
        viewModel.handleEvent(MomRegistrationEvent.PasswordChanged("securePassword123"))
        viewModel.handleEvent(MomRegistrationEvent.PhoneChanged("+1-555-0001"))
        viewModel.handleEvent(MomRegistrationEvent.MaritalStatusChanged("SINGLE"))
        
        // When
        viewModel.handleEvent(MomRegistrationEvent.Register)
        
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertFalse(viewModel.currentState.isLoading)
        
        coVerify {
            mockRegisterMomUseCase.execute(
                fullName = "Alice Mom",
                email = "alice@example.com", 
                password = "securePassword123",
                phone = "+1-555-0001",
                maritalStatus = "SINGLE"
            )
        }
    }
}
```

## **🔄 Integration Testing**

### **Feature Flow Testing**
```kotlin
class MomRegistrationFlowTest {
    
    private lateinit var viewModel: MomRegistrationViewModel
    private lateinit var testDispatcher: TestDispatcher
    
    @BeforeEach
    fun setup() {
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        
        val mockRepository = MockMomRepository()
        val useCase = RegisterMomUseCase(mockRepository)
        viewModel = MomRegistrationViewModel(useCase)
    }
    
    @Test
    fun `complete registration flow should succeed with valid data`() = runTest {
        // Given - Fill valid form data
        viewModel.handleEvent(MomRegistrationEvent.FullNameChanged("Alice Mom"))
        viewModel.handleEvent(MomRegistrationEvent.EmailChanged("alice@example.com"))
        viewModel.handleEvent(MomRegistrationEvent.PasswordChanged("securePassword123"))
        viewModel.handleEvent(MomRegistrationEvent.ConfirmPasswordChanged("securePassword123"))
        viewModel.handleEvent(MomRegistrationEvent.PhoneChanged("1234567890"))
        viewModel.handleEvent(MomRegistrationEvent.MaritalStatusChanged("SINGLE"))
        
        // Verify form is valid
        assertTrue(viewModel.currentState.isFormValid)
        
        // When - Submit registration
        viewModel.handleEvent(MomRegistrationEvent.Register)
        
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then - Registration should succeed
        assertFalse(viewModel.currentState.isLoading)
        assertNull(viewModel.currentState.error)
    }
    
    @Test
    fun `registration flow should handle validation errors`() = runTest {
        // Given - Invalid email
        viewModel.handleEvent(MomRegistrationEvent.EmailChanged("invalid-email"))
        viewModel.handleEvent(MomRegistrationEvent.PasswordChanged("password"))
        
        // Then - Form should be invalid
        assertFalse(viewModel.currentState.isFormValid)
        
        // When - Try to register
        viewModel.handleEvent(MomRegistrationEvent.Register)
        
        // Then - Should not proceed with invalid form
        assertFalse(viewModel.currentState.isLoading)
    }
}
```

## **🎯 Test Utilities**

### **Mock Implementations**
```kotlin
class MockMomRepository : IMomRepository {
    override suspend fun registerMom(
        fullName: String,
        email: String, 
        password: String,
        phone: String,
        maritalStatus: String
    ): Result<Mom> {
        return if (email == "alice@example.com") {
            Result.success(Mom(
                id = "mock_mom_id",
                fullName = fullName,
                email = email,
                phone = phone,
                maritalStatus = MaritalStatus.valueOf(maritalStatus)
            ))
        } else {
            Result.failure(Exception("Mock registration failed"))
        }
    }
}
```

### **Test Extensions**
```kotlin
fun TestScope.advanceTimeAndRun(delayMs: Long, block: () -> Unit) {
    testDispatcher.scheduler.advanceTimeBy(delayMs)
    block()
    testDispatcher.scheduler.runCurrent()
}

fun <T> Result<T>.shouldBeSuccess(): T {
    assertTrue(isSuccess, "Expected success but got failure: ${exceptionOrNull()}")
    return getOrThrow()
}

fun <T> Result<T>.shouldBeFailure(): Throwable {
    assertTrue(isFailure, "Expected failure but got success: ${getOrNull()}")
    return exceptionOrNull()!!
}
```
