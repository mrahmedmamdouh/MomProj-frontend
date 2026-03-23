---
applyTo: "**/*.{kt,swift}"
---

# MomProj Material 3 Design System

This document explains how to use the consolidated Material 3 design system in the MomProj KMP application.

## Overview

The design system provides:
- **Unified Material 3 theme** with light/dark mode support
- **Extended color palette** for app-specific needs
- **Comprehensive icon library** with semantic naming
- **Clean theme access** through `MomProjThemeAccessor`
- **Cross-platform consistency** (Android focus, future iOS support)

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

Use semantic icon names from the icon library:

```kotlin
// Navigation
Icon(
    imageVector = MomProjThemeAccessor.icons.home,
    contentDescription = "Home"
)

// Actions
IconButton(onClick = { /* logout */ }) {
    Icon(
        imageVector = MomProjThemeAccessor.icons.logout,
        contentDescription = "Logout"
    )
}

// Status indicators
Icon(
    imageVector = MomProjThemeAccessor.icons.error,
    contentDescription = null,
    tint = MomProjThemeAccessor.error
)
```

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

### From Old Design System

#### Before:
```kotlin
// Old scattered approach
import com.evelolvetech.momproj.shared.design.DesignSystem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning

Icon(
    imageVector = Icons.Default.Warning,
    tint = DesignSystem.Colors.MdThemeError.color()
)
```

#### After:
```kotlin
// New consolidated approach
import com.evelolvetech.momproj.shared.theme.MomProjThemeAccessor

Icon(
    imageVector = MomProjThemeAccessor.icons.error,
    tint = MomProjThemeAccessor.error
)
```

### Component Updates

Update existing components to use the new theme system:

```kotlin
// OLD: GlobalErrorBottomSheet
Icon(
    imageVector = Icons.Default.Warning,
    tint = MaterialTheme.colorScheme.error
)

// NEW: GlobalErrorBottomSheet  
Icon(
    imageVector = MomProjThemeAccessor.icons.error,
    tint = MomProjThemeAccessor.error
)
```

## Best Practices

1. **Always use `MomProjThemeAccessor`** for cleaner, more readable code
2. **Use semantic color names** (success, warning, etc.) instead of generic colors
3. **Use semantic icon names** (error, home, etc.) instead of generic Material icons
4. **Follow Material 3 patterns** for container/content color relationships
5. **Use extended colors** for app-specific branding and states
6. **Test in both light and dark modes** to ensure proper contrast

## Benefits

- ✅ **One consistent API** for all theme access
- ✅ **Better code readability** with shorter property names  
- ✅ **App-specific colors** for branding and semantic states
- ✅ **Comprehensive icon library** with semantic naming
- ✅ **Material 3 compliance** with dynamic color support
- ✅ **Future-proof** for additional theme customizations
- ✅ **No more scattered** design files across different directories

## Future Enhancements

- iOS SwiftUI theme system integration
- Additional semantic color variants
- Custom typography scales
- Accessibility contrast helpers
- Theme animation utilities
