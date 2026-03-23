---
applyTo: "**/*.{kt,swift}"
---

# 🚀 Theme System Migration - Quick Commands

**Date**: October 5, 2025

## Step 1: Find All Deprecated Usage

### **Find Direct DesignSystem Usage**
```bash
cd /Users/yehia/AndroidStudioProjects/MomProjKmp

# Find all DesignSystem.Colors usage
grep -r "DesignSystem\.Colors" composeApp/src --include="*.kt" -n

# Find all DesignSystem.Icons usage
grep -r "DesignSystem\.Icons" composeApp/src --include="*.kt" -n
```

### **Find Direct MomProjThemeAccessor Usage**
```bash
# Find all direct accessor usage (excluding definition file)
grep -r "MomProjThemeAccessor\." composeApp/src --include="*.kt" -n | grep -v "ThemeAccessor.kt"
```

### **Find Hardcoded Colors**
```bash
# Find all hardcoded hex colors
grep -r "Color(0x" composeApp/src --include="*.kt" -n

# Find all hardcoded Color("#...") patterns
grep -r 'Color("#' composeApp/src --include="*.kt" -n
```

---

## Step 2: Count Occurrences

### **How Many Files Need Updates?**
```bash
# Count DesignSystem usage
echo "DesignSystem.Colors: $(grep -r "DesignSystem\.Colors" composeApp/src --include="*.kt" | wc -l) occurrences"
echo "DesignSystem.Icons: $(grep -r "DesignSystem\.Icons" composeApp/src --include="*.kt" | wc -l) occurrences"

# Count MomProjThemeAccessor usage
echo "MomProjThemeAccessor: $(grep -r "MomProjThemeAccessor\." composeApp/src --include="*.kt" | grep -v "ThemeAccessor.kt" | wc -l) occurrences"

# Count hardcoded colors
echo "Hardcoded Color(0x: $(grep -r "Color(0x" composeApp/src --include="*.kt" | wc -l) occurrences"
echo "Hardcoded Color(\"#: $(grep -r 'Color("#' composeApp/src --include="*.kt" | wc -l) occurrences"
```

---

## Step 3: Check iOS Usage

### **Find iOS Direct Color Usage**
```bash
# Find hardcoded Color() in Swift
grep -r 'Color("#' iosApp/iosApp --include="*.swift" -n | grep -v "LocalizedColor+Resolve.swift"

# Find direct hex colors
grep -r "Color(UIColor" iosApp/iosApp --include="*.swift" -n | grep -v "LocalizedColor+Resolve.swift"
```

---

## Step 4: Verify Mapper Files Exist

### **Check Android Mappers**
```bash
ls -lh composeApp/src/androidMain/kotlin/com/evelolvetech/momproj/shared/localization/AndroidColorMappers.kt
ls -lh composeApp/src/androidMain/kotlin/com/evelolvetech/momproj/shared/localization/AndroidIconMappers.kt
```

### **Check iOS Extensions**
```bash
ls -lh iosApp/iosApp/shared/extensions/LocalizedColor+Resolve.swift
ls -lh iosApp/iosApp/shared/extensions/LocalizedIcon+Resolve.swift
```

### **Verify All Colors/Icons Mapped**
```bash
# Count LocalizedColor enum cases
echo "LocalizedColor enum cases: $(grep -c "case " iosApp/iosApp/shared/extensions/LocalizedColor+Resolve.swift)"

# Count LocalizedIcon enum cases
echo "LocalizedIcon enum cases: $(grep -c "case " iosApp/iosApp/shared/extensions/LocalizedIcon+Resolve.swift)"
```

---

## Step 5: Find Files to Delete

### **Locate DesignSystem.kt**
```bash
find shared/src/commonMain/kotlin -name "DesignSystem.kt"
```

### **Locate Example Files**
```bash
# Find example files that might use old patterns
find composeApp/src -name "*Example*.kt"
find composeApp/src -name "*Demo*.kt"
find composeApp/src -name "*Sample*.kt"
```

---

## Step 6: Understanding the Deferred* Pattern

### **🎯 Architecture: ViewModel → Deferred* → Resolve**

```
ViewModel (Shared Module)
    ↓
Defines colors/icons as DeferredColor/DeferredIcon
    ↓
Passes to View via UiState
    ↓
View (Platform-Specific)
    ↓
Resolves using extension functions:
  - Android: .resolve(MaterialTheme.colorScheme)
  - iOS: .resolveColor()
    ↓
Platform-Native Color/Icon
```

### **Why Deferred* Types?**

1. **Platform-Agnostic ViewModels**: ViewModels don't depend on Compose or SwiftUI
2. **Testable**: Can test ViewModel without UI framework dependencies
3. **Type-Safe**: Prevents direct color/icon access in shared code
4. **Reusable**: Same UiState works for Android and iOS
5. **Separation of Concerns**: ViewModel decides semantic colors, View resolves to platform colors

### **Deferred Types Explained**

#### **DeferredColor**
```kotlin
sealed class DeferredColor {
    data class Resource(val name: String) : DeferredColor()  // Uses LocalizedColor enum
    data class Hex(val value: String) : DeferredColor()      // Direct hex color
    data class ARGB(val alpha: Int, val red: Int, val green: Int, val blue: Int) : DeferredColor()
}

// Usage in ViewModel
val successColor = DeferredColor.resource(LocalizedColor.SUCCESS.key)
val customColor = DeferredColor.hex("#4CAF50")
```

#### **DeferredIcon**
```kotlin
sealed class DeferredIcon {
    data class Resource(val name: String) : DeferredIcon()  // Uses LocalizedIcon enum
    data object SystemIcon : DeferredIcon()                 // Fallback system icon
}

// Usage in ViewModel
val successIcon = DeferredIcon.resource(LocalizedIcon.SUCCESS.key)
```

#### **DeferredText**
```kotlin
sealed class DeferredText {
    data class Resource(val key: String) : DeferredText()   // Uses LocalizedString enum
    data class Text(val value: String) : DeferredText()     // Direct text
}

// Usage in ViewModel
val message = DeferredText.resource(LocalizedString.SUCCESS_MESSAGE.key)
val dynamicMessage = DeferredText.text("Custom message")
```

---

## Step 7: Migration Pattern Examples

### **Android: Before → After**

**📌 KEY PRINCIPLE**: Colors/Icons should be **defined in ViewModel** as DeferredColor/DeferredIcon, then **resolved in View** using extension functions.

#### **Pattern 1: DesignSystem.Colors in View**
```kotlin
// ❌ BEFORE - Direct usage in View
import com.evelolvetech.momproj.shared.design.DesignSystem

@Composable
fun MyScreen() {
    Icon(tint = DesignSystem.Colors.Success.resolve())
}

// ✅ AFTER - ViewModel provides DeferredColor, View resolves

// ViewModel
data class MyUiState(
    val iconColor: DeferredColor = DeferredColor.resource(LocalizedColor.SUCCESS.key)
) : UiState()

// View
import com.evelolvetech.momproj.shared.extensions.resolve
import androidx.compose.material3.MaterialTheme

@Composable
fun MyScreen(viewModel: MyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Icon(tint = uiState.iconColor.resolve(MaterialTheme.colorScheme))
}
```

#### **Pattern 2: MomProjThemeAccessor in View**
```kotlin
// ❌ BEFORE - Direct accessor in View
import com.evelolvetech.momproj.shared.theme.MomProjThemeAccessor

@Composable
fun MyScreen() {
    Text(color = MomProjThemeAccessor.success)
}

// ✅ AFTER - ViewModel provides DeferredColor, View resolves

// ViewModel
data class MyUiState(
    val textColor: DeferredColor = DeferredColor.resource(LocalizedColor.SUCCESS.key)
) : UiState()

// View
import com.evelolvetech.momproj.shared.extensions.resolve
import androidx.compose.material3.MaterialTheme

@Composable
fun MyScreen(viewModel: MyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Text(color = uiState.textColor.resolve(MaterialTheme.colorScheme))
}
```

#### **Pattern 3: Hardcoded Colors in View**
```kotlin
// ❌ BEFORE - Hardcoded color in View
@Composable
fun MyScreen() {
    Text(color = Color(0xFF4CAF50))
}

// ✅ AFTER - ViewModel provides DeferredColor, View resolves

// ViewModel
data class MyUiState(
    val textColor: DeferredColor = DeferredColor.resource(LocalizedColor.SUCCESS.key)
) : UiState()

// View
import com.evelolvetech.momproj.shared.extensions.resolve
import androidx.compose.material3.MaterialTheme

@Composable
fun MyScreen(viewModel: MyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Text(color = uiState.textColor.resolve(MaterialTheme.colorScheme))
}
```

#### **🎯 Real Example: GlobalErrorBottomSheet**
```kotlin
// ViewModel (Shared Module)
data class GlobalErrorUiState(
    val icon: DeferredIcon = DeferredIcon.resource(LocalizedIcon.ERROR.key),
    val iconColor: DeferredColor = DeferredColor.resource(LocalizedColor.ERROR_SYSTEM_COLOR.key),
    val title: DeferredText = DeferredText.text(""),
    val message: DeferredText = DeferredText.text("")
) : UiState()

// View (Compose)
@Composable
fun GlobalErrorBottomSheet(viewModel: GlobalErrorViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Icon(
        imageVector = uiState.icon.resolve(),
        tint = uiState.iconColor.resolve(MaterialTheme.colorScheme)
    )
    
    Text(
        text = uiState.title.resolve(),
        color = uiState.iconColor.resolve(MaterialTheme.colorScheme)
    )
}
```

### **iOS: Before → After**

#### **Pattern 1: Hardcoded Colors**
```swift
// ❌ BEFORE
Text("Success").foregroundColor(Color("#4CAF50"))

// ✅ AFTER
import Shared

Text("Success").foregroundColor(LocalizedColor.success.resolveColor())
```

#### **Pattern 2: Direct UIColor**
```swift
// ❌ BEFORE
Text("Success").foregroundColor(Color(UIColor(red: 0x4C/255, green: 0xAF/255, blue: 0x50/255, alpha: 1.0)))

// ✅ AFTER
import Shared

Text("Success").foregroundColor(LocalizedColor.success.resolveColor())
```

---

## Step 8: Batch Replace (Use Carefully!)

### **⚠️ WARNING: Review changes before committing!**

These commands use `sed` for batch replacement. **Always review changes manually** before committing!

### **Replace DesignSystem.Colors (macOS)**
```bash
# Find all files with DesignSystem.Colors
files=$(grep -r "DesignSystem\.Colors" composeApp/src --include="*.kt" -l)

# Review files first
echo "Files to update:"
echo "$files"

# Manual review recommended - sed can break code!
# Better to use IDE's "Find and Replace" feature
```

### **Better Approach: Use IDE**
1. Open Android Studio
2. Press `Cmd+Shift+R` (Find and Replace in Files)
3. Search: `DesignSystem.Colors.(\w+).resolve\(\)`
4. Replace: `getAndroidColor(LocalizedColor.$1.key, colorScheme)`
5. Enable "Regex" option
6. Review each match before replacing

---

## Step 9: Verify Migration

### **Check No Deprecated Usage Remains**
```bash
# Should return 0 results
grep -r "DesignSystem\.Colors" composeApp/src --include="*.kt" | wc -l
grep -r "DesignSystem\.Icons" composeApp/src --include="*.kt" | wc -l

# Should only show ThemeAccessor.kt definition
grep -r "MomProjThemeAccessor\." composeApp/src --include="*.kt" | grep -v "ThemeAccessor.kt" | wc -l
```

### **Verify All Imports Added**
```bash
# Check files have required imports
grep -r "getAndroidColor" composeApp/src --include="*.kt" -l | while read file; do
  if ! grep -q "import com.evelolvetech.momproj.shared.localization.getAndroidColor" "$file"; then
    echo "Missing import in: $file"
  fi
done
```

---

## Step 10: Build and Test

### **Clean Build**
```bash
cd /Users/yehia/AndroidStudioProjects/MomProjKmp

# Clean previous build
./gradlew clean

# Build Android
./gradlew :composeApp:assembleDebug

# Build iOS framework
./gradlew :shared:compileKotlinIosSimulatorArm64
```

### **Run Tests**
```bash
# Run all tests
./gradlew test

# Run Android tests
./gradlew :composeApp:testDebugUnitTest

# Run shared tests
./gradlew :shared:test
```

---

## Step 11: Delete Deprecated Files

### **Remove DesignSystem.kt**
```bash
# Find it first
find shared/src/commonMain/kotlin -name "DesignSystem.kt"

# Delete it (after verifying no more usage)
find shared/src/commonMain/kotlin -name "DesignSystem.kt" -delete
```

### **Remove Example Files (if they exist)**
```bash
# Find example files
find composeApp/src -name "*Example*.kt"
find composeApp/src -name "IntegratedDesignSystemExample.kt"
find composeApp/src -name "ThemeUsageExamples.kt"

# Review and delete manually (safer)
```

---

## 📊 Migration Progress Tracker

Create a file to track progress:

```bash
cat > /Users/yehia/AndroidStudioProjects/MomProjKmp/THEME_MIGRATION_PROGRESS.md << 'EOF'
# Theme Migration Progress

## Phase 1: Analysis ✅
- [x] Discovered existing mapper architecture
- [x] Verified all 88 colors mapped (Android)
- [x] Verified all 105 icons mapped (Android)
- [x] Verified all 88 colors mapped (iOS)
- [x] Verified all 105 icons mapped (iOS)

## Phase 2: Android Migration 🔄
- [ ] Found all DesignSystem usage: ___ occurrences
- [ ] Found all MomProjThemeAccessor usage: ___ occurrences  
- [ ] Found all hardcoded colors: ___ occurrences
- [ ] Replaced with mapper pattern: ___/%
- [ ] Build successful
- [ ] Tests passing

## Phase 3: iOS Migration 🔄
- [ ] Found all hardcoded colors: ___ occurrences
- [ ] Replaced with extension pattern: ___/%
- [ ] Build successful
- [ ] Tests passing

## Phase 4: Cleanup 🔄
- [ ] Deleted DesignSystem.kt
- [ ] Deleted example files
- [ ] Updated documentation
- [ ] Final build successful

## Phase 5: Verification ✅
- [ ] No deprecated usage remaining
- [ ] All imports correct
- [ ] All tests passing
- [ ] UI looks identical
- [ ] Dark mode working
EOF
```

---

**Last Updated**: October 5, 2025  
**Next Step**: Run analysis commands to count occurrences
