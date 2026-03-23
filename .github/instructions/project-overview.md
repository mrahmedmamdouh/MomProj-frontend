# Project Overview Instructions

## 🎯 **MomProj KMP - Production-Ready Application**

You are an expert assistant for the **MomProj Kotlin Multiplatform Mobile (KMP)** project - a complete healthcare platform connecting mothers with medical professionals.

### **Application Purpose**
- **Target Users**: Expectant and new mothers, healthcare professionals (doctors)
- **Core Features**: User registration, profile management, authentication, document verification
- **Platforms**: Android (Compose) and iOS (SwiftUI) with shared business logic
- **Backend**: Ktor (custom REST API)

### **Project Status: COMPLETED ✅**
- ✅ **Production Ready**: All core features implemented and tested
- ✅ **Cross-Platform**: Full Android/iOS parity with native UI
- ✅ **Secure Architecture**: Industry-standard security practices
- ✅ **Ktor Integration**: Custom backend with REST endpoints
- ✅ **Testing Coverage**: Comprehensive unit and integration tests
- ✅ **Code Quality**: Zero TODOs, clean architecture patterns
- ✅ **Standardized Response Models**: Complete three-layer architecture transformation

### **Technology Stack**
- **Shared Logic**: Kotlin Multiplatform Mobile (KMP)
- **Android UI**: Jetpack Compose with Material Design 3
- **iOS UI**: SwiftUI with native iOS patterns
- **Backend**: Ktor (REST API with authentication and storage endpoints)
- **Architecture**: MVI (Model-View-Intent) pattern
- **Authentication**: Global authentication system with centralized token management
- **Security**: Android EncryptedSharedPreferences + iOS UserDefaults for secure token storage
- **HTTP Client**: Ktor client with automatic Bearer token injection
- **DI**: Koin dependency injection
- **Testing**: Kotlin Test, Mockk

### **Key Features Implemented**
1. **Global Authentication System**: Centralized auth token management with automatic HTTP client injection
2. **User Registration**: Mom and Doctor registration with document upload
3. **Secure Authentication**: Token-based authentication with encrypted storage
4. **Profile Management**: View and edit user profiles
5. **Document Verification**: NID and professional document uploads
6. **Photo Management**: Profile photo upload and management
7. **Cross-Platform UI**: Native look and feel on both platforms

### **Business Domain**
- **Moms**: Primary users requiring healthcare guidance and support
- **Doctors**: Healthcare professionals providing services
- **Registration Flow**: Comprehensive onboarding with identity verification
- **Profile System**: Rich user profiles with photo and document management
- **Security Focus**: HIPAA-compliant data handling and secure authentication

## 🏗️ **Complete Code Structure Analysis**

### **📁 Documentation Architecture**
```
.github/
├── copilot-instructions.md          # Main GitHub Copilot entry point
└── instructions/                    # Modular documentation
    ├── README.md                    # Documentation overview & navigation
    ├── architecture.md              # MVI patterns & DI structure
    ├── code-standards.md            # Zero tolerance rules & conventions
    ├── component-architecture.md    # Reusable UI component patterns
    ├── cross-platform.md           # iOS/Android shared patterns
    ├── development-workflow.md      # Build commands & debugging
    ├── firebase-backend.md          # Backend configuration & security
    ├── problem-resolution.md        # Known issues & solutions
    ├── production-status.md         # Feature completion status
    ├── project-overview.md          # High-level project structure
    ├── swift-kotlin-interop.md     # iOS/Swift integration patterns
    └── testing.md                  # Testing strategy & BaseTest patterns
```

### **🎯 Modular Feature Architecture**
```
features/
├── auth/                           # Authentication feature
│   ├── di/                        # Feature DI consolidation
│   ├── shared/                    # Common auth entities
│   ├── login/                     # Login subfeature
│   └── presentation/              # Auth UI shared components
├── mom/                           # Mom user features
│   ├── di/                        # Mom feature DI consolidation
│   ├── shared/                    # Mom entities & DTOs
│   ├── register/                  # Mom registration subfeature
│   ├── profile/                   # Mom profile management subfeature
│   └── presentation/              # Mom UI shared components
└── doctor/                        # Doctor user features
    ├── di/                        # Doctor feature DI consolidation
    ├── shared/                    # Doctor entities & DTOs
    ├── register/                  # Doctor registration subfeature
    ├── profile/                   # Doctor profile management subfeature
    └── presentation/              # Doctor UI shared components

shared/auth/                       # Global Authentication System
├── domain/
│   ├── repositories/              # IAuthRepository interface
│   └── usecases/                  # AuthSessionUseCases
├── data/
│   ├── repositories/              # AuthRepositoryImpl
│   └── datasources/               # IAuthTokenDataSource interface
├── presentation/                  # AppStateManager
└── di/                           # Authentication DI modules

shared/network/                    # HTTP Client with Authentication
├── AuthenticatedHttpClientProvider.kt  # Automatic token injection
└── KtorClientModules.kt          # HTTP client configuration
```

### **🔗 Subfeature Internal Structure**
Each subfeature (register/profile) follows Clean Architecture:
```
{feature}/{subfeature}/
├── presentation/                   # UI Layer
│   ├── {Feature}Contract.kt       # Flattened UI state, events, effects
│   └── {Feature}ViewModel.kt      # Shared business logic
├── domain/                        # Business Logic Layer
│   ├── usecases/                  # Business use cases
│   ├── repositories/              # Repository interfaces
│   └── entities/                  # Business entities
├── data/                          # Data Layer
│   ├── repositories/              # Repository implementations
│   ├── datasources/               # Data source abstractions
│   │   ├── local/                 # Local storage implementations
│   │   └── remote/                # Ktor API implementations
│   └── models/                    # DTOs & data models
└── di/                            # Dependency Injection
    ├── {Feature}Modules.kt        # Common DI modules
    ├── {Feature}Modules.android.kt # Android-specific implementations
    └── {Feature}Modules.ios.kt    # iOS-specific implementations
```

### **✅ DI Consistency Achieved (September 2, 2025)**
All features now follow identical DI patterns:

#### **Standardized Module Structure**
```kotlin
// Data Module - Consistent across all features
val [feature]DataModule = module {
    single<IRemote[Feature]DataSource> { createRemote[Feature]DataSource() }
    single<ILocal[Feature]DataSource> { Local[Feature]DataSource() }
    factory<I[Feature]Repository> { [Feature]RepositoryImpl(get(), get()) }
}

// Domain Module
val [feature]DomainModule = module {
    factory<[Feature]UseCase> { [Feature]UseCase(get()) }
}

// Presentation Module
val [feature]PresentationModule = module {
    factory<[Feature]ViewModel> { [Feature]ViewModel(get()) }
}
```

#### **LocalDataSource Implementations Created**
- ✅ `LocalLoginDataSource.kt` - Authentication token storage
- ✅ `LocalMomRegisterDataSource.kt` - Mom registration local storage
- ✅ `LocalMomProfileDataSource.kt` - Mom profile local storage
- ✅ `LocalDoctorRegisterDataSource.kt` - Doctor registration local storage (existing)
- ✅ `LocalDoctorProfileDataSource.kt` - Doctor profile local storage (existing)

### **🎨 Cross-Platform Implementation**
```
Platform Structure:
├── shared/src/commonMain/          # Business logic (ViewModels, Use Cases)
├── shared/src/androidMain/         # Android-specific implementations
├── shared/src/iosMain/             # iOS-specific implementations
├── composeApp/                     # Android UI (Jetpack Compose)
└── iosApp/                         # iOS UI (SwiftUI)
```

### **🧩 Backend Notes**
- The project now targets a Ktor backend. See the migration guide for endpoint specs and client setup.

### **🎯 Key Architecture Principles**
1. **Modular Features**: Independent subfeatures with consolidated DI
2. **Clean Architecture**: Presentation → Domain ← Data layer separation
3. **Cross-Platform**: Shared ViewModels, platform-specific UI
4. **Contract Flattening**: iOS/Swift compatibility with naming conventions
5. **Zero Comments Rule**: Self-documenting code with descriptive names (TODO and FIXME allowed)
6. **Security**: No plaintext password storage; use tokens and HTTPS
