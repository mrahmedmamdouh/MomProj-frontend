# Code Standards Instructions

## **CRITICAL CODE STANDARDS - ZERO TOLERANCE**

### **🚫 NO COMMENTS RULE**
- **NEVER write comments in source code files** - this is strictly forbidden
- **APPLIES TO**: All .kt (Kotlin) and .swift (Swift) files in the project
- **ZERO TOLERANCE**: Any code with comments (except TODO and FIXME) must be rejected and rewritten
- Write clean, self-documenting code with descriptive names instead
- Use meaningful variable and function names that explain the purpose
- **ALLOWED EXCEPTIONS**: 
  - **TODO comments**: For marking future work or planned improvements
  - **FIXME comments**: For marking code that needs immediate attention or known issues
- **NO OTHER COMMENTS**: No inline comments, no explanatory comments, no documentation comments in source code

### **🚫 NO UNUSED IMPORTS RULE**
- **NEVER leave unused imports in Kotlin files** - this is strictly forbidden
- **APPLIES TO**: All .kt (Kotlin) files in the project
- **ZERO TOLERANCE**: Any unused imports must be removed immediately
- Keep imports clean and minimal - only import what is actually used

### **🚫 ADDITIONAL ZERO TOLERANCE RULES**
- **NO deprecated APIs** - always use the latest stable alternatives
- **NO hardcoded values** - use constants, resources, or configuration
- **NO password storage** in Firestore (Firebase Auth handles all password operations)
- **NO null safety violations** - leverage Kotlin's null safety features
- **NO platform-specific code in common** - use expect/actual declarations

### **📊 EXCEPTION HANDLING AND LOGGING POLICY**

#### **Exception Handling Strategy**
- **Data Sources**: Throw exceptions up to repositories
- **Repositories**: Throw exceptions up to use cases 
- **Use Cases**: Throw exceptions up to ViewModels
- **ViewModels**: ONLY ViewModels should catch and log exceptions
- **Result Pattern**: Use Result<T> for all operations that can fail

#### **Logging Rules**
- **ONLY ViewModels** are allowed to use LoggingHelper for exception logging
- **All other layers** must throw exceptions without logging
- **Debug Mode Only**: All logging only works when BuildConfig.IS_DEBUG is true
- **No Production Logging**: LoggingHelper automatically filters out production logs

#### **Exception Flow Pattern**
```kotlin
// ❌ WRONG: Repository logging exceptions
class RepositoryImpl {
    override suspend fun getData(): Result<Data> {
        return try {
            remoteDataSource.getData()
        } catch (e: Exception) {
            LoggingHelper.logException(TAG, "getData", e) // ❌ NO
            Result.failure(e)
        }
    }
}

// ✅ CORRECT: Repository throwing exceptions
class RepositoryImpl {
    override suspend fun getData(): Result<Data> {
        return try {
            remoteDataSource.getData()
        } catch (e: Exception) {
            Result.failure(e) // ✅ Just throw it up
        }
    }
}

// ✅ CORRECT: ViewModel logging exceptions
class FeatureViewModel {
    private fun loadData() {
        launchCoroutine {
            try {
                val result = useCase.execute()
                // Handle success
            } catch (e: Exception) {
                LoggingHelper.logException(TAG, "loadData", e) // ✅ Only in ViewModels
                // Handle error
            }
        }
    }
}
```

### **✅ POSITIVE CODE STANDARDS**

#### **Naming Conventions**
```kotlin
// ✅ GOOD: Descriptive, self-documenting names
class UserRegistrationViewModel
fun validateEmailFormat(email: String): Boolean
val isFormValidForSubmission: Boolean

// ❌ BAD: Requires comments to understand
class URV // What does this mean?
fun validate(e: String): Boolean // Validate what?
val isValid: Boolean // Valid for what?
```

#### **Function Design**
- Single responsibility principle
- Pure functions when possible
- Descriptive parameter names
- Return meaningful types (Result<T> for operations that can fail)

#### **Class Structure**
- Properties before functions
- Public API first, private implementation last
- Group related functionality together
- Use data classes for data containers

#### **Error Handling**
- Use Result<T> for operations that can fail
- Provide meaningful error messages
- Handle all error cases explicitly
- Never ignore exceptions
