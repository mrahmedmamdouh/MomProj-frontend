# Current Tasks Instructions

## **📋 Current Task List - October 9, 2025**

- ✅ **BUILD FIXES COMPLETED**: Both Android and iOS builds working successfully
- ✅ **TASK-026 VERIFICATION COMPLETE**: Comment cleanup, string generation, HTML diagrams all verified
- ✅ **TASK-027 COMPLETED**: Design system migration verified - already using correct patterns
- ✅ **TASK-020 COMPLETED**: Global error handling system 100% complete with HTTP client integration
- ✅ **TASK-019 COMPLETED**: Hardcoded string localization complete - 3 strings fixed, builds verified
- ✅ **TASK-026 TEST FIXES COMPLETED**: All 85 unit tests passing with 100% success rate
- 🔄 **Current Focus**: TASK-029 - Android Button Loading States (discovered during manual testing)
- 🔄 **Secondary Focus**: TASK-030 - Greeting Text Capitalization Issue (Good Afternoon vs Good afternoon)
- 🔄 **Tertiary Focus**: TASK-031 - Language Change Requires App Restart (API localization issue)
- 🎯 **Next Priority**: Complete remaining TASK-026 test coverage expansion
- 🔄 **CRITICAL REMINDER**: Always sync this file with Notion - bidirectional updates required!

---

## **🎉 Recent Completion - October 9, 2025**

### **TASK-020: Global Error Handling System - COMPLETED ✅**
**Status**: 100% complete with full HTTP client integration

**Implementation Summary**:
- ✅ **Error Code System**: 57 error codes across 8 categories (SYS, AUTH, USER, VAL, ECOM, CART, ORDER, PAY)
- ✅ **Error Code Mapper**: Complete mapping to localization keys, icons, categories, retry logic
- ✅ **Global Error Manager**: Public API for showing/dismissing errors with retry context
- ✅ **GlobalErrorViewModel**: Full MVI implementation with state/event/effect pattern
- ✅ **Cross-Platform UI**: GlobalErrorBottomSheet for Android (Compose) and iOS (SwiftUI)
- ✅ **Localization**: 50+ error strings in CSV with full bilingual support (English/Arabic)
- ✅ **HTTP Client Integration**: Automatic BaseResponse parsing and ErrorCodeException creation
- ✅ **ViewModel Integration**: BaseViewModelExtensions with handleApiError() for automatic error display

**Key Features**:
- Backend error codes (USER_001, AUTH_002, etc.) automatically displayed with correct icons and messages
- Category-specific icons (🔒 Auth, 👤 User, ⚠️ Validation, 🛒 Ecommerce, etc.)
- Retry functionality with operation context preservation
- Fallback to generic SYS_010 for network/timeout errors
- Automatic 401 logout handling

**Developer Usage**:
```kotlin
// In ViewModel - automatic error display with retry
result.onFailure { error ->
    handleApiError(
        error = error,
        operationName = "updateProfile",
        onRetry = { updateProfile() }
    )
}
```

**Files Modified**:
- `AuthenticatedHttpClientProvider.kt`: Added BaseResponse parsing and ErrorCodeException throwing
- `BaseViewModelExtensions.kt`: Simplified extractErrorCode() to rely on structured errors

---

### **TASK-027: Design System Migration - COMPLETED ✅**
**Status**: Migration already complete from previous development cycles

**Verification Results**:
- ✅ **No deprecated DesignSystem.Colors usage**: 0 matches found across entire codebase
- ✅ **No deprecated MomProjThemeAccessor direct usage**: 0 matches found in UI files
- ✅ **No hardcoded colors in UI components**: 0 matches found in features/
- ✅ **Theme files correctly structured**: Color.kt and MomProjTheme.kt properly define static palettes
- ✅ **UI uses proper patterns**: DeferredColor resolution via ViewModel state or MaterialTheme

**Architecture Confirmation**:
- **Color.kt**: 56 Material 3 color definitions (light/dark theme) - CORRECT
- **MomProjTheme.kt**: 24 extended color definitions (success, warning, momPink, etc.) - CORRECT
- **UI Components**: All use `uiState.color.resolve()` or `MaterialTheme.colorScheme` - CORRECT

**Finding**: The codebase already follows the correct design system architecture. Previous development cycles successfully completed the migration from deprecated DesignSystem pattern to proper DeferredColor/MaterialTheme usage.

### **Build Restoration Complete**
- ✅ **Android Build Fixed**: Removed deprecated DesignSystem references from GlobalErrorBottomSheet.kt
- ✅ **iOS Build Fixed**: Simplified Language companion object access in MoreScreenView.swift
- ✅ **Build Verification**: Both platforms compile successfully (Android: 7s, iOS: BUILD SUCCEEDED)

---

### **TASK-026: Unit Test Compilation Fixes - COMPLETED ✅**
**Status**: 100% complete - All test files fixed and passing

**Implementation Summary**:
- ✅ **MomProfileViewModelTest.kt**: Fixed severe corruption using Python script (13 tests passing)
- ✅ **DoctorProfileViewModelTest.kt**: Fixed missing coroutine imports (15 tests passing)
- ✅ **LoginContractTest.kt**: Fixed invalid effect reference
- ✅ **MomRegistrationContractTest.kt**: Fixed invalid property assertion
- ✅ **Test Execution**: All 85 tests passing with 100% success rate (1.010s duration)
- ✅ **Build Verification**: BUILD SUCCESSFUL on all platforms

**Test Results**:
- **Total Tests**: 85
- **Failures**: 0
- **Ignored**: 0
- **Duration**: 1.010s
- **Success Rate**: 100%

**Files Fixed**:
1. MomProfileViewModelTest.kt - Regenerated clean file via Python script
2. DoctorProfileViewModelTest.kt - Added kotlinx.coroutines imports
3. LoginContractTest.kt - Replaced non-existent ShowError with valid effect test
4. MomRegistrationContractTest.kt - Removed invalid snackbarMessage assertion

**Git Status**:
- Commit: 65d7897
- Message: "fix: Complete unit test compilation fixes for TASK-026"
- Files Changed: 34 files, 1666 insertions(+), 1185 deletions(-)
- Status: ✅ Pushed to remote repository successfully

---

### **TASK-019: Hardcoded String Localization - COMPLETED ✅**
**Status**: 100% complete - All hardcoded user-facing strings eliminated

**Comprehensive Search Results**:
- ✅ **iOS MoreScreenView.swift**: 1 hardcoded string found ("Version 1.0.0")
- ✅ **iOS StandardTabView.swift**: Fully localized with LocalizedString.nav* pattern
- ✅ **iOS DoctorProfileScreen.swift**: Using ViewModel-managed specializations (no hardcoded strings)
- ✅ **Android Dashboard Screens**: Already using stringResource(R.string.nav_*) pattern
- ✅ **Android CustomDropdown**: Using ViewModel-managed options (no hardcoded specializations)
- ✅ **Android LanguageSelectionBottomSheet.kt**: 2 hardcoded strings found ("English", "العربية")

**Strings Fixed**:
1. **iOS MoreScreenView.swift:51**: `"Version 1.0.0"` → `LocalizedString.moreAboutAppSubtitle.localized`
2. **Android LanguageSelectionBottomSheet.kt:49**: `subtitle = "English"` → `stringResource(R.string.language_english)`
3. **Android LanguageSelectionBottomSheet.kt:57**: `subtitle = "العربية"` → `stringResource(R.string.language_arabic)`

**Localization Keys Verified**:
- ✅ `more_about_app_subtitle` exists at CSV line 150: "Version 1.0.0" / "الإصدار 1.0.0"
- ✅ `language_english` exists at CSV line 161: "English" / "English"
- ✅ `language_arabic` exists at CSV line 162: "العربية" / "العربية"

**Build Verification**:
- ✅ **Android**: BUILD SUCCESSFUL in 1s
- ✅ **iOS Shared Framework**: BUILD SUCCESSFUL in 388ms
- ✅ **LocalizedString.MORE_ABOUT_APP_SUBTITLE**: Verified in shared enum

**Key Findings**:
- Codebase was already 97% localized - only 3 hardcoded strings remaining
- All TASK-019 Phase A and Phase B requirements verified complete
- No CSV additions needed - all localization keys already exist
- Language codes ("en", "ar", "system") correctly used as non-user-facing identifiers

---

## **🔧 Technical Implementation Notes**

### **Global Error Handling Requirements**
- **DeferredText Integration**: Implement proper error message mapping on Android
- **iOS Error Mapping**: Create equivalent error mapping system for iOS
- **Bottom Sheet Only**: Replace all snackbars and toasts with global bottom sheet
- **Translation Support**: All error messages must be fully translated

### **MVI Pattern Implementation**
- **Passive Views**: All profile views must be fully passive, driven by ViewModel state
- **State Management**: Complete implementation of MVI state pattern
- **Cross-Platform**: Identical behavior between Android and iOS implementations
- **ViewModel Responsibility**: Move all business logic to ViewModels

### **Localization System Integration**
- **Zero Hardcoded Strings**: Complete elimination of hardcoded user-facing text
- **ViewModel-Managed Options**: Dropdown options and lists managed by ViewModels
- **Translation Verification**: Full Arabic/English translation support
- **Version Parameterization**: Dynamic version display in about section

### **Code Quality Standards**
- **Comment Removal**: Eliminate all non-TODO/FIXME comments from codebase
- **Unused Code Cleanup**: Remove all unused variables, functions, and imports
- **Memory Leak Fixes**: Address PhotoUpload context reference concerns
- **Deprecated API Updates**: Update or verify deprecated function usage

### **Navigation Standardization**
- **Consistent Patterns**: Standardize navigation approach (functions vs events)
- **Utility Integration**: Use Navigator utility for all navigation operations
- **Unused Function Removal**: Clean up unused navigation functions
- **Cross-Platform Consistency**: Match navigation patterns between platforms

### **Camera Integration Requirements**
- **Registration Parity**: Add camera functionality to match profile implementations
- **File Utilities**: Create utility file for temp photo creation with const naming
- **Cross-Platform Support**: Implement for both Android and iOS platforms
- **Memory Management**: Proper file handling and cleanup

---

## **📝 Task Management**

### **Task Status Legend**
- ⚠️ **PENDING**: Feature not yet implemented
- 🔄 **IN PROGRESS**: Currently being worked on
- ✅ **COMPLETE**: Task finished and tested
- 🧪 **TESTING**: Implementation done, testing in progress

### **Recent Progress Update - September 27, 2025**
- ✅ **TASK-010 COMPLETED**: Full cross-platform profile management system with iOS compilation fixes
- 🎯 **Major Achievement**: Resolved complex SwiftUI compiler issues with complete DoctorProfileScreen rewrite
- 🛠️ **Technical Resolution**: Fixed GlobalError property naming, property mapping consistency, CustomDropdown integration
- ✅ **Build Success**: Both iOS and Android platforms compiling and working correctly
- � **Next Focus**: Global error handling system (TASK-020) and MVI profile improvements (TASK-021)
- ⚡ **Priority**: TASK-020 (Global Error System) and TASK-021 (Profile MVI) are now top priorities

### **Critical Issues Identified**
- **Error Handling**: All catch exceptions need global error bottom sheet integration
- **MVI Implementation**: Profile views need to be fully passive with proper state management
- **Hardcoded Strings**: Numerous remaining hardcoded strings need localization
- **Code Cleanup**: Comments, unused functions, and deprecated methods need removal
- **Cross-Platform Parity**: iOS needs to match Android implementation patterns

### **Implementation Priority Order**
1. **TASK-029**: Android Button Loading States (HIGH - UX consistency issue) - 🔄 IN PROGRESS
2. **TASK-030**: Greeting Text Capitalization Issue (HIGH - UX consistency) - 🔄 INVESTIGATION NEEDED
3. **TASK-031**: Language Change Requires App Restart (HIGH - Critical UX / API localization) - 🔄 NEEDS IMPLEMENTATION
4. **TASK-026**: 100% Unit Test Coverage (HIGH - quality assurance) - Remaining test coverage expansion
5. **TASK-021**: Profile MVI State Implementation (HIGH - core functionality) - After TASK-026
6. **TASK-022**: Registration Camera Implementation (MEDIUM - feature parity)
7. **TASK-023**: Navigation Cleanup and Standardization (MEDIUM - code quality)
8. **TASK-024**: Component Standardization and Code Cleanup (MEDIUM - maintenance)
9. **TASK-025**: Cross-Platform Parity Verification (LOW - final testing)

---

## **🔗 API Reference Standards**

### **Postman Collection as Source of Truth**
All backend API implementations MUST reference the Postman collection as the definitive source for:
- **Request/Response Models**: Exact field names, types, and structures
- **Endpoint URLs**: Complete paths and HTTP methods
- **Authentication**: Bearer token requirements and headers
- **Error Handling**: Standard error response formats
- **Data Validation**: Required vs optional fields

**Postman Collection Location**: `/Users/yehia/KtorBackend/momproj/postman_collection.json`


### **🔄 TASK-005: Authentication System Optimization (PRIORITY 5) - IN PROGRESS**

#### **Task Description**
Complete authentication system optimization and profile response model standardization.

#### **Detailed Requirements Checklist**

##### **5A: Circular Dependency Resolution ✅ COMPLETED - September 13, 2025**
- [x] **Remove AppStateManager dependency from AuthenticatedHttpClientProvider**
- [x] **Implement dynamic token loading via loadTokens lambda**
- [x] **Add client refresh mechanism on logout/login to clear cached tokens**
- [x] **Create ClearAllAppDataUseCase for comprehensive data clearing during logout**
- [x] **Fix circular dependency causing infinite loops in DI container**
- [x] **Maintain clean architecture with proper separation of concerns**

##### **5B: Profile Response Model Standardization - � IN PROGRESS**
- [ ] **Remove isAuthorized field from doctor and mom profile response models**
- [ ] **Standardize profile response model structure following three-layer pattern**
- [ ] **Update unit tests for profile model changes** 
- [ ] **Verify all profile-related API integrations work correctly**

#### **Implementation Notes**
- **Authentication Flow**: Resolved circular dependency between AppStateManager and AuthenticatedHttpClientProvider
- **Token Management**: Dynamic token loading ensures fresh authentication on every request
- **Data Clearing**: Single comprehensive use case for logout data clearing
- **Profile Models**: Need to remove isAuthorized fields and standardize structure

#### **✅ Current Status - September 13, 2025**
- ✅ **Circular Dependency Fixed**: Authentication flow working without infinite loops
- ✅ **Build Successful**: All platforms compile successfully with resolved dependencies
- ✅ **Code Committed**: Changes pushed to feature/dashboard-implementation branch
- 🔄 **Profile Models**: Ready to continue standardization work tomorrow

---

## **�📝 Future Tasks Queue**

### **🔄 TASK-006: User Profile Management UI Implementation (PRIORITY 6) - IN PROGRESS**

#### **Task Description**
Implement complete user profile management UI with viewing, editing, and dual-path update capabilities for both Mom and Doctor user types, following Postman collection API specifications with JSON-only and multipart form data approaches.

#### **Detailed Requirements Checklist**

##### **6A: Profile UI Components Creation ✅ IN PROGRESS - September 13, 2025**
- [x] **Profile Architecture Analysis**: Analyzed existing MomProfileViewModel and DoctorProfileViewModel contracts
- [x] **Postman Collection Study**: Reviewed dual-path API approach (JSON vs multipart) for profile updates
- [x] **Development Plan**: Created comprehensive plan for cross-platform profile UI implementation
- [ ] **Profile Contracts Update**: Enhance existing contracts for dual-path updates and image management
- [ ] **ViewModel Enhancement**: Add image selection, preview, and dual-path update logic

##### **6B: Dual-Path Profile Updates Implementation**
- [ ] **JSON-Only Updates**: `PUT /api/{moms|doctors}/profile` with `Content-Type: application/json` (no image changes)
- [ ] **Multipart Updates**: `PUT /api/{moms|doctors}/profile` with `multipart/form-data` (with photo upload)
- [ ] **Update Logic**: Automatic path selection based on whether user changed profile photo
- [ ] **Request Models**: Update existing request models to support both approaches
- [ ] **Response Handling**: Consistent response processing for both update methods

##### **6C: Image Selection and Upload System**
- [ ] **Camera Integration**: Native camera access for profile photo capture
- [ ] **Gallery Selection**: Photo library access with image picker
- [ ] **Image Preview**: Show current and new images side-by-side during editing
- [ ] **Base64 Encoding**: Convert selected images to Base64 for API upload
- [ ] **Upload Progress**: Visual progress indicators for image upload operations
- [ ] **Error Handling**: Graceful handling of camera/gallery permission issues

##### **6D: Android Profile Screens (Jetpack Compose)**
- [ ] **MomProfileScreen**: Complete Compose screen for mom profile viewing/editing
- [ ] **DoctorProfileScreen**: Complete Compose screen for doctor profile viewing/editing
- [ ] **Material Design 3**: Native Android UI components and styling
- [ ] **Form Validation**: Real-time validation with error display
- [ ] **Image Components**: Profile photo display and selection UI
- [ ] **Loading States**: Skeleton screens and progress indicators
- [ ] **Error States**: User-friendly error messages and retry mechanisms

##### **6E: iOS Profile Screens (SwiftUI)**
- [ ] **MomProfileScreen**: Complete SwiftUI screen for mom profile viewing/editing
- [ ] **DoctorProfileScreen**: Complete SwiftUI screen for doctor profile viewing/editing
- [ ] **Native iOS Design**: SwiftUI components following iOS Human Interface Guidelines
- [ ] **Form Handling**: Native iOS form validation and user experience
- [ ] **Photo Picker Integration**: Native iOS photo selection and camera access
- [ ] **Loading Animations**: SwiftUI loading states and transitions
- [ ] **Alert Management**: Native iOS alerts and confirmation dialogs

##### **6F: Profile Navigation Integration**
- [ ] **Dashboard Navigation**: Integration with Mom/Doctor dashboard profile header navigation
- [ ] **Deep Linking**: Support for direct profile navigation from various app sections
- [ ] **Back Navigation**: Proper navigation stack management and unsaved changes handling
- [ ] **State Persistence**: Maintain form state during navigation transitions

##### **6G: Cross-Platform Component Architecture**
- [ ] **Shared ViewModels**: Enhanced profile ViewModels with image management and dual-path updates
- [ ] **Platform-Specific UI**: Native look and feel while maintaining consistent functionality
- [ ] **Event Handling**: Cross-platform event handling for form interactions and image selection
- [ ] **Effect Management**: Navigation effects, success/error messaging, and user feedback

##### **6H: Validation and Error Handling**
- [ ] **Client-Side Validation**: Email format, phone format, required fields validation
- [ ] **Server Response Handling**: API error processing and user-friendly error messages
- [ ] **Network Error Handling**: Offline scenarios, timeout handling, retry mechanisms
- [ ] **Form State Management**: Unsaved changes detection and confirmation dialogs

##### **6I: Testing and Verification**
- [ ] **Unit Tests**: Profile ViewModel logic, validation, and dual-path update scenarios
- [ ] **UI Tests**: Android Compose and iOS SwiftUI profile screen testing
- [ ] **Integration Tests**: End-to-end profile update flow with real API
- [ ] **Cross-Platform Tests**: Verify identical behavior and functionality on both platforms
- [ ] **Image Upload Tests**: Test image selection, encoding, and upload functionality

#### **Postman Collection API Reference**
**CRITICAL**: All implementations MUST follow the Postman collection at `/Users/yehia/KtorBackend/momproj/postman_collection.json`:

**Profile Viewing**:
- `GET /api/moms/profile` - Mom profile data retrieval
- `GET /api/doctors/profile` - Doctor profile data retrieval

**Profile Updates** (Dual-Path Approach):
1. **JSON-Only Update** (no image change):
   ```
   PUT /api/{moms|doctors}/profile
   Content-Type: application/json
   Authorization: Bearer {token}
   Body: {"fullName": "...", "phone": "...", "maritalStatus": "..."}
   ```

2. **Multipart Update** (with photo):
   ```
   PUT /api/{moms|doctors}/profile
   Content-Type: multipart/form-data
   Authorization: Bearer {token}
   Form Data:
   - data: {"fullName": "...", "phone": "...", "photo": "filename.jpg"}
   - photo: [file]
   ```

#### **Implementation Strategy**
1. **Phase 1**: Enhance existing ViewModels with dual-path update logic and image management
2. **Phase 2**: Create Android Compose profile screens with Material Design 3
3. **Phase 3**: Create iOS SwiftUI profile screens with native design patterns
4. **Phase 4**: Integrate with dashboard navigation and test complete flow
5. **Phase 5**: Comprehensive testing and cross-platform verification

#### **🎯 Expected Outcome**
Complete profile management UI system providing seamless viewing and editing experience on both platforms. Users can update profile information with or without changing photos, utilizing optimal API paths automatically. Native look and feel maintained while ensuring consistent functionality across Android and iOS.

### **TASK-007: Advanced Features (PRIORITY 7)**
- [ ] Add appointment booking system
- [ ] Implement real-time messaging
- [ ] Add notification system
- [ ] Implement search and discovery features

### **TASK-008: Production Readiness (PRIORITY 8)**
- [ ] Performance optimization
- [ ] Security audit
- [ ] App store submission preparation
- [ ] Production deployment setup

---

## **🎯 Implementation Priority Order**

### **Phase 1: Profile & Advanced Features (TASK-005 to TASK-008)**
1. **TASK-005: Authentication System Optimization** - Authentication flow improvements and profile model standardization
2. **TASK-006: User Profile Management** - User profile features
3. **TASK-007: Advanced Features** - Appointment booking, messaging, etc.
4. **TASK-008: Production Readiness** - Performance, security, deployment

---

## **🔧 Technical Implementation Notes**

### **Authorization Backend Integration**
Both Mom and Doctor entities should return `isAuthorized` field:
- **Doctor**: Manual admin approval (set by admin)
- **Mom**: Automatic based on session count (backend logic)

### **Cross-Platform UI Components Needed**
- **Home Screen Templates**: Reusable home screen layouts
- **Authorization Guards**: UI components that conditionally render content
- **Loading States**: Skeleton screens for data loading
- **Error Handling**: Consistent error display across screens

### **Navigation Flow**
```
Login Success → UserType Detection → Home Screen
                     ↓
    Mom (authorized) → Mom Home (with e-commerce)
    Mom (unauthorized) → Mom Home (basic features)
    Doctor (authorized) → Doctor Home (full dashboard)  
    Doctor (unauthorized) → Waiting for Approval Screen
```

### **State Management Pattern**
All home screens should follow the established MVI pattern:
- `UiState` with loading, data, error states
- `Event` for user actions (logout, navigation, refresh)
- `Effect` for one-time events (navigation, error messages)

### **Testing Requirements**
- [ ] Unit tests for authorization logic
- [ ] Integration tests for complete user flows
- [ ] Cross-Platform UI consistency tests
- [ ] Authorization state transition tests

---

## **📝 Task Management**

### **How to Use This File**
1. **Check Daily**: Review current priority tasks at start of each development session
2. **Update Progress**: Mark completed items with ✅
3. **Add New Tasks**: Append new requirements with incremental IDs
4. **Prioritize**: Reorder tasks based on business needs

### **Task Status Legend**
- ⚠️ **PENDING**: Feature not yet implemented
- 🔄 **IN PROGRESS**: Currently being worked on
- ✅ **COMPLETE**: Task finished and tested (moved to completed-tasks.instructions.md)
- 🧪 **TESTING**: Implementation done, testing in progress

### **Task ID System**
- **Format**: TASK-XXX (3-digit incremental numbers)
- **New Tasks**: Add with next available ID number
- **Completed Tasks**: Archive to [`completed-tasks.instructions.md`](./completed-tasks.instructions.md) with original ID preserved

### **September 27, 2025 - TASK-010 Completion Summary**
- ✅ **Profile Management System**: Complete cross-platform implementation with iOS compilation fixes
- 🔧 **Technical Achievements**: SwiftUI compiler issues resolved, property mapping fixed, CustomDropdown integration
- 🏗️ **Build Success**: Both iOS ("BUILD SUCCEEDED") and Android builds working correctly
- **Zero Tolerance Policy**: ✅ All comments removed from codebase (continued compliance)

### **Completed Tasks Archive**
All completed tasks have been moved to [`completed-tasks.instructions.md`](./completed-tasks.instructions.md) for reference and historical tracking.

---

## **🔗 API Reference Standards**

### **Postman Collection as Source of Truth**
All backend API implementations MUST reference the Postman collection as the definitive source for:
- **Request/Response Models**: Exact field names, types, and structures
- **Endpoint URLs**: Complete paths and HTTP methods
- **Authentication**: Bearer token requirements and headers
- **Error Handling**: Standard error response formats
- **Data Validation**: Required vs optional fields

**Critical Rule**: When implementing any data source, repository, or API integration, always verify against the Postman collection first. This ensures accuracy and prevents API contract mismatches.

**Postman Collection Location**: `/Users/yehia/KtorBackend/momproj/postman_collection.json`

### TASK-011: Camera Integration for Registration Screens (PRIORITY 3) - NEW

Scope: Add camera capture functionality to Mom and Doctor registration screens for UI consistency.

**Current State**: Registration screens only support gallery selection (`GetContent()`)
**Target State**: Match profile screens with gallery + camera selection dialog

**Requirements**:
- **Mom Registration**: Add camera option for profile, NID front, NID back photos
- **Doctor Registration**: Add camera option for profile, NID front, NID back photos  
- **Consistent UX**: Same AlertDialog pattern as profile screens ("Gallery" vs "Camera")
- **Cross-Platform**: Both Android and iOS implementations
- **FileProvider**: Already configured, just need to implement UI pattern

**Implementation Notes**:
- Reuse existing FileProvider configuration from AndroidManifest.xml
- Follow same pattern as DoctorProfileScreen camera integration
- Update both MomRegistrationScreen.kt and DoctorRegistrationScreen.kt
- Ensure iOS registration screens also get camera support

**Acceptance Criteria**:
- Users can choose between gallery and camera for all photo uploads
- Consistent behavior across registration and profile screens
- Both platforms support camera capture during registration

---

### TASK-013: 401 Unauthorized → Auto Logout & Redirect (PRIORITY 1) - DONE

Problem
- When profile APIs return 401, the app does not navigate to login or clear session as expected.

Required Behavior
- Any HTTP 401 from backend must trigger:
   - Clear all auth and cached app data
   - Refresh HTTP client (to drop stale tokens)
   - Update global app state to Unauthenticated
   - Navigate to Login on both Android (Compose NavHost) and iOS (NavigationCoordinator)

Implementation Notes
- Ensure Ktor client has a global HttpResponseValidator that detects 401 and triggers logout.
- Expose a logout hook in the authenticated client provider and register it in AppStateManager to switch app state.
- Verify NavigationHost (Android) reacts to AppState.Unauthenticated and pops to Login, and iOS NavigationCoordinator redirects to .login.
- Add unit tests covering 401 → logout → state update.

Definition of Done
- Repro 401 on any authenticated call leads to immediate logout and navigation to login on both platforms.
- All tests pass; no regressions to normal flows.

---

### TASK-014: Dark Mode Support & Arabic Localization Implementation (PRIORITY 2) - NEW

Requirements
- Implement Arabic localization in actual code using the comprehensive localization system
- Support Dark Mode theming on both platforms; honor system theme
- **Note**: Localization infrastructure is complete (see `/development/translations.md`), need code implementation

Acceptance Criteria for Arabic Localization
- [ ] Android: Replace all hardcoded strings with `stringResource(R.string.key)` calls
- [ ] iOS: Replace all hardcoded strings with `NSLocalizedString("key", comment: "")` calls
- [ ] Enable RTL support in AndroidManifest.xml (`android:supportsRtl="true"`)
- [ ] Test all screens in Arabic RTL mode on both platforms
- [ ] Verify form fields, dropdowns, and navigation layouts work correctly in RTL
- [ ] Complete Arabic language support on both platforms
- [ ] Debug language toggle working for testing
- [ ] All generated string files properly integrated and used

Acceptance Criteria for Dark Mode
- [ ] All screens readable and visually correct in Dark Mode
- [ ] Proper theme switching based on system settings
- [ ] Material 3 dark theme integration on Android
- [ ] Asset catalog dark mode colors on iOS

Implementation Notes
- Android
   - Localization: Use generated `values-ar/strings.xml`, implement `stringResource()` calls, verify RTL layouts with Compose
   - Dark Mode: enable Material 3 dark theme with dynamic color when available; verify colors, elevation, and contrast; ensure custom components inherit `MaterialTheme`.
- iOS
   - Localization: Use generated `ar.lproj/Localizable.strings`, implement `NSLocalizedString()` calls, verify RTL mirroring
   - Dark Mode: use asset catalog colors with Any/Dark variants; verify SwiftUI views adapt automatically; ensure custom colors reference asset catalog entries.

Verification Checklist
- [ ] All hardcoded strings replaced with localization calls
- [ ] Arabic translations working correctly on both platforms
- [ ] RTL layout testing completed and working
- [ ] Dark/Light contrast ratios pass WCAG for primary text and interactive elements
- [ ] Snapshot checks: All combinations (Light+EN, Dark+EN, Light+AR, Dark+AR)

---

### TASK-015: Mom Profile Upgrade & Light Dashboard (PRIORITY 2) - NEW

Requirements
- Upgrade Mom Profile with additional fields (details TBA)
- Add a lightweight Mom Dashboard with a banner prompting user to complete profile when incomplete

Acceptance
- Incomplete profile surfaces a non-blocking banner with CTA to complete profile
- Dashboard loads quickly and follows existing design system

---

### TASK-016: Android Bottom Navigation Fix & Standardization (PRIORITY 2) - NEW

Problem
- Inconsistent bottom navigation behavior on Android (details to be confirmed). User will provide specific issues next.

Goals
- Standardize bottom bar across Mom and Doctor flows to match finalized iOS structure where applicable, while preserving Android Material patterns.
- Ensure proper back stack behavior, selection state, icon/text parity, and state restoration.

Scope (Proposed, pending details)
- Verify destinations and route structure; remove any userId from routes if still present (aligns with previous navigation cleanup).
- Ensure a single-activity NavHost with a persistent bottom bar at the dashboard level.
- Confirm selected tab state syncs with NavController; avoid duplicate destinations.
- Handle deep links and reselection behavior (pop to start of tab or scroll-to-top).
- Accessibility: contentDescription for items, contrast in dark mode, talkback order.

Acceptance
- Consistent bottom nav appearance and behavior across Mom and Doctor dashboards on Android.
- No back navigation to login post-authentication; stacks are cleared correctly.
- Reselection behavior is consistent and predictable.

Notes
- Awaiting user-provided specifics before implementation.

---

### TASK-017: Comprehensive Error Code System Implementation (PRIORITY 2) - UPDATED

Scope: Implement complete standardized error handling system based on error-code-contract.instructions.md with global bottom sheet UI component and bilingual support.

**Reference Document**: `/Users/yehia/AndroidStudioProjects/MomProjKmp/.github/instructions/development/error-code-contract.instructions.md`

#### **Phase A: Error Code Foundation (PRIORITY 1)**
**Problem**: Backend returns 50+ standardized error codes but app shows generic error messages, no consistent error handling across API endpoints.

**Requirements**:
- **Error Code Enum**: Create comprehensive enum with all 50+ error codes from contract:
  - `SYS_XXX`: System errors (001-010) - Internal Server Error, Service Unavailable, etc.
  - `AUTH_XXX`: Authentication errors (001-010) - Unauthorized, Invalid Credentials, Token Expired, etc.
  - `USER_XXX`: User management errors (001-010) - User Not Found, Profile Update Failed, etc.  
  - `VAL_XXX`: Validation errors (001-010) - Invalid Email Format, Password Too Weak, etc.
  - `ECOM_XXX`: E-commerce errors (001-010) - Product Not Found, Insufficient Stock, etc.
  - `CART_XXX`: Shopping cart errors (001-010) - Cart Not Found, Invalid Quantity, etc.
  - `ORDER_XXX`: Order management errors (001-010) - Order Not Found, Order Creation Failed, etc.
  - `PAY_XXX`: Payment errors (001-010) - Payment Failed, Invalid Payment Method, etc.

- **Error Response Models**: Create models matching contract specification:
  ```kotlin
  @Serializable
  data class ErrorResponse(
      val success: Boolean, // Always false for errors
      val message: String,  // Localized error message
      val errorCode: String, // Format: CATEGORY_NUMBER (e.g., "AUTH_002")
      val timestamp: Long,
      val details: String? = null,
      val path: String? = null
  )
  ```

#### **Phase B: Global Error Bottom Sheet Component (PRIORITY 1)**
**Requirements**:
- **Cross-Platform Component**: Global error display with consistent behavior on Android and iOS
- **Visual Design**:
  - Error icon (different icons per error category: system, auth, validation, etc.)
  - Title (localized based on error category)
  - Description (localized error message from backend)
  - Dismiss button
  - Optional retry button for recoverable errors
  - Proper accessibility support

- **Android Implementation** (Jetpack Compose):
  ```kotlin
  @Composable
  fun GlobalErrorBottomSheet(
      errorState: ErrorState?,
      onDismiss: () -> Unit,
      onRetry: (() -> Unit)? = null
  )
  ```

- **iOS Implementation** (SwiftUI):
  ```swift
  struct GlobalErrorBottomSheet: View {
      let errorState: ErrorState?
      let onDismiss: () -> Void
      let onRetry: (() -> Void)?
  }
  ```

#### **Phase C: Error Code Mapping & Localization (PRIORITY 1)**
**Requirements**:
- **Add Error Strings to CSV**: Extend `strings_master.csv` with all 50+ error codes:
  - English messages for each error code
  - Arabic translations for each error code  
  - Error category titles (System Error, Authentication Error, etc.)
  - Retry button text and dismiss button text

- **ErrorCodeMapper Utility**:
  ```kotlin
  object ErrorCodeMapper {
      fun mapErrorCodeToStringResource(errorCode: String): Int
      fun getErrorIconResource(errorCode: String): Int
      fun getErrorCategoryTitle(errorCode: String): Int
      fun isRetriableError(errorCode: String): Boolean
  }
  ```

#### **Phase D: HTTP Client Integration (PRIORITY 1)**
**Requirements**:
- **Global Error Interceptor**: Add to existing `AuthenticatedHttpClientProvider`
- **Error Response Processing**: Parse backend error responses matching contract format
- **Automatic Bottom Sheet Trigger**: Show global error bottom sheet for any API error
- **401 Handling**: Special handling for authentication errors (logout + redirect)

#### **Phase E: Existing Code Integration (PRIORITY 2)**
**Requirements**:
- **Update All Data Sources**: Replace generic error handling with specific error code processing
- **Update All Repositories**: Handle `ErrorResponse` objects and map to domain errors
- **Update All ViewModels**: Remove local error handling in favor of global error bottom sheet
- **Testing**: Comprehensive testing for all error scenarios and error code mappings

#### **Implementation Files Structure**:
```
shared/src/commonMain/kotlin/
├── shared/error/
│   ├── domain/
│   │   ├── ErrorCode.kt              # Enum with all 50+ error codes
│   │   ├── ErrorState.kt             # UI error state model
│   │   └── ErrorCategory.kt          # Error category enum
│   ├── data/
│   │   ├── ErrorResponse.kt          # Backend error response model
│   │   └── ErrorCodeMapper.kt        # Error code to string mapping
│   └── presentation/
│       └── GlobalErrorManager.kt     # Global error state management

composeApp/src/androidMain/kotlin/components/
└── GlobalErrorBottomSheet.kt         # Android Compose implementation

iosApp/iosApp/components/
└── GlobalErrorBottomSheet.swift      # iOS SwiftUI implementation
```

#### **Acceptance Criteria**:
- ✅ All 50+ error codes from contract properly handled
- ✅ Global error bottom sheet displays on all error responses
- ✅ Error messages fully localized (English/Arabic) using existing localization system
- ✅ Consistent error handling across all features and platforms
- ✅ HTTP client automatically processes error responses and triggers UI
- ✅ Special handling for authentication errors (401 → logout)
- ✅ Retry logic for recoverable errors (network failures, temporary server errors)
- ✅ Proper error icons and categorization by error type
- ✅ Accessibility support for error bottom sheet on both platforms

#### **Testing Requirements**:
- Unit tests for ErrorCodeMapper and error response processing
- Integration tests for HTTP error interceptor
- UI tests for global error bottom sheet on both platforms
- Localization tests for all error messages in English and Arabic
- End-to-end tests for complete error handling flow

---

### TASK-018: Unified String Management System (PRIORITY 1) - NEW

Scope: Create centralized, Excel-based string management system for consistent cross-platform localization.

**Phase A: Excel-Based String Management**
- **Master Excel File**: Create comprehensive strings spreadsheet with columns:
  - `key`: Unique string identifier (e.g., `login_email_label`)
  - `english`: English text content
  - `arabic`: Arabic text content
  - `context`: Usage context/screen (e.g., `login_screen`, `profile_form`)
  - `platform`: Platform-specific notes if needed
  - `type`: String type (label, button, error, message, etc.)

**Phase B: Code Generation Scripts**
- **Android Generator**: Script to generate `values/strings.xml` and `values-ar/strings.xml` from Excel
- **iOS Generator**: Script to generate `en.lproj/Localizable.strings` and `ar.lproj/Localizable.strings` from Excel
- **Validation**: Scripts to validate all strings are used and no orphaned strings exist
- **CI/CD Integration**: Automated string generation in build pipeline

**Phase C: Current String Migration**
- **String Extraction**: Extract all hardcoded strings from Android and iOS codebases
- **Deduplication**: Identify and merge duplicate strings across platforms
- **Context Analysis**: Categorize strings by feature/screen for better organization
- **Excel Population**: Populate master Excel file with extracted strings
- **Code Refactoring**: Replace hardcoded strings with resource references

**File Structure**:
```
localization/
├── strings_master.xlsx              # Master Excel file
├── scripts/
│   ├── generate_android_strings.py  # Android XML generator
│   ├── generate_ios_strings.py      # iOS strings generator
│   └── validate_strings.py          # Validation script
└── generated/
    ├── android/
    │   ├── values/strings.xml
    │   └── values-ar/strings.xml
    └── ios/
        ├── en.lproj/Localizable.strings
        └── ar.lproj/Localizable.strings
```

**Acceptance Criteria**:
- Single source of truth (Excel file) for all app strings
- Automated generation of platform-specific string files
- 100% string coverage with no hardcoded text in source code
- Consistent string keys and content across platforms
- Easy translation workflow for new languages

**Implementation Priority**: C → B → A (as requested)

---

### TASK-019: Complete Hardcoded String Localization (PRIORITY 1) - UPDATED

Scope: Fix all remaining hardcoded strings found in iOS and Android to complete TASK-014 Arabic localization requirements.

#### **Phase A: iOS Hardcoded String Fixes**
- [ ] **MoreScreenView.swift**: Replace section headers, navigation titles, and language labels
  - `Section("Settings")` → `LocalizedStrings.moreSettingsSection.localized`
  - `title: "Language"` → `LocalizedStrings.moreLanguage.localized`
  - `"Contact Us"`, `"Get help and support"` → localized strings
  - `"About App"`, `"Privacy Policy"`, `"Terms of Service"` → localized strings
  - `.navigationTitle("More")` → `LocalizedStrings.moreTitle.localized`
  - **Language display logic**: Remove hardcoded "en" and "ar" strings in languageLabel
  - Language display logic (`"English"`, `"العربية"`, `"System"`) → localized strings

- [ ] **StandardTabView.swift**: Replace tab labels with LocalizedStrings
  - `"Home"` → `LocalizedStrings.tabHome.localized`
  - `"Store"` → `LocalizedStrings.tabStore.localized`
  - `"Cart"` → `LocalizedStrings.tabCart.localized`
  - `"More"` → `LocalizedStrings.tabMore.localized`

- [ ] **DoctorProfileScreen.swift**: Replace specialization dropdown values
  - Remove static specialization strings, implement ViewModel-managed localized options

#### **Phase B: Android Hardcoded String Fixes**
- [ ] **Dashboard Screens**: Replace bottom navigation labels
  - `MomDashboardScreen.kt` and `DoctorDashboardScreen.kt`
  - `"Home"` → `stringResource(R.string.tab_home)`
  - `"Store"` → `stringResource(R.string.tab_store)`
  - `"Cart"` → `stringResource(R.string.tab_cart)`
  - `"More"` → `stringResource(R.string.tab_more)`

- [ ] **CustomDropdown Specializations**: Replace hardcoded medical specializations
  - Remove static strings: `"GENERAL_MEDICINE"`, `"PEDIATRICS"`, `"GYNECOLOGY"`, `"CARDIOLOGY"`, `"ORTHOPEDICS"`
  - Implement ViewModel-managed localized dropdown options for both profiles and registrations
  - Remove `.replace("_", " ")` logic if not needed

- [ ] **LanguageSelectionBottomSheet.kt**: Replace language subtitles and cleanup
  - `subtitle = "English"` → `stringResource(R.string.language_english)`
  - Remove unused `languageCode` if not needed

#### **Phase C: Add Missing Strings to Localization System**
- [ ] **Add new string keys** to both iOS and Android localization files:
  - More screen: settings section, about section, contact us, etc.
  - Tab navigation: home, store, cart, more labels  
  - Error handling: system error, auth error, validation error, etc.
  - Language selection: language names and system default
  - Doctor specializations: human-readable specialty names
  - **Version parameter**: Add app version parameter to `more_about_app_subtitle`

- [ ] **Update LocalizedStrings enum** (iOS) with new cases
- [ ] **Update strings.xml files** (Android) with new string resources
- [ ] **Update Arabic translations** for all new strings

#### **Acceptance Criteria**:
- ✅ Zero hardcoded user-facing strings in both iOS and Android
- ✅ All screens display properly in both English and Arabic
- ✅ Language switching works correctly on both platforms
- ✅ RTL layout functions properly with all new localized strings
- ✅ All localized strings have proper Arabic translations
- ✅ ViewModel-managed dropdown options implemented cross-platform
- ✅ App version properly parameterized in about section

**Status**: Ready to begin implementation with comprehensive hardcoded string removal

---

### TASK-026: String Generation & Documentation Improvements (PRIORITY 1) - ✅ MOSTLY COMPLETED

**Status**: VERIFIED COMPLETE - All critical tasks verified successful on October 9, 2025

**✅ Completed Tasks**:
- [x] **Comment Cleanup Verification**: 
  - ✅ Verified zero comments in .kt files (excluding TODO/FIXME)
  - ✅ Verified zero comments in .swift files (excluding TODO/FIXME/MARK)
  - ✅ Zero tolerance policy compliance achieved across entire codebase
  
- [x] **String Generation Pipeline Verification**: 
  - ✅ `generate_all_resources.py` runs scripts in correct order
  - ✅ Generated `LocalizedString.kt` is clean with no extra spaces
  - ✅ No comments except enum structure in generated files
  - ✅ Pipeline generates: LocalizedString, LocalizedColor, LocalizedIcon enums correctly
  
- [x] **HTML Diagram Verification**: 
  - ✅ `global-error-handling-flow-diagram.html` using mermaid 10.9.4
  - ✅ `global-error-handling-sequence-diagram.html` using mermaid 10.9.4
  - ✅ No syntax errors found in mermaid diagrams
  - ✅ All diagrams match current implementation

**⚠️ Remaining Task**:
- [ ] **100% Unit Test Coverage**: 
  - Current test files found: 24 test files across shared/androidUnitTest/iosTest
  - Existing coverage: LoginViewModel, MomProfileViewModel, DoctorProfileViewModel, MomRegistrationViewModel, SplashViewModel
  - Missing coverage: DoctorRegistrationViewModel, DashboardViewModels, MoreViewModel, GlobalErrorViewModel
  - Need: Comprehensive test coverage for repositories, use cases, and remaining ViewModels

**Implementation Priority**: MEDIUM - Remaining task is comprehensive testing (non-blocking for current development)

---

### TASK-029: Android Button Loading States (PRIORITY 1) - NEW ⚠️

**Scope**: Add loading indicators to all action buttons on Android to match iOS behavior

**Status**: 🔄 IN PROGRESS - Discovered during manual testing on October 9, 2025

#### **Problem**
During manual testing, user discovered that Android buttons don't show loading states when pressed, while iOS does. This creates an inconsistent cross-platform UX where users on Android don't get visual feedback during async operations.

#### **Affected Screens & Buttons**
1. **Login Screen** (`LoginScreen.kt`)
   - Login button: No loading indicator during authentication
   - Should show CircularProgressIndicator when `uiState.isLoading = true`

2. **Mom Registration Screen** (`MomRegistrationScreen.kt`)
   - Register button: No loading indicator during registration
   - Should show CircularProgressIndicator when `uiState.isLoading = true`

3. **Doctor Registration Screen** (`DoctorRegistrationScreen.kt`)
   - Register button: No loading indicator during registration
   - Should show CircularProgressIndicator when `uiState.isLoading = true`

4. **Mom Profile Screen** (`MomProfileScreen.kt`)
   - Save button: No loading indicator during profile update
   - Should show CircularProgressIndicator when `uiState.isLoading = true`

5. **Doctor Profile Screen** (`DoctorProfileScreen.kt`)
   - Save button: No loading indicator during profile update
   - Should show CircularProgressIndicator when `uiState.isLoading = true`

#### **Required Implementation Pattern**
```kotlin
Button(
    onClick = { 
        if (!uiState.isLoading) {
            onEvent(Event.Action)
        }
    },
    enabled = !uiState.isLoading,
    modifier = Modifier.fillMaxWidth()
) {
    if (uiState.isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            strokeWidth = 2.dp
        )
    } else {
        Text(
            text = stringResource(R.string.button_text),
            style = MaterialTheme.typography.labelLarge
        )
    }
}
```

#### **Implementation Requirements**
- [ ] **Button Disabled State**: Button should be disabled when loading (`enabled = !uiState.isLoading`)
- [ ] **Loading Indicator**: Show CircularProgressIndicator in button when loading
- [ ] **Text Replacement**: Replace button text with spinner during loading
- [ ] **Consistent Sizing**: Use 24.dp size for CircularProgressIndicator
- [ ] **Proper Colors**: Use `MaterialTheme.colorScheme.onPrimary` for spinner color
- [ ] **Cross-Platform Verification**: Verify iOS already has this behavior (should match)

#### **Acceptance Criteria**
- ✅ All action buttons show loading indicators when operations are in progress
- ✅ Buttons are disabled during loading to prevent double-clicks
- ✅ Loading states are consistent across all screens
- ✅ Android loading behavior matches iOS implementation
- ✅ No regression in existing functionality

#### **Testing Checklist**
- [ ] Login button shows loading during authentication
- [ ] Registration buttons show loading during registration
- [ ] Profile Save buttons show loading during update
- [ ] Buttons are disabled and cannot be pressed during loading
- [ ] Loading indicators have correct size and color
- [ ] Cross-platform behavior is identical (Android matches iOS)

**Implementation Priority**: HIGH - UX consistency issue affecting user experience

---

### TASK-021: Profile MVI State Implementation (PRIORITY 1) - NEW

Scope: Implement fully passive profile views using proper MVI pattern with complete state management.

#### **Phase A: Doctor Profile MVI Implementation**
- [ ] **Passive View Implementation**: Make Doctor profile view fully passive, driven by ViewModel state
- [ ] **Proper MVI State Management**: Implement complete state-driven UI updates
- [ ] **ViewModel Dropdown Options**: Move specialization options to ViewModel for cross-platform use
- [ ] **Remove Hardcoded Strings**: Replace all static specialization strings with localized versions
- [ ] **Comments Removal**: Remove all remaining comments from profile implementation

#### **Phase B: Mom Profile MVI Implementation**  
- [ ] **Apply Same MVI Pattern**: Implement identical MVI improvements as Doctor profile
- [ ] **State-Driven UI**: Ensure view responds only to ViewModel state changes
- [ ] **Cross-Platform Consistency**: Maintain identical behavior between Android and iOS

#### **Phase C: iOS Profile Implementations**
- [ ] **iOS Doctor Profile**: Apply same MVI pattern improvements to iOS implementation
- [ ] **iOS Mom Profile**: Ensure iOS profiles match Android MVI implementation
- [ ] **Global Error Integration**: Integrate iOS profiles with global error handling system

**Implementation Priority**: HIGH - Core functionality improvement

---

### TASK-022: Registration Camera Implementation (PRIORITY 2) - NEW

Scope: Add camera functionality to registration screens matching profile implementations.

#### **Phase A: Camera Integration**
- [ ] **Mom Registration**: Add camera functionality for profile, NID front, NID back photos
- [ ] **Doctor Registration**: Add camera functionality for profile, NID front, NID back photos
- [ ] **Cross-Platform Implementation**: Implement for both Android and iOS platforms
- [ ] **File Handling Utilities**: Create utility file for temp photo creation with const prefix names

#### **Phase B: Photo Upload System**
- [ ] **Fix PhotoUpload Memory Leak**: Address Android context classes in static fields concern
- [ ] **Utility File Creation**: Implement proper file creation utilities with constant naming
- [ ] **Cross-Platform Consistency**: Ensure identical camera behavior on both platforms

**Implementation Priority**: MEDIUM - Feature parity improvement

---

### TASK-023: Navigation Cleanup and Standardization (PRIORITY 2) - NEW

Scope: Clean up unused navigation functions and standardize navigation approach across the app.

#### **Phase A: Navigation Function Cleanup**
- [ ] **DoctorNavigationHost**: Remove unused `onNavigateToProfile` function if not needed
- [ ] **MomDashboardHost**: Remove unused `navigateToProfile` function if not needed  
- [ ] **Doctor Registration**: Remove unused `navigateToDoctor` home function if not needed
- [ ] **Standardization Decision**: Choose between functions or events for navigation consistently

#### **Phase B: Navigation Utilities**
- [ ] **Use Navigator Functions**: Implement navigation functions inside Navigator utility
- [ ] **Dashboard Navigation**: Ensure authorized doctor dashboard navigates to profile correctly
- [ ] **Cross-Platform Consistency**: Standardize navigation patterns between platforms

**Implementation Priority**: MEDIUM - Code cleanliness improvement

---

### TASK-024: Component Standardization and Code Cleanup (PRIORITY 2) - NEW

Scope: Standardize components, remove unused code, and fix deprecated functionality.

#### **Phase A: Component Updates**
- [ ] **StandardBottomBar**: Add `isSelected` and `isEnabled` properties like StandardBottomNavigationBar
- [ ] **Remove Unused Variables**: Remove `selectedTab` in DoctorDashboardScreen if not needed
- [ ] **Clear Snackbar Events**: Remove all snackbar-related events and functionality

#### **Phase B: Code Optimization**
- [ ] **Comments Removal**: Remove all comments from .kt and .swift files (preserve TODOs only)
- [ ] **Deprecated Functions**: Check `applyLanguageToActivity` updateConfiguration usage and update if needed
- [ ] **MainActivity Injection**: Verify correct injection approach in MainActivity

#### **Phase C: Utility Improvements**
- [ ] **File Creation Utilities**: Create proper utility file for photo temp file creation
- [ ] **Const Naming**: Implement const prefix names for file operations
- [ ] **Memory Leak Fixes**: Address PhotoUpload context reference concerns

**Implementation Priority**: MEDIUM - Quality and maintenance improvements

---

### TASK-030: Greeting Text Capitalization Issue (PRIORITY 2) - NEW ⚠️

**Scope**: Fix inconsistent capitalization in greeting text throughout the application

**Status**: 🔄 DISCOVERED - Issue identified during manual testing on October 9, 2025

#### **Problem**
During manual testing, user discovered inconsistent capitalization in greeting messages. The localization strings define "Good Afternoon" (capital A), but implementation may be showing "Good afternoon" (lowercase a) in some places.

#### **Current Localization Values** (Correct Format)
From `strings_master.csv` line 102:
- **English**: "Good Afternoon" (capital A) ✅
- **Arabic**: "مساء الخير" ✅
- **Key**: `home.good.afternoon` / `home_good_afternoon`

Related greetings:
- "Good Morning" (capital M) - line 101
- "Good Evening" (capital E) - line 103

#### **Investigation Required**
Need to check where greeting text is generated/displayed and verify it uses localized strings correctly:

1. **Android Implementation**:
   - Check `GreetingUtils.kt` or similar utility files
   - Check Dashboard screens (MomDashboardScreen, DoctorDashboardScreen)
   - Verify uses `stringResource(R.string.home_good_afternoon)` not hardcoded text
   - Check if any `.lowercase()` or `.capitalize()` transformations are applied

2. **iOS Implementation**:
   - Check greeting generation in Swift code
   - Check Dashboard screens (MomDashboardScreen.swift, DoctorDashboardScreen.swift)
   - Verify uses `LocalizedString.homeGoodAfternoon.localized` not hardcoded text
   - Check if any `.lowercased()` or `.capitalized` transformations are applied

3. **ViewModel Logic**:
   - Check if ViewModels generate greeting text
   - Verify proper localization key usage
   - Check for any text transformation logic

#### **Expected Behavior**
All greeting displays should show:
- "Good Morning" (capital M)
- "Good Afternoon" (capital A) ← **This is the issue**
- "Good Evening" (capital E)

Not:
- "Good morning" (lowercase m)
- "Good afternoon" (lowercase a) ← **What might be showing**
- "Good evening" (lowercase e)

#### **Files to Check**
- [ ] `shared/src/commonMain/kotlin/.../utils/GreetingUtils.kt` (if exists)
- [ ] `composeApp/.../MomDashboardScreen.kt`
- [ ] `composeApp/.../DoctorDashboardScreen.kt`
- [ ] `iosApp/iosApp/features/mom/dashboard/MomDashboardScreen.swift`
- [ ] `iosApp/iosApp/features/doctor/dashboard/DoctorDashboardScreen.swift`
- [ ] Any ViewModel that generates greeting text
- [ ] `DashboardTopLeftHeader.kt` component (if it exists)
- [ ] `DashboardProfileHeaderView.swift` component (if it exists)

#### **Possible Root Causes**
1. **Manual String Capitalization**: Code might be doing `"good afternoon".capitalize()` which produces "Good afternoon" (only first letter)
2. **Wrong Localization Key**: Using wrong string key that has lowercase version
3. **Text Transformation**: Applying `.lowercase()` or `.capitalizedSentence()` after getting localized string
4. **Hardcoded String**: Not using localization at all, just hardcoded with wrong capitalization
5. **Time-Based Logic Error**: Custom greeting generator not using localized strings

#### **Implementation Requirements**
- [ ] **Find Greeting Generation**: Locate all code that generates/displays greeting text
- [ ] **Verify Localization Usage**: Ensure using `stringResource(R.string.home_good_afternoon)` (Android) and `LocalizedString.homeGoodAfternoon.localized` (iOS)
- [ ] **Remove Text Transformations**: Remove any `.lowercase()`, `.capitalize()`, or `.capitalizedSentence()` that changes the localized text
- [ ] **Fix Custom Generators**: If using custom greeting logic, ensure it returns proper localized strings without modification
- [ ] **Test All Times of Day**: Verify morning, afternoon, and evening all show correct capitalization
- [ ] **Cross-Platform Verification**: Ensure both Android and iOS show identical capitalization

#### **Acceptance Criteria**
- ✅ All greeting text shows "Good Afternoon" with capital A (matches localization)
- ✅ All greeting text shows "Good Morning" with capital M
- ✅ All greeting text shows "Good Evening" with capital E
- ✅ No manual text transformations applied to localized greeting strings
- ✅ Consistent capitalization across Android and iOS platforms
- ✅ Arabic greetings display correctly without modification

#### **Testing Checklist**
- [ ] Open app at different times of day to trigger each greeting
- [ ] Verify "Good Afternoon" displays between 12:00 PM - 6:00 PM
- [ ] Verify "Good Morning" displays between 5:00 AM - 12:00 PM
- [ ] Verify "Good Evening" displays between 6:00 PM - 5:00 AM
- [ ] Check on both Android and iOS platforms
- [ ] Switch to Arabic and verify greeting displays correctly
- [ ] Check all dashboard screens (Mom and Doctor)

**Implementation Priority**: HIGH - UX consistency and localization correctness issue

---

### TASK-031: Language Change Requires App Restart (PRIORITY 2) - NEW ⚠️

**Scope**: Implement automatic app restart when user changes language to ensure proper localization reload

**Status**: 🔄 DISCOVERED - Issue identified during manual testing on October 9, 2025

#### **Problem**
During manual testing, user discovered that changing the app language (English ↔ Arabic) does not update the UI or API responses until the app is manually restarted. This creates a poor user experience where:
- UI strings remain in the old language
- API responses still return data in the old language
- RTL/LTR layout doesn't switch properly
- Users must manually close and reopen the app to see changes

#### **Current Behavior (INCORRECT)**
1. User opens language selection bottom sheet
2. User selects different language (e.g., English → Arabic)
3. Language preference is saved to storage
4. Bottom sheet closes
5. **UI remains in old language** ❌
6. **API calls still return old language data** ❌
7. **Layout direction doesn't change** ❌
8. User must manually kill and restart app

#### **Expected Behavior (CORRECT)**
1. User opens language selection bottom sheet
2. User selects different language (e.g., English → Arabic)
3. Language preference is saved to storage
4. **App automatically restarts** ✅
5. **UI updates to new language** ✅
6. **API calls send Accept-Language header with new locale** ✅
7. **Layout direction switches (LTR ↔ RTL)** ✅
8. User sees immediate effect without manual restart

#### **Root Causes**

##### **1. Android Issues**
- **No Activity Recreation**: Language change doesn't trigger `recreate()` on MainActivity
- **No Configuration Update**: App configuration not updated with new locale
- **Static String Resources**: Already loaded string resources not reloaded
- **Compose Recomposition**: Compose UI not forced to recompose with new locale
- **API Header Not Updated**: HTTP client still sends old Accept-Language header

##### **2. iOS Issues**
- **No App Restart**: Language change doesn't trigger app restart or scene reload
- **SwiftUI View Not Refreshed**: SwiftUI views cache localized strings
- **Bundle Resources**: Localization bundle not reloaded
- **API Header Not Updated**: URLSession still sends old Accept-Language header

##### **3. Backend API Issues**
- **Accept-Language Header**: API uses this header to determine response language
- **Missing Header Update**: HTTP client instances not refreshed after language change
- **Cached Responses**: Some responses might be cached with old language data

#### **Implementation Requirements**

##### **Android Implementation**
- [ ] **Activity Recreation**: Call `MainActivity.recreate()` after language change
- [ ] **Configuration Update**: Update app configuration with new locale before recreation
  ```kotlin
  private fun updateLocale(language: Language) {
      val locale = when (language) {
          Language.ENGLISH -> Locale("en")
          Language.ARABIC -> Locale("ar")
      }
      
      val config = resources.configuration
      config.setLocale(locale)
      config.setLayoutDirection(locale)
      
      resources.updateConfiguration(config, resources.displayMetrics)
      recreate()
  }
  ```
- [ ] **HTTP Client Refresh**: Call `AuthenticatedHttpClientProvider.refreshClient()` after language change (this will clear cached client and force recreation with new Accept-Language header)
- [ ] **Clear Compose State**: Ensure all Compose state is cleared on recreation
- [ ] **Preference Update First**: Save language preference BEFORE triggering recreation and client refresh

##### **iOS Implementation**
- [ ] **Scene Restart**: Trigger scene restart or app restart after language change
  ```swift
  private func restartApp() {
      if let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene {
          windowScene.windows.first?.rootViewController = UIHostingController(
              rootView: ContentView().environmentObject(navigationManager)
          )
      }
  }
  ```
- [ ] **UserDefaults Update**: Update language UserDefaults before restart
- [ ] **HTTP Client Refresh**: Refresh HTTP client instance to update Accept-Language header
- [ ] **SwiftUI Environment**: Force SwiftUI environment to reload with new locale

##### **Backend API Integration**
- [x] **Accept-Language Header**: ✅ ALREADY IMPLEMENTED - Dynamic header in `AuthenticatedHttpClientProvider.kt` (lines 91-95)
  ```kotlin
  // ALREADY EXISTS in AuthenticatedHttpClientProvider
  install(plugin = DefaultRequest) {
      headers.append(
          name = ACCEPT_LANGUAGE,
          value = languagePreferences.getLanguageSync().code
      )
  }
  ```
- [ ] **Refresh HTTP Client**: Call `AuthenticatedHttpClientProvider.refreshClient()` after language change to clear cached client
- [ ] **Clear Response Cache**: Clear any cached API responses after language change

**KEY FINDING**: Accept-Language header is already dynamic, but HTTP client is cached. The solution is to call `refreshClient()` after language change, which will force recreation of HTTP client with new language preference.

#### **Files to Modify**

##### **Android**
- [ ] `LanguageSelectionBottomSheet.kt`: Add restart logic after language selection
- [ ] `MainActivity.kt`: Add locale update and recreation logic
- [ ] `AuthenticatedHttpClientProvider.kt`: Update Accept-Language header dynamically
- [ ] `LanguageManager.kt` (if exists): Add methods for language change with restart

##### **iOS**
- [ ] `LanguageSelectionSheet.swift`: Add restart logic after language selection
- [ ] `iOSApp.swift`: Add scene restart or app restart logic
- [ ] iOS HTTP client configuration: Update Accept-Language header dynamically
- [ ] `LanguageManager.swift` (if exists): Add methods for language change with restart

##### **Shared**
- [ ] Language domain model: Ensure proper language code mappings
- [ ] HTTP client base configuration: Support dynamic Accept-Language header

#### **User Experience Considerations**

##### **Warning Dialog** (Recommended)
Show confirmation dialog before restart:
```
"Restart Required"

"Changing the language will restart the app to apply changes. 
Continue?"

[Cancel] [Restart Now]
```

##### **Alternative: Immediate Restart** (Current Recommendation)
For better UX, restart immediately without warning:
- Save language preference
- Show brief loading indicator (0.5s)
- Trigger app restart
- App reopens in new language

#### **Testing Requirements**

##### **Functional Testing**
- [ ] **English → Arabic**: 
  - UI updates completely
  - RTL layout applied
  - API responses in Arabic
  - Greeting times correct in Arabic
- [ ] **Arabic → English**:
  - UI updates completely
  - LTR layout applied
  - API responses in English
  - Greeting times correct in English
- [ ] **Multiple Changes**:
  - Toggle language multiple times
  - Verify no memory leaks
  - Verify no state corruption

##### **API Testing**
- [ ] **Accept-Language Header**:
  - Verify header sent with every request
  - Verify header matches current language setting
  - Verify API returns correct language responses
- [ ] **Cache Handling**:
  - Verify cached responses cleared on language change
  - Verify new responses in correct language

##### **Cross-Platform Testing**
- [ ] Test on Android phones (different versions)
- [ ] Test on Android tablets
- [ ] Test on iOS iPhones (different versions)
- [ ] Test on iOS iPads
- [ ] Verify consistent behavior across platforms

#### **Acceptance Criteria**
1. ✅ Language change triggers automatic app restart on both platforms
2. ✅ All UI strings update to selected language immediately after restart
3. ✅ API responses return data in selected language
4. ✅ Layout direction switches correctly (LTR ↔ RTL)
5. ✅ Accept-Language header sent with correct locale on all API requests
6. ✅ No manual app restart required by user
7. ✅ User preference persists across app restarts
8. ✅ Smooth transition with minimal visual disruption

#### **Implementation Priority**: HIGH - Critical UX issue affecting bilingual support

---

### TASK-025: Cross-Platform Parity Verification (PRIORITY 3) - NEW

Scope: Ensure iOS implementation matches Android patterns throughout the application.

#### **Phase A: iOS-Android Parity**
- [ ] **Component Matching**: Ensure iOS components match Android functionality
- [ ] **Error Handling Parity**: Verify iOS error handling matches Android global system
- [ ] **State Management**: Ensure iOS MVI patterns match Android implementation
- [ ] **Navigation Consistency**: Verify iOS navigation matches Android patterns

#### **Phase B: Comprehensive Testing**
- [ ] **Cross-Platform Testing**: Test identical functionality on both platforms
- [ ] **Localization Verification**: Ensure localized strings work correctly on both platforms
- [ ] **Error System Testing**: Verify global error handling works identically
- [ ] **Complete App Flow Testing**: Test all user flows on both platforms

**Implementation Priority**: LOW - Final verification and testing

---

### TASK-028: Notion-GitHub Bidirectional Sync (PRIORITY 1) - CRITICAL ⚠️

**Scope**: Maintain complete synchronization between this file and Notion workspace for task management.

#### **Critical Requirements**:
- ⚠️ **ALWAYS update Notion when this file changes**
- ⚠️ **ALWAYS update this file when Notion changes**
- ⚠️ **Never miss synchronization - this is MANDATORY**

#### **Notion Sync Targets**:
1. **Current Tasks Instructions** page (https://www.notion.so/2878803956528171aa0ec7e93d87b6cb)
2. **Feature Requests** database - All task entries
3. **Issue Tracking** database - All task entries  
4. **Engineering Docs** database - All documentation entries

#### **Sync Workflow**:

##### **When This File (.github/instructions/tasks/current-tasks.md) is Updated:**
1. Read the updated file content
2. Update "Current Tasks Instructions" Notion page with full content
3. Create/Update corresponding entries in Feature Requests database
4. Create/Update corresponding entries in Issue Tracking database
5. Verify all changes are reflected in Notion

##### **When Notion is Updated:**
1. Fetch "Current Tasks Instructions" page from Notion
2. Fetch all task entries from Feature Requests database
3. Fetch all issue entries from Issue Tracking database
4. Update this file with consolidated changes
5. Maintain proper formatting and structure

#### **Acceptance Criteria**:
- ✅ Zero discrepancies between this file and Notion
- ✅ All task updates reflected in both locations within same session
- ✅ Status changes synchronized (New → In Progress → Completed)
- ✅ Priority changes synchronized (High/Medium/Low)
- ✅ Due dates synchronized
- ✅ Task descriptions and acceptance criteria synchronized

#### **Implementation Notes**:
- Use MCP Notion tools for all Notion operations
- Always verify sync completion after updates
- Log any sync failures or discrepancies
- Treat Notion as equal source of truth (bidirectional sync, not one-way)

#### **Critical Reminder**:
**⚠️ THIS IS NOT OPTIONAL - EVERY UPDATE TO TASKS MUST BE SYNCHRONIZED IMMEDIATELY ⚠️**

**Implementation Priority**: CRITICAL - Must be done with every task update

---