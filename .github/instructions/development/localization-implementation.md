# Complete Localization Implementation Instructions

---
applyTo: "**/*.{kt,swift,xml,strings}"
---

This guide shows how to implement localization across all screens for both Android and iOS platforms.

## Implementation Pattern

### Android Localization Pattern

Replace all hardcoded strings with `stringResource()` calls:

```kotlin
// Before (hardcoded strings)
Text("Welcome to Mom Care")
Button("Login") { }

// After (localized strings)
Text(stringResource(R.string.login_welcome_title))
Button(stringResource(R.string.login_button_text)) { }
```

### iOS Localization Pattern

Replace all hardcoded strings with `NSLocalizedString()` calls:

```swift
// Before (hardcoded strings)
Text("Welcome to Mom Care")
Button("Login") { }

// After (localized strings)  
Text(NSLocalizedString("login.welcome.title", comment: ""))
Button(NSLocalizedString("login.button.text", comment: "")) { }
```

## Screen-by-Screen Implementation Checklist

### ✅ Login Screen
- **Android**: Already properly localized with stringResource calls
- **iOS**: ✅ COMPLETED - Updated with NSLocalizedString calls

### ⏳ Registration Screens
- **Mom Registration Android**: Update hardcoded strings
- **Mom Registration iOS**: Update hardcoded strings
- **Doctor Registration Android**: Update hardcoded strings
- **Doctor Registration iOS**: Update hardcoded strings

### ⏳ Profile Screens
- **Mom Profile Android**: Update hardcoded strings
- **Mom Profile iOS**: Update hardcoded strings
- **Doctor Profile Android**: Update hardcoded strings
- **Doctor Profile iOS**: Update hardcoded strings

### ⏳ Dashboard Screens
- **Mom Dashboard Android**: Update hardcoded strings
- **Mom Dashboard iOS**: Update hardcoded strings
- **Doctor Dashboard Android**: Update hardcoded strings
- **Doctor Dashboard iOS**: Update hardcoded strings

## Implementation Order

1. **Phase 1**: Update all Android screens (easier since resources are already generated)
2. **Phase 2**: Update all iOS screens (following iOS LoginScreen pattern)
3. **Phase 3**: Test language switching on both platforms
4. **Phase 4**: Verify RTL support for Arabic

## Error Handling Integration

Every screen should also integrate GlobalErrorManager:

### Android Screens
```kotlin
@Composable
fun FeatureScreen() {
    // Your screen content
    
    // Global error handling will be handled by GlobalErrorIntegration at app root
}
```

### iOS Screens  
```swift
struct FeatureScreen: View {
    var body: some View {
        // Your screen content
        
        // Global error handling will be handled by shared GlobalErrorManager
    }
}
```

## String Key Conventions

Follow these naming patterns from strings_master.csv:

- **Screen Titles**: `{feature}.title` (e.g., `login.title`, `profile.title`)
- **Form Labels**: `{feature}.{field}.label` (e.g., `login.email.label`)
- **Buttons**: `{feature}.{action}.button` (e.g., `login.submit.button`)
- **Messages**: `{feature}.{message}.text` (e.g., `login.success.text`)
- **Errors**: `error.{code}.message` (e.g., `error.auth_002.message`)

## Testing Localization

1. **Language Switching**: Test all screens in both English and Arabic
2. **RTL Layout**: Verify Arabic text displays correctly right-to-left
3. **Text Overflow**: Ensure longer Arabic text doesn't break layouts
4. **Error Messages**: Verify error codes display localized messages

## Next Steps

1. Continue updating remaining screens with localization
2. Fix iOS build configuration for proper Shared module import
3. Test complete error handling flow with GlobalErrorBottomSheet
4. Verify language switching works seamlessly across all screens