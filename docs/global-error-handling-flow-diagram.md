# Global Error Handling - Flow Diagram

## System Architecture Overview

```mermaid
flowchart TD
    A[API Call with 400/500 Error] --> B[ViewModel Catch Block]
    B --> B1{Error Code Check}
    
    B1 --> C1[401 Authentication Error]
    B1 --> C2[Other Error Codes<br/>400, 500, etc.]
    
    C1 --> C1a[Existing 401 Flow<br/>Redirect to Login<br/>NOT Global Error Sheet]
    
    C2 --> D[Store Retry Context<br/>Original API Call + Params]
    D --> E[GlobalErrorManager Injectable]
    E --> F[GlobalErrorViewModel]
    F --> G[Specific Error Code Mapping]
    
    G --> H[ErrorCodeMapper<br/>getSpecificErrorString]
    H --> I[LocalizedString Enum Key<br/>ERROR_AUTH_002]
    
    I --> J{Platform Resolution}
    
    J --> K[Android Path<br/>stringResource]
    J --> L[iOS Path<br/>LocalizedString.localized]
    
    K --> M[stringResource LocalizedString.resourceId<br/>Generated from CSV]
    L --> N[LocalizedString.localized<br/>Generated Extension]
    
    M --> O[Global Bottom Sheet Display<br/>Across All Screens]
    N --> O
    
    O --> P{User Action}
    
    P --> Q[Retry Button Clicked<br/>If Retriable Error]
    P --> R[Dismiss Button Clicked]
    
    Q --> S[Retrieve Stored API Call<br/>From Retry Context]
    S --> T[Re-invoke SAME Original API]
    T --> U{Retry Result}
    
    U --> U1[Success - Hide Sheet]
    U --> U2[Failure - Show New Error]
    
    R --> V[Hide Bottom Sheet<br/>Clear Retry Context]
    
    style C1a fill:#e3f2fd,stroke:#1976d2,stroke-width:2px
    style O fill:#e8f5e8,stroke:#4caf50,stroke-width:3px
    style T fill:#fff3e0,stroke:#f57c00,stroke-width:2px
```

## Specific Error Code Implementation

### Non-Generalized Approach
Each error code maps to a **specific string key**, not a generic message:

```kotlin
// ❌ WRONG - Generalized approach
when (errorCode) {
    "SYS_001", "SYS_002" -> "System error occurred"
    "VAL_001", "VAL_002" -> "Validation failed"
}

// ✅ CORRECT - Specific error code mapping
when (errorCode) {
    "SYS_001" -> "error.sys.001.message" // "Internal Server Error"
    "SYS_002" -> "error.sys.002.message" // "Service Unavailable"  
    "VAL_001" -> "error.val.001.message" // "Validation Failed"
    "VAL_002" -> "error.val.002.message" // "Invalid Email Format"
    "ECOM_002" -> "error.ecom.002.message" // "Category Not Found"
}
```

### Retry Context Implementation

```kotlin
data class RetryContext(
    val originalApiCall: suspend () -> Result<Any>,
    val errorCode: String,
    val isRetriable: Boolean,
    val maxAttempts: Int = 3,
    val currentAttempt: Int = 1
)

class GlobalErrorManager(
    private val globalErrorViewModel: GlobalErrorViewModel
) {
    private var currentRetryContext: RetryContext? = null
    
    suspend fun showError(
        errorCode: String,
        retryContext: RetryContext? = null
    ) {
        this.currentRetryContext = retryContext
        globalErrorViewModel.showError(errorCode, retryContext)
    }
    
    suspend fun handleRetry() {
        currentRetryContext?.let { context ->
            if (context.isRetriable && context.currentAttempt < context.maxAttempts) {
                // Re-invoke the SAME original API call
                val result = context.originalApiCall()
                result.fold(
                    onSuccess = { hideError() },
                    onFailure = { 
                        // Show error with incremented attempt count
                        val updatedContext = context.copy(
                            currentAttempt = context.currentAttempt + 1
                        )
                        showError(context.errorCode, updatedContext)
                    }
                )
            }
        }
    }
}
```

### Error Code Classification

#### Retriable Errors (Show Retry Button)
- **System**: `SYS_001`, `SYS_002`, `SYS_003` (server issues)
- **Network**: Connection timeouts, temporary server errors
- **Temporary**: `ECOM_005` (insufficient stock - might change)
- **Processing**: `PAY_002` (payment failed - might succeed on retry)

#### Non-Retriable Errors (Dismiss Only)
- **Validation**: `VAL_001`, `VAL_002`, `VAL_003` (user input issues)
- **Authentication**: `AUTH_002` (invalid credentials)
- **Not Found**: `ECOM_001`, `USER_001` (resource doesn't exist)
- **Conflicts**: `USER_002` (user already exists)

## Cross-Platform Resolution Flow

```mermaid
flowchart TB
    A[LocalizedString.ERROR_SYS_001] --> B{Platform}
    
    B --> C[Android Path]
    B --> D[iOS Path]
    
    C --> C1[LocalizedStringResources.kt<br/>resourceId property]
    C1 --> C2[Generated mapping to R.string]
    C2 --> C3[R.string.error_sys_001]
    C3 --> C4[values/strings.xml<br/>values-ar/strings.xml]
    C4 --> C5[Generated from strings_master.csv]
    C5 --> C6[English: 'System Error'<br/>Arabic: 'خطأ في النظام']
    
    D --> D1[LocalizationUtils.swift<br/>localized property]
    D1 --> D2[NSLocalizedString from key]
    D2 --> D3[en.lproj/Localizable.strings<br/>ar.lproj/Localizable.strings]
    D3 --> D4[Generated from strings_master.csv]
    D4 --> D5[English: 'System Error'<br/>Arabic: 'خطأ في النظام']
    
    C6 --> E[Same Result]
    D5 --> E
    
    style A fill:#fff3e0
    style C fill:#e3f2fd
    style D fill:#f3e5f5
    style E fill:#c8e6c9,stroke:#4caf50,stroke-width:3px
```

## Icon & Color Resolution Flow

```mermaid
flowchart TB
    A[Error Category] --> B[LocalizedIcon Enum]
    A --> C[LocalizedColor Enum]
    
    B --> B1[LocalizedIcon.ERROR<br/>From design_tokens.json]
    C --> C1[LocalizedColor.ERROR<br/>From design_tokens.json]
    
    B1 --> B2{Platform}
    C1 --> C2{Platform}
    
    B2 --> B3[Android Mapper<br/>getAndroidIconVector]
    B2 --> B4[iOS Extension<br/>resolveSystemName]
    
    C2 --> C3[Android Mapper<br/>getAndroidColor]
    C2 --> C4[iOS Extension<br/>resolveColor]
    
    B3 --> B5[Icons.Default.Error<br/>Material Icons]
    B4 --> B6[checkmark.circle<br/>SF Symbols]
    
    C3 --> C7[Color HEX #F44336<br/>Material Theme]
    C4 --> C8[Color HEX #F44336<br/>iOS SwiftUI]
    
    style B1 fill:#e3f2fd
    style C1 fill:#f3e5f5
    style B5 fill:#c8e6c9
    style B6 fill:#c8e6c9
    style C7 fill:#c8e6c9
    style C8 fill:#c8e6c9
```

## Implementation Layers

### Layer 1: Error Generation
- **API Layer**: HTTP errors, network failures
- **Repository Layer**: Business logic errors
- **Use Case Layer**: Domain validation errors

### Layer 2: Error Processing
- **ErrorCodeMapper**: Categorizes errors into 8 categories
- **GlobalErrorManager**: Injectable singleton for centralized error handling
- **GlobalErrorViewModel**: MVI pattern with state management

### Layer 3: UI State Management
- **LocalizedString**: Kotlin enum with 247+ strings (single source of truth)
- **LocalizedIcon**: Kotlin enum with 105+ icons (generated from design_tokens.json)
- **LocalizedColor**: Kotlin enum with 88+ colors (generated from design_tokens.json)

### Layer 4: Platform Resolution
- **Android**: Generated LocalizedStringResources.kt mapping + AndroidColorMappers + AndroidIconMappers
- **iOS**: Generated LocalizationUtils.swift extension + LocalizedColor+Resolve.swift + LocalizedIcon+Resolve.swift

### Layer 5: User Interface
- **GlobalErrorBottomSheet**: Modal presentation
- **Localized Content**: Arabic/English support
- **Consistent Design**: Material Design / iOS Human Interface

## Key Benefits of Target Architecture

### ✅ Single Source of Truth
- All error messages defined in `strings_master.csv`
- Consistent behavior across platforms
- Centralized error handling logic

### ✅ Cross-Platform Parity
- Identical error categories and messages
- Same visual design language
- Unified user experience

### ✅ Maintainability
- No hardcoded strings in UI code
- Easy to add new error types
- Localization-ready architecture

### ✅ Type Safety
- Compile-time error checking
- Proper resource validation
- No runtime string lookup failures

## Current Implementation Issues

### ❌ Problem Areas
1. **Local Resolution Functions**: UI components bypass DeferredText system
2. **Hardcoded Mappings**: Direct string resource lookups in UI
3. **Platform Inconsistency**: Different resolution logic for Android/iOS
4. **Limited Localization**: Not using CSV-based translation system

### ✅ Solution Requirements
1. **Use Extension Functions**: Replace all local resolvers with `resolve()` extensions
2. **Resource System Integration**: Proper CSV lookup through resource mappers
3. **Cross-Platform Alignment**: Same resolution flow on both platforms
4. **Complete Localization**: Full Arabic/English support for all error messages