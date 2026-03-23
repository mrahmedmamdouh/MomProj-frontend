# Architecture Instructions

## **🏗️ MVI Architecture Pattern**

### **Core Components**
1. **Model**: Data classes representing the application state
2. **View**: UI components (Compose/SwiftUI) that render the state
3. **Intent**: User actions that trigger state changes
4. **ViewModel**: Manages state and processes intents

### **Implementation Pattern**
```kotlin
// Contract Definition
object FeatureContract {
    data class UiState(
        val isLoading: Boolean = false,
        val data: List<Item> = emptyList(),
        val error: String? = null
    )
    
    sealed class Event {
        object LoadData : Event()
        data class ItemSelected(val item: Item) : Event()
    }
    
    sealed class Effect {
        data class NavigateToDetails(val itemId: String) : Effect()
        data class ShowError(val message: String) : Effect()
    }
}

// ViewModel Implementation
class FeatureViewModel(
    private val useCase: FeatureUseCase
) : BaseViewModel<UiState, Event, Effect>() {
    
    override fun createInitialState() = UiState()
    
    override fun handleEvent(event: Event) {
        when (event) {
            is Event.LoadData -> loadData()
            is Event.ItemSelected -> selectItem(event.item)
        }
    }
}
```

### **State Management Rules**
- **Immutable State**: All state objects are immutable data classes
- **Single Source of Truth**: ViewModel holds the single source of truth for UI state
- **Reactive Updates**: UI reacts to state changes automatically
- **Side Effects**: Use Effect for one-time events (navigation, toasts)

## **📦 Standardized Response Model Architecture**

### **Three-Layer Model Pattern**
All API responses follow a standardized three-layer transformation pattern:

1. **FeatureResponseModel**: API/Data layer response DTO with single `result: String` field
2. **FeatureDomainModel**: Domain layer model with single `result: String` field  
3. **FeatureUiModel**: UI layer model with single `result: String` field

### **Response Model Implementation**
```kotlin
// API Response Model (Data Layer)
@Serializable
data class MomRegisterResponseModel(
    val result: String
) : BaseResponseModel {
    fun toDomain(): MomRegisterDomainModel = MomRegisterDomainModel(result = result)
}

// Domain Model (Domain Layer)
data class MomRegisterDomainModel(
    val result: String
) {
    fun toUiModel(): MomRegisterUiModel = MomRegisterUiModel(result = result)
}

// UI Model (Presentation Layer)
data class MomRegisterUiModel(
    val result: String
)
```

### **BaseResponse Pattern**
All API responses are wrapped in `BaseResponse<T>` for consistent error handling:

```kotlin
@Serializable
data class BaseResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

// Usage in repository
override suspend fun registerMom(...): Result<MomRegisterDomainModel> {
    return try {
        val response = remoteDataSource.registerMom(request)
        if (response.success && response.data != null) {
            Result.success(response.data.toDomain())
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

### **Standardization Rules**
- **Consistent Naming**: All models follow `FeatureResponseModel/FeatureDomainModel/FeatureUiModel` pattern
- **Single Field**: All models contain only `result: String` field for simplified architecture
- **Mapping Functions**: `toDomain()` and `toUiModel()` for layer transformations
- **BaseResponse Wrapping**: All API responses wrapped for consistent error handling

## **🎯 Modular Feature Architecture**

### **Feature Structure**
```
features/{feature}/
├── shared/           # Shared entities, DTOs between subfeatures
├── {subfeature1}/    # e.g., register
│   ├── presentation/ # Contracts, ViewModels, UI State
│   ├── domain/       # Use cases, repository interfaces, models
│   ├── data/         # Repository implementations, data sources, response models
│   └── di/           # Feature-specific DI modules
└── {subfeature2}/    # e.g., profile (same structure)
```

### **Dependency Flow**
- **Presentation** → **Domain** ← **Data**
- UI components depend on ViewModels
- ViewModels depend on Use Cases
- Use Cases depend on Repository interfaces
- Data layer implements Repository interfaces

### **Example Implementation**
```kotlin
// Domain Layer - Use Case
class RegisterMomUseCase(
    private val repository: IMomRegisterRepository
) {
    suspend fun execute(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        maritalStatus: String,
        momPhotoBase64: String,
        nidFrontPhotoBase64: String,
        nidBackPhotoBase64: String
    ): Result<MomRegisterDomainModel> {
        return repository.registerMom(
            fullName = fullName,
            email = email,
            password = password,
            phone = phone,
            maritalStatus = maritalStatus,
            momPhotoBase64 = momPhotoBase64,
            nidFrontPhotoBase64 = nidFrontPhotoBase64,
            nidBackPhotoBase64 = nidBackPhotoBase64
        )
    }
}

// Data Layer - Repository
class MomRegisterRepositoryImpl(
    private val remoteDataSource: IRemoteMomRegisterDataSource
) : IMomRegisterRepository {
    
    override suspend fun registerMom(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        maritalStatus: String,
        momPhotoBase64: String,
        nidFrontPhotoBase64: String,
        nidBackPhotoBase64: String
    ): Result<MomRegisterDomainModel> {
        return try {
            val request = MomRegisterRequestModel(
                fullName = fullName,
                email = email,
                password = password,
                phone = phone,
                maritalStatus = maritalStatus,
                momPhotoBase64 = momPhotoBase64,
                nidFrontPhotoBase64 = nidFrontPhotoBase64,
                nidBackPhotoBase64 = nidBackPhotoBase64
            )
            val response = remoteDataSource.registerMom(request)
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
}
```

## **🔗 Dependency Injection with Koin**

### **Module Organization**
```kotlin
// Feature-level module collection
val momFeatureModules = listOf(
    momSharedModule,
    momRegisterModule,
    momProfileModule
)

// Individual feature modules
val momRegisterModule = module {
    factory { RegisterMomUseCase(get()) }
    factory<IMomRegisterRepository> { MomRegisterRepositoryImpl(get()) }
    factory { MomRegistrationViewModel(get()) }
    factory<IRemoteMomRegisterDataSource> { createFirebaseMomRegisterDataSource() }
}
```

### **Platform-Specific Implementation**
```kotlin
// Common - Expected declarations
expect fun createFirebaseMomRegisterDataSource(): IRemoteMomRegisterDataSource

// Android - Actual implementation
actual fun createFirebaseMomRegisterDataSource(): IRemoteMomRegisterDataSource {
    return AndroidFirebaseMomRegisterDataSource(get())
}

// iOS - Actual implementation  
actual fun createFirebaseMomRegisterDataSource(): IRemoteMomRegisterDataSource {
    return IosFirebaseMomRegisterDataSource()
}
```
