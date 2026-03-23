# Cross-Platform Resource Management Architecture

---
applyTo: "**/*.{kt,swift,xml,strings}"
---

## Overview

This document explains the **best practice architecture** for managing resources (strings, icons, colors) in a Kotlin Multiplatform Mobile (KMP) project. The architecture ensures:

1. **Platform-agnostic ViewModels** that work with abstract resource keys
2. **Platform-specific UI layers** handle actual resource resolution
3. **Single source of truth** for all resource mappings
4. **Type-safe resource references** with compile-time checking
5. **Integrated error handling** with standardized error codes

## Architecture Components

### 1. Deferred Resources (Shared)

```kotlin
// shared/src/commonMain/kotlin/.../DeferredText.kt
sealed class DeferredText {
    data class Resource(val key: String) : DeferredText()
    data class Plain(val text: String) : DeferredText()
    data class Formatted(val key: String, val args: List<Any>) : DeferredText()
}

sealed class DeferredIcon {
    data class Resource(val key: String) : DeferredIcon()
}

sealed class DeferredColor {
    data class Resource(val key: String) : DeferredColor()
}
```

**Purpose**: Platform-agnostic resource references that ViewModels can use without knowing about platform specifics.

### 2. Platform-Specific Resolvers

#### Android (Compose)
```kotlin
// composeApp/.../DeferredTextAndroid.kt
@Composable
fun DeferredText.resolve(): String = getAndroidStringResource(key)

@Composable  
fun DeferredIcon.resolve(): ImageVector = getAndroidIconResource(key)

@Composable
fun DeferredColor.resolve(): Color = getAndroidColorResource(key)
```

#### iOS (SwiftUI)
```swift
// iosApp/.../DeferredText+Resolve.swift
extension DeferredText {
    func resolve() -> String {
        return NSLocalizedString(key, comment: "")
    }
}
```

**Purpose**: Convert abstract resource keys to platform-specific resources using native APIs.

### 3. Resource Mapping System

#### Android Resource Mappers
```kotlin
// composeApp/.../AndroidResourceMappers.kt  
@Composable
fun getAndroidStringResource(key: String): String {
    val resourceId = when (key) {
        "login.email.label" -> R.string.login_email_label
        "error.auth.001" -> R.string.error_auth_001
        // ... 244+ string mappings
        else -> R.string.error_sys_010
    }
    return stringResource(resourceId)
}
```

#### iOS Resource Functions
```swift
// iosApp/.../DeferredText+Resolve.swift
func getIosIconResource(key: String) -> String {
    switch key {
    case "icon.home": return "house"
    case "icon.store": return "storefront" 
    // ... iOS SF Symbols mapping
    default: return "questionmark.circle"
    }
}
```

**Purpose**: Map abstract keys to platform-specific resource identifiers.

### 4. Integrated Error Handling

#### Error Code System
```kotlin
// shared/.../ErrorCode.kt
enum class ErrorCode(val code: String, val category: ErrorCategory) {
    AUTH_001("AUTH_001", ErrorCategory.AUTHENTICATION),
    USER_002("USER_002", ErrorCategory.USER),
    // ... 50+ error codes
}
```

#### Error Resource Helper
```kotlin
// shared/.../ErrorResourceHelper.kt
object ErrorResourceHelper {
    fun getErrorMessage(errorCode: ErrorCode): DeferredText {
        val stringKey = ErrorCodeMapper.mapErrorCodeToStringKey(errorCode)
        return DeferredText.resource(stringKey)
    }
    
    fun getErrorIcon(category: ErrorCategory): DeferredIcon {
        val iconKey = ErrorCodeMapper.getErrorIcon(category)
        return DeferredIcon.resource("icon.$iconKey")
    }
}
```

**Purpose**: Bridge between error codes and resource system for consistent error handling.

## Best Practice Usage

### ViewModel Implementation

```kotlin
data class ExampleUiState(
    val title: DeferredText = DeferredText.resource("example.title"),
    val saveButtonText: DeferredText = DeferredText.resource("common.save"),
    val saveButtonIcon: DeferredIcon = DeferredIcon.resource("icon.save"),
    val primaryColor: DeferredColor = DeferredColor.resource("color.primary"),
    val errorState: ErrorState? = null
)

class ExampleViewModel {
    private fun handleApiError(errorResponse: String) {
        val errorState = ErrorState.fromErrorCodeString(errorResponse)
        // errorState contains DeferredText/Icon/Color for UI
        updateState(currentState.copy(errorState = errorState))
    }
}
```

### Android UI Implementation

```kotlin
@Composable
fun ExampleScreen(uiState: ExampleUiState) {
    Column {
        Text(
            text = uiState.title.resolve(), // Platform-specific resolution
            color = uiState.primaryColor.resolve()
        )
        
        Button(onClick = { /* ... */ }) {
            Icon(imageVector = uiState.saveButtonIcon.resolve())
            Text(uiState.saveButtonText.resolve())
        }
        
        // Error handling
        uiState.errorState?.let { error ->
            GlobalErrorBottomSheet(
                errorState = error,
                onDismiss = { /* ... */ }
            )
        }
    }
}
```

### iOS UI Implementation

```swift
struct ExampleScreen: View {
    let uiState: ExampleUiState
    
    var body: some View {
        VStack {
            Text(uiState.title.resolve()) // Platform-specific resolution
                .foregroundColor(uiState.primaryColor.resolve())
            
            Button(action: { /* ... */ }) {
                HStack {
                    Image(systemName: uiState.saveButtonIcon.resolve())
                    Text(uiState.saveButtonText.resolve())
                }
            }
            
            // Error handling
            if let error = uiState.errorState {
                GlobalErrorBottomSheetIOS(errorState: error)
            }
        }
    }
}
```

## Key Benefits

### 1. **Separation of Concerns**
- **ViewModels**: Focus on business logic, use abstract resource keys
- **UI Layer**: Handle platform-specific resource resolution
- **Resource Layer**: Manage mapping from keys to platform resources

### 2. **Type Safety**
- Compile-time checking for resource keys
- Platform-specific resource types (ImageVector vs String for icons)
- Sealed classes prevent invalid resource states

### 3. **Single Source of Truth** 
- All strings managed in `strings_master.csv`
- Automated generation of platform resource files
- Consistent resource keys across platforms

### 4. **Maintainability**
- Easy to add new resources by updating mapping functions
- Clear separation between shared logic and platform specifics
- Automated resource generation reduces manual errors

### 5. **Localization Ready**
- Abstract keys work seamlessly with platform localization
- Android: Automatic `values-ar/strings.xml` generation
- iOS: Standard `NSLocalizedString()` integration

### 6. **Error Handling Integration**
- Standardized error codes map to localized messages
- Consistent error UI across platforms
- Automatic retry logic based on error types

## Implementation Steps

1. **Update shared module** with DeferredText/Icon/Color classes
2. **Create platform resolvers** for Android and iOS  
3. **Generate resource mappings** from CSV using automation scripts
4. **Integrate error system** with resource management
5. **Update ViewModels** to use deferred resources
6. **Update UI components** to call `.resolve()` on deferred resources

## Files Structure

```
shared/src/commonMain/kotlin/
├── shared/presentation/text/
│   └── DeferredText.kt                    # Deferred resource classes
├── shared/error/
│   ├── domain/ErrorCode.kt               # Error code definitions
│   ├── data/ErrorCodeMapper.kt           # Error code to string mapping  
│   └── presentation/ErrorResourceHelper.kt # Integration helper

composeApp/src/androidMain/kotlin/
├── shared/presentation/text/
│   └── DeferredTextAndroid.kt            # Android resolvers
└── shared/resources/
    └── AndroidResourceMappers.kt         # Android resource mapping

iosApp/iosApp/shared/extensions/
└── DeferredText+Resolve.swift            # iOS resolvers & resource mapping
```

This architecture provides a robust, maintainable, and scalable approach to cross-platform resource management while preserving native platform behavior and performance.