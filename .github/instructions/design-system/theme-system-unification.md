---
applyTo: "**/*.{kt,swift}"
---

# 🎨 Theme System Unification Plan

## Current State: Design System ALREADY EXISTS! ✅

**Date**: October 5, 2025 (UPDATED AFTER DISCOVERY)

### 🎉 Great News - You Already Have The Architecture!

#### **✅ ALREADY IMPLEMENTED: Cross-Platform Design System**

**The correct architecture is ALREADY IN PLACE:**

```
LocalizedColor.kt enum (88 colors) ←→ LocalizedIcon.kt enum (105 icons)
            ↓                                    ↓
    ┌───────────────┴──────────────────────────────┴────────┐
    ↓                                                        ↓
Android Mappers                                      iOS Extensions
AndroidColorMappers.kt                      LocalizedColor+Resolve.swift
AndroidIconMappers.kt                       LocalizedIcon+Resolve.swift
    ↓                                                        ↓
getAndroidColor(key, colorScheme)              LocalizedColor.resolveColor()
getAndroidIconVector(key)                      LocalizedIcon.resolveSystemName()
```

---

#### **System 1: Shared Design System (CORRECT - ALREADY EXISTS)** ✅

**File**: `shared/.../localization/LocalizedColor.kt` + `LocalizedIcon.kt`

```kotlin
enum class LocalizedColor(val key: String) {
    MD_THEME_LIGHT_PRIMARY("md_theme_light_primary"),
    SUCCESS("success"),
    MOM_PINK("mom_pink"),
    DOCTOR_BLUE("doctor_blue"),
    ERROR_SYSTEM_COLOR("error_system_color"),
    // ... 88 total colors
}

enum class LocalizedIcon(val key: String) {
    HOME("home"),
    STORE("store"),
    CART("cart"),
    PROFILE("profile"),
    SUCCESS("success"),
    ERROR("error"),
    // ... 105 total icons
}
```

**Usage**: ✅ Used in GlobalErrorUseCase with enum-based system

---

#### **System 2: Android Platform Mappers (CORRECT - ALREADY EXISTS)** ✅

**File**: `composeApp/.../AndroidColorMappers.kt` + `AndroidIconMappers.kt`

```kotlin
fun getAndroidColor(key: String, colorScheme: ColorScheme): Color {
    return when (key) {
        LocalizedColor.MD_THEME_LIGHT_PRIMARY.key -> colorScheme.primary
        LocalizedColor.SUCCESS.key -> Color("#4CAF50".toColorInt())
        LocalizedColor.MOM_PINK.key -> Color("#E91E63".toColorInt())
        // ... 88 colors mapped
        else -> colorScheme.primary
    }
}

fun getAndroidIconVector(key: String): ImageVector {
    return when (key) {
        LocalizedIcon.HOME.key -> Icons.Default.Home
        LocalizedIcon.SUCCESS.key -> Icons.Default.Check
        // ... 105 icons mapped
        else -> Icons.Default.Help
    }
}
```

**Usage**: ✅ Maps LocalizedColor/LocalizedIcon enums to Material Design 3 + Custom colors

---

#### **System 3: iOS Platform Extensions (CORRECT - ALREADY EXISTS)** ✅

**File**: `iosApp/.../LocalizedColor+Resolve.swift` + `LocalizedIcon+Resolve.swift`

```swift
extension LocalizedColor {
    func resolveColor() -> Color {
        switch self {
        case LocalizedColor.mdThemeLightPrimary: return Color("#B0006D")
        case LocalizedColor.success: return Color("#4CAF50")
        case LocalizedColor.momPink: return Color("#E91E63")
        // ... 88 colors mapped
        default: return .primary
        }
    }
}

extension LocalizedIcon {
    func resolveSystemName() -> String {
        switch self {
        case LocalizedIcon.home: return "house"
        case LocalizedIcon.success: return "checkmark.circle"
        // ... 105 icons mapped (SF Symbols)
        default: return "questionmark.circle"
        }
    }
}
```

**Usage**: ✅ Maps LocalizedColor/LocalizedIcon enums to SwiftUI Color + SF Symbols

---

### ❌ The Only Problem: Inconsistent Usage Patterns

**The architecture is PERFECT**, but it's not being used consistently:

#### **Problem 1: `DesignSystem.kt` Still Exists** ⚠️
```kotlin
// shared/.../design/DesignSystem.kt - DEPRECATED, REMOVE THIS
object DesignSystem {
    object Colors {
        val Success = DeferredColor.hex("#4CAF50")  // ❌ Don't use this
    }
}
```
**Solution**: Delete this file, use LocalizedColor enum instead

#### **Problem 2: `MomProjThemeAccessor.kt` Direct Usage** ⚠️
```kotlin
// composeApp/.../theme/ThemeAccessor.kt
object MomProjThemeAccessor {
    val success @Composable get() = extendedColorScheme().success  // ❌ Don't use directly
}
```
**Solution**: Keep this for ExtendedColorScheme definition, but access via mapper

#### **Problem 3: Hardcoded `Color.kt` Values** ⚠️
```kotlin
// composeApp/.../theme/Color.kt
val md_theme_light_primary = Color(0xFFB0006D)  // ❌ Hardcoded
```
**Solution**: Keep for Material 3 theme setup, but access via mapper

---

### 🎯 What You Want (The Correct Approach)

**Cross-Platform Design System** → **Platform Wrappers**

```
Shared Design System (LocalizedColor/LocalizedIcon enums)
            ↓
    ┌───────────────┴───────────────┐
    ↓                               ↓
Android Wrapper              iOS Wrapper
(MomProjTheme)              (SwiftUI extensions)
    ↓                               ↓
MaterialTheme.colorScheme    Color.resolve()
```

**Example Usage You Want**:

```kotlin
// ❌ WRONG: Direct DesignSystem usage
Icon(tint = DesignSystem.Colors.Success.resolve())

// ❌ WRONG: Direct MomProjThemeAccessor
Icon(tint = MomProjThemeAccessor.success)

// ✅ CORRECT: Semantic color via wrapper
Icon(tint = MomProjTheme.colors.success)

// Under the hood on Android:
// MomProjTheme.colors.success → MaterialTheme.colorScheme.primary (or extended)

// Under the hood on iOS:
// LocalizedColor.SUCCESS.key → Color.resolve() → UIColor
```

---

## 🛠️ Solution: Use The Existing System Consistently!

### **The Architecture is ALREADY PERFECT - Just Use It!** ✅

You have all the pieces in place. The only task is to **standardize usage patterns**.

---

### **Step 1: Understand What You Already Have** ✅

#### **Shared Design System (Source of Truth)**
- `LocalizedColor.kt` enum (88 colors)
- `LocalizedIcon.kt` enum (105 icons)
- Generated from `design_tokens.json`

#### **Shared Deferred Types (ViewModel Layer)**
- `DeferredColor` - Platform-agnostic color wrapper (Resource, Hex, ARGB)
- `DeferredIcon` - Platform-agnostic icon wrapper (Resource, SystemIcon)
- `DeferredText` - Platform-agnostic text wrapper (Resource, Text)

#### **Android Platform Mappers (Used by Extensions)**
- `AndroidColorMappers.kt` - Maps LocalizedColor enum → Material 3 Color
- `AndroidIconMappers.kt` - Maps LocalizedIcon enum → Material Icons

#### **Android Platform Extensions (View Layer)**
- `DeferredColorExtensions.kt` - Resolves DeferredColor → Compose Color
- `DeferredIconExtensions.kt` - Resolves DeferredIcon → ImageVector
- `DeferredTextExtensions.kt` - Resolves DeferredText → String

#### **iOS Platform Extensions**
- `LocalizedColor+Resolve.swift` - Maps LocalizedColor enum → SwiftUI Color
- `LocalizedIcon+Resolve.swift` - Maps LocalizedIcon enum → SF Symbols

---

### **Step 2: Standardize Android Usage Pattern** 🔄

**Current Problem**: Multiple ways to access colors

**❌ WRONG - Don't Do This:**
```kotlin
// Direct DesignSystem usage in View
Icon(tint = DesignSystem.Colors.Success.resolve())

// Direct MomProjThemeAccessor usage in View
Text(color = MomProjThemeAccessor.success)

// Direct hardcoded Color in View
Text(color = Color(0xFF4CAF50))

// Direct mapper usage in View (AVOID THIS)
val colorScheme = MaterialTheme.colorScheme
Text(color = getAndroidColor(LocalizedColor.SUCCESS.key, colorScheme))
```

**✅ CORRECT - Use ViewModel → DeferredColor → Resolve Pattern:**

#### **In ViewModel (Shared Module)**
```kotlin
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import com.evelolvetech.momproj.shared.design.icon.DeferredIcon
import shared.localization.LocalizedColor
import shared.localization.LocalizedIcon

data class MyUiState(
    val successColor: DeferredColor = DeferredColor.resource(LocalizedColor.SUCCESS.key),
    val successIcon: DeferredIcon = DeferredIcon.resource(LocalizedIcon.SUCCESS.key),
    val containerColor: DeferredColor = DeferredColor.resource(LocalizedColor.MOM_PINK_CONTAINER.key),
    val textColor: DeferredColor = DeferredColor.resource(LocalizedColor.ON_MOM_PINK_CONTAINER.key)
) : UiState()
```

#### **In View (Compose)**
```kotlin
import com.evelolvetech.momproj.shared.extensions.resolve
import androidx.compose.material3.MaterialTheme

@Composable
fun MyScreen(viewModel: MyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // ✅ Resolve DeferredColor/DeferredIcon from ViewModel
    Text(
        "Success!",
        color = uiState.successColor.resolve(colorScheme = MaterialTheme.colorScheme)
    )
    
    Icon(
        imageVector = uiState.successIcon.resolve(),
        tint = uiState.successColor.resolve(colorScheme = MaterialTheme.colorScheme)
    )
    
    Card(
        containerColor = uiState.containerColor.resolve(colorScheme = MaterialTheme.colorScheme)
    ) {
        Text(
            "Mom Profile",
            color = uiState.textColor.resolve(colorScheme = MaterialTheme.colorScheme)
        )
    }
}
```

**Why This Pattern?**
- ✅ **Separation of Concerns**: ViewModel decides semantic colors, View just renders
- ✅ **Testability**: ViewModel can be tested without Compose dependencies
- ✅ **Reusability**: Same UiState works for Android and iOS (with different resolvers)
- ✅ **Type Safety**: DeferredColor prevents direct color access in ViewModels

---

### **Step 3: Standardize iOS Usage Pattern** 🔄

**Current Problem**: May be using direct Color() constructors

**❌ WRONG - Don't Do This:**
```swift
// Direct color hex values
Text("Success").foregroundColor(Color("#4CAF50"))

// Hardcoded system colors
Icon(systemName: "checkmark").foregroundColor(.green)
```

**✅ CORRECT - Use This Pattern:**
```swift
import Shared

struct MyScreen: View {
    @Environment(\.colorScheme) var colorScheme
    
    var body: some View {
        VStack {
            // ✅ Use extension methods
            Text("Success!")
                .foregroundColor(LocalizedColor.success.resolveColor())
            
            Image(systemName: LocalizedIcon.success.resolveSystemName())
                .foregroundColor(LocalizedColor.onSuccess.resolveColor())
            
            VStack {
                Text("Mom Profile")
                    .foregroundColor(LocalizedColor.onMomPinkContainer.resolveColor())
            }
            .background(LocalizedColor.momPinkContainer.resolveColor())
        }
    }
}
```

---

### **Step 4: Create Convenience Wrappers (Optional)** 🆕

To make it even easier to use, you can create thin wrapper objects:

#### **Android Convenience Wrapper**
```kotlin
// composeApp/.../theme/MomProjTheme.kt
package com.evelolvetech.momproj.shared.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.evelolvetech.momproj.shared.localization.getAndroidColor
import com.evelolvetech.momproj.shared.localization.getAndroidIconVector
import shared.localization.LocalizedColor
import shared.localization.LocalizedIcon

object MomProjTheme {
    
    object colors {
        val primary: Color @Composable @ReadOnlyComposable get() = 
            getAndroidColor(LocalizedColor.MD_THEME_LIGHT_PRIMARY.key, MaterialTheme.colorScheme)
        
        val success: Color @Composable @ReadOnlyComposable get() = 
            getAndroidColor(LocalizedColor.SUCCESS.key, MaterialTheme.colorScheme)
        
        val momPink: Color @Composable @ReadOnlyComposable get() = 
            getAndroidColor(LocalizedColor.MOM_PINK.key, MaterialTheme.colorScheme)
        
        val doctorBlue: Color @Composable @ReadOnlyComposable get() = 
            getAndroidColor(LocalizedColor.DOCTOR_BLUE.key, MaterialTheme.colorScheme)
        
        // Add all commonly used colors as properties
    }
    
    object icons {
        val home: ImageVector get() = getAndroidIconVector(LocalizedIcon.HOME.key)
        val success: ImageVector get() = getAndroidIconVector(LocalizedIcon.SUCCESS.key)
        val error: ImageVector get() = getAndroidIconVector(LocalizedIcon.ERROR.key)
        
        // Add all commonly used icons as properties
    }
}

// Cleaner usage:
@Composable
fun MyScreen() {
    Text("Success!", color = MomProjTheme.colors.success)
    Icon(imageVector = MomProjTheme.icons.success)
}
```

#### **iOS Convenience Extension**
```swift
// iosApp/.../extensions/MomProjTheme.swift
import SwiftUI
import Shared

struct MomProjTheme {
    struct Colors {
        static var primary: Color { LocalizedColor.mdThemeLightPrimary.resolveColor() }
        static var success: Color { LocalizedColor.success.resolveColor() }
        static var momPink: Color { LocalizedColor.momPink.resolveColor() }
        static var doctorBlue: Color { LocalizedColor.doctorBlue.resolveColor() }
        // Add all commonly used colors
    }
    
    struct Icons {
        static var home: String { LocalizedIcon.home.resolveSystemName() }
        static var success: String { LocalizedIcon.success.resolveSystemName() }
        static var error: String { LocalizedIcon.error.resolveSystemName() }
        // Add all commonly used icons
    }
}

// Cleaner usage:
struct MyScreen: View {
    var body: some View {
        Text("Success!").foregroundColor(MomProjTheme.Colors.success)
        Image(systemName: MomProjTheme.Icons.success)
    }
}
```

---

### **Step 5: Real Usage Examples**

#### **✅ CORRECT: Android Compose - ViewModel → DeferredColor → Resolve**:

**ViewModel (Shared)**:
```kotlin
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import com.evelolvetech.momproj.shared.design.icon.DeferredIcon
import com.evelolvetech.momproj.shared.design.text.DeferredText
import shared.localization.LocalizedColor
import shared.localization.LocalizedIcon
import shared.localization.LocalizedString

data class MyUiState(
    val successMessage: DeferredText = DeferredText.resource(LocalizedString.SUCCESS_MESSAGE.key),
    val successColor: DeferredColor = DeferredColor.resource(LocalizedColor.SUCCESS.key),
    val successIcon: DeferredIcon = DeferredIcon.resource(LocalizedIcon.SUCCESS.key),
    val containerColor: DeferredColor = DeferredColor.resource(LocalizedColor.MOM_PINK_CONTAINER.key),
    val textColor: DeferredColor = DeferredColor.resource(LocalizedColor.ON_MOM_PINK_CONTAINER.key)
) : UiState()
```

**View (Compose)**:
```kotlin
import com.evelolvetech.momproj.shared.extensions.resolve
import androidx.compose.material3.MaterialTheme

@Composable
fun MyScreen(viewModel: MyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colorScheme = MaterialTheme.colorScheme
    
    Column {
        Text(
            text = uiState.successMessage.resolve(),
            color = uiState.successColor.resolve(colorScheme)
        )
        
        Icon(
            imageVector = uiState.successIcon.resolve(),
            tint = uiState.successColor.resolve(colorScheme)
        )
        
        Card(
            containerColor = uiState.containerColor.resolve(colorScheme)
        ) {
            Text(
                "Mom Profile",
                color = uiState.textColor.resolve(colorScheme)
            )
        }
    }
}
```

**Real Example: GlobalErrorBottomSheet**:
```kotlin
@Composable
fun GlobalErrorBottomSheet(viewModel: GlobalErrorViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    ModalBottomSheet(onDismissRequest = { /* ... */ }) {
        Column {
            Icon(
                imageVector = uiState.icon.resolve(),
                tint = uiState.iconColor.resolve(MaterialTheme.colorScheme)
            )
            
            Text(
                text = uiState.title.resolve(),
                color = uiState.iconColor.resolve(MaterialTheme.colorScheme)
            )
            
            Text(
                text = uiState.message.resolve()
            )
        }
    }
}
```

#### **iOS SwiftUI - Direct Extension Usage**:
```swift
import Shared

struct MyScreen: View {
    var body: some View {
        VStack {
            Text("Success Message")
                .foregroundColor(LocalizedColor.success.resolveColor())
            
            Image(systemName: LocalizedIcon.success.resolveSystemName())
                .foregroundColor(LocalizedColor.onSuccess.resolveColor())
            
            VStack {
                Text("Mom Profile")
                    .foregroundColor(LocalizedColor.onMomPinkContainer.resolveColor())
            }
            .background(LocalizedColor.momPinkContainer.resolveColor())
        }
    }
}
```

#### **iOS SwiftUI - With Convenience Wrapper** (Optional):
```swift
struct MyScreen: View {
    var body: some View {
        VStack {
            Text("Success Message").foregroundColor(MomProjTheme.Colors.success)
            Image(systemName: MomProjTheme.Icons.success).foregroundColor(MomProjTheme.Colors.onSuccess)
            VStack {
                Text("Mom Profile").foregroundColor(MomProjTheme.Colors.onMomPinkContainer)
            }
            .background(MomProjTheme.Colors.momPinkContainer)
        }
    }
}
```

---

## 📋 Migration Checklist - SIMPLIFIED!

### **Phase 1: Understand Current System** ✅ DONE
- [x] Verify `LocalizedColor.kt` enum exists (88 colors)
- [x] Verify `LocalizedIcon.kt` enum exists (105 icons)
- [x] Verify `AndroidColorMappers.kt` exists and maps all colors
- [x] Verify `AndroidIconMappers.kt` exists and maps all icons
- [x] Verify `LocalizedColor+Resolve.swift` exists and maps all colors
- [x] Verify `LocalizedIcon+Resolve.swift` exists and maps all icons

**Result**: ✅ **Perfect architecture already exists!**

---

### **Phase 2: Standardize Android Usage** 🔄 IN PROGRESS
- [ ] **Find all direct `DesignSystem.Colors` usage**
  ```bash
  grep -r "DesignSystem.Colors" composeApp/src --include="*.kt"
  ```
  
- [ ] **Find all direct `MomProjThemeAccessor` usage**
  ```bash
  grep -r "MomProjThemeAccessor\." composeApp/src --include="*.kt"
  ```
  
- [ ] **Find all hardcoded `Color(0x` usage**
  ```bash
  grep -r "Color(0x" composeApp/src --include="*.kt"
  ```

- [ ] **Replace with mapper pattern**:
  ```kotlin
  // Before:
  Text(color = DesignSystem.Colors.Success.resolve())
  Text(color = MomProjThemeAccessor.success)
  Text(color = Color(0xFF4CAF50))
  
  // After:
  val colorScheme = MaterialTheme.colorScheme
  Text(color = getAndroidColor(LocalizedColor.SUCCESS.key, colorScheme))
  ```

---

### **Phase 3: Create Convenience Wrappers (Optional)** 🆕
- [ ] Create `MomProjTheme.kt` object with `colors` and `icons` properties
- [ ] Add commonly used colors as @Composable properties
- [ ] Add commonly used icons as properties
- [ ] Test with example screens

- [ ] Create `MomProjTheme.swift` struct with `Colors` and `Icons` nested structs
- [ ] Add commonly used colors as static properties
- [ ] Add commonly used icons as static properties
- [ ] Test with example screens

---

### **Phase 4: Clean Up Deprecated Files** 🧹
- [ ] **Delete `DesignSystem.kt`** (no longer needed)
  - File: `shared/src/commonMain/kotlin/.../design/DesignSystem.kt`
  - Reason: LocalizedColor/LocalizedIcon enums + mappers replace this
  
- [ ] **Keep `Color.kt`** ✅ (still needed)
  - File: `composeApp/.../theme/Color.kt`
  - Reason: Defines Material 3 color scheme vals
  
- [ ] **Keep `ThemeAccessor.kt`** ✅ (still needed)
  - File: `composeApp/.../theme/ThemeAccessor.kt`
  - Reason: Defines ExtendedColorScheme for custom colors
  - Note: Access via mappers, not directly

- [ ] **Delete example files**:
  - `IntegratedDesignSystemExample.kt` (if exists)
  - `ThemeUsageExamples.kt` (if exists)

---

### **Phase 5: Documentation** 📚
- [ ] Update `.github/instructions/code-standards.md`:
  - Document standard Android pattern: `getAndroidColor(LocalizedColor.XXX.key, colorScheme)`
  - Document standard iOS pattern: `LocalizedColor.xxx.resolveColor()`
  - Add to "ZERO TOLERANCE" rules: No direct DesignSystem or MomProjThemeAccessor usage

- [ ] Update component documentation:
  - Show correct mapper usage in examples
  - Remove deprecated DesignSystem examples

- [ ] Create quick reference guide:
  - "How to use colors" cheat sheet
  - "How to use icons" cheat sheet

---

## 🎯 Current Architecture (ALREADY COMPLETE!)

```
design_tokens.json (88 colors, 105 icons)
        ↓
  (Generation Scripts)
        ↓
LocalizedColor.kt enum (88 cases) - SHARED ✅
LocalizedIcon.kt enum (105 cases) - SHARED ✅
        ↓
    ┌────────────────────────────┴────────────────────────────┐
    ↓                                                          ↓
Android Mappers ✅                                    iOS Extensions ✅
AndroidColorMappers.kt                        LocalizedColor+Resolve.swift
AndroidIconMappers.kt                         LocalizedIcon+Resolve.swift
    ↓                                                          ↓
getAndroidColor(key, colorScheme)              LocalizedColor.xxx.resolveColor()
getAndroidIconVector(key)                      LocalizedIcon.xxx.resolveSystemName()
    ↓                                                          ↓
Maps to MaterialTheme + Extended colors           Maps to SwiftUI Color + SF Symbols
```

**Status**: ✅ **COMPLETE - Just needs consistent usage!**

---

## ✅ Benefits

1. **Single Source of Truth**: `LocalizedColor` enum generated from `design_tokens.json`
2. **Cross-Platform Consistency**: Same semantic color names on iOS and Android
3. **Type Safety**: Compile-time color validation
4. **Dark Mode Support**: Automatic light/dark theme support
5. **Material Design Compliance**: Android uses Material 3 properly
6. **Native Feel**: iOS uses native SwiftUI colors
7. **Easy Maintenance**: Change `design_tokens.json` → regenerate → done

---

## 🚫 What NOT to Use

### ❌ **DEPRECATED: Colors/Icons Directly in View**
```kotlin
// ❌ DON'T USE - Direct DesignSystem in View
@Composable
fun MyScreen() {
    Icon(tint = DesignSystem.Colors.Success.resolve())
}

// ❌ DON'T USE - Hardcoded colors in View
@Composable
fun MyScreen() {
    Text(color = Color(0xFF4CAF50))
}

// ❌ DON'T USE - Direct mapper calls in View (breaks separation of concerns)
@Composable
fun MyScreen() {
    val colorScheme = MaterialTheme.colorScheme
    Text(color = getAndroidColor(LocalizedColor.SUCCESS.key, colorScheme))
}
```

### ⚠️ **MomProjThemeAccessor - USE WITH CARE**
```kotlin
// ✅ OK - Use MomProjThemeAccessor for STATIC extended colors only
@Composable
fun StaticSuccessCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MomProjThemeAccessor.successContainer,  // ✅ Static extended color
            contentColor = MomProjThemeAccessor.onSuccessContainer   // ✅ Static extended color
        )
    ) {
        Icon(tint = MomProjThemeAccessor.success)  // ✅ Static extended color
    }
}

// ❌ DON'T USE - For dynamic/state-dependent colors
@Composable
fun DynamicCard(isSuccess: Boolean) {
    val color = if (isSuccess) 
        MomProjThemeAccessor.success  // ❌ Use ViewModel → DeferredColor instead
    else 
        MomProjThemeAccessor.error
}
```

**Extended Colors Available via MomProjThemeAccessor:**
- `success`, `successContainer`, `onSuccess`, `onSuccessContainer`
- `warning`, `warningContainer`, `onWarning`, `onWarningContainer`
- `info`, `infoContainer`, `onInfo`, `onInfoContainer`
- `neutral`, `neutralContainer`, `onNeutral`, `onNeutralContainer`
- `momPink`, `momPinkContainer`, `onMomPink`, `onMomPinkContainer`
- `doctorBlue`, `doctorBlueContainer`, `onDoctorBlue`, `onDoctorBlueContainer`

---

## ✅ What TO Use

### ✅ **PATTERN 1: ViewModel → DeferredColor → Resolve (For Dynamic Colors)**

**Use when colors depend on state/business logic:**
1. **ViewModel** defines colors/icons as `DeferredColor`/`DeferredIcon` in `UiState`
2. **View** resolves them using `.resolve()` extension functions

#### **Android (Compose)**

**ViewModel (Shared Module):**
```kotlin
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import com.evelolvetech.momproj.shared.design.icon.DeferredIcon
import shared.localization.LocalizedColor
import shared.localization.LocalizedIcon

data class MyUiState(
    val successColor: DeferredColor = DeferredColor.resource(LocalizedColor.SUCCESS.key),
    val successIcon: DeferredIcon = DeferredIcon.resource(LocalizedIcon.SUCCESS.key)
) : UiState()
```

**View (Compose):**
```kotlin
import com.evelolvetech.momproj.shared.extensions.resolve
import androidx.compose.material3.MaterialTheme

@Composable
fun MyScreen(viewModel: MyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // ✅ Resolve from ViewModel UiState
    Text(color = uiState.successColor.resolve(MaterialTheme.colorScheme))
    Icon(imageVector = uiState.successIcon.resolve())
}
```

#### **iOS (SwiftUI)**

**ViewModel (Shared Module):** Same as Android

**View (SwiftUI):**
```swift
import Shared

struct MyScreen: View {
    @ObservedObject var viewModel: MyViewModelWrapper
    
    var body: some View {
        // ✅ Resolve from ViewModel UiState
        Text("Hello")
            .foregroundColor(viewModel.uiState.successColor.resolveColor())
        Image(systemName: viewModel.uiState.successIcon.resolveSystemName())
    }
}
```

---

### ✅ **PATTERN 2: MomProjThemeAccessor / LocalizedColor (For Static Extended Colors)**

**Use when colors are FIXED and don't depend on state:**

#### **Android - MomProjThemeAccessor**
```kotlin
import com.evelolvetech.momproj.shared.theme.MomProjThemeAccessor

@Composable
fun StaticSuccessBadge() {
    Surface(
        color = MomProjThemeAccessor.successContainer,  // ✅ Static extended color
        contentColor = MomProjThemeAccessor.onSuccessContainer
    ) {
        Row {
            Icon(
                imageVector = Icons.Default.Check,
                tint = MomProjThemeAccessor.success  // ✅ Static extended color
            )
            Text(
                text = "Success!",
                color = MomProjThemeAccessor.onSuccessContainer
            )
        }
    }
}
```

#### **iOS - LocalizedColor Enum**
```swift
import Shared

struct StaticSuccessBadge: View {
    var body: some View {
        HStack {
            Image(systemName: "checkmark")
                .foregroundColor(LocalizedColor.success.resolveColor())  // ✅ Static extended color
            Text("Success!")
                .foregroundColor(LocalizedColor.onSuccessContainer.resolveColor())
        }
        .padding()
        .background(LocalizedColor.successContainer.resolveColor())  // ✅ Static extended color
        .cornerRadius(8)
    }
}
```

**📝 Note**: Extended colors (success, warning, info, neutral, momPink, doctorBlue) are app-specific semantic colors that are **NOT** part of Material Design 3 standard. Both platforms have identical hex values for these colors.

---

### 📚 **Real Production Examples**

**Dynamic Colors (Pattern 1):**
See `GlobalErrorBottomSheet.kt` for complete working example:
- ViewModel defines `iconColor: DeferredColor` in `GlobalErrorUiState`
- View resolves: `uiState.iconColor.resolve(MaterialTheme.colorScheme)`

---

## 🎉 Summary: You're Almost Done!

### **What You Have** ✅
- ✅ Perfect cross-platform design system architecture
- ✅ LocalizedColor enum (88 colors) + LocalizedIcon enum (105 icons)
- ✅ Android mappers (AndroidColorMappers.kt + AndroidIconMappers.kt)
- ✅ iOS extensions (LocalizedColor+Resolve.swift + LocalizedIcon+Resolve.swift)
- ✅ All 88 colors and 105 icons fully mapped on both platforms

### **What You Need to Do** 🔄
1. **Find and replace** all deprecated usage patterns:
   - ❌ `DesignSystem.Colors.xxx.resolve()` → ✅ `getAndroidColor(LocalizedColor.XXX.key, colorScheme)`
   - ❌ `MomProjThemeAccessor.xxx` → ✅ `getAndroidColor(LocalizedColor.XXX.key, colorScheme)`
   - ❌ `Color(0xFFxxxxxx)` → ✅ `getAndroidColor(LocalizedColor.XXX.key, colorScheme)`

2. **Delete deprecated files**:
   - `DesignSystem.kt` (no longer needed)
   - Example files using old patterns

3. **Optional: Create convenience wrappers** for cleaner syntax:
   - `MomProjTheme.colors.success` (Android)
   - `MomProjTheme.Colors.success` (iOS)

### **Why This is the Right Approach** 🎯
- **Single Source of Truth**: `design_tokens.json` → enums → platform mappers
- **Type Safety**: Compile-time validation of all colors and icons
- **Cross-Platform**: Identical semantic names on both platforms
- **Native Feel**: Material Design on Android, SF Symbols on iOS
- **Dark Mode**: Automatic support through platform theme systems
- **Maintainable**: Change once in design_tokens.json, regenerate everywhere

**You already built the perfect system - now just use it consistently!** 🚀

---

**Last Updated**: October 5, 2025  
**Status**: ✅ ARCHITECTURE COMPLETE - Just needs usage standardization
