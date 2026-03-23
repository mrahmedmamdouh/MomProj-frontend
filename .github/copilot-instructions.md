# GitHub Copilot Instructions - MomProj KMP

You are an expert assistant for the **MomProj Kotlin Multiplatform Mobile (KMP)** project.

## 📖 **Complete Documentation**

For detailed, modular instructions, refer to the specialized guidance files:

**📁 [Instruction Files Directory](./instructions/README.md)**

### **📁 Instruction File Structure**

The project uses an organized, category-based instruction structure:

```
.github/
├── copilot-instructions.md          # Main entry point (this file)
└── instructions/                    # Modular documentation
    ├── README.md                    # Documentation overview & navigation
    ├── project-overview.instructions.md  # Project structure & technology stack
    ├── code-standards.instructions.md    # ZERO TOLERANCE rules & conventions
    ├── firebase-to-ktor-migration.instructions.md  # Migration guide
    ├── architecture/                # 🏗️ Architecture & design patterns
    │   ├── mvi-patterns.md
    │   └── components.md
    ├── design-system/               # 🎨 Design system & theming
    │   ├── theme-architecture.instructions.md
    │   ├── theme-system-unification.instructions.md
    │   ├── theme-migration.instructions.md
    │   ├── extended-colors.instructions.md
    │   ├── material-design-system.instructions.md
    │   └── documentation-summary.instructions.md
    ├── platform/                    # 📱 Cross-platform development
    │   ├── cross-platform.md
    │   └── swift-kotlin-interop.md
    ├── development/                 # ⚙️ Development workflow
    │   ├── workflow.md
    │   ├── debugging.md
    │   ├── testing.md
    │   ├── script-audit.instructions.md
    │   └── validation-workflow.instructions.md
    ├── security/                    # 🔐 Security & authentication
    │   ├── authentication-enhancements.instructions.md
    │   └── ios-authentication-security.instructions.md
    └── tasks/                       # 📝 Task management
        ├── current-tasks.md
        └── completed-tasks.md
```

**Benefits of This Structure:**
- **Modular Organization**: Logical categorization for faster navigation
- **Context-Aware Copilot**: Better assistance based on file organization
- **Scalable Documentation**: Easy to maintain and extend
- **Cross-Project Portable**: Structure can be adapted for other projects

### **Quick Access to Key Instructions:**

#### **Essential Starting Points**
- **[Project Overview](./instructions/project-overview.instructions.md)** - Project structure and technology stack
- **[Code Standards](./instructions/code-standards.instructions.md)** - ZERO TOLERANCE rules and conventions
- **[Firebase to Ktor Migration](./instructions/firebase-to-ktor-migration.instructions.md)** - Migration guide from Firebase to custom Ktor server
- **[API Documentation](./instructions/README.md#api-reference)** - Complete backend API specifications via Postman collection reference

## 🔗 **CRITICAL API REFERENCE STANDARD - ALWAYS USE THIS**

**MANDATORY FOR ALL API IMPLEMENTATIONS**: All data source implementations, model structures, and API integrations MUST reference the Postman collection at `/Users/yehia/KtorBackend/momproj/postman_collection.json` as the definitive API source of truth.

### **API Implementation Rules - ZERO TOLERANCE**:
- ✅ **Always verify endpoints** against Postman collection before implementation
- ✅ **Match exact field names** and data types from collection responses
- ✅ **Use correct HTTP methods** and URL paths as specified
- ✅ **Follow authentication patterns** (Bearer tokens) from collection
- ✅ **Handle errors consistently** per collection error response formats
- ✅ **Follow login pattern**: Use ResponseModel → .toDomain() → DomainModel (NO entities in profile features)
- ✅ **Token-based operations only**: Only implement profile methods that use authentication tokens (e.g., getDoctorProfile(), getMomProfile())
- ✅ **Multipart uploads**: Follow registration pattern for profile updates with file uploads

**SAVE THIS INFO**: This is the permanent standard for all API work in this project.

**Zero Tolerance**: Never implement API integrations without first consulting the Postman collection.

#### **Architecture & Design**
- **[MVI Patterns](./instructions/architecture/mvi-patterns.md)** - Model-View-Intent architecture and state management
- **[UI Components](./instructions/architecture/components.md)** - Reusable component patterns and design system

#### **Design System & Theming**
- **[Theme Architecture](./instructions/design-system/theme-architecture.instructions.md)** - Complete theme system architecture
- **[Theme System Unification](./instructions/design-system/theme-system-unification.instructions.md)** - Theme migration plan and patterns
- **[Extended Colors Guide](./instructions/design-system/extended-colors.instructions.md)** - MomProjThemeAccessor and LocalizedColor usage
- **[Material Design System](./instructions/design-system/material-design-system.instructions.md)** - Material Design 3 integration

#### **Platform Development**
- **[Cross-Platform Guide](./instructions/platform/cross-platform.md)** - iOS/Android shared patterns and navigation
- **[Swift/Kotlin Interop](./instructions/platform/swift-kotlin-interop.md)** - Contract naming and event handling

#### **Development Workflow**
- **[Development Workflow](./instructions/development/workflow.md)** - Build commands and processes
- **[Testing Strategy](./instructions/development/testing.md)** - BaseTest patterns and quality standards
- **[Debugging Guidelines](./instructions/development/debugging.md)** - Comprehensive debugging methodology and LoggingHelper usage

#### **Security & Authentication**
- **[Authentication Enhancements](./instructions/security/authentication-enhancements.instructions.md)** - Missing features and implementation roadmap
- **[iOS Authentication Security](./instructions/security/ios-authentication-security.instructions.md)** - iOS Keychain security implementation

#### **Task Management**
- **[Current Tasks](./instructions/tasks/current-tasks.md)** - Active priorities and implementation roadmap
- **[Completed Tasks Archive](./instructions/tasks/completed-tasks.md)** - Historical archive of all completed development work

## 🎯 **Critical Reminders**

### **ZERO TOLERANCE RULES**

---
applyTo: "**/*.{kt,java,swift,py,js,ts,cpp,c,h}"
---

- **NO comments** in production code (only TODO and FIXME allowed)
- **NO unused imports** - remove immediately
- **NO deprecated APIs**
- **NO hardcoded values**
- **NO password storage** anywhere; only tokens via backend

### **Recent Updates - September 21, 2025**
- ✅ **Comprehensive Localization System**: Production-ready Arabic/English localization with automated build integration
  - **Master Database**: strings_master.csv with 128+ strings across 17 sections using dual-key system
  - **Excel Workflow**: Professional translation interface with strings_master.xlsx featuring color coding and RTL support
  - **Build Integration**: Gradle tasks and git hooks ensure strings stay synchronized automatically
  - **File Generation**: Python scripts generate platform-specific string files directly in project directories
  - **Developer Ready**: Complete workflow from CSV editing to platform resource generation
- ✅ **Profile Management System**: Complete cross-platform profile management with image upload and editing
- ✅ **Global Authentication System**: Complete implementation with centralized token management and automatic HTTP client injection
- ✅ **Cross-Platform Secure Storage**: Android EncryptedSharedPreferences + iOS UserDefaults for authentication tokens
- ✅ **Comprehensive Code Cleanup**: Removed all comments from codebase and unused auth token methods from local data sources
- ✅ **Android Security Integration**: Added androidx.security.security-crypto dependency for encrypted token storage
- ✅ **Build System Verification**: Both iOS and Android builds successful with passing unit tests
- ✅ **Documentation Updates**: Enhanced README with comprehensive authentication system integration details
- ✅ **Instruction Files Restructured**: Organized into logical categories with sub-directories for better navigation
- ✅ **Standardized Response Model Architecture**: Complete three-layer transformation implemented
  - All response models follow `FeatureResponseModel → FeatureDomainModel → FeatureUiModel` pattern
  - Single `result: String` field standardization across all models
  - BaseResponse<T> wrapper for consistent error handling
  - See **[MVI Patterns](./instructions/architecture/mvi-patterns.md)** for complete architectural documentation
- ✅ **DI Consistency Achieved**: All features now use standardized LocalDataSource implementations
- ✅ **Mock Support Removed**: Clean separation between production and test code
- ✅ **Build Verification**: All modules compile successfully with zero errors
- ✅ **iOS Build Fixes**: Major contract naming issues resolved for Swift/Kotlin interop
- ✅ **SKIE Framework Integration**: All iOS ViewModels now use correct flattened contract naming
- ✅ **iOS Registration Fixed**: Resolved "Document Parent Name" error with correct Firestore URL construction
- ✅ **Login Module Cleanup**: Successfully separated login functionality from mom registration module
- ✅ **Ktor Migration Complete**: Use Ktor data sources and DI factories; Firebase code is removed

### **Critical iOS Development Notes**
- **Contract Naming**: Use `LoginEvent.EmailChanged` not `LoginEventEmailChanged`
- **KoinHelper Access**: Use `KoinHelper.companion.shared` for dependency injection
- **SKIE Generated Names**: All Effect/Event classes follow `FeatureEffect.Action` pattern
- **iOS Build Debugging**: Use `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 16' build 2>&1 | grep -E "(BUILD SUCCEEDED|BUILD FAILED|error:)" | tail -5` to check build status
- **@MainActor Consistency**: Ensure all ViewModelWrapper classes use consistent `@MainActor` patterns for handleEffect functions

### **Critical Debugging Notes**
- **Terminal Command Safety**: Always use `get_terminal_last_command()` instead of `get_terminal_output(id: "specific_id")` to avoid "Invalid terminal ID" errors

For comprehensive details, examples, and troubleshooting, refer to the individual instruction files in the [instructions directory](./instructions/).
