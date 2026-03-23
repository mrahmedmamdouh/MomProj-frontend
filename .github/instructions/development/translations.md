# Translation Instructions

## **🌐 Comprehensive Localization System**

### **System Overview**
The MomProj KMP application uses a comprehensive CSV-based localization system with professional Excel workflow, automated build integration, and cross-platform string generation.

#### **Architecture Components**
- **Master Database**: `strings_master.csv` - Single source of truth for all app strings
- **Excel Interface**: `strings_master.xlsx` - Professional translation interface with formatting
- **Python Scripts**: Automated generation of platform-specific string files
- **Build Integration**: Gradle tasks and git hooks for seamless development workflow

## **📁 File Structure**

```
localization/
├── strings_master.csv              # Master string database (CSV format)
├── strings_master.xlsx             # Professional Excel interface for translators
└── scripts/
    ├── csv_to_excel.py             # Convert CSV → Excel (formatted)
    ├── excel_to_csv.py             # Convert Excel → CSV (round-trip)
    ├── generate_android_strings.py # Generate Android XML files
    ├── generate_ios_strings.py     # Generate iOS strings files
    ├── validate_strings.py         # Validate string usage
    ├── build_all_strings.sh        # Master build pipeline
    ├── generate_ios_build.sh       # iOS build script
    └── translation_workflow.sh     # Complete workflow manager
```

## **🔑 String Key System**

### **Dual-Key Architecture**
The system uses platform-specific key formats for optimal native integration:

- **iOS Keys**: Dot notation format (`section.feature.element`)
  - Example: `login.email.label`, `profile.edit.button`, `error.network.message`
- **Android Keys**: Underscore format (`section_feature_element`)
  - Example: `login_email_label`, `profile_edit_button`, `error_network_message`

### **CSV Structure**
```csv
section,ios_key,android_key,english,arabic
login,login.email.label,login_email_label,Email Address,عنوان البريد الإلكتروني
login,login.password.label,login_password_label,Password,كلمة المرور
profile,profile.edit.button,profile_edit_button,Edit Profile,تعديل الملف الشخصي
```

## **🔄 Translation Workflow**

### **For Developers (Working with CSV)**
```bash
# Navigate to scripts directory
cd localization/scripts

# Generate all platform files from CSV
./build_all_strings.sh

# Validate string usage in codebase
python validate_strings.py

# Generate only Android strings
python generate_android_strings.py

# Generate only iOS strings
python generate_ios_strings.py
```

### **For Translators (Excel Workflow)**
```bash
# Convert CSV to Excel for editing
./translation_workflow.sh csv-to-excel

# After editing strings_master.xlsx in Excel/Google Sheets:
# Convert back to CSV and regenerate all files
./translation_workflow.sh excel-to-csv

# Check workflow status
./translation_workflow.sh status
```

### **Excel Interface Features**
- **Color-coded sections** for visual organization
- **RTL support** for Arabic text editing
- **Professional formatting** with headers and cell styling
- **Section highlighting** for easy navigation
- **Validation-ready** structure for translation teams

## **🚀 Build Integration**

### **Gradle Integration (Android)**
```kotlin
// Automatically runs during Android builds
task generateAndroidStrings(type: Exec) {
    workingDir '../localization/scripts'
    commandLine 'python', 'generate_android_strings.py'
}

preBuild.dependsOn generateAndroidStrings
```

### **Git Hooks (Automatic Regeneration)**
Pre-commit hook automatically regenerates string files when CSV changes:
```bash
# Installed at: .git/hooks/pre-commit
#!/bin/bash
if git diff --cached --name-only | grep -q "localization/strings_master.csv"; then
    cd localization/scripts
    ./build_all_strings.sh
    git add ../../composeApp/src/androidMain/res/values*/strings.xml
    git add ../../iosApp/iosApp/*/Localizable.strings
fi
```

### **iOS Build Integration**
```bash
# Add to Xcode Build Phases (Run Script Phase)
cd "${SRCROOT}/../localization/scripts"
./generate_ios_build.sh
```

## **📱 Generated Files**

### **Android Output**
- `composeApp/src/androidMain/res/values/strings.xml` (English)
- `composeApp/src/androidMain/res/values-ar/strings.xml` (Arabic)

### **iOS Output**
- `iosApp/iosApp/en.lproj/Localizable.strings` (English)
- `iosApp/iosApp/ar.lproj/Localizable.strings` (Arabic)

## **💻 Code Implementation**

### **Android Usage (Kotlin)**
```kotlin
// In Composable functions
Text(text = stringResource(R.string.login_email_label))
Text(text = stringResource(R.string.profile_edit_button))

// In ViewModels or other classes
val emailLabel = context.getString(R.string.login_email_label)
val editButton = context.getString(R.string.profile_edit_button)
```

### **iOS Usage (Swift)**
```swift
// In SwiftUI Views
Text(NSLocalizedString("login.email.label", comment: ""))
Button(NSLocalizedString("profile.edit.button", comment: "")) { /* action */ }

// Shorter form with String extension
Text("login.email.label".localized)
Button("profile.edit.button".localized) { /* action */ }
```

## **🔧 Development Commands**

### **Master Build Pipeline**
```bash
# Build all platform files
cd localization/scripts
./build_all_strings.sh
```

### **Individual Operations**
```bash
# CSV to Excel conversion
python csv_to_excel.py

# Excel to CSV conversion  
python excel_to_csv.py

# Generate Android strings only
python generate_android_strings.py

# Generate iOS strings only
python generate_ios_strings.py

# Validate string usage
python validate_strings.py
```

### **Workflow Management**
```bash
# Complete translation workflow
./translation_workflow.sh csv-to-excel    # Prepare for translation
./translation_workflow.sh excel-to-csv    # Process translations
./translation_workflow.sh status          # Check workflow status
```

## **📊 Current Status**

### **String Database**
- **Total Strings**: 128+ entries
- **Sections**: 17 categories (login, registration, profile, dashboard, etc.)
- **Languages**: English and Arabic with RTL support
- **Format**: Dual-key system for platform optimization

### **Coverage Areas**
- ✅ **Authentication**: Login, registration, password recovery
- ✅ **Profile Management**: View, edit, photo upload
- ✅ **Dashboard**: Home screens, navigation, user actions
- ✅ **Forms**: Labels, validation, buttons, placeholders
- ✅ **Error Messages**: Network, validation, system errors
- ✅ **Navigation**: Menu items, screen titles, back buttons
- ✅ **Actions**: Buttons, confirmations, success messages

### **Implementation Status**
- ✅ **System Architecture**: Complete localization infrastructure
- ✅ **Build Automation**: Gradle, git hooks, CI/CD integration
- ✅ **Excel Workflow**: Professional translator interface
- ✅ **File Generation**: Direct output to project directories
- ⚠️ **Code Implementation**: Replace hardcoded strings with resource references

## **🎯 Next Steps**

### **Code Implementation Phase**
Replace hardcoded strings in actual source files:

1. **Android Files (.kt)**
   - Replace hardcoded text with `stringResource(R.string.key)`
   - Update ViewModels to use `context.getString(R.string.key)`

2. **iOS Files (.swift)**
   - Replace hardcoded text with `NSLocalizedString("key", comment: "")`
   - Add String extension for `.localized` convenience

### **Quality Assurance**
- Verify all generated strings are used in code
- Test RTL layout behavior in Arabic
- Validate translation accuracy and context
- Ensure consistent terminology across features

## **🔍 Troubleshooting**

### **Common Issues**

#### **Missing Generated Files**
```bash
# Regenerate all files
cd localization/scripts
./build_all_strings.sh
```

#### **Excel Conversion Errors**
```bash
# Check Excel file format and try conversion
./translation_workflow.sh csv-to-excel
./translation_workflow.sh excel-to-csv
```

#### **Build Integration Issues**
```bash
# Verify Gradle task runs
./gradlew generateAndroidStrings

# Check git hook installation
ls -la .git/hooks/pre-commit
```

### **Validation Commands**
```bash
# Check string usage in codebase
python validate_strings.py

# Verify CSV format
head -5 ../strings_master.csv

# Test workflow status
./translation_workflow.sh status
```

## **📚 Best Practices**

### **Adding New Strings**
1. **Add to CSV**: Edit `strings_master.csv` with new entries
2. **Follow Key Convention**: Use section.feature.element (iOS) and section_feature_element (Android)
3. **Regenerate Files**: Run `./build_all_strings.sh`
4. **Commit Changes**: Git will auto-regenerate via pre-commit hook

### **Translation Guidelines**
- **Context Awareness**: Provide clear context for translators
- **Consistency**: Use established terminology across similar features
- **RTL Considerations**: Ensure Arabic text flows correctly in UI
- **Length Considerations**: Account for text expansion in translations

### **Development Workflow**
- **Edit CSV Directly**: For small changes and development
- **Use Excel Interface**: For bulk translations and team collaboration
- **Run Validation**: Always validate strings before commits
- **Test Localization**: Verify UI with Arabic RTL layout

This comprehensive translation system provides professional-grade localization capabilities while maintaining development efficiency and code quality standards.