# Platform Development Instructions

This directory contains platform-specific development guidance for iOS and Android.

## 📋 **Platform Files**

### **[Cross-Platform Development](./cross-platform.md)**
Comprehensive guide for shared development patterns:
- iOS and Android shared navigation patterns
- Platform-specific UI considerations
- Cross-platform state management
- Platform differences and compatibility
- Shared business logic implementation

### **[Swift/Kotlin Interop](./swift-kotlin-interop.md)**
Detailed interoperability guidance:
- Contract naming conventions for iOS
- Event and Effect handling in Swift
- ViewModel wrapper patterns
- SKIE framework integration
- iOS-specific implementation patterns

## 🎯 **Quick Reference**

### **For iOS Development**
1. **Primary**: **[Swift/Kotlin Interop](./swift-kotlin-interop.md)** for contract naming and wrappers
2. **Secondary**: **[Cross-Platform Development](./cross-platform.md)** for navigation and UI patterns
3. Focus on SKIE-generated names and `@MainActor` patterns

### **For Android Development**
1. **Primary**: **[Cross-Platform Development](./cross-platform.md)** for shared patterns
2. **Reference**: **[Swift/Kotlin Interop](./swift-kotlin-interop.md)** to understand iOS requirements
3. Ensure contract compatibility with iOS naming

### **For Cross-Platform Features**
1. Design contracts in **[Swift/Kotlin Interop](./swift-kotlin-interop.md)** style
2. Implement shared logic using **[Cross-Platform Development](./cross-platform.md)** patterns
3. Test on both platforms for consistency

## 📱 **Platform Highlights**

### **iOS Specific**
- Contract naming: `LoginEvent.EmailChanged` not `LoginEventEmailChanged`
- KoinHelper access: `KoinHelper.companion.shared`
- SKIE generated names: `FeatureEffect.Action` pattern
- `@MainActor` consistency for ViewModelWrapper classes

### **Android Specific**
- Native Compose UI implementation
- Material Design 3 theming
- Navigation Compose integration
- Direct ViewModel usage without wrappers

### **Shared Patterns**
- MVI architecture across platforms
- Consistent state management
- Shared business logic
- Cross-platform navigation contracts

---

*These platform-specific patterns ensure consistent user experience while leveraging native platform capabilities.*
