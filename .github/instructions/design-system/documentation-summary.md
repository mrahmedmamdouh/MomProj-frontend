---
applyTo: "**/*.md"
---

# 📋 Documentation Update Summary - Extended Colors Usage

**Date**: October 5, 2025  
**Context**: Clarifying MomProjThemeAccessor usage for static extended colors

---

## ✅ What Was Updated

### **1. theme-architecture.instructions.md** ✅
- **Added section**: "Static Extended Colors - Special Case"
- **Clarified**: When to use MomProjThemeAccessor directly vs ViewModel pattern
- **Added**: Cross-platform extended colors reference table (Android ↔ iOS)
- **Key Message**: Extended colors (success, warning, momPink, etc.) can be accessed via `MomProjThemeAccessor` for STATIC usage

### **2. theme-system-unification.instructions.md** ✅
- **Updated**: "What NOT to Use" section - removed MomProjThemeAccessor from deprecated list
- **Clarified**: MomProjThemeAccessor is OK for static extended colors
- **Added**: Extended colors list (success, warning, info, neutral, momPink, doctorBlue)
- **Updated**: "What TO Use" section with Pattern 1 (Dynamic) and Pattern 2 (Static)

### **3. extended-colors.instructions.md** ✅ (NEW FILE)
- **Complete guide** for extended colors usage
- **Reference table** with all extended colors and their hex values
- **Android examples** using MomProjThemeAccessor
- **iOS examples** using LocalizedColor enum
- **Best practices** and decision tree
- **Design system integration** explanation

---

## 🎯 Key Concepts Clarified

### **Extended Colors Definition**
Extended colors are **app-specific semantic colors** that are NOT part of Material Design 3:
- `success`, `successContainer`, `onSuccess`, `onSuccessContainer`
- `warning`, `warningContainer`, `onWarning`, `onWarningContainer`
- `info`, `infoContainer`, `onInfo`, `onInfoContainer`
- `neutral`, `neutralContainer`, `onNeutral`, `onNeutralContainer`
- `momPink`, `momPinkContainer`, `onMomPink`, `onMomPinkContainer`
- `doctorBlue`, `doctorBlueContainer`, `onDoctorBlue`, `onDoctorBlueContainer`

### **Two Valid Usage Patterns**

#### **Pattern 1: Dynamic Colors (ViewModel → DeferredColor → Resolve)**
**Use when**: Color depends on application state or business logic

**Android:**
```kotlin
// ViewModel
data class MyUiState(
    val color: DeferredColor = DeferredColor.resource(LocalizedColor.SUCCESS.key)
)

// View
val uiState by viewModel.uiState.collectAsStateWithLifecycle()
Text(color = uiState.color.resolve(MaterialTheme.colorScheme))
```

**iOS:**
```swift
// View
Text("Hello")
    .foregroundColor(viewModel.uiState.color.resolveColor())
```

---

#### **Pattern 2: Static Colors (MomProjThemeAccessor / LocalizedColor)**
**Use when**: Color is FIXED and never changes

**Android:**
```kotlin
Card(
    colors = CardDefaults.cardColors(
        containerColor = MomProjThemeAccessor.successContainer,
        contentColor = MomProjThemeAccessor.onSuccessContainer
    )
)
```

**iOS:**
```swift
HStack {
    Text("Success")
        .foregroundColor(LocalizedColor.onSuccessContainer.resolveColor())
}
.background(LocalizedColor.successContainer.resolveColor())
```

---

## 🌍 Cross-Platform Consistency

### **Android - MomProjThemeAccessor**
Provides access to `ExtendedColorScheme` which contains:
```kotlin
object MomProjThemeAccessor {
    val success @Composable get() = extendedColorScheme().success
    val successContainer @Composable get() = extendedColorScheme().successContainer
    val warning @Composable get() = extendedColorScheme().warning
    // ... etc
}
```

Backed by:
```kotlin
object MomProjExtendedColors {
    val success = Color(0xFF4CAF50)
    val successContainer = Color(0xFFC8E6C9)
    val warning = Color(0xFFFF9800)
    // ... etc
}
```

### **iOS - LocalizedColor Enum**
Provides equivalent resolution:
```swift
extension LocalizedColor {
    func resolveColor() -> Color {
        switch self {
        case .success: return Color("#4CAF50")
        case .successContainer: return Color("#C8E6C9")
        case .warning: return Color("#FF9800")
        // ... etc
        }
    }
}
```

### **Identical Values**
Both platforms use **identical hex values** for all extended colors, ensuring perfect visual consistency.

---

## 📚 Documentation Files

| File | Purpose | Status |
|------|---------|--------|
| `theme-architecture.instructions.md` | Overall theme system architecture | ✅ Updated |
| `theme-system-unification.instructions.md` | Complete migration plan | ✅ Updated |
| `theme-migration.instructions.md` | Executable migration commands | ✅ Existing |
| `extended-colors.instructions.md` | Extended colors usage guide | ✅ NEW |

---

## 🎓 Learning Resources

### **For Android Developers:**
1. Read `extended-colors.instructions.md` for complete guide
2. See Android examples in "Common Patterns" section
3. Reference `MomProjThemeAccessor` for available colors
4. Use Pattern 1 for dynamic, Pattern 2 for static colors

### **For iOS Developers:**
1. Read `extended-colors.instructions.md` for complete guide
2. See iOS examples in "Common Patterns" section
3. Reference `LocalizedColor+Resolve.swift` for available colors
4. Use Pattern 1 for dynamic, Pattern 2 for static colors

### **For Both:**
- **Decision Tree**: Use the quick decision tree in `extended-colors.instructions.md`
- **Cross-Platform Table**: Reference the color mapping table for consistency
- **Best Practices**: Follow DO/DON'T guidelines

---

## ✅ What to Remember

### **For Dynamic/State-Dependent Colors:**
✅ Use ViewModel → DeferredColor → Resolve pattern
✅ ViewModel decides the color based on business logic
✅ View just resolves what ViewModel provides

### **For Static/Fixed Extended Colors:**
✅ Use `MomProjThemeAccessor.xxx` on Android
✅ Use `LocalizedColor.xxx.resolveColor()` on iOS
✅ Perfect for component defaults and fixed UI elements

### **Cross-Platform Consistency:**
✅ All extended colors have identical hex values
✅ Use container/on-container pairs for proper contrast
✅ Colors are synchronized via `design_tokens.json`

---

## 🚀 Next Steps

1. **Read** `extended-colors.instructions.md` for comprehensive examples
2. **Choose Pattern** using the decision tree
3. **Follow Examples** matching your use case
4. **Test** on both platforms

---

**Summary**: MomProjThemeAccessor and LocalizedColor enum are the CORRECT way to access static extended colors on Android and iOS respectively. The ViewModel → DeferredColor → Resolve pattern remains the correct approach for dynamic/state-dependent colors.

**Key Principle**: Choose the pattern based on whether the color is static (fixed) or dynamic (depends on state/logic).
