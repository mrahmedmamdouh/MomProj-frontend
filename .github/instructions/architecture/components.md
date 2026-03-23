# Component Architecture Instructions

## **🧩 Reusable Component Patterns**

### **Design Philosophy**
- **DRY Principle**: Don't Repeat Yourself - create reusable components
- **Cross-Platform Consistency**: Identical behavior across Android and iOS
- **Type Safety**: Use generics to prevent type errors
- **Native Feel**: Platform-specific implementations following native design patterns

### **Component Development Lifecycle**
1. **Identify Duplication**: Find repeated UI patterns across screens
2. **Design Generic Interface**: Create type-safe, flexible component API
3. **Implement Platform Versions**: Native Android (Compose) and iOS (SwiftUI)
4. **Test Cross-Platform**: Verify identical behavior on both platforms
5. **Document Usage**: Clear examples and integration patterns

## **🛠️ Utility Components - Shared Business Logic**

### **Networking Helpers - Ktor Client Patterns**

#### Purpose
Shared patterns for HTTP operations using Ktor Client across iOS and Android.

#### Key Ideas
- Provide a single HttpClient via DI with JSON, Logging, and Timeout plugins.
- Use runCatching for Result<T> ergonomics and consistent error propagation.
- Encode base64 images on the client and send via JSON or multipart as required by the API.

#### Example: JSON POST
```kotlin
suspend fun <TReq : Any, TRes : Any> postJson(url: String, body: TReq, client: HttpClient): TRes =
    client.post(url) {
        contentType(ContentType.Application.Json)
        setBody(body)
    }.body()
```

### **TimestampUtils - Consistent Timestamp Generation**

#### File Location
`shared/src/commonMain/kotlin/com/evelolvetech/momproj/shared/utils/TimestampUtils.kt`

#### Purpose
Cross-platform RFC 3339 timestamps using kotlinx-datetime.

#### Implementation
```kotlin
object TimestampUtils {
    fun nowRfc3339(): String = Clock.System.now().toString()
}
```

### **LocalDataSource Utilities - Standardized Local Storage**

#### **Purpose**
Consistent local storage patterns across all features for offline capability and caching.

#### **Implementation Pattern**
```kotlin
class LocalMomRegisterDataSource : ILocalMomDataSource {
    private val storage = mutableMapOf<String, Any>()
    
    override suspend fun saveMomRegistration(data: MomRegistrationData): Result<Unit> {
        return try {
            storage["momRegistration"] = data
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getMomRegistration(): Result<MomRegistrationData?> {
        return try {
            val data = storage["momRegistration"] as? MomRegistrationData
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

#### **Standardized Local Data Sources**
- ✅ `LocalLoginDataSource.kt` - Authentication token storage
- ✅ `LocalMomRegisterDataSource.kt` - Mom registration local storage
- ✅ `LocalMomProfileDataSource.kt` - Mom profile local storage
- ✅ `LocalDoctorRegisterDataSource.kt` - Doctor registration local storage
- ✅ `LocalDoctorProfileDataSource.kt` - Doctor profile local storage

## **🏠 DashboardTopLeftHeader Component - Cross-Platform**

### **Purpose**
Shared dashboard header component displaying user greeting, name, and initials for both Mom and Doctor dashboards. Provides consistent navigation to profile screens.

### **Design Decision: Initials-Only Display**
The dashboard header component shows **only user initials** (first letters of names) rather than profile images. Profile image loading and display is handled exclusively in profile screens to optimize dashboard performance and maintain consistent user experience.

### **Android Implementation (Compose)**

#### **File Location**
`composeApp/src/androidMain/kotlin/com/evelolvetech/momproj/shared/components/DashboardTopLeftHeader.kt`

#### **Component Implementation**
```kotlin
@Composable
fun DashboardTopLeftHeader(
    greetingMessage: String,
    fullName: String,
    userInitials: String,
    profileImageUrl: String? = null, // Always passed as null in dashboards
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileImage(
            imageUrl = profileImageUrl, // null = shows initials only
            userInitials = userInitials,
            size = 40,
            onImageClick = onProfileClick
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = greetingMessage,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = fullName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

### **iOS Implementation (SwiftUI)**

#### **File Location**
`iosApp/iosApp/shared/components/DashboardProfileHeaderView.swift`

#### **Component Implementation**
```swift
struct DashboardProfileHeaderView: View {
    let greetingMessage: String
    let fullName: String
    let userInitials: String
    let profileImageUrl: String? // Always nil in dashboards
    let onProfileClick: () -> Void
    
    init(
        greetingMessage: String,
        fullName: String,
        userInitials: String,
        profileImageUrl: String? = nil, // Default to nil for dashboard usage
        onProfileClick: @escaping () -> Void
    ) {
        self.greetingMessage = greetingMessage
        self.fullName = fullName
        self.userInitials = userInitials
        self.profileImageUrl = profileImageUrl
        self.onProfileClick = onProfileClick
    }
    
    var body: some View {
        HStack(alignment: .center, spacing: 12) {
            ProfileImageView(
                imageUrl: profileImageUrl, // nil = shows initials only
                userInitials: userInitials,
                size: 40,
                onImageClick: onProfileClick
            )
            
            VStack(alignment: .leading, spacing: 2) {
                Text(greetingMessage)
                    .font(.headline)
                    .foregroundColor(.primary)
                
                Text(fullName)
                    .font(.subheadline)
                    .foregroundColor(.secondary)
            }
            
            Spacer()
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 8)
    }
}
```

### **Usage Examples**

#### **Mom Dashboard Usage**
```kotlin
// Android Compose - MomHomeScreen.kt
DashboardTopLeftHeader(
    greetingMessage = uiState.greetingMessage,
    fullName = uiState.fullName,
    userInitials = uiState.userInitials,
    profileImageUrl = null, // Dashboard shows initials only
    onProfileClick = { onEvent(MomDashboardEvent.NavigateToProfile) }
)
```

```swift
// iOS SwiftUI - MomDashboardScreen.swift
DashboardProfileHeaderView(
    greetingMessage: viewModel.uiState.greetingMessage,
    fullName: viewModel.uiState.fullName,
    userInitials: viewModel.uiState.userInitials,
    profileImageUrl: nil, // Dashboard shows initials only
    onProfileClick: { 
        viewModel.handleEvent(MomDashboardEvent.NavigateToProfile())
    }
)
```

#### **Doctor Dashboard Usage**
```kotlin
// Android Compose - DoctorHomeScreen.kt
DashboardTopLeftHeader(
    greetingMessage = uiState.greetingMessage,
    fullName = uiState.doctorName,
    userInitials = uiState.userInitials,
    profileImageUrl = null, // Dashboard shows initials only
    onProfileClick = { onEvent(DoctorDashboardEvent.NavigateToProfile) }
)
```

### **Component Features**

#### **Consistent Cross-Platform Behavior**
- **Identical Layout**: Same spacing, alignment, and visual hierarchy on both platforms
- **Time-Based Greetings**: "Good Morning/Afternoon/Evening" generated by `GreetingUtils`
- **User Initials**: Generated from full name using `GreetingUtils.extractUserInitials()`
- **Profile Navigation**: Consistent navigation to profile screens via callback

#### **Performance Optimization**
- **No Image Loading**: Dashboards avoid network image requests for faster loading
- **Lightweight Rendering**: Initials display is faster than image loading and caching
- **Memory Efficient**: Reduces memory usage by avoiding image buffers in dashboard screens

#### **Dependency Pattern**
- **ProfileImage Component**: Depends on the shared `ProfileImage` component
- **GreetingUtils**: Uses shared utilities for greeting generation and initial extraction
- **Navigation Callbacks**: Platform-specific navigation handling via callback pattern

### **Architecture Benefits**
- **Separation of Concerns**: Dashboard focuses on navigation, profiles handle image display
- **Performance**: Faster dashboard loading without image network requests
- **Consistency**: Identical user experience across both platforms
- **Maintainability**: Single component shared across all dashboard implementations

### **Integration Requirements**
- **UiState Fields**: Dashboard UiState must provide `greetingMessage`, `fullName`, and `userInitials`
- **No profileImageUrl**: Dashboard contracts should NOT include `profileImageUrl` field
- **Navigation Events**: Dashboard events must include `NavigateToProfile` for header clicks
- **ViewModel Logic**: ViewModels must generate greetings and initials using `GreetingUtils`

## **�📋 CustomDropdown Component - Cross-Platform**

### **Android Implementation (Compose)**

#### **File Location**
`composeApp/src/androidMain/kotlin/com/evelolvetech/momproj/components/CustomDropdown.kt`

#### **Component Implementation**
```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> CustomDropdown(
    selectedValue: T,
    options: List<T>,
    label: String,
    onSelectionChanged: (T) -> Unit,
    displayText: (T) -> String = { it.toString() },
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = displayText(selectedValue),
            onValueChange = { },
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(displayText(option)) },
                    onClick = {
                        onSelectionChanged(option)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
```

#### **Usage Examples**
```kotlin
// Doctor specialization dropdown
CustomDropdown(
    selectedValue = uiState.selectedSpecialization,
    options = uiState.availableSpecializations,
    label = "Medical Specialization",
    onSelectionChanged = { specialization ->
        onEvent(DoctorRegistrationEventSpecializationChanged(specialization))
    },
    displayText = { it.replace("_", " ") }
)

// Marital status dropdown
CustomDropdown(
    selectedValue = uiState.maritalStatus,
    options = listOf(MaritalStatus.SINGLE, MaritalStatus.MARRIED, MaritalStatus.DIVORCED, MaritalStatus.WIDOWED),
    label = "Marital Status",
    onSelectionChanged = { status ->
        onEvent(MomRegistrationEventMaritalStatusChanged(status))
    },
    displayText = { it.name.lowercase().replaceFirstChar { char -> char.uppercase() } }
)
```

### **iOS Implementation (SwiftUI)**

#### **File Location**
`iosApp/iosApp/components/CustomDropdown.swift`

#### **Component Implementation**
```swift
import SwiftUI

struct CustomDropdown<T>: View where T: Equatable {
    let selectedValue: T
    let options: [T]
    let label: String
    let onSelectionChanged: (T) -> Void
    let displayText: (T) -> String
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(label)
                .font(.caption)
                .foregroundColor(.secondary)
            
            Menu {
                ForEach(options.indices, id: \.self) { index in
                    let option = options[index]
                    Button(action: {
                        onSelectionChanged(option)
                    }) {
                        HStack {
                            Text(displayText(option))
                            if option == selectedValue {
                                Spacer()
                                Image(systemName: "checkmark")
                                    .foregroundColor(.accentColor)
                            }
                        }
                    }
                }
            } label: {
                HStack {
                    Text(displayText(selectedValue))
                        .foregroundColor(.primary)
                    Spacer()
                    Image(systemName: "chevron.down")
                        .foregroundColor(.secondary)
                        .font(.caption)
                }
                .padding()
                .background(
                    RoundedRectangle(cornerRadius: 8)
                        .stroke(Color.secondary.opacity(0.3), lineWidth: 1)
                )
            }
        }
    }
}
```

#### **Usage Examples**
```swift
// Doctor specialization dropdown
CustomDropdown(
    selectedValue: viewModel.uiState.selectedSpecialization,
    options: viewModel.uiState.availableSpecializations,
    label: "Medical Specialization",
    onSelectionChanged: { specialization in
        viewModel.handleEvent(DoctorRegistrationEventSpecializationChanged(specialization: specialization))
    },
    displayText: { $0.replacingOccurrences(of: "_", with: " ") }
)

// Marital status dropdown
CustomDropdown(
    selectedValue: viewModel.uiState.maritalStatus,
    options: [.single, .married, .divorced, .widowed],
    label: "Marital Status",
    onSelectionChanged: { status in
        viewModel.handleEvent(MomRegistrationEventMaritalStatusChanged(maritalStatus: status))
    },
    displayText: { $0.name.capitalized }
)
```

### **Component Features**

#### **Type Safety**
- **Generic `<T>` Implementation**: Prevents type errors at compile time
- **Equatable Constraint**: Ensures proper selection comparison
- **Type-Safe Callbacks**: Strongly typed selection events

#### **Display Transformation**
- **Custom Text Formatting**: Transform enum values for display (e.g., replace "_" with " ")
- **Flexible Display Logic**: Custom display functions for any transformation
- **Internationalization Ready**: Display text can be localized

#### **Consistent UX**
- **Identical Behavior**: Same user interaction patterns across platforms
- **Native Design**: Material 3 on Android, native Menu on iOS
- **Accessibility**: Proper accessibility support on both platforms

#### **Reusability**
- **Multiple Use Cases**: Registration forms, profile editing, settings
- **Any Data Type**: Works with enums, strings, custom objects
- **Configurable**: Label, options, and display logic all customizable

## **🎨 Platform-Specific Design Patterns**

### **Android (Material 3)**
- **ExposedDropdownMenuBox**: Standard Material 3 dropdown component
- **OutlinedTextField**: Consistent with form field styling
- **Proper Accessibility**: Built-in screen reader support
- **Touch Interactions**: Standard Android touch patterns

### **iOS (Native SwiftUI)**
- **Menu Component**: Native iOS dropdown behavior
- **SF Symbols**: Standard iOS iconography (chevron.down, checkmark)
- **Dynamic Type**: Automatic font scaling support
- **VoiceOver**: Native accessibility integration

## **🔧 Implementation Guidelines**

### **When Creating New Components**
1. **Identify Pattern**: Look for UI elements used in 2+ places
2. **Design API**: Create generic, type-safe interface
3. **Platform Implementation**: Native components for each platform
4. **Test Consistency**: Verify identical behavior across platforms
5. **Document Usage**: Clear examples and integration patterns

### **Component Architecture Checklist**
- [ ] **Generic Type Support**: Use `<T>` for flexibility
- [ ] **Platform Native**: Use platform-specific UI components
- [ ] **Type Safety**: Compile-time error prevention
- [ ] **Accessibility**: Screen reader and navigation support
- [ ] **Consistent Behavior**: Identical user experience across platforms
- [ ] **Performance**: Efficient rendering and state management
- [ ] **Documentation**: Clear usage examples and API documentation

### **Common Reusable Components Needed**
- **CustomDropdown** ✅ Implemented
- **CustomButton** (with loading states, different styles)
- **CustomTextField** (with validation, error states)
- **PhotoPicker** (camera/gallery selection)
- **LoadingOverlay** (with progress indicators)
- **ErrorBanner** (consistent error display)
- **ConfirmationDialog** (with customizable actions)

### **Testing Reusable Components**
```kotlin
// Android Compose Testing
@Test
fun customDropdown_selection_updatesValue() {
    composeTestRule.setContent {
        CustomDropdown(
            selectedValue = initialValue,
            options = testOptions,
            label = "Test Label",
            onSelectionChanged = { /* test callback */ }
        )
    }
    
    // Test interactions
    composeTestRule.onNodeWithText("Test Label").performClick()
    composeTestRule.onNodeWithText("Option 1").performClick()
    
    // Verify selection
    // Assert expected behavior
}
```

```swift
// iOS SwiftUI Testing
class CustomDropdownTests: XCTestCase {
    func testDropdownSelection() {
        let expectation = expectation(description: "Selection changed")
        var selectedValue: TestEnum?
        
        let dropdown = CustomDropdown(
            selectedValue: .option1,
            options: [.option1, .option2],
            label: "Test",
            onSelectionChanged: { value in
                selectedValue = value
                expectation.fulfill()
            },
            displayText: { $0.rawValue }
        )
        
        // Test selection logic
        waitForExpectations(timeout: 1.0)
        XCTAssertEqual(selectedValue, .option2)
    }
}
```

## **📚 Component Library Organization**

### **Recommended Structure**
```
shared/src/commonMain/kotlin/components/
├── base/               # Base component interfaces
├── models/            # Component-specific models
└── contracts/         # Component state contracts

composeApp/src/androidMain/kotlin/components/
├── CustomDropdown.kt
├── CustomButton.kt
├── CustomTextField.kt
└── PhotoPicker.kt

iosApp/iosApp/components/
├── CustomDropdown.swift
├── CustomButton.swift
├── CustomTextField.swift
└── PhotoPicker.swift
```

### **Component Documentation Template**
```markdown
# ComponentName

## Purpose
Brief description of component functionality.

## Usage
```kotlin
// Android usage example
```

```swift
// iOS usage example
```

## Parameters
- `param1`: Description of parameter
- `param2`: Description of parameter

## Features
- Feature 1
- Feature 2

## Platform Differences
- Android: Specific behavior
- iOS: Specific behavior
```

This component architecture ensures consistent, reusable UI elements across the entire application while maintaining platform-native feel and behavior.
