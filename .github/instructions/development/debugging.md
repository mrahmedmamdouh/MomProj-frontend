# 🔍 Debugging Guidelines for MomProj KMP

## **✅ COMPLETED TASKS**

### **✅ Image Content Type Issue (iOS)**
- **Status:** FULLY RESOLVED
- **Issue:** iOS image content type showing as "application/octet-stream"
- **Solution:** Firebase Storage emulator workaround with automatic metadata correction
- **Files Updated:** FirebaseUtils.kt, ContentTypeUtils.kt
- **Result:** Image uploads now correctly preserve content type on iOS

### **✅ Data Layer Logging Cleanup**
- **Status:** COMPLETED
- **Action:** Removed all LoggingHelper usage from data sources, repositories, and use cases
- **Preserved:** ViewModel logging for user-facing error handling
- **Files Cleaned:** FirebaseUtils.kt, ContentTypeUtils.kt, IosFirebaseRemoteMomRegisterDataSource.kt, AndroidFirebaseRemoteMomProfileDataSource.kt

### **✅ Exception Handling Verification**
- **Status:** VERIFIED WORKING
- **Result:** All repositories properly catch exceptions and wrap in Result.failure()
- **Outcome:** ViewModels receive proper error information for user feedback

### **✅ Profile Upload Features**
- **Status:** VERIFIED WORKING
- **Features:** Doctor registration, mom profile upload, doctor profile upload
- **Implementation:** All use FirebaseUtils.uploadToFirebaseStorage with proper error handling
- **Result:** Photo upload functionality working correctly across all features

## **CRITICAL: Always Use LoggingHelper**

---
applyTo: "**/*.{kt,swift}"
---

### **❌ NEVER Use Direct println() or console.log()**
```kotlin
// ❌ WRONG - Direct println statements
println("Debug: Something happened")
println("🔍 DEBUG: value=$value")
console.log("Debug info")
```

### **✅ ALWAYS Use LoggingHelper Instead**
```kotlin
private const val TAG = "YourClassName"

// ✅ CORRECT - Structured logging with LoggingHelper
LoggingHelper.logDebug(TAG, "Operation started with param=$param")
LoggingHelper.logInfo(TAG, "User action completed successfully")
LoggingHelper.logWarning(TAG, "Deprecated API usage detected")
LoggingHelper.logError(TAG, "Operation failed with error: $errorMessage")
LoggingHelper.logException(TAG, "uploadImage", exception)
```

## **Why LoggingHelper is Required**

### **1. Automatic Debug-Only Filtering**
- LoggingHelper respects `BuildConfig.IS_DEBUG`
- Production builds automatically exclude all debug logs
- No performance impact in release builds

### **2. Structured Output Format**
- Consistent `[TAG] message` format across all platforms
- Automatic message chunking for long content
- Platform-specific output (Android Logcat, iOS Console)

### **3. Zero Comments Policy Compliance**
- Debugging logs are not considered "comments"
- LoggingHelper provides structured debugging without violating code standards
- Production code remains clean and comment-free

### **2. Structured Logging by Category**

#### **Firebase Operations**
```kotlin
LoggingHelper.logFirebaseError(TAG, "createDocument", errorResponse)
```

#### **Network Operations**
```kotlin
LoggingHelper.logNetworkError(TAG, "uploadImage", statusCode, responseMessage)
```

#### **Validation Errors**
```kotlin
LoggingHelper.logValidationError(TAG, "email", "Invalid email format")
```

#### **Authentication**
```kotlin
LoggingHelper.logAuthenticationError(TAG, "login", "Invalid credentials")
```

#### **Performance Monitoring**
```kotlin
val startTime = System.currentTimeMillis()
// ... operation ...
val duration = System.currentTimeMillis() - startTime
LoggingHelper.logPerformanceWarning(TAG, "imageUpload", duration, 5000L)
```

#### **State Changes**
```kotlin
LoggingHelper.logStateTransition(TAG, "Loading", "Success")
```

#### **User Actions**
```kotlin
LoggingHelper.logUserAction(TAG, "registerAccount", "Mom registration")
```

### **3. Content Type Detection Debugging**

When debugging image upload issues:

```kotlin
private const val TAG = "ContentTypeUtils"

fun detectContentType(base64Image: String, path: String): String {
    LoggingHelper.logDebug(TAG, "detectContentType called with path=$path")
    LoggingHelper.logDebug(TAG, "base64 prefix=${base64Image.take(50)}")
    
    // ... detection logic ...
    
    LoggingHelper.logDebug(TAG, "Final result=$detectedType")
    return detectedType
}
```

### **4. Firebase Storage Upload Debugging**

```kotlin
private const val TAG = "FirebaseUtils"

suspend fun uploadToFirebaseStorage(...): String {
    LoggingHelper.logDebug(TAG, "Starting upload for path=$path")
    LoggingHelper.logDebug(TAG, "base64 length=${base64Image.length}")
    LoggingHelper.logDebug(TAG, "Detected content type=$contentType")
    LoggingHelper.logDebug(TAG, "Decoded ${imageBytes.size} bytes")
    
    // ... upload logic ...
}
```

### **5. Error Handling with Logging**

```kotlin
fun performOperation() {
    LoggingHelper.tryWithLogging(TAG, "performOperation") {
        // Your operation code here
        riskyOperation()
    }
}
```

### **6. Data Transformation Debugging**

```kotlin
private const val TAG = "DataMapper"

fun mapToEntity(dto: SomeDTO): SomeEntity {
    LoggingHelper.logDebug(TAG, "Mapping DTO: ${dto.toString()}")
    
    val entity = SomeEntity(
        id = dto.id,
        name = dto.name
    )
    
    LoggingHelper.logDebug(TAG, "Mapped to entity: ${entity.toString()}")
    return entity
}
```

## **Platform-Specific Debugging**

### **iOS Debugging**
```kotlin
// iOS-specific logging in expect/actual implementations
actual fun platformLog(level: String, message: String) {
    // Will show in Xcode console
    println("[$level] $message")
}
```

### **Android Debugging**
```kotlin
// Android-specific logging
actual fun platformLog(level: String, message: String) {
    // Will show in Logcat
    Log.d("MomProj", "[$level] $message")
}
```

## **File-by-File Application**

### **Apply LoggingHelper to All Kotlin Files**

1. **Add TAG constant:**
```kotlin
private const val TAG = "ClassName"
```

2. **Replace all println() statements:**
```kotlin
// Before
println("Debug info: $value")

// After  
LoggingHelper.logDebug(TAG, "Debug info: $value")
```

3. **Add exception handling:**
```kotlin
try {
    riskyOperation()
} catch (e: Exception) {
    LoggingHelper.logException(TAG, "riskyOperation", e)
    throw e
}
```

4. **Add performance monitoring for critical operations:**
```kotlin
val startTime = System.currentTimeMillis()
performCriticalOperation()
val duration = System.currentTimeMillis() - startTime
LoggingHelper.logPerformanceWarning(TAG, "criticalOperation", duration, 3000L)
```

## **Critical Areas Requiring Debug Logging**

### **🔥 High Priority**
1. **Content Type Detection** - `ContentTypeUtils.kt`
2. **Firebase Storage Upload** - `FirebaseUtils.kt`
3. **Image Data Processing** - All data sources handling images
4. **Authentication Flow** - All auth-related classes
5. **Registration Process** - Mom/Doctor registration data sources

### **📊 Medium Priority**
1. **Profile Updates** - Profile data sources
2. **Data Mapping** - Entity/DTO mappers
3. **Network Requests** - All HTTP client usage
4. **Local Storage** - Database operations

### **📝 Low Priority**
1. **UI State Changes** - ViewModels
2. **Navigation** - Screen transitions
3. **Validation Logic** - Form validators

## **Debug Build Configuration**

Ensure `BuildConfig.IS_DEBUG` is properly configured:

```kotlin
// In build.gradle.kts
android {
    buildTypes {
        debug {
            buildConfigField("boolean", "IS_DEBUG", "true")
        }
        release {
            buildConfigField("boolean", "IS_DEBUG", "false")
        }
    }
}
```

## **Log Output Examples**

```
[DEBUG] [ContentTypeUtils] detectContentType called with path=profile_images/user123.jpg
[DEBUG] [ContentTypeUtils] base64 prefix=data:image/jpeg;base64,/9j/4AAQSkZJRgABAQEASA
[DEBUG] [ContentTypeUtils] Detected JPEG from data URL (jpeg)
[DEBUG] [ContentTypeUtils] Final result=image/jpeg

[DEBUG] [FirebaseUtils] Starting upload for path=profile_images/user123.jpg
[DEBUG] [FirebaseUtils] base64 length=125847
[DEBUG] [FirebaseUtils] Detected content type=image/jpeg
[DEBUG] [FirebaseUtils] Decoded 94385 bytes

[ERROR] [FirebaseUtils] Network Error in uploadImage: Status=400, Message=Invalid payload
```

## **Troubleshooting Common Issues**

### **Content Type Always "application/octet-stream"**
1. Check if `base64Image` parameter contains data URL prefix
2. Verify `path` parameter has correct file extension
3. Look for binary signatures in decoded data
4. Check LoggingHelper output for detection flow

### **iOS Build Issues After Adding Logging**
1. Ensure LoggingHelper import is correct
2. Check expect/actual implementations are in place
3. Verify BuildConfig is accessible in iOS targets

### **Performance Impact**
- LoggingHelper automatically chunks long messages
- Logging is disabled in release builds via `BuildConfig.IS_DEBUG`
- Use appropriate log levels (DEBUG for detailed info, ERROR for critical issues)
