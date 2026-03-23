# Development Workflow Instructions

## **🚀 Development Commands**

### **Project Build & Testing**
```bash
# Build all platforms
./gradlew build

# Run shared module tests
./gradlew :shared:test

# Run Android tests
./gradlew testDebugUnitTest testReleaseUnitTest

# Run iOS tests  
./gradlew iosSimulatorArm64Test

# Run all tests across platforms
./gradlew testDebugUnitTest testReleaseUnitTest iosSimulatorArm64Test

# Clean build
./gradlew clean build
```

### **iOS App Building**
```bash
# Build iOS framework only
./gradlew :shared:compileKotlinIosSimulatorArm64

# List available iOS simulators
xcrun simctl list devices

# Build iOS app with Xcode (use available simulator)
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 16' build

# Available simulators include:
# - iPhone 16, iPhone 16 Plus, iPhone 16 Pro, iPhone 16 Pro Max
# - iPad (A16), iPad Air 11-inch (M3), iPad Pro 11-inch (M4)
# - Use 'xcrun simctl list devices' to see all available devices

# NOTE: iOS build compiles successfully as of September 7, 2025
```

### **Backend Management**
```bash
# Start Ktor server for development
# Note: Ktor server setup required for API endpoints
# Reference Postman collection at /Users/yehia/KtorBackend/momproj/postman_collection.json for complete API specifications

# 1. Clone and setup Ktor backend (if not already done)
git clone https://github.com/yehia2030/MomProjBackend.git
cd MomProjBackend

# 2. Start MongoDB (required for Ktor backend)
brew services start mongodb-community  # macOS
# OR
sudo systemctl start mongod  # Linux

# 3. Build and start Ktor server
chmod +x gradlew
./gradlew build -x test
./gradlew run

# 4. Verify server is running
curl http://localhost:8000/
# Expected response: "Hello World!"
```

## **📁 Project Structure Navigation**

### **Key Directories**
```
MomProjKmp/
├── composeApp/              # Android UI with Compose
├── iosApp/                  # iOS UI with SwiftUI
├── shared/                  # Shared business logic (KMP)
└── .github/instructions/    # Modular instruction files
```

### **Feature Organization**
```
shared/src/commonMain/kotlin/features/
├── auth/login/             # Login feature
├── mom/register/           # Mom registration
├── mom/profile/            # Mom profile management  
├── doctor/register/        # Doctor registration
├── doctor/profile/         # Doctor profile management
└── shared/                 # Shared entities and utilities
```

**For complete project structure details, see [`project-overview.instructions.md`](./project-overview.instructions.md)**

## **🔧 Development Environment Setup**

### **Prerequisites**
- **Android Studio**: Latest stable version with KMP plugin
- **Xcode**: Latest version for iOS development
- **MongoDB**: For Ktor backend database
- **Java 21+**: For Ktor server

### **Environment Configuration**
```kotlin
// Build configuration for development
object BuildConfig {
    const val API_BASE_URL = "http://localhost:8000"  // Ktor server
    const val IS_DEBUG = true
}
```

## **🎯 Development Workflow**

### **New Feature Development**
1. **Create Feature Structure**
   ```bash
   features/{feature}/
   ├── shared/           # Common entities
   ├── {subfeature}/     # Feature implementation
   │   ├── presentation/ # ViewModels, Contracts
   │   ├── domain/       # Use cases, interfaces
   │   ├── data/         # Implementations
   │   └── di/           # Dependency injection
   ```

2. **Implement Layers (Bottom-Up)**
   - Data layer (repositories, data sources)
   - Domain layer (use cases, entities)
   - Presentation layer (ViewModels, contracts)
   - UI layer (platform-specific)

3. **Write Tests**
   - Unit tests for each layer
   - Integration tests for workflows
   - Verify on both platforms

4. **Update DI Configuration**
   ```kotlin
   val newFeatureModules = listOf(
       newFeatureDataModule,
       newFeatureDomainModule, 
       newFeaturePresentationModule
   )
   ```

### **Bug Fix Workflow**
1. **Reproduce Issue**: Create failing test case
2. **Identify Root Cause**: Use debugging and logging
3. **Implement Fix**: Minimal change to resolve issue
4. **Verify Fix**: Ensure test passes
5. **Regression Testing**: Run full test suite

### **Code Review Checklist**
- ✅ No comments in source code (except TODOs and FIXMEs)
- ✅ No unused imports
- ✅ Follows MVI architecture pattern
- ✅ Proper error handling with Result<T>
- ✅ Unit tests for new functionality
- ✅ Both platforms work correctly
- ✅ Firebase integration tested with emulators

## **🐛 Debugging & Troubleshooting**

### **Common Issues**

#### **Ktor Server Connection Issues**
```bash
# Check if Ktor server is running
curl http://localhost:8000/
# Expected response: "Hello World!"

# Check MongoDB is running
brew services list | grep mongodb  # macOS
sudo systemctl status mongod       # Linux

# Restart Ktor server
cd MomProjBackend
./gradlew run
```

#### **Build Issues**
```bash
# Clean and rebuild
./gradlew clean build

# Check for dependency conflicts
./gradlew dependencies

# Verify iOS build
./gradlew :shared:compileKotlinIosSimulatorArm64
```

#### **iOS Simulator Issues**
```bash
# List available iOS simulators
xcrun simctl list devices

# Common issue: Device not found
# Solution: Use an available device name from the list above
# Example: Change 'iPhone 15' to 'iPhone 16' if iPhone 15 is not available

# Build with correct simulator
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 16' build
```

#### **Test Failures**
```bash
# Run specific test
./gradlew :shared:test --tests "*MomRegistrationUseCaseTest*"

# Debug test with verbose output
./gradlew :shared:test --info --debug
```

### **Logging Strategy**
```kotlin
// Use structured logging for debugging
object Logger {
    fun d(tag: String, message: String) {
        if (BuildConfig.DEBUG) {
            println("[$tag] $message")
        }
    }
    
    fun e(tag: String, message: String, throwable: Throwable? = null) {
        println("ERROR [$tag] $message")
        throwable?.printStackTrace()
    }
}
```

**For comprehensive debugging issues and solutions, see [`problem-resolution.instructions.md`](./problem-resolution.instructions.md)**

## **📋 Code Quality Checks**

### **Pre-Commit Checklist**
- [ ] All tests pass on both platforms
- [ ] No unused imports in Kotlin files
- [ ] No comments in source code (except TODOs and FIXMEs)
- [ ] Ktor server connection works correctly
- [ ] Code follows established patterns
- [ ] New features have unit tests
- [ ] Error handling is comprehensive

### **Automated Quality Checks**
```bash
# Run lint checks
./gradlew lint

# Check for unused imports (custom script)
./scripts/check-imports.sh

# Verify code style
./gradlew ktlintCheck
```

## **🔄 Release Process**

### **Development Release**
1. Ensure all tests pass
2. Start Ktor server and MongoDB
3. Build and test on both platforms
4. Verify core features work end-to-end

### **Production Release**
1. Update version numbers
2. Run full test suite
3. Deploy Ktor server to production
4. Build production artifacts
5. Test with production server
6. Tag release and create release notes
