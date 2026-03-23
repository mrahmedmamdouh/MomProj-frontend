# MomProj Material 3 Design System

**Last Updated**: October 2025 - Kotlin-First Enum Architecture Integration

This document explains how to use the Material 3 design system integrated with LocalizedColor/Icon enum architecture in the MomProj KMP application.

## Overview

The design system provides:
- **Unified Material 3 theme** with light/dark mode support
- **LocalizedColor enum integration** (88 colors from design_tokens.json)
- **LocalizedIcon enum integration** (105 icons from design_tokens.json)
- **Extended color palette** for app-specific needs (success, warning, info, neutral, momPink, doctorBlue)
- **Clean theme access** through `MomProjThemeAccessor` (for static extended colors) OR **LocalizedColor mappers** (for Material 3 integration)
- **Cross-platform consistency** (Android Material 3 + iOS SwiftUI Color)

## Usage

### 1. Basic Theme Setup

Wrap your app content with `MomProjTheme`:

```kotlin
@Composable
fun MyApp() {
    MomProjTheme {
        // Your app content here
        MyScreen()
    }
}
```

### 2. Using Colors

#### Option 1: Traditional MaterialTheme (verbose)
```kotlin
Card(
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )
)
```

#### Option 2: MomProjThemeAccessor (recommended)
```kotlin
Card(
    colors = CardDefaults.cardColors(
        containerColor = MomProjThemeAccessor.primaryContainer,
        contentColor = MomProjThemeAccessor.onPrimaryContainer
    )
)
```

### 3. Extended Colors

Use app-specific colors for semantic meaning:

```kotlin
// Success state
Box(
    modifier = Modifier.background(MomProjThemeAccessor.successContainer),
) {
    Text(
        text = "Success message",
        color = MomProjThemeAccessor.onSuccessContainer
    )
}

// Mom-specific branding
Card(
    colors = CardDefaults.cardColors(
        containerColor = MomProjThemeAccessor.momPinkContainer,
        contentColor = MomProjThemeAccessor.onMomPinkContainer
    )
) {
    // Mom-related content
}

// Doctor-specific branding
Card(
    colors = CardDefaults.cardColors(
        containerColor = MomProjThemeAccessor.doctorBlueContainer,
        contentColor = MomProjThemeAccessor.onDoctorBlueContainer
    )
) {
    // Doctor-related content
}
```

### 4. Icons

Use LocalizedIcon enum with mapper functions:

```kotlin
// Import required
import shared.localization.LocalizedIcon
import com.evelolvetech.momproj.shared.localization.getAndroidIconVector

// Navigation
Icon(
    imageVector = getAndroidIconVector(LocalizedIcon.HOME.key),
    contentDescription = "Home"
)

// Actions
IconButton(onClick = { /* logout */ }) {
    Icon(
        imageVector = getAndroidIconVector(LocalizedIcon.LOGOUT.key),
        contentDescription = "Logout"
    )
}

// Status indicators
Icon(
    imageVector = getAndroidIconVector(LocalizedIcon.ERROR.key),
    contentDescription = null,
    tint = MomProjThemeAccessor.error  // Extended color via theme accessor
)
```

**Note**: Icons use LocalizedIcon enum + getAndroidIconVector() mapper for Material Icons integration.

### 5. Typography

Access typography styles through the accessor:

```kotlin
Text(
    text = "Title",
    style = MomProjThemeAccessor.typography.headlineSmall,
    color = MomProjThemeAccessor.onSurface
)
```

## Available Colors

### Material 3 Standard Colors
- `primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`
- `secondary`, `onSecondary`, `secondaryContainer`, `onSecondaryContainer`
- `tertiary`, `onTertiary`, `tertiaryContainer`, `onTertiaryContainer`
- `error`, `onError`, `errorContainer`, `onErrorContainer`
- `background`, `onBackground`
- `surface`, `onSurface`, `surfaceVariant`, `onSurfaceVariant`
- `outline`, `outlineVariant`, `scrim`
- `inverseSurface`, `inverseOnSurface`, `inversePrimary`

### Extended Colors
- **Success**: `success`, `onSuccess`, `successContainer`, `onSuccessContainer`
- **Warning**: `warning`, `onWarning`, `warningContainer`, `onWarningContainer`
- **Info**: `info`, `onInfo`, `infoContainer`, `onInfoContainer`
- **Neutral**: `neutral`, `onNeutral`, `neutralContainer`, `onNeutralContainer`
- **Mom Branding**: `momPink`, `onMomPink`, `momPinkContainer`, `onMomPinkContainer`
- **Doctor Branding**: `doctorBlue`, `onDoctorBlue`, `doctorBlueContainer`, `onDoctorBlueContainer`

## Icon Categories

### Navigation
`home`, `store`, `cart`, `more`, `profile`, `back`, `forward`

### Actions
`add`, `edit`, `delete`, `close`, `menu`, `search`, `filter`, `sort`

### Authentication
`login`, `logout`, `lock`, `unlock`, `visibility`, `visibilityOff`

### Status & Feedback
`success`, `error`, `warning`, `info`, `loading`, `checkCircle`, `errorCircle`

### Medical & Healthcare
`medical`, `doctor`, `medication`, `heart`, `health`, `emergency`, `pregnancy`, `baby`

### Communication
`email`, `phone`, `call`, `videocall`, `message`, `chat`, `notification`

### Documents & Media
`document`, `upload`, `download`, `camera`, `gallery`, `image`, `pdf`

### E-commerce
`payment`, `creditCard`, `money`, `discount`, `favorite`, `addToCart`, `checkout`

### Settings
`settings`, `language`, `theme`, `privacy`, `about`, `help`, `support`

## File Structure

```
composeApp/src/androidMain/kotlin/com/evelolvetech/momproj/shared/theme/
├── MomProjTheme.kt          # Main theme composable
├── Color.kt                 # Material 3 color definitions
├── Typography.kt            # Typography definitions  
├── Icons.kt                 # Comprehensive icon library
├── ThemeAccessor.kt         # Clean API for accessing theme
└── examples/
    └── ThemeUsageExamples.kt # Usage examples
```

## Dynamic Colors

The theme supports Android 12+ dynamic colors:

```kotlin
MomProjTheme(
    dynamicColor = true  // Uses system colors on Android 12+
) {
    // Your content
}
```

## Dark Mode

Dark mode is automatically supported:

```kotlin
MomProjTheme(
    darkTheme = isSystemInDarkTheme()  // Follows system setting
) {
    // Your content
}
```

## Migration Guide

### From Old Design System (October 2025 Migration)

#### Before (OLD - DeferredColor/Icon approach):
```kotlin
// Old scattered approach with DeferredColor/Icon
import com.evelolvetech.momproj.shared.design.DesignSystem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning

Icon(
    imageVector = Icons.Default.Warning,
    tint = DesignSystem.Colors.MdThemeError.color()
)
```

#### After (CURRENT - LocalizedColor/Icon enum approach):
```kotlin
// Current approach: LocalizedIcon enum + mapper functions
import shared.localization.LocalizedIcon
import shared.localization.LocalizedColor
import com.evelolvetech.momproj.shared.localization.getAndroidIconVector
import com.evelolvetech.momproj.shared.localization.getAndroidColor
import androidx.compose.material3.MaterialTheme

val colorScheme = MaterialTheme.colorScheme

Icon(
    imageVector = getAndroidIconVector(LocalizedIcon.ERROR.key),  // LocalizedIcon enum
    tint = getAndroidColor(LocalizedColor.ERROR_SYSTEM_COLOR.key, colorScheme)  // LocalizedColor enum
)

// OR for static extended colors:
Icon(
    imageVector = getAndroidIconVector(LocalizedIcon.ERROR.key),
    tint = MomProjThemeAccessor.error  // Static extended color
)
```

### Component Updates

Update existing components to use LocalizedIcon/Color enum system:

```kotlin
// OLD: Direct Material Icons
Icon(
    imageVector = Icons.Default.Warning,
    tint = MaterialTheme.colorScheme.error
)

// CURRENT: LocalizedIcon enum with mapper
import shared.localization.LocalizedIcon
import com.evelolvetech.momproj.shared.localization.getAndroidIconVector

Icon(
    imageVector = getAndroidIconVector(LocalizedIcon.ERROR.key),  // Material Icons via mapper
    tint = MomProjThemeAccessor.error  // Extended color for consistency
)
```

**Architecture Notes**:
- **LocalizedIcon.ERROR** → `getAndroidIconVector()` → Material Icons `ImageVector`
- **LocalizedColor.ERROR_SYSTEM_COLOR** → `getAndroidColor()` → Material 3 Color with colorScheme integration
- **MomProjThemeAccessor** → Static extended colors (success, warning, info, momPink, doctorBlue)

## Best Practices

1. **Use LocalizedIcon enum + mappers** for Material Icons integration via `getAndroidIconVector(LocalizedIcon.XXX.key)`
2. **Use LocalizedColor enum + mappers** for Material 3 color integration via `getAndroidColor(LocalizedColor.XXX.key, colorScheme)`
3. **Use MomProjThemeAccessor** for static extended colors (success, warning, info, momPink, doctorBlue) when color doesn't depend on state
4. **Follow Material 3 patterns** for container/content color relationships
5. **Test in both light and dark modes** to ensure proper contrast
6. **Update design_tokens.json** when adding new colors/icons, then regenerate via Python scripts

## Benefits

- ✅ **Kotlin-First Architecture**: Single source of truth (LocalizedColor/Icon enums) for all platforms
- ✅ **Type Safety**: Compile-time validation prevents invalid color/icon references
- ✅ **Material 3 compliance** with proper colorScheme integration via mappers
- ✅ **Cross-platform consistency**: Android (Material Icons) + iOS (SF Symbols) from same enums
- ✅ **Auto-generated code**: Python scripts generate mappers/extensions from design_tokens.json
- ✅ **Extended colors**: App-specific semantic colors (success, warning, info, neutral, momPink, doctorBlue)
- ✅ **Performance**: No runtime color parsing, direct enum → platform value mapping
- ✅ **Enum counts**: 88 colors, 105 icons, 247+ strings

## Architecture Integration (October 2025)

### **Design Token Pipeline**
1. **Source**: design_tokens.json (master file with 88 colors, 105 icons)
2. **Generation**: Python scripts create LocalizedColor.kt and LocalizedIcon.kt enums
3. **Android Mappers**: AndroidColorMappers.kt (Material 3 integration), AndroidIconMappers.kt (Material Icons)
4. **iOS Extensions**: LocalizedColor+Resolve.swift, LocalizedIcon+Resolve.swift (SwiftUI Color, SF Symbols)

### **Usage Patterns**
- **Android**: `getAndroidColor(LocalizedColor.XXX.key, MaterialTheme.colorScheme)` + `getAndroidIconVector(LocalizedIcon.XXX.key)`
- **iOS**: `LocalizedColor.xxx.resolveColor()` + `LocalizedIcon.xxx.resolveSystemName()`
- **Static Extended**: `MomProjThemeAccessor.success` (when color doesn't change with state)

## Future Enhancements

- ✅ iOS SwiftUI theme system integration (COMPLETED October 2025 - LocalizedColor+Resolve.swift)
- Additional semantic color variants (add to design_tokens.json + regenerate)
- Custom typography scales
- Accessibility contrast helpers
- Theme animation utilities