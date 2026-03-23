# Global Error Handling - Sequence Diagram

## Current Implementation Flow

```mermaid
sequenceDiagram
    participant API as "API/Repository"
    participant VM as "ViewModel" 
    participant GEM as "GlobalErrorManager"
    participant GEVM as "GlobalErrorViewModel"
    participant ECM as "ErrorCodeMapper"
    participant DT as "DeferredText"
    participant UI as "GlobalErrorBottomSheet"
    participant Res as "Resource System"
    participant RetryCtx as "Retry Context"
    
    Note over API,RetryCtx: API Call with Error Handling
    API->>VM: HTTP 400/500 Error Response + ErrorCode
    alt 401 Authentication Error (Preserved)
        API->>VM: HTTP 401 Error
        VM->>VM: Handle 401 (Existing Flow)
        Note over VM: 401 flows unchanged - redirect to login
    else Other Error Codes (400, 500, etc.)
        VM->>RetryCtx: Store retry context (API call, params)
        VM->>GEM: globalErrorManager.showError(errorCode, retryContext)
    end
    
    Note over GEM,ECM: Specific Error Code Processing
    GEM->>GEVM: globalErrorViewModel.showError(errorCode, retryContext)
    GEVM->>ECM: getSpecificErrorString&#40;errorCode&#41;
    ECM-->>GEVM: ECOM_002 to error.ecom.002.message
    ECM->>ECM: isRetriable&#40;errorCode&#41; returns true or false
    GEVM->>GEVM: createSpecificDeferredText&#40;error.ecom.002.message&#41;
    
    Note over GEVM,UI: Global State Update (All Screens)
    GEVM-->>UI: uiState.isVisible = true (GLOBALLY)
    GEVM-->>UI: uiState.errorCode = "ECOM_002"
    GEVM-->>UI: uiState.message = DeferredText.resource&#40;error.ecom.002.message&#41;
    GEVM-->>UI: uiState.isRetriable = true
    GEVM-->>UI: uiState.retryContext = originalAPICall
    
    Note over UI,Res: Platform-Specific Resolution
    UI->>DT: deferredText.resolve() - EXTENSION
    alt Android Platform
        DT->>Res: getAndroidStringResource&#40;error.ecom.002.message&#41;
        Res-->>DT: Product not found OR المنتج غير موجود
    else iOS Platform
        DT->>Res: NSLocalizedString&#40;error.ecom.002.message&#41;
        Res-->>DT: Product not found OR المنتج غير موجود
    end
    DT-->>UI: Localized Specific Error Message
    
    Note over UI,RetryCtx: User Interaction with Retry
    alt User clicks Retry (if retriable)
        UI->>GEVM: handleEvent(RetryClicked)
        GEVM->>RetryCtx: getStoredApiCall()
        RetryCtx->>API: Re-invoke SAME original API call
        GEVM-->>UI: updateState(isVisible = false)
        Note over API,RetryCtx: Retry triggers exact same API
    else User clicks Dismiss
        UI->>GEVM: handleEvent(DismissClicked)
        GEVM-->>UI: updateState(isVisible = false)
        GEVM->>RetryCtx: clearRetryContext&#40;&#41;
    end
```

## Specific Error Code Mapping Examples

Based on the error code contract, here are specific mappings (not generalized):

### System Errors
- `SYS_001` → `"error.sys.001.message"` → "Internal Server Error" / "خطأ داخلي في الخادم"
- `SYS_002` → `"error.sys.002.message"` → "Service Unavailable" / "الخدمة غير متاحة"
- `SYS_010` → `"error.sys.010.message"` → "Unknown Error" / "خطأ غير معروف"

### Authentication Errors (401 Flow Preserved)
- `AUTH_001` → **Handled by existing 401 mechanism** (no global error sheet)
- `AUTH_002` → `"error.auth.002.message"` → "Invalid Credentials" / "بيانات اعتماد غير صالحة"
- `AUTH_003` → `"error.auth.003.message"` → "Token Expired" / "انتهت صلاحية الرمز"

### Validation Errors (400)
- `VAL_001` → `"error.val.001.message"` → "Validation Failed" / "فشل التحقق من الصحة"
- `VAL_002` → `"error.val.002.message"` → "Invalid Email Format" / "تنسيق البريد الإلكتروني غير صالح"
- `VAL_003` → `"error.val.003.message"` → "Password Too Weak" / "كلمة المرور ضعيفة جداً"

### E-commerce Errors (400/500)
- `ECOM_001` → `"error.ecom.001.message"` → "Product Not Found" / "المنتج غير موجود"
- `ECOM_002` → `"error.ecom.002.message"` → "Category Not Found" / "الفئة غير موجودة"
- `ECOM_005` → `"error.ecom.005.message"` → "Insufficient Stock" / "مخزون غير كافٍ"

## Retry Mechanism Details

### Retriable Error Codes
- ✅ **Retriable**: `SYS_001`, `SYS_002`, `SYS_003`, `ECOM_005`, `CART_004`, `ORDER_003`, `PAY_002`
- ❌ **Non-Retriable**: `VAL_001`, `VAL_002`, `AUTH_002`, `USER_002`, `ECOM_001`

### Retry Context Storage
```kotlin
data class RetryContext(
    val apiCall: suspend () -> Result<Any>,
    val errorCode: String,
    val timestamp: Long,
    val attemptCount: Int = 1
)
```

### Retry Flow Implementation
1. **API Call Fails** with specific error code (400/500)
2. **Store Retry Context** with original API call reference
3. **Show Global Bottom Sheet** with specific error message
4. **User Clicks Retry** → Re-invoke stored API call
5. **Success** → Hide sheet | **Failure** → Show updated error

## Key Components

### 1. GlobalErrorManager (Injectable Service)
```kotlin
class GlobalErrorManager(
    private val globalErrorViewModel: GlobalErrorViewModel
) {
    suspend fun showError(errorCode: String) {
        globalErrorViewModel.showError(errorCode)
    }
}
```

### 2. GlobalErrorViewModel (MVI Pattern)
```kotlin
class GlobalErrorViewModel(
    private val globalErrorUseCase: GlobalErrorUseCase
) : BaseViewModel<GlobalErrorUiState, GlobalErrorEffect, GlobalErrorEvent>
```

### 3. DeferredText System
```kotlin
sealed class DeferredText {
    data class Resource(val key: String) : DeferredText()
    data class Plain(val text: String) : DeferredText()
    data class Formatted(val key: String, val args: List<Any>) : DeferredText()
}
```

### 4. Cross-Platform Resolution
**Android (Target):**
```kotlin
@Composable
fun DeferredText.resolve(): String {
    return when (this) {
        is DeferredText.Resource -> getAndroidStringResource(key)
        is DeferredText.Plain -> text
        is DeferredText.Formatted -> stringResource(getAndroidStringResourceId(key), *args.toTypedArray())
    }
}
```

**iOS (Target):**
```swift
extension DeferredText {
    func resolve() -> String {
        switch self {
        case let resource as DeferredTextResource:
            return NSLocalizedString(resource.key, comment: "")
        case let plain as DeferredTextPlain:
            return plain.text
        case let formatted as DeferredTextFormatted:
            return String(format: NSLocalizedString(formatted.key, comment: ""), formatted.args)
        }
    }
}
```

## Current Issues to Fix

### ❌ Problem: Local Resolution Functions
The `GlobalErrorBottomSheet.kt` currently uses local resolver functions instead of the proper `DeferredText.resolve()` extensions:

```kotlin
// CURRENT (Wrong)
@Composable
private fun resolveDeferredText(deferredText: DeferredText): String {
    return when (deferredText) {
        is DeferredText.Resource -> {
            when (deferredText.key) {
                "error.category.system" -> stringResource(R.string.error_category_system)
                // ... hardcoded mappings
            }
        }
        // ...
    }
}
```

### ✅ Solution: Use Extension Functions
```kotlin
// TARGET (Correct)
@Composable
fun GlobalErrorBottomSheet() {
    val resolvedTitle = uiState.title.resolve()
    val resolvedMessage = uiState.message.resolve()
    val resolvedIcon = uiState.icon.resolve()
    val resolvedColor = uiState.iconColor.resolve()
}
```

This ensures:
- ✅ Consistent cross-platform behavior
- ✅ Proper integration with localization system
- ✅ Single source of truth for resource resolution
- ✅ Maintainable and scalable error handling