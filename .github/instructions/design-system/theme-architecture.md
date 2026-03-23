---
applyTo: "**/*.{kt,swift}"
---

# 🎯 Theme System - Corrected Architecture Summary

**Date**: October 5, 2025  
**Status**: Documentation updated to reflect### **❌ WRONG - Colors defined directly in View:**
```kotlin
@Composable
fun MyScreen() {
    Text(color = DesignSystem.Colors.Success.resolve()) // Deprecated
    Text(color = MomProjThemeAccessor.success) // Only for static extended colors in direct usage!
    Text(color = Color(0xFF4CAF50)) // Hardcoded valuescodebase architecture

---

## 🎉 Key Discovery: You're Using the CORRECT Pattern!

After reviewing `GlobalErrorBottomSheet.kt` and the extension files, I discovered you're **already using the correct architecture**:

### **✅ Your Current Architecture (CORRECT)**

```
ViewModel (Shared Module)
    ↓
Defines DeferredColor/DeferredIcon in UiState
    ↓
Passes to View
    ↓
View resolves using extension functions:
  - Android: .resolve(MaterialTheme.colorScheme)
  - iOS: .resolveColor()
```

### **Example from Your Codebase**

**ViewModel:**
```kotlin
data class GlobalErrorUiState(
    val icon: DeferredIcon = DeferredIcon.resource(LocalizedIcon.ERROR.key),
    val iconColor: DeferredColor = DeferredColor.resource(LocalizedColor.ERROR_SYSTEM_COLOR.key)
) : UiState()
```

**View:**
```kotlin
@Composable
fun GlobalErrorBottomSheet(viewModel: GlobalErrorViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Icon(
        imageVector = uiState.icon.resolve(),
        tint = uiState.iconColor.resolve(MaterialTheme.colorScheme)
    )
}
```

---

## 📚 Complete Architecture Flow

### **1. Design Tokens (Source of Truth)**
```
design_tokens.json + strings_master.csv
    ↓
Generation Scripts
    ↓
LocalizedColor.kt enum (88 colors)
LocalizedIcon.kt enum (105 icons)
LocalizedString.kt enum (247+ strings)
```

### **2. Deferred Types (ViewModel Layer)**
```kotlin
// Shared Module - Platform-agnostic
sealed class DeferredColor {
    data class Resource(val name: String) : DeferredColor()
    data class Hex(val value: String) : DeferredColor()
    data class ARGB(...) : DeferredColor()
}

sealed class DeferredIcon {
    data class Resource(val name: String) : DeferredIcon()
    data object SystemIcon : DeferredIcon()
}

sealed class DeferredText {
    data class Resource(val name: String) : DeferredText()
    data class Text(val value: String) : DeferredText()
}
```

### **3. Platform Mappers (Hidden Layer)**
```kotlin
// composeApp/.../AndroidColorMappers.kt
fun getAndroidColor(key: String, colorScheme: ColorScheme): Color {
    return when (key) {
        LocalizedColor.SUCCESS.key -> Color("#4CAF50".toColorInt())
        // ... 88 colors
    }
}

// composeApp/.../AndroidIconMappers.kt
fun getAndroidIconVector(key: String): ImageVector {
    return when (key) {
        LocalizedIcon.SUCCESS.key -> Icons.Default.Check
        // ... 105 icons
    }
}
```

### **4. Extension Functions (View Layer)**
```kotlin
// composeApp/.../DeferredColorExtensions.kt
@Composable
fun DeferredColor.resolve(colorScheme: ColorScheme): Color {
    return when (this) {
        is DeferredColor.Resource -> getAndroidColor(name, colorScheme)
        is DeferredColor.Hex -> Color(value.toColorInt())
        is DeferredColor.ARGB -> Color(red/255f, green/255f, blue/255f, alpha/255f)
    }
}

// composeApp/.../DeferredIconExtensions.kt
@Composable
fun DeferredIcon.resolve(): ImageVector {
    return when (this) {
        is DeferredIcon.Resource -> getAndroidIconVector(name)
        is DeferredIcon.SystemIcon -> Icons.AutoMirrored.Default.Help
    }
}
```

---

## ✅ What You Need to Do

### **Find and Replace Deprecated Patterns**

**❌ WRONG - Colors defined directly in View:**
```kotlin
@Composable
fun MyScreen() {
    Text(color = DesignSystem.Colors.Success.resolve())
    Text(color = MomProjThemeAccessor.success)
    Text(color = Color(0xFF4CAF50))
}
```

**✅ CORRECT - Colors defined in ViewModel when business logic decides:**
```kotlin
// ViewModel - Use when color depends on state/logic
data class MyUiState(
    val textColor: DeferredColor = DeferredColor.resource(LocalizedColor.SUCCESS.key),
    val isSuccess: Boolean = false
) : UiState()

// View - Resolve from ViewModel state
@Composable
fun MyScreen(viewModel: MyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Text(color = uiState.textColor.resolve(MaterialTheme.colorScheme))
}
```

**✅ ALSO CORRECT - MomProjThemeAccessor for static extended colors:**
```kotlin
// Direct usage for fixed extended colors (no ViewModel needed)
@Composable
fun StaticSuccessBadge() {
    Surface(
        color = MomProjThemeAccessor.successContainer,
        contentColor = MomProjThemeAccessor.onSuccessContainer
    ) {
        Text("Success")
    }
}
```

**📱 iOS Equivalent:**
```swift
// Direct usage with LocalizedColor enum
ZStack {
    RoundedRectangle(cornerRadius: 8)
        .fill(LocalizedColor.successContainer.resolveColor())
    Text("Success")
        .foregroundColor(LocalizedColor.onSuccessContainer.resolveColor())
}
```

---

## 🎨 Static Extended Colors - Special Case

### **When to Use MomProjThemeAccessor Directly**

**Extended colors** like `success`, `warning`, `info`, `neutral`, `momPink`, `doctorBlue` are **NOT** part of Material Design 3 standard colors. These are app-specific semantic colors.

**✅ CORRECT - Static extended colors for direct usage:**
```kotlin
@Composable
fun MyScreen() {
    // For static colors that don't need ViewModel state management
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MomProjThemeAccessor.successContainer,
            contentColor = MomProjThemeAccessor.onSuccessContainer
        )
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            tint = MomProjThemeAccessor.success
        )
    }
}
```

**⚠️ IMPORTANT**: Use `MomProjThemeAccessor` for static extended colors when:
- The color is fixed and doesn't depend on ViewModel state
- You're setting component defaults (Card, Button, etc.)
- The color doesn't change based on business logic

### **iOS Equivalent - LocalizedColor Enum**

On iOS, these same extended colors are available in the `LocalizedColor` enum:

```swift
// iOS - Using LocalizedColor for extended colors
Card(
    backgroundColor: LocalizedColor.successContainer.resolveColor(),
    contentColor: LocalizedColor.onSuccessContainer.resolveColor()
) {
    Image(systemName: "checkmark")
        .foregroundColor(LocalizedColor.success.resolveColor())
}
```

### **Cross-Platform Extended Colors**

| Android (MomProjThemeAccessor) | iOS (LocalizedColor) | Hex Value |
|-------------------------------|---------------------|------------|
| `success` | `.success` | #4CAF50 |
| `successContainer` | `.successContainer` | #C8E6C9 |
| `warning` | `.warning` | #FF9800 |
| `warningContainer` | `.warningContainer` | #FFE0B2 |
| `info` | `.info` | #2196F3 |
| `infoContainer` | `.infoContainer` | #BBDEFB |
| `neutral` | `.neutral` | #9E9E9E |
| `neutralContainer` | `.neutralContainer` | #F5F5F5 |
| `momPink` | `.momPink` | #E91E63 |
| `momPinkContainer` | `.momPinkContainer` | #FCE4EC |
| `doctorBlue` | `.doctorBlue` | #2196F3 |
| `doctorBlueContainer` | `.doctorBlueContainer` | #E3F2FD |

**🎯 Key Principle**: These values are **identical** on both platforms, ensuring visual consistency.

---

## 🔍 Migration Search Commands

### **Find Deprecated Usage in Views**

```bash
cd /Users/yehia/AndroidStudioProjects/MomProjKmp

# Find DesignSystem.Colors in Compose files
grep -r "DesignSystem\.Colors" composeApp/src --include="*.kt" -n

# Find MomProjThemeAccessor in Compose files
grep -r "MomProjThemeAccessor\." composeApp/src --include="*.kt" -n | grep -v "ThemeAccessor.kt"

# Find hardcoded Color(0x in Compose files
grep -r "Color(0x" composeApp/src --include="*.kt" -n
```

### **Verify Correct Pattern Usage**

```bash
# Should find DeferredColor in UiState definitions
grep -r "DeferredColor" shared/src --include="*.kt" -n

# Should find .resolve() in Compose files
grep -r "\.resolve(MaterialTheme\.colorScheme)" composeApp/src --include="*.kt" -n
```

---

## 📋 Migration Checklist

### **Phase 1: Identify** ✅
- [x] Understand current architecture
- [x] Find all deprecated usage patterns
- [x] Count occurrences to fix

### **Phase 2: Migrate**
For each screen/component with deprecated usage:

1. **Create UiState properties** in ViewModel:
   ```kotlin
   data class MyUiState(
       val color: DeferredColor = DeferredColor.resource(LocalizedColor.XXX.key)
   )
   ```

2. **Update View to resolve** from UiState:
   ```kotlin
   @Composable
   fun MyScreen(viewModel: MyViewModel) {
       val uiState by viewModel.uiState.collectAsStateWithLifecycle()
       Text(color = uiState.color.resolve(MaterialTheme.colorScheme))
   }
   ```

3. **Remove deprecated imports**:
   - Remove `import com.evelolvetech.momproj.shared.design.DesignSystem`
   - Remove `import com.evelolvetech.momproj.shared.theme.MomProjThemeAccessor`

4. **Add required imports**:
   - Add `import com.evelolvetech.momproj.shared.extensions.resolve`
   - Add `import androidx.compose.material3.MaterialTheme`

### **Phase 3: Clean Up**
- [ ] Delete `DesignSystem.kt` (no longer needed)
- [ ] Delete example files using old patterns
- [ ] Update code standards documentation

### **Phase 4: Verify**
- [ ] All builds successful
- [ ] All tests passing
- [ ] No deprecated usage remaining
- [ ] UI looks identical

---

## 🎯 Why This Pattern is Better

### **Separation of Concerns**
- ✅ **ViewModel**: Decides dynamic/state-dependent colors
- ✅ **MomProjThemeAccessor**: Provides static extended colors (success, warning, etc.)
- ✅ **View**: Just renders from ViewModel state OR static theme colors
- ✅ **Mappers**: Hidden implementation detail
- ✅ **iOS**: Uses LocalizedColor enum for equivalent extended colors

### **Testability**
- ✅ **ViewModel**: Can test without Compose dependencies
- ✅ **Pure Logic**: Color decisions are pure business logic
- ✅ **Mock-Friendly**: Easy to mock UiState in tests

### **Reusability**
- ✅ **Same UiState**: Works for Android and iOS
- ✅ **Platform-Agnostic**: ViewModel has no platform code
- ✅ **Type-Safe**: Can't accidentally use wrong colors

### **Maintainability**
- ✅ **Single Source**: Change colors in design_tokens.json
- ✅ **Regenerate All**: Scripts update all platforms
- ✅ **No Duplication**: Colors defined once in ViewModel

---

## � LocalizedString Pattern (Kotlin-First Localization)

### **Architecture: Shared Kotlin Enum → Platform Extensions**

Just like `LocalizedColor` and `LocalizedIcon`, the app uses a **Kotlin-first approach** for localization:

```
shared/src/commonMain/kotlin/.../localization/LocalizedString.kt (247+ strings)
                    ↓
    ┌───────────────────────────────────────────────────┐
    ↓                                                     ↓
Android: stringResource(LocalizedString.KEY.resourceId)  iOS: LocalizedString.KEY.localized
```

### **1. Kotlin Source of Truth**

```kotlin
// shared/.../localization/LocalizedString.kt
enum class LocalizedString(val key: String) {
    // Login Screen
    LOGIN_TITLE("login_title"),
    LOGIN_EMAIL_LABEL("login_email_label"),
    LOGIN_PASSWORD_LABEL("login_password_label"),
    LOGIN_BUTTON_TEXT("login_button_text"),
    
    // Registration
    MOM_REGISTRATION_TITLE("mom_registration_title"),
    DOCTOR_REGISTRATION_TITLE("doctor_registration_title"),
    
    // Errors
    ERROR_INVALID_EMAIL("error_invalid_email"),
    ERROR_PASSWORD_TOO_SHORT("error_password_too_short"),
    
    // ... 247+ total strings
}
```

### **2. Android Implementation**

**Generated Resource IDs** (via Python script):
```kotlin
// composeApp/.../generated/LocalizedStringResources.kt
val LocalizedString.resourceId: Int
    get() = when (this) {
        LocalizedString.LOGIN_TITLE -> R.string.login_title
        LocalizedString.LOGIN_EMAIL_LABEL -> R.string.login_email_label
        // ... all 247+ mappings
        else -> R.string.app_name
    }
```

**Usage in Compose**:
```kotlin
@Composable
fun LoginScreen() {
    Text(text = stringResource(LocalizedString.LOGIN_TITLE.resourceId))
    TextField(
        label = { Text(stringResource(LocalizedString.LOGIN_EMAIL_LABEL.resourceId)) }
    )
}
```

### **3. iOS Implementation**

**Generated Swift Extension** (via Python script):
```swift
// iosApp/iosApp/LocalizationUtils.swift
extension LocalizedString {
    var localized: String {
        switch self {
        case LocalizedString.loginTitle:
            return NSLocalizedString("login_title", comment: "")
        case LocalizedString.loginEmailLabel:
            return NSLocalizedString("login_email_label", comment: "")
        // ... all 247+ mappings
        default:
            return NSLocalizedString("app_name", comment: "")
        }
    }
}
```

**Usage in SwiftUI**:
```swift
struct LoginScreen: View {
    var body: some View {
        VStack {
            Text(LocalizedString.loginTitle.localized)
            TextField(LocalizedString.loginEmailLabel.localized, text: $email)
        }
    }
}
```

### **4. String Generation Workflow**

**Files**:
- **Master CSV**: `localization/strings_master.csv` (247+ strings, EN + AR)
- **Excel Version**: `localization/strings_master.xlsx` (user-friendly editing)
- **Generation Scripts**:
  - `generate_android_strings.py` → `values/strings.xml`, `values-ar/strings.xml`
  - `generate_android_resources.py` → `LocalizedStringResources.kt` (resource ID mapping)
  - `generate_ios_strings.py` → `en.lproj/Localizable.strings`, `ar.lproj/Localizable.strings`, `LocalizationUtils.swift`

**Build Integration**:
```bash
# Full regeneration (run after CSV changes)
cd localization/scripts
./build_all_strings.sh
```

### **5. Benefits of Kotlin-First Localization**

**✅ Single Source of Truth**:
- `LocalizedString.kt` enum defines all string keys
- No duplicate Swift enum maintenance
- Cross-platform consistency guaranteed

**✅ Type Safety**:
- Compile-time validation of string keys
- Autocomplete in both Xcode and Android Studio
- Impossible to use non-existent strings

**✅ Refactoring Safety**:
- Rename string key in Kotlin → regenerate → all platforms updated
- Find all usages works across platforms
- Deprecation warnings propagate to both platforms

**✅ Translation Workflow**:
- Translators work in CSV/Excel (no code exposure)
- Single file contains all translations
- Easy to validate completeness (all keys have AR + EN values)

**✅ Platform Integration**:
- Android: Native `stringResource()` with Material Design
- iOS: Native `NSLocalizedString()` with SwiftUI `.localized` extension
- Both platforms use standard localization systems

### **6. Migration from Swift Enum (COMPLETED October 5, 2025)**

**Before** (Duplicate Maintenance):
```swift
// iosApp/iosApp/LocalizedStrings.swift (252 lines)
enum LocalizedStrings: String {
    case loginTitle = "login_title"
    case loginEmailLabel = "login_email_label"
    // ... 247+ cases duplicated from Kotlin
    
    var localized: String {
        return NSLocalizedString(self.rawValue, comment: "")
    }
}
```

**After** (Kotlin-First):
```swift
// Uses shared/localization/LocalizedString.kt via Shared framework
import Shared

Text(LocalizedString.loginTitle.localized) // Extension generated by script
```

**Files Removed**:
- ❌ `iosApp/iosApp/LocalizedStrings.swift` (252 lines) - DELETED
- ✅ Uses Kotlin `LocalizedString` via Shared framework instead

**Migration Impact**:
- **100+ iOS files updated**: `LocalizedStrings.X` → `LocalizedString.X`
- **Zero duplication**: Only Kotlin enum exists
- **Pattern consistency**: Matches `LocalizedIcon` and `LocalizedColor` approach
- **Build integration**: Python script generates Swift extension from Kotlin enum

---

## �📚 References

- **Working Example**: `GlobalErrorBottomSheet.kt` + `GlobalErrorViewModel.kt`
- **Extension Files**: `DeferredColorExtensions.kt`, `DeferredIconExtensions.kt`
- **Mapper Files**: `AndroidColorMappers.kt`, `AndroidIconMappers.kt`
- **iOS Extensions**: `LocalizedColor+Resolve.swift`, `LocalizedIcon+Resolve.swift`

---

**Last Updated**: October 5, 2025  
**Next Steps**: Run search commands to find deprecated usage, then migrate screen by screen
