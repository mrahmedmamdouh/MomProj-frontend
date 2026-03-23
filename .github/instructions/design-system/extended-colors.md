---
applyTo: "**/*.{kt,swift}"
---

# 🎨 Extended Colors Usage Guide

**Date**: October 5, 2025  
**Status**: Production Guidelines for Static Extended Colors

---

## 🎯 Overview

This guide explains when and how to use **Extended Colors** (success, warning, info, momPink, doctorBlue, etc.) in your app. These are **app-specific semantic colors** that are NOT part of Material Design 3 standard color scheme.

---

## 📊 Available Extended Colors

| Color Family | Container | On-Color | On-Container | Purpose |
|-------------|-----------|----------|--------------|---------|
| **success** | successContainer | onSuccess | onSuccessContainer | Success states, confirmations |
| **warning** | warningContainer | onWarning | onWarningContainer | Warnings, cautions |
| **info** | infoContainer | onInfo | onInfoContainer | Informational messages |
| **neutral** | neutralContainer | onNeutral | onNeutralContainer | Neutral states |
| **momPink** | momPinkContainer | onMomPink | onMomPinkContainer | Mom-specific features |
| **doctorBlue** | doctorBlueContainer | onDoctorBlue | onDoctorBlueContainer | Doctor-specific features |

### **Color Values** (Identical on Both Platforms)

```kotlin
// Android - MomProjExtendedColors.kt
success = Color(0xFF4CAF50)           // Green
successContainer = Color(0xFFC8E6C9)   // Light Green
warning = Color(0xFFFF9800)           // Orange
warningContainer = Color(0xFFFFE0B2)   // Light Orange
info = Color(0xFF2196F3)              // Blue
infoContainer = Color(0xFFBBDEFB)      // Light Blue
neutral = Color(0xFF9E9E9E)           // Gray
neutralContainer = Color(0xFFF5F5F5)   // Light Gray
momPink = Color(0xFFE91E63)           // Pink
momPinkContainer = Color(0xFFFCE4EC)   // Light Pink
doctorBlue = Color(0xFF2196F3)        // Blue
doctorBlueContainer = Color(0xFFE3F2FD) // Light Blue
```

```swift
// iOS - LocalizedColor+Resolve.swift
case .success: return Color("#4CAF50")
case .successContainer: return Color("#C8E6C9")
case .warning: return Color("#FF9800")
case .warningContainer: return Color("#FFE0B2")
case .info: return Color("#2196F3")
case .infoContainer: return Color("#BBDEFB")
case .neutral: return Color("#9E9E9E")
case .neutralContainer: return Color("#F5F5F5")
case .momPink: return Color("#E91E63")
case .momPinkContainer: return Color("#FCE4EC")
case .doctorBlue: return Color("#2196F3")
case .doctorBlueContainer: return Color("#E3F2FD")
```

---

## 🔀 Two Usage Patterns

### **Pattern 1: Dynamic Colors via ViewModel** (Preferred for Business Logic)

**Use when:**
- Color depends on application state
- Business logic determines the color
- Color changes based on user actions or data

**Example:**
```kotlin
// ViewModel decides color based on state
data class MyUiState(
    val statusColor: DeferredColor = if (isSuccess) 
        DeferredColor.resource(LocalizedColor.SUCCESS.key)
    else 
        DeferredColor.resource(LocalizedColor.ERROR.key)
)

// View resolves color from ViewModel
@Composable
fun MyScreen(viewModel: MyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Text(color = uiState.statusColor.resolve(MaterialTheme.colorScheme))
}
```

---

### **Pattern 2: Static Colors via MomProjThemeAccessor / LocalizedColor** (For Fixed UI)

**Use when:**
- Color is FIXED and never changes
- Setting component defaults (Cards, Buttons, etc.)
- Creating reusable UI components with consistent colors

---

## 🤖 Android Implementation

### **Using MomProjThemeAccessor**

```kotlin
import com.evelolvetech.momproj.shared.theme.MomProjThemeAccessor

@Composable
fun SuccessAlert() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MomProjThemeAccessor.successContainer,
            contentColor = MomProjThemeAccessor.onSuccessContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                tint = MomProjThemeAccessor.success,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Operation successful!",
                color = MomProjThemeAccessor.onSuccessContainer
            )
        }
    }
}
```

### **Common Patterns**

```kotlin
// Success Badge
Surface(
    color = MomProjThemeAccessor.successContainer,
    contentColor = MomProjThemeAccessor.onSuccessContainer,
    shape = RoundedCornerShape(4.dp)
) {
    Text(
        text = "Success",
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

// Warning Banner
Box(
    modifier = Modifier
        .fillMaxWidth()
        .background(MomProjThemeAccessor.warningContainer)
        .padding(16.dp)
) {
    Text(
        text = "Please review your information",
        color = MomProjThemeAccessor.onWarningContainer
    )
}

// Mom-Specific Button
Button(
    onClick = { },
    colors = ButtonDefaults.buttonColors(
        containerColor = MomProjThemeAccessor.momPink,
        contentColor = MomProjThemeAccessor.onMomPink
    )
) {
    Text("Mom Dashboard")
}

// Doctor-Specific Card
Card(
    colors = CardDefaults.cardColors(
        containerColor = MomProjThemeAccessor.doctorBlueContainer,
        contentColor = MomProjThemeAccessor.onDoctorBlueContainer
    )
) {
    Text("Doctor Profile")
}
```

---

## 📱 iOS Implementation

### **Using LocalizedColor Enum**

```swift
import Shared

struct SuccessAlert: View {
    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: "checkmark.circle.fill")
                .foregroundColor(LocalizedColor.success.resolveColor())
                .font(.system(size: 24))
            Text("Operation successful!")
                .foregroundColor(LocalizedColor.onSuccessContainer.resolveColor())
        }
        .padding()
        .background(LocalizedColor.successContainer.resolveColor())
        .cornerRadius(8)
    }
}
```

### **Common Patterns**

```swift
// Success Badge
Text("Success")
    .padding(.horizontal, 8)
    .padding(.vertical, 4)
    .background(LocalizedColor.successContainer.resolveColor())
    .foregroundColor(LocalizedColor.onSuccessContainer.resolveColor())
    .cornerRadius(4)

// Warning Banner
HStack {
    Image(systemName: "exclamationmark.triangle.fill")
        .foregroundColor(LocalizedColor.warning.resolveColor())
    Text("Please review your information")
        .foregroundColor(LocalizedColor.onWarningContainer.resolveColor())
}
.frame(maxWidth: .infinity)
.padding()
.background(LocalizedColor.warningContainer.resolveColor())
.cornerRadius(8)

// Mom-Specific Button
Button(action: {}) {
    Text("Mom Dashboard")
        .foregroundColor(LocalizedColor.onMomPink.resolveColor())
}
.buttonStyle(.borderedProminent)
.tint(LocalizedColor.momPink.resolveColor())

// Doctor-Specific Card
VStack {
    Text("Doctor Profile")
        .foregroundColor(LocalizedColor.onDoctorBlueContainer.resolveColor())
}
.padding()
.background(LocalizedColor.doctorBlueContainer.resolveColor())
.cornerRadius(12)
```

---

## ✅ Best Practices

### **DO:**

✅ Use `MomProjThemeAccessor` for static extended colors on Android
```kotlin
Card(colors = CardDefaults.cardColors(
    containerColor = MomProjThemeAccessor.successContainer
))
```

✅ Use `LocalizedColor.xxx.resolveColor()` for static extended colors on iOS
```swift
.background(LocalizedColor.successContainer.resolveColor())
```

✅ Use ViewModel → DeferredColor for dynamic/state-dependent colors
```kotlin
// ViewModel
val statusColor: DeferredColor = DeferredColor.resource(
    if (isSuccess) LocalizedColor.SUCCESS.key else LocalizedColor.ERROR.key
)
```

✅ Always use container/on-container pairs for proper contrast
```kotlin
containerColor = MomProjThemeAccessor.successContainer,
contentColor = MomProjThemeAccessor.onSuccessContainer
```

### **DON'T:**

❌ Don't hardcode color values
```kotlin
Text(color = Color(0xFF4CAF50)) // ❌ Bad
```

❌ Don't use DesignSystem (deprecated)
```kotlin
Icon(tint = DesignSystem.Colors.Success.resolve()) // ❌ Bad
```

❌ Don't call mappers directly in Views
```kotlin
Text(color = getAndroidColor(LocalizedColor.SUCCESS.key, colorScheme)) // ❌ Bad
```

---

## 🎨 Design System Integration

### **How It Works**

```
1. Design Tokens (design_tokens.json)
         ↓
2. Generated Enums (LocalizedColor.kt, LocalizedIcon.kt)
         ↓
3. Platform Implementations
    ├─ Android: MomProjThemeAccessor → ExtendedColorScheme → MomProjExtendedColors
    └─ iOS: LocalizedColor+Resolve.swift → SwiftUI Color
         ↓
4. Views access via:
    ├─ Android: MomProjThemeAccessor.success
    └─ iOS: LocalizedColor.success.resolveColor()
```

### **Synchronization**

All extended colors are synchronized across:
- `design_tokens.json` (source of truth)
- `LocalizedColor.kt` enum (shared)
- `MomProjExtendedColors.kt` (Android)
- `LocalizedColor+Resolve.swift` (iOS)
- `ThemeAccessor.kt` (Android wrapper)

**To update colors**: Modify `design_tokens.json` and regenerate using localization scripts.

---

## 📚 Reference

- **Android Theme**: `composeApp/.../theme/MomProjTheme.kt`
- **Android Accessor**: `composeApp/.../theme/ThemeAccessor.kt`
- **Android Colors**: `composeApp/.../theme/Color.kt`
- **iOS Extension**: `iosApp/.../extensions/LocalizedColor+Resolve.swift`
- **Shared Enum**: `shared/.../localization/LocalizedColor.kt`

---

## 🎯 Quick Decision Tree

```
Do you need a color?
    ↓
Is it an extended color (success, warning, momPink, etc.)?
    ├─ YES → Is it fixed/static?
    │   ├─ YES → Use MomProjThemeAccessor (Android) or LocalizedColor (iOS)
    │   └─ NO → Use ViewModel → DeferredColor → Resolve
    └─ NO → Is it Material Design 3 color (primary, secondary, surface, etc.)?
        └─ YES → Use MaterialTheme.colorScheme (Android) or standard SwiftUI colors
```

---

**Last Updated**: October 5, 2025  
**Maintainer**: MomProj Development Team
