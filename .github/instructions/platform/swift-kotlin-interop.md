# Swift-Kotlin Interop Instructions

## **🔗 Critical Swift/Kotlin Interoperability**

### **Contract Event Naming - COMPLETED ✅**
**CRITICAL**: All contracts use flattened naming for iOS compatibility.

#### **✅ CORRECT Pattern (Current Implementation)**
```kotlin
// Flattened structure - works perfectly on iOS
data class MomRegistrationUiState(...) : UiState()
sealed class MomRegistrationEffect : Effect() {
    data object NavigateToSuccess : MomRegistrationEffect()
    data class ShowError(val message: String) : MomRegistrationEffect()
}
sealed class MomRegistrationEvent : Event() {
    data object SubmitRegistration : MomRegistrationEvent()
    data class EmailChanged(val email: String) : MomRegistrationEvent()
}
```

#### **❌ OLD Pattern (Removed from Codebase)**
```kotlin
// Nested structure - caused iOS compilation issues
object MomRegistrationContract {
    data class UiState(...) : UiState()
    sealed class Effect : Effect() {
        object NavigateToSuccess : Effect()
    }
    sealed class Event : Event() {
        object SubmitRegistration : Event()
    }
}
```

### **Cross-Platform Usage Examples**

### **Cross-Platform Usage Examples - UPDATED ✅**

#### **Android (Kotlin)**
```kotlin
// ViewModel usage
class MomRegistrationViewModel : BaseViewModel<MomRegistrationUiState, MomRegistrationEffect, MomRegistrationEvent>

// Screen usage
viewModel.handleEvent(MomRegistrationEvent.EmailChanged("test@example.com"))
when (effect) {
    is MomRegistrationEffect.NavigateToSuccess -> navigateToSuccess()
    is MomRegistrationEffect.ShowError -> showError(effect.message)
}
```

#### **iOS (Swift) - SKIE Generated Naming**
```swift
// ViewModel wrapper
class MomRegistrationViewModelWrapper: BaseViewModelWrapper<MomRegistrationUiState, MomRegistrationEffect, MomRegistrationEvent>

// Screen usage - CORRECT PATTERNS
viewModel.handleEvent(MomRegistrationEvent.EmailChanged(email: "test@example.com"))
viewModel.handleEvent(MomRegistrationEvent.SubmitRegistration())

// Effect handling - CORRECT PATTERNS
if effect is MomRegistrationEffect.NavigateToSuccess {
    navigationManager.navigate(to: .success)
} else if let errorEffect = effect as? MomRegistrationEffect.ShowError {
    showAlert(message: errorEffect.message)
}

// KoinHelper access - CORRECT PATTERN
let viewModel = KoinHelper.companion.shared.getMomRegistrationViewModel()
```

#### **CRITICAL: iOS Naming Patterns**
```swift
// ✅ CORRECT - Use dot notation for nested types
LoginEvent.EmailChanged(email: "test@example.com")
LoginEffect.NavigateToHome
HomeEffect.ShowToast(message: "Success")

// ❌ INCORRECT - Don't use flattened names
LoginEventEmailChanged(email: "test@example.com") 
LoginEffectNavigateToHome
HomeEffectShowToast(message: "Success")
```

### **All Converted Contracts ✅**

1. **LoginContract** → `LoginUiState`, `LoginEffect`, `LoginEvent`
2. **MomRegistrationContract** → `MomRegistrationUiState`, `MomRegistrationEffect`, `MomRegistrationEvent`
3. **DoctorRegistrationContract** → `DoctorRegistrationUiState`, `DoctorRegistrationEffect`, `DoctorRegistrationEvent`
4. **HomeContract** → `HomeUiState`, `HomeEffect`, `HomeEvent`
5. **SuccessContract** → `SuccessUiState`, `SuccessEffect`, `SuccessEvent`
6. **ProfileContract** → `ProfileUiState`, `ProfileEffect`, `ProfileEvent`

### **iOS ViewModel Wrapper Pattern**
```swift
// Base wrapper for all iOS ViewModels
class BaseViewModelWrapper<TUiState, TEffect, TEvent>: ObservableObject 
where TUiState: UiState, TEffect: Effect, TEvent: Event {
    @Published var uiState: TUiState
    private let viewModel: BaseViewModel<TUiState, TEffect, TEvent>
    
    init(viewModel: BaseViewModel<TUiState, TEffect, TEvent>) {
        self.viewModel = viewModel
        self.uiState = viewModel.currentState
        
        viewModel.uiState.collect { state in
            DispatchQueue.main.async {
                self.uiState = state
            }
        }
    }
    
    func handleEvent(_ event: TEvent) {
        viewModel.handleEvent(event: event)
    }
    
    var effect: AnyPublisher<TEffect, Never> {
        viewModel.effect.asPublisher()
    }
}
```

### **Foundation Framework Integration (iOS)**
```kotlin
// iOS-specific imports for native functionality
import platform.Foundation.*

// Native timestamp generation
private fun getCurrentTimestamp(): String {
    val date = NSDate()
    val formatter = NSISO8601DateFormatter()
    return formatter.stringFromDate(date)
}

// Native URL encoding
private fun encodeUrl(path: String): String {
    return NSURL.fileURLWithPath(path).absoluteString?.substringAfter("file://") ?: path
}
```

### **iOS Dependency Injection Pattern**
```kotlin
// Constructor injection pattern for iOS data sources
class IosFirebaseRemoteDataSource(
    private val httpClient: HttpClient  // Injected via constructor
) : IRemoteDataSource {
    
    private val authBaseUrl = "http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1"
    private val firestoreBaseUrl = "http://127.0.0.1:8000/v1/projects/momproject-c444c/databases/(default)/documents"
    private val storageBaseUrl = "http://127.0.0.1:9199/v0/b/momproject-c444c.firebasestorage.app/o"
}

// Factory pattern in DI modules
actual fun createFirebaseDataSource(): IRemoteDataSource {
    return DataSourceFactory().create()
}

class DataSourceFactory : KoinComponent {
    private val httpClient: HttpClient by inject()
    
    fun create(): IRemoteDataSource {
        return IosFirebaseRemoteDataSource(httpClient)
    }
}
```

### **Troubleshooting Swift/Kotlin Issues - UPDATED ✅**

#### **Problem**: iOS events not compiling
```swift
// ❌ This fails to compile (old flattened approach)
FeatureEventAction(param: value)
```

#### **Solution**: Use dot notation (current approach)
```swift  
// ✅ This works correctly (current approach)
FeatureEvent.Action(param: value)
```

#### **Problem**: KoinHelper access issues
```swift
// ❌ This fails to compile
let viewModel = KoinHelper.shared.getViewModel()
```

#### **Solution**: Use companion.shared pattern
```swift
// ✅ This works correctly
let viewModel = KoinHelper.companion.shared.getViewModel()
```

#### **Problem**: Property access issues on iOS
```kotlin
// ❌ Old model structure might not work as expected
data class Mom(val photoUrl: String)
```
```swift
// This may have issues
mom.photoUrl
```

#### **Solution**: Use explicit naming patterns
```kotlin
// ✅ Current working pattern
data class Mom(val momPhotoBase64: String)
```
```swift
// This works correctly
mom.momPhotoBase64
```

#### **Problem**: Missing ViewModelWrapper override methods
```swift
// ❌ This causes compilation errors
private func handleEffect(_ effect: Effect) async {
    // Missing override keyword
}
```

#### **Solution**: Use proper override patterns
```swift
// ✅ This works correctly
@MainActor
override func handleEffect(_ effect: Effect) async {
    // Correct override implementation
}
```

#### **Problem**: DoctorRegistrationScreen UI component compatibility
```swift
// ❌ These cause iOS build failures
// Error: cannot convert value of type 'DoctorRegistrationViewModelWrapper' to expected argument type 'MomRegistrationViewModelWrapper'
// Error: value of type 'DoctorRegistrationUiState' has no member 'snackbarMessage'
// Error: type 'DoctorRegistrationEvent' has no member 'ClearSnackbar'
```

#### **Solution**: Use correct ViewModel types and UiState properties
```swift
// ✅ This works correctly
struct DoctorAlertModifier: ViewModifier {
    let viewModel: DoctorRegistrationViewModelWrapper
    
    func body(content: Content) -> some View {
        content
            .alert("Registration Status", isPresented: .constant(viewModel.uiState.error != nil)) {
                Button("OK") {
                    viewModel.handleEvent(DoctorRegistrationEvent.ClearError())
                }
            } message: {
                Text(viewModel.uiState.error ?? "")
            }
    }
}
```

### **Cross-Platform Field Naming**
- `momPhotoBase64` - Mom profile photo (Base64 encoded)
- `doctorPhotoBase64` - Doctor profile photo (Base64 encoded)
- `nidFrontPhotoBase64` - Front of National ID (Base64 encoded)
- `nidBackPhotoBase64` - Back of National ID (Base64 encoded)

### **Debugging Swift/Kotlin Interop**
```bash
# Inspect actual Swift symbols generated
nm shared.framework/shared | grep -i "ContractEvent"

# Check iOS build symbols
./gradlew :shared:compileKotlinIosSimulatorArm64 --info
```
