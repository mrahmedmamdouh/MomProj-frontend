# MomProj KMP - GitHub Copilot Instructions

Welcome to the **MomProj Kotlin Multiplatform Mobile (KMP)** project instructions. This directory contains modular, specialized guidance for GitHub Copilot organized in logical categories.

## 📁 **Organized Instruction Structure**

### **📋 Core Project Files**
- [`project-overview.md`](./project-overview.md) - Project structure, technology stack, and business domain
- [`code-standards.md`](./code-standards.md) - Critical coding standards, zero-tolerance rules, and conventions
- **API Documentation**: Reference Postman collection at `/Users/yehia/KtorBackend/momproj/postman_collection.json` for all backend API specifications

## 🔗 **API Reference Standards**

### **Postman Collection as Source of Truth**
All backend API implementations MUST reference the Postman collection as the definitive source for:
- **Request/Response Models**: Exact field names, types, and structures
- **Endpoint URLs**: Complete paths and HTTP methods
- **Authentication**: Bearer token requirements and headers
- **Error Handling**: Standard error response formats
- **Data Validation**: Required vs optional fields

**Critical Rule**: When implementing any data source, repository, or API integration, always verify against the Postman collection first. This ensures accuracy and prevents API contract mismatches.

### **🏗️ Architecture (`/architecture/`)**
- [`mvi-patterns.md`](./architecture/mvi-patterns.md) - MVI architecture, state management, and ViewModel patterns
- [`components.md`](./architecture/components.md) - Reusable UI components and design system patterns

### **📱 Platform Development (`/platform/`)**
- [`cross-platform.md`](./platform/cross-platform.md) - iOS/Android shared patterns and navigation
- [`swift-kotlin-interop.md`](./platform/swift-kotlin-interop.md) - Contract naming, event handling, and iOS wrapper patterns
- [`cross-platform-resources.md`](./platform/cross-platform-resources.md) - Cross-platform resource management
- [`cross-platform-resources-architecture.md`](./platform/cross-platform-resources-architecture.md) - Resource architecture and patterns

### **⚙️ Development Workflow (`/development/`)**
- [`workflow.md`](./development/workflow.md) - Build commands, processes, and development environment
- [`debugging.md`](./development/debugging.md) - Comprehensive debugging methodology and LoggingHelper usage
- [`testing.md`](./development/testing.md) - Testing strategy, BaseTest patterns, and quality standards
- [`translations.md`](./development/translations.md) - Localization system and translation workflow
- [`localization-guide.md`](./development/localization-guide.md) - Complete localization implementation guide
- [`localization-implementation.md`](./development/localization-implementation.md) - Localization implementation details
- [`error-code-contract.md`](./development/error-code-contract.md) - Error code system and contract specifications
- [`script-audit.md`](./development/script-audit.md) - Script validation and audit procedures
- [`validation-workflow.md`](./development/validation-workflow.md) - Validation workflow and standards

### **🎨 Design System (`/design-system/`)**
- [`material-design-system.md`](./design-system/material-design-system.md) - Material 3 design system implementation
- [`theme-architecture.md`](./design-system/theme-architecture.md) - Theme system architecture and patterns
- [`theme-migration.md`](./design-system/theme-migration.md) - Theme migration guide
- [`theme-system-unification.md`](./design-system/theme-system-unification.md) - Cross-platform theme unification
- [`extended-colors.md`](./design-system/extended-colors.md) - Extended color palette specifications
- [`documentation-summary.md`](./design-system/documentation-summary.md) - Design system documentation summary

### **🔐 Security & Authentication (`/security/`)**
- [`authentication-enhancements.md`](./security/authentication-enhancements.md) - Missing features and implementation roadmap
- [`ios-authentication-security.md`](./security/ios-authentication-security.md) - iOS Keychain security implementation

### **📝 Task Management (`/tasks/`)**
- [`current-tasks.md`](./tasks/current-tasks.md) - Active priorities and implementation roadmap
- [`completed-tasks.md`](./tasks/completed-tasks.md) - Historical archive of completed development work
- [`profile-acceptance-criteria.md`](./tasks/profile-acceptance-criteria.md) - Profile feature acceptance criteria

## 🎯 **Quick Navigation Guide**

### **🚀 Getting Started (New Developers)**
1. **Project Understanding**: [`project-overview.md`](./project-overview.md)
2. **Critical Rules**: [`code-standards.md`](./code-standards.md)
3. **Environment Setup**: [`development/workflow.md`](./development/workflow.md)
4. **Architecture Patterns**: [`architecture/mvi-patterns.md`](./architecture/mvi-patterns.md)

### **🔧 Feature Development**
1. **Architecture**: [`architecture/mvi-patterns.md`](./architecture/mvi-patterns.md) - MVI patterns and state management
2. **Cross-Platform**: [`platform/cross-platform.md`](./platform/cross-platform.md) - Platform considerations
3. **UI Components**: [`architecture/components.md`](./architecture/components.md) - Reusable component patterns
4. **Testing**: [`development/testing.md`](./development/testing.md) - Test implementation standards

### **📱 iOS Development**
1. **Swift/Kotlin Interop**: [`platform/swift-kotlin-interop.md`](./platform/swift-kotlin-interop.md) - Contract naming and wrappers
2. **Cross-Platform Patterns**: [`platform/cross-platform.md`](./platform/cross-platform.md) - Navigation and UI patterns
3. **Cross-Platform Resources**: [`platform/cross-platform-resources.md`](./platform/cross-platform-resources.md) - Resource management patterns

### **🐛 Debugging & Troubleshooting**
1. **Debugging Guide**: [`development/debugging.md`](./development/debugging.md) - LoggingHelper methodology
2. **Workflow Commands**: [`development/workflow.md`](./development/workflow.md) - Debugging commands and tools

### **🔐 Security & Authentication**
1. **Authentication Roadmap**: [`security/authentication-enhancements.md`](./security/authentication-enhancements.md) - Missing features and implementation priorities
2. **iOS Security**: [`security/ios-authentication-security.md`](./security/ios-authentication-security.md) - Keychain security implementation

### **📋 Task Management**
1. **Current Work**: [`tasks/current-tasks.md`](./tasks/current-tasks.md) - Active priorities and implementation status
2. **Historical Reference**: [`tasks/completed-tasks.md`](./tasks/completed-tasks.md) - Completed features and fixes

## ✨ **Instruction Benefits**

### **🎯 Organized Structure**
- **Category-Based**: Logical grouping by development area
- **Quick Reference**: Find relevant information faster with clear hierarchy
- **Maintainable**: Update specific areas without affecting other documentation

### **🤖 GitHub Copilot Integration**
- **Context-Aware**: Copilot can reference specific instruction files based on current task
- **Comprehensive Coverage**: All development aspects covered across organized files
- **Current Standards**: Reflects latest project state and architectural decisions

### **⚡ Development Efficiency**
- **Faster Onboarding**: Structured learning path for new team members
- **Consistent Patterns**: Standardized approaches across all development areas
- **Quality Assurance**: Built-in standards and validation requirements

## 🎨 **Architecture Highlights**

### **📊 Current Project Status**
- ✅ **Production Ready**: All core features implemented and tested
- ✅ **Global Authentication System**: Complete centralized token management with automatic HTTP injection
- ✅ **Standardized Architecture**: Complete three-layer response model transformation
- ✅ **Cross-Platform Parity**: Full Android/iOS compatibility with native UI
- ✅ **Ktor Integration**: Custom backend with REST endpoints
- ✅ **Zero Technical Debt**: Clean codebase with comprehensive testing

### **🏗️ Key Architectural Patterns**
- **MVI Architecture**: Model-View-Intent with immutable state management
- **Global Authentication**: Centralized auth token management with automatic HTTP client injection
- **Secure Storage**: Android EncryptedSharedPreferences + iOS UserDefaults for token storage
- **Standardized Response Models**: `FeatureResponseModel → FeatureDomainModel → FeatureUiModel` pattern
- **BaseResponse Wrapper**: Consistent error handling across all API responses
- **Dependency Injection**: Koin-based modular DI with feature-specific modules
- **Cross-Platform UI**: Native Compose/SwiftUI with shared business logic

## 🚀 **Getting Started Checklist**

- [ ] Read [`project-overview.md`](./project-overview.md) for project understanding
- [ ] Review [`code-standards.md`](./code-standards.md) for critical rules (ZERO TOLERANCE)
- [ ] Set up environment using [`development/workflow.md`](./development/workflow.md)
- [ ] Study [`architecture/mvi-patterns.md`](./architecture/mvi-patterns.md) for architectural patterns
- [ ] Check [`tasks/current-tasks.md`](./tasks/current-tasks.md) for active work items

**For platform-specific development**, reference the appropriate files in [`/platform/`](./platform/) directory.

**For debugging assistance**, use [`development/debugging.md`](./development/debugging.md) for comprehensive troubleshooting methodology.

**For localization work**, reference [`development/translations.md`](./development/translations.md) and [`development/localization-guide.md`](./development/localization-guide.md).

---

*This organized structure ensures efficient development workflow while maintaining comprehensive guidance for all aspects of the MomProj KMP development process.*
