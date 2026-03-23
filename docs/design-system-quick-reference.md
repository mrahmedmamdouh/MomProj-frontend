# 🎨 Design System Quick Reference Guide

**Last Updated**: October 2025 - Kotlin-First Enum Architecture

## 📋 **Usage Patterns**

### **🤖 Android (Kotlin + Compose)**
```kotlin
// Import LocalizedColor/Icon enums and mappers
import shared.localization.LocalizedColor
import shared.localization.LocalizedIcon
import com.evelolvetech.momproj.shared.localization.getAndroidColor
import com.evelolvetech.momproj.shared.localization.getAndroidIconVector
import androidx.compose.material3.MaterialTheme

// Use colors with Material 3 integration (via mappers)
val colorScheme = MaterialTheme.colorScheme
Card(
    colors = CardDefaults.cardColors(
        containerColor = getAndroidColor(LocalizedColor.MOM_PINK_CONTAINER.key, colorScheme),
        contentColor = getAndroidColor(LocalizedColor.ON_MOM_PINK_CONTAINER.key, colorScheme)
    )
) {
    // Use icons with Material Icons (via mappers)
    Icon(
        imageVector = getAndroidIconVector(LocalizedIcon.PREGNANCY.key),
        contentDescription = "Pregnancy",
        tint = getAndroidColor(LocalizedColor.MOM_PINK.key, colorScheme)
    )
}
```

### **🍎 iOS (Swift + SwiftUI)**
```swift
// Import the shared module
import Shared

// Use colors with SwiftUI Color (via LocalizedColor enum)
RoundedRectangle(cornerRadius: 12)
    .fill(LocalizedColor.momPinkContainer.resolveColor())
    .overlay(
        // Use icons with SF Symbols (via LocalizedIcon enum)
        Image(systemName: LocalizedIcon.pregnancy.resolveSystemName())
            .foregroundColor(LocalizedColor.onMomPinkContainer.resolveColor())
    )
```

## 🎯 **Available Design Tokens**

### **🌈 Color Categories (88 Total)**
- **Material 3 Theme**: 46 colors (Primary, Secondary, Tertiary, Error, Surface, etc.)
- **Extended Semantic**: 16 colors (Success, Warning, Info, Neutral + containers)
- **Brand Colors**: 8 colors (MomPink, DoctorBlue + containers)
- **Error Categories**: 8 colors (System, Auth, User, Validation, E-commerce, etc.)

### **🔮 Icon Categories (105 Total)**
- **Navigation** (8): home, store, cart, profile, more, back, forward, search
- **Actions** (12): add, edit, delete, close, menu, filter, sort, expand, etc.
- **Authentication** (8): login, logout, lock, unlock, visibility, security, etc.
- **Medical** (10): doctor, medication, heart, health, emergency, pregnancy, baby
- **Communication** (8): email, phone, call, videocall, message, chat, notification
- **Documents** (10): document, upload, download, attachment, pdf, image, camera
- **E-commerce** (8): payment, credit_card, money, discount, favorite, add_to_cart
- **Status** (8): error, warning, info, success, loading, check_circle, etc.
- **Settings** (8): settings, language, theme, privacy, about, help, support
- **System** (8): wifi, sync, offline, online, update, star, thumb_up, etc.
- **Error Types** (8): system_error, auth_error, user_error, validation_error, etc.

## 🛠️ **Quick Development Workflow**

### **1. Adding New Design Tokens**
```bash
# Edit the master design file
vim design_tokens.json

# Add your new color/icon
{
  "colors": {
    "my_new_color": "#FF5722"
  },
  "icons": {
    "my_new_icon": "star"
  }
}

# Regenerate all platform code (Python scripts auto-generate enums + mappers)
cd localization/scripts
python3 generate_complete_localized_resources.py

# New tokens are now available:
# - LocalizedColor.MY_NEW_COLOR enum case
# - LocalizedIcon.MY_NEW_ICON enum case
# - Android: getAndroidColor(LocalizedColor.MY_NEW_COLOR.key, colorScheme)
# - iOS: LocalizedColor.myNewColor.resolveColor()
```

### **2. Using in Code**
```kotlin
// Android - Use mapper functions
val colorScheme = MaterialTheme.colorScheme
val color = getAndroidColor(LocalizedColor.MY_NEW_COLOR.key, colorScheme)
val icon = getAndroidIconVector(LocalizedIcon.MY_NEW_ICON.key)
```

```swift
// iOS - Use enum extension methods
let color = LocalizedColor.myNewColor.resolveColor()
let icon = LocalizedIcon.myNewIcon.resolveSystemName()
```

### **3. Generation System**
- **Source Files**: `design_tokens.json` (icons/colors), `strings_master.csv` (247+ strings)
- **Python Scripts**: Auto-generate platform-specific files at build time
- **Android Output**: LocalizedStringResources.kt, AndroidColorMappers.kt, AndroidIconMappers.kt
- **iOS Output**: LocalizationUtils.swift, LocalizedColor+Resolve.swift, LocalizedIcon+Resolve.swift

## 🎨 **Color Usage Examples**

### **Brand Colors**
```kotlin
// Android - Mom-specific branding
val colorScheme = MaterialTheme.colorScheme
val momPink = getAndroidColor(LocalizedColor.MOM_PINK.key, colorScheme)         // #E91E63
val onMomPink = getAndroidColor(LocalizedColor.ON_MOM_PINK.key, colorScheme)    // #FFFFFF

// Android - Doctor-specific branding  
val doctorBlue = getAndroidColor(LocalizedColor.DOCTOR_BLUE.key, colorScheme)      // #2196F3
val onDoctorBlue = getAndroidColor(LocalizedColor.ON_DOCTOR_BLUE.key, colorScheme) // #FFFFFF
```

```swift
// iOS - Mom-specific branding
let momPink = LocalizedColor.momPink.resolveColor()         // #E91E63
let onMomPink = LocalizedColor.onMomPink.resolveColor()     // #FFFFFF

// iOS - Doctor-specific branding
let doctorBlue = LocalizedColor.doctorBlue.resolveColor()      // #2196F3
let onDoctorBlue = LocalizedColor.onDoctorBlue.resolveColor()  // #FFFFFF
```

### **Semantic Colors**
```kotlin
// Android - Status colors
val success = getAndroidColor(LocalizedColor.SUCCESS.key, colorScheme)         // #4CAF50
val warning = getAndroidColor(LocalizedColor.WARNING.key, colorScheme)         // #FF9800
val info = getAndroidColor(LocalizedColor.INFO.key, colorScheme)               // #2196F3
val error = getAndroidColor(LocalizedColor.ERROR_SYSTEM_COLOR.key, colorScheme) // #F44336
```

```swift
// iOS - Status colors
let success = LocalizedColor.success.resolveColor()         // #4CAF50
let warning = LocalizedColor.warning.resolveColor()         // #FF9800
let info = LocalizedColor.info.resolveColor()               // #2196F3
let error = LocalizedColor.errorSystemColor.resolveColor()  // #F44336
```

## 🔮 **Icon Usage Examples**

### **Navigation Icons**
```kotlin
// Android - Main navigation
val home = getAndroidIconVector(LocalizedIcon.HOME.key)       // Material Icons: Icons.Default.Home
val store = getAndroidIconVector(LocalizedIcon.STORE.key)     // Material Icons: Icons.Default.Store
val cart = getAndroidIconVector(LocalizedIcon.CART.key)       // Material Icons: Icons.Default.ShoppingCart
val profile = getAndroidIconVector(LocalizedIcon.PROFILE.key) // Material Icons: Icons.Default.Person
```

```swift
// iOS - Main navigation
let home = LocalizedIcon.home.resolveSystemName()       // SF Symbols: "house"
let store = LocalizedIcon.store.resolveSystemName()     // SF Symbols: "storefront"
let cart = LocalizedIcon.cart.resolveSystemName()       // SF Symbols: "cart"
let profile = LocalizedIcon.profile.resolveSystemName() // SF Symbols: "person"
```

### **Medical Icons**
```kotlin
// Android - Healthcare-specific
val doctor = getAndroidIconVector(LocalizedIcon.DOCTOR.key)       // Material Icons
val pregnancy = getAndroidIconVector(LocalizedIcon.PREGNANCY.key) // Material Icons
val heart = getAndroidIconVector(LocalizedIcon.HEART.key)         // Material Icons: Icons.Default.Favorite
```

```swift
// iOS - Healthcare-specific
let doctor = LocalizedIcon.doctor.resolveSystemName()       // SF Symbols: "stethoscope"
let pregnancy = LocalizedIcon.pregnancy.resolveSystemName() // SF Symbols: "figure.stand"
let heart = LocalizedIcon.heart.resolveSystemName()         // SF Symbols: "heart.fill"
```

### **Status Icons**
```kotlin
// Android - Status indicators
val success = getAndroidIconVector(LocalizedIcon.SUCCESS.key)    // ✓ Icons.Default.Check
val warning = getAndroidIconVector(LocalizedIcon.WARNING.key)    // ⚠ Icons.Default.Warning
val error = getAndroidIconVector(LocalizedIcon.ERROR.key)        // ✗ Icons.Default.Error
val info = getAndroidIconVector(LocalizedIcon.INFO.key)          // ℹ Icons.Default.Info
```

```swift
// iOS - Status indicators
let success = LocalizedIcon.success.resolveSystemName()    // ✓ "checkmark.circle"
let warning = LocalizedIcon.warning.resolveSystemName()    // ⚠ "exclamationmark.triangle"
let error = LocalizedIcon.error.resolveSystemName()        // ✗ "xmark.circle"
let info = LocalizedIcon.info.resolveSystemName()          // ℹ "info.circle"
```

## 📱 **Platform-Specific Mappings**

### **Kotlin-First Architecture (October 2025)**
- **Shared Source**: LocalizedColor enum (88 colors), LocalizedIcon enum (105 icons)
- **Generated from**: `design_tokens.json` via Python scripts
- **Android**: Mapper functions (getAndroidColor, getAndroidIconVector) → Material 3 + Material Icons
- **iOS**: Extension methods (resolveColor, resolveSystemName) → SwiftUI Color + SF Symbols

### **Color Resolution Pipeline**
- **Android**: LocalizedColor.XXX.key → getAndroidColor() → Material 3 colorScheme integration → androidx.compose.ui.graphics.Color
- **iOS**: LocalizedColor.xxx → .resolveColor() → SwiftUI.Color (hex-based)

### **Icon Resolution Pipeline**
- **Android**: LocalizedIcon.XXX.key → getAndroidIconVector() → Material Icons ImageVector
- **iOS**: LocalizedIcon.xxx → .resolveSystemName() → SF Symbols String (system name)

### **Examples**
| LocalizedIcon Enum | Android Output (Material Icons) | iOS Output (SF Symbols) |
|--------------------|--------------------------------|-------------------------|
| `HOME` | `Icons.Default.Home` | `"house"` |
| `DOCTOR` | `Icons.Default.LocalHospital` | `"stethoscope"` |
| `PREGNANCY` | `Icons.Default.PregnantWoman` | `"figure.stand"` |
| `HEART` | `Icons.Default.Favorite` | `"heart.fill"` |

## 🚀 **Performance Notes**

- **Compile-Time Generation**: All enums and mappers generated before build
- **No Runtime Overhead**: Direct enum → platform value mapping, no string parsing
- **Type Safety**: Kotlin enum system prevents typos and invalid token references
- **Platform Optimization**: Uses native Material 3 colorScheme and SF Symbols systems
- **Build Integration**: Python scripts run automatically during build process

## 🎯 **Best Practices**

1. **Use LocalizedColor/Icon enums**: Never hardcode colors, icons, or strings
2. **Test on both platforms**: Verify visual consistency after design_tokens.json changes
3. **Use semantic names**: Prefer `SUCCESS` over `GREEN`, `WARNING` over `ORANGE` (enum naming)
4. **Follow platform conventions**: Let mappers/extensions handle platform-specific implementations
5. **Update JSON first**: Always edit `design_tokens.json`, then run generation scripts
6. **Check enum counts**: 247+ strings, 105+ icons, 88+ colors (verify after regeneration)