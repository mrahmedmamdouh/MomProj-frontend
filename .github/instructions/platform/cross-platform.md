# Cross-Platform Instructions

## **📱 Platform-Specific UI Implementation**

### **Android - Jetpack Compose**
```kotlin
@Composable
fun MomRegistrationScreen(
    viewModel: MomRegistrationViewModel,
    onNavigateToLogin: () -> Unit = {},
    onNavigateToSuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MomRegistrationEffect.NavigateToLogin -> onNavigateToLogin()
                is MomRegistrationEffect.NavigateToSuccess -> onNavigateToSuccess()
                is MomRegistrationEffect.ShowError -> {
                    // Handle error display
                }
            }
        }
    }
    
    MomRegistrationContent(
        uiState = uiState,
        onEvent = viewModel::handleEvent
    )
}
```

### **iOS - SwiftUI**
```swift
struct MomRegistrationScreen: View {
    @StateObject private var viewModel = MomRegistrationViewModel()
    @EnvironmentObject private var navigationManager: NavigationManager
    
    var body: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 24) {
                    registrationForm
                    submitButton
                }
                .padding(.horizontal, 20)
            }
            .navigationBarHidden(true)
        }
        .onAppear {
            viewModel.startObserving()
        }
        .onReceive(viewModel.effect) { effect in
            switch effect {
            case is MomRegistrationEffectNavigateToLogin:
                navigationManager.navigateToLogin()
            case is MomRegistrationEffectNavigateToSuccess:
                navigationManager.navigateToSuccess()
            case is MomRegistrationEffectShowError:
                // Handle error display
            }
        }
    }
}
```

## **🔗 Shared Business Logic**

### **ViewModel Pattern**
```kotlin
// Shared ViewModel (works on both platforms)
class MomRegistrationViewModel(
    private val registerMomUseCase: RegisterMomUseCase
) : BaseViewModel<MomRegistrationUiState, MomRegistrationEvent, MomRegistrationEffect>() {
    
    override fun createInitialState() = MomRegistrationUiState()
    
    override fun handleEvent(event: MomRegistrationEvent) {
        when (event) {
            is MomRegistrationEvent.FullNameChanged -> {
                updateState(currentState.copy(fullName = event.fullName))
                validateForm()
            }
            is MomRegistrationEvent.EmailChanged -> {
                updateState(currentState.copy(email = event.email))
                validateForm()
            }
            is MomRegistrationEvent.Register -> performRegistration()
        }
    }
    
    private fun performRegistration() {
        updateState(currentState.copy(isLoading = true))
        
        launchCoroutine {
            val result = registerMomUseCase.execute(
                fullName = currentState.fullName,
                email = currentState.email,
                password = currentState.password,
                phone = currentState.phone,
                maritalStatus = currentState.selectedMaritalStatus
            )
            
            updateState(currentState.copy(isLoading = false))
            
            result.fold(
                onSuccess = { sendEffect(MomRegistrationEffect.NavigateToSuccess) },
                onFailure = { error -> 
                    sendEffect(MomRegistrationEffect.ShowError(error.message ?: "Registration failed"))
                }
            )
        }
    }
}
```

### **Contract Definitions**
```kotlin
object MomRegistrationContract {
    data class UiState(
        val fullName: String = "",
        val email: String = "",
        val password: String = "",
        val confirmPassword: String = "",
        val phone: String = "",
        val selectedMaritalStatus: String = "",
        val availableMaritalStatuses: List<String> = listOf("SINGLE", "MARRIED", "DIVORCED"),
        val profilePhoto: ByteArray? = null,
        val nidFrontPhoto: ByteArray? = null,
        val nidBackPhoto: ByteArray? = null,
        val isLoading: Boolean = false,
        val isFormValid: Boolean = false,
        val error: String? = null
    )
    
    sealed class Event {
        data class FullNameChanged(val fullName: String) : Event()
        data class EmailChanged(val email: String) : Event()
        data class PasswordChanged(val password: String) : Event()
        data class ConfirmPasswordChanged(val confirmPassword: String) : Event()
        data class PhoneChanged(val phone: String) : Event()
        data class MaritalStatusChanged(val maritalStatus: String) : Event()
        data class ProfilePhotoSelected(val photo: ByteArray) : Event()
        data class NidFrontPhotoSelected(val photo: ByteArray) : Event()
        data class NidBackPhotoSelected(val photo: ByteArray) : Event()
        object Register : Event()
        object ClearError : Event()
    }
    
    sealed class Effect {
        object NavigateToLogin : Effect()
        object NavigateToSuccess : Effect()
        data class ShowError(val message: String) : Effect()
    }
}
```

## **🎨 UI Component Patterns**

### **Android Compose Components**
```kotlin
@Composable
private fun PhotoUploadSection(
    label: String,
    photo: ByteArray?,
    onPhotoSelected: (ByteArray) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { selectedUri ->
            // Convert URI to ByteArray and call onPhotoSelected
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable { launcher.launch("image/*") }
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (photo != null) {
                AsyncImage(
                    model = photo,
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text(text = "Upload $label")
                }
            }
        }
    }
}
```

## **🏗️ iOS/Android Structural Parity (ACHIEVED October 5, 2025)**

### **Feature-Based Organization - Identical Structures**

Both platforms now follow the exact same organizational pattern:

#### **Android Structure** (Reference):
```
composeApp/src/androidMain/kotlin/.../features/
├── auth/login/
│   ├── LoginScreen.kt
│   └── LoginViewModel.kt (from shared)
├── doctor/
│   ├── dashboard/
│   │   ├── DoctorDashboardScreen.kt
│   │   └── DoctorNavigationHost.kt
│   ├── profile/presentation/
│   │   ├── DoctorProfileScreen.kt
│   │   └── DoctorProfileViewModel.kt (from shared)
│   └── register/
│       ├── DoctorRegistrationScreen.kt
│       └── DoctorRegistrationViewModel.kt (from shared)
├── global/
│   ├── error/
│   │   └── GlobalErrorViewModel.kt (from shared)
│   └── language/
│       └── LanguageSelectionBottomSheet.kt
├── mom/
│   ├── cart/
│   │   └── CartScreen.kt
│   ├── dashboard/
│   │   ├── MomDashboardScreen.kt
│   │   └── MomNavigationHost.kt
│   ├── profile/presentation/
│   │   ├── MomProfileScreen.kt
│   │   └── MomProfileViewModel.kt (from shared)
│   ├── register/
│   │   ├── MomRegistrationScreen.kt
│   │   └── MomRegistrationViewModel.kt (from shared)
│   └── store/
│       └── StoreScreen.kt
├── more/
│   └── MoreScreenView.kt
├── splash/
│   ├── SplashScreen.kt
│   └── SplashViewModel.kt (from shared)
└── success/
    ├── SuccessScreen.kt
    └── SuccessViewModel.kt (from shared)
```

#### **iOS Structure** (NOW MATCHING):
```
iosApp/iosApp/features/
├── auth/login/
│   ├── LoginScreen.swift
│   └── LoginViewModelWrapper.swift
├── doctor/
│   ├── dashboard/
│   │   ├── DoctorDashboardScreen.swift
│   │   └── DoctorDashboardViewModelWrapper.swift
│   ├── profile/presentation/
│   │   ├── DoctorProfileScreen.swift
│   │   └── DoctorProfileViewModelWrapper.swift
│   └── register/
│       ├── DoctorRegistrationScreen.swift
│       └── DoctorRegistrationViewModelWrapper.swift
├── global/
│   ├── error/
│   │   └── GlobalErrorViewModelWrapper.swift
│   └── language/
│       └── LanguageSelectionSheet.swift
├── mom/
│   ├── cart/
│   │   └── CartScreen.swift
│   ├── dashboard/
│   │   ├── MomDashboardScreen.swift
│   │   └── MomDashboardViewModelWrapper.swift
│   ├── profile/presentation/
│   │   ├── MomProfileScreen.swift
│   │   └── MomProfileViewModelWrapper.swift
│   ├── register/
│   │   ├── MomRegistrationScreen.swift
│   │   └── MomRegistrationViewModelWrapper.swift
│   └── store/
│       └── StoreScreen.swift
├── more/
│   └── MoreScreenView.swift
├── splash/
│   ├── SplashScreen.swift
│   └── SplashViewModelWrapper.swift
└── success/
    ├── SuccessScreen.swift
    └── SuccessViewModelWrapper.swift
```

### **Key Differences: Platform Patterns**

**ViewModels**:
- **Android**: Uses Kotlin ViewModels directly from `shared` module
- **iOS**: Uses `ViewModelWrapper` pattern to bridge Kotlin ViewModels to SwiftUI

**Navigation**:
- **Android**: Compose Navigation with `NavHost` and routes
- **iOS**: `NavigationCoordinator` with enum-based screen routing

**Shared Infrastructure**:
```
iOS:                              Android:
iosApp/iosApp/                   composeApp/src/androidMain/kotlin/
├── components/                  ├── shared/components/
│   ├── CustomDropdown.swift     │   └── CustomDropdown.kt
│   ├── ProfileImageView.swift   │   └── (similar components)
│   └── StandardTabView.swift    │
├── shared/                      ├── shared/
│   ├── base/                    │   ├── base/
│   │   └── BaseViewModelWrapper │   │   └── (no wrapper needed)
│   ├── extensions/              │   ├── extensions/
│   └── models/                  │   └── models/
├── navigation/                  ├── navigation/
│   └── NavigationCoordinator    │   └── NavigationHost
└── DI/                          └── di/
```

### **Benefits of Structural Parity**

**✅ Consistent Development Experience**:
- Same feature locations across platforms
- Predictable file paths for any feature
- Easy to find corresponding iOS/Android files

**✅ Improved Collaboration**:
- iOS developers can reference Android structure
- Android developers can reference iOS structure
- Shared mental model of feature organization

**✅ Easier Onboarding**:
- Learn one structure, understand both platforms
- Documentation applies to both platforms
- Feature requests map to same paths

**✅ Simplified Maintenance**:
- Parallel refactoring across platforms
- Consistent feature additions
- Clear architectural decisions

### **Migration Completed (October 5, 2025)**

**Files Moved**: 18 iOS files restructured via `git mv` (preserving history)
- ✅ Auth/Login → `features/auth/login/`
- ✅ Doctor Registration → `features/doctor/register/`
- ✅ Mom Registration → `features/mom/register/`
- ✅ Splash/Success → `features/splash/`, `features/success/`
- ✅ More Screen → `features/more/`
- ✅ Language Selection → `features/global/language/`
- ✅ Global Error → `features/global/error/`
- ✅ Components → top-level `components/`
- ✅ Base Infrastructure → `shared/base/`

**Deleted**: `presentation/` directory (replaced by feature-based organization)

**Build Status**: ✅ iOS and Android both compile successfully

### **iOS SwiftUI Components**
```swift
struct PhotoUploadView: View {
    let label: String
    let photo: Data?
    let onPhotoSelected: (Data) -> Void
    
    @State private var showImagePicker = false
    
    var body: some View {
        Button(action: {
            showImagePicker = true
        }) {
            RoundedRectangle(cornerRadius: 12)
                .fill(Color.gray.opacity(0.1))
                .frame(height: 200)
                .overlay(
                    Group {
                        if let photo = photo, let uiImage = UIImage(data: photo) {
                            Image(uiImage: uiImage)
                                .resizable()
                                .aspectRatio(contentMode: .fill)
                                .clipped()
                        } else {
                            VStack {
                                Image(systemName: "plus")
                                    .font(.title)
                                Text("Upload \(label)")
                                    .font(.body)
                            }
                            .foregroundColor(.secondary)
                        }
                    }
                )
        }
        .sheet(isPresented: $showImagePicker) {
            ImagePicker { selectedImage in
                if let imageData = selectedImage.jpegData(compressionQuality: 0.8) {
                    onPhotoSelected(imageData)
                }
            }
        }
    }
}
```

## **🔄 Data Flow Pattern**

### **Platform Integration**
1. **UI Layer**: Platform-specific (Compose/SwiftUI)
2. **Presentation Layer**: Shared ViewModels with Contracts
3. **Domain Layer**: Shared Use Cases and Repository Interfaces  
4. **Data Layer**: Platform-specific implementations with shared interfaces

### **Navigation Handling**
```kotlin
// Android Navigation
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Login
    ) {
        composable<Screen.Login> {
            LoginScreen(
                viewModel = getViewModel(),
                onNavigateToMomRegistration = {
                    navController.navigate(Screen.MomRegistration)
                }
            )
        }
    }
}
```

```swift
// iOS Navigation
class NavigationManager: ObservableObject {
    @Published var currentScreen: Screen = .login
    
    func navigateToMomRegistration() {
        currentScreen = .momRegistration
    }
    
    func navigateToLogin() {
        currentScreen = .login
    }
}
```
