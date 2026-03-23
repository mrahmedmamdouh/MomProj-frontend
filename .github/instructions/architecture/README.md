# Architecture Instructions

This directory contains comprehensive architectural guidance for the MomProj KMP application.

## 📋 **Architecture Files**

### **[MVI Patterns](./mvi-patterns.md)**
Complete guide to Model-View-Intent architecture implementation:
- Core MVI components and patterns
- State management with immutable data classes
- ViewModel implementation with BaseViewModel
- Event and Effect handling
- Standardized Response Model Architecture
- Three-layer transformation patterns

### **[UI Components](./components.md)**
Reusable component patterns and design system:
- Cross-platform component architecture
- Compose and SwiftUI component patterns
- Design system implementation
- Theme and styling standards
- Component testing strategies

## 🎯 **Quick Reference**

### **For Feature Development**
1. Start with **[MVI Patterns](./mvi-patterns.md)** for architectural foundation
2. Reference **[UI Components](./components.md)** for reusable UI patterns
3. Follow standardized response model transformations

### **For New Developers**
1. Study **[MVI Patterns](./mvi-patterns.md)** to understand state management
2. Review **[UI Components](./components.md)** for component structure
3. Understand the three-layer response model architecture

## 🏗️ **Architectural Highlights**

### **Standardized Response Models**
- `FeatureResponseModel → FeatureDomainModel → FeatureUiModel` pattern
- Single `result: String` field across all models
- BaseResponse<T> wrapper for consistent error handling

### **MVI Implementation**
- Immutable state management
- Reactive UI updates
- Clear separation of concerns
- Event-driven architecture

### **Component Architecture**
- Cross-platform compatibility
- Reusable design patterns
- Consistent styling and theming
- Comprehensive testing coverage

---

*These architectural patterns ensure consistent, maintainable, and scalable development across the entire MomProj KMP application.*
