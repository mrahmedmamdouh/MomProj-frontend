# 🔄 Global Error Handling Documentation

This directory contains comprehensive documentation for the Global Error Handling system implementation in the MomProj KMP application.

## 📁 Documentation Files

### 📊 Sequence Diagrams
- **[global-error-handling-sequence-diagram.md](./global-error-handling-sequence-diagram.md)** - Markdown version with Mermaid diagrams
- **[global-error-handling-sequence-diagram.html](./global-error-handling-sequence-diagram.html)** - Interactive HTML version

### 🔄 Flow Diagrams  
- **[global-error-handling-flow-diagram.md](./global-error-handling-flow-diagram.md)** - Markdown version with Mermaid diagrams
- **[global-error-handling-flow-diagram.html](./global-error-handling-flow-diagram.html)** - Interactive HTML version

## 🎯 Key Concepts Covered

### 1. **Current Architecture (Kotlin-First Design System)**
- Error generation from API/Repository layers using **ErrorCodeException**
- GlobalErrorManager injectable service pattern
- GlobalErrorViewModel MVI implementation
- **LocalizedString** enum (247+ strings) as single source of truth
- **LocalizedIcon** enum (105+ icons) from design_tokens.json
- **LocalizedColor** enum (88+ colors) from design_tokens.json

### 2. **Completed Implementation ✅**
- ✅ Kotlin-first localization: LocalizedString enum replaces duplicate Swift enum
- ✅ Platform-specific string generation from strings_master.csv
- ✅ Android: LocalizedStringResources.kt with resourceId mapping
- ✅ iOS: LocalizationUtils.swift with .localized extension
- ✅ Cross-platform icon/color resolution via mappers and extensions
- ✅ Complete Arabic/English localization support

### 3. **Implementation Layers**
1. **Error Generation**: API, Repository, Use Case layers throw ErrorCodeException
2. **Error Processing**: ErrorCodeMapper, GlobalErrorManager, GlobalErrorViewModel
3. **UI State Management**: LocalizedString, LocalizedIcon, LocalizedColor enums (Kotlin)
4. **Platform Resolution**: 
   - Android: Generated LocalizedStringResources.kt + AndroidColorMappers + AndroidIconMappers
   - iOS: Generated LocalizationUtils.swift + LocalizedColor+Resolve.swift + LocalizedIcon+Resolve.swift
5. **User Interface**: GlobalErrorBottomSheet with localized content

## 🔧 Technical Flow

```
Error Code → ErrorCodeException → ErrorCodeMapper → GlobalErrorViewModel → LocalizedString Enum → Platform Resolution → Localized UI
```

### Error Categories (8 Total)
- **SYSTEM** (SYS_001 - SYS_010)
- **AUTHENTICATION** (AUTH_001 - AUTH_010)
- **USER MANAGEMENT** (USER_001 - USER_010)
- **VALIDATION** (VAL_001 - VAL_010)
- **ECOMMERCE** (ECOM_001 - ECOM_010)
- **SHOPPING CART** (CART_001 - CART_010)
- **ORDER MANAGEMENT** (ORDER_001 - ORDER_010)
- **PAYMENT** (PAY_001 - PAY_010)

## 📱 Platform Support

### Android Implementation
- `LocalizedStringResources.kt` - Generated mapping from LocalizedString enum to R.string IDs
- `AndroidColorMappers.kt` - Maps LocalizedColor enum to Material 3 colors
- `AndroidIconMappers.kt` - Maps LocalizedIcon enum to Material Icons
- `GlobalErrorBottomSheet.kt` - Material Design 3 UI component
- `stringResource(LocalizedString.XXX.resourceId)` - Direct usage pattern

### iOS Implementation
- `LocalizationUtils.swift` - Generated extension: LocalizedString.XXX.localized
- `LocalizedColor+Resolve.swift` - Extension: LocalizedColor.XXX.resolveColor()
- `LocalizedIcon+Resolve.swift` - Extension: LocalizedIcon.XXX.resolveSystemName()
- `GlobalErrorBottomSheet.swift` - SwiftUI native component
- Native localization via `NSLocalizedString()` wrapper

## 🎨 Visual Elements

### Icons by Category
- System: `gear.badge.xmark`
- Authentication: `lock.slash`  
- User Management: `person.crop.circle.badge.xmark`
- Validation: `exclamationmark.triangle`
- E-commerce: `cart.badge.minus`
- Shopping Cart: `cart.fill.badge.minus`
- Order Management: `doc.text.fill.badge.ellipsis`
- Payment: `creditcard.trianglebadge.exclamationmark`

### Color Theming
- Each category has dedicated color resources
- Support for Material Design and iOS Dynamic Colors
- Dark mode compatibility

## 🌍 Localization Support

### String Resources
- All error messages sourced from `strings_master.csv`
- English and Arabic translations
- Proper RTL support for Arabic text
- Consistent terminology across platforms

### Resource Generation
- Automated generation of platform-specific string files
- Build-time validation of string usage
- Version control integration for translation updates

## 🚀 Benefits of Target Architecture

1. **Single Source of Truth**: All error content managed centrally
2. **Cross-Platform Parity**: Identical behavior on Android and iOS  
3. **Maintainability**: Easy to add new error types and translations
4. **Type Safety**: Compile-time validation of resource usage
5. **Performance**: Efficient resource lookup and caching
6. **User Experience**: Consistent, localized error presentation

## ✅ Completed Implementation (October 2025)

1. ✅ **Kotlin-First Design System**: LocalizedString/Icon/Color enums as single source of truth
2. ✅ **iOS LocalizedString Migration**: Eliminated duplicate Swift enum (252 lines removed)
3. ✅ **Cross-Platform String Generation**: Automated scripts from strings_master.csv
4. ✅ **Platform Resolution**: Complete Android mappers + iOS extensions
5. ✅ **Build Integration**: Python scripts generate platform-specific files automatically
6. ✅ **ErrorCodeException**: Type-safe error handling with ErrorCode enum
7. ✅ **GlobalErrorBottomSheet**: Cross-platform error UI with LocalizedString support

## 📖 How to Use This Documentation

1. **Developers**: Reference sequence diagrams for understanding error flow
2. **Architects**: Use flow diagrams for system design decisions  
3. **QA Engineers**: Validate error handling behavior using documented flows
4. **Designers**: Reference visual elements and localization requirements
5. **Product Managers**: Understand error categorization and user experience

Open the HTML files in a web browser for interactive Mermaid diagrams with proper styling and navigation.