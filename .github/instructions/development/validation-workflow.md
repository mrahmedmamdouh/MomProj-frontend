---
applyTo: "**/*.{py,sh,md,csv,json,kt,swift}"
---

# Validation Workflow Instructions

## Overview

This document describes the validation workflow for the MomProj KMP application, including automated pre-commit hooks and manual validation scripts.

---

## 🤖 Automated Validation (Pre-Commit Hook)

### Git Pre-Commit Hook: `.git/hooks/pre-commit`

**Trigger**: Automatically runs on every `git commit` command

**Behavior**:
1. **Detects CSV Changes**: Checks if `localization/strings_master.csv` is being committed
2. **Auto-Regeneration**: If CSV changed, regenerates all platform string files:
   - `generate_android_strings.py` → Android `values/strings.xml` and `values-ar/strings.xml`
   - `generate_ios_strings.py` → iOS `en.lproj/Localizable.strings` and `ar.lproj/Localizable.strings`
3. **Auto-Stage**: Adds regenerated files to the commit
4. **Background Validation**: Runs `validate_strings.py` in background (non-blocking)

**Exit Behavior**:
- ✅ **Success**: Commit proceeds normally
- ❌ **Failure**: Commit is blocked if generation scripts fail

**Example Output**:
```bash
🔄 Detected changes to strings_master.csv, regenerating string files...
📱 Generating Android strings...
🍎 Generating iOS strings...
✅ String files regenerated and added to commit!
🔍 Validating string consistency...
✅ Pre-commit validation complete!
```

---

## 🛠️ Manual Validation Scripts

### 1. **Comprehensive Pre-Commit Validation**

**Script**: `localization/scripts/pre_commit_validation.sh`

**Purpose**: Complete validation before committing changes (run manually)

**Usage**:
```bash
cd /Users/yehia/AndroidStudioProjects/MomProjKmp
./localization/scripts/pre_commit_validation.sh
```

**Validation Steps**:

1. **String Validation** (`validate_strings.py`)
   - Checks all 247 strings are properly used
   - Validates CSV format and completeness
   - Ensures no missing translations

2. **Design System Validation** (`validate_design_system.py`)
   - Validates 88 colors sync with `design_tokens.json`
   - Validates 105 icons sync with `design_tokens.json`
   - Checks `GlobalErrorUseCase` uses enum-based design system
   - Verifies no hardcoded strings in error handling

3. **Zero Comments Policy**
   - Scans all auto-generated files for comments
   - Ensures ZERO TOLERANCE policy compliance
   - Allows only section headers (e.g., `// MARK: - Section`)

4. **Hardcoded String Detection**
   - Checks `GlobalErrorUseCase.kt` for hardcoded error strings
   - Ensures enum-based design system usage

5. **Enum Import Verification**
   - Validates `LocalizedIcon` and `LocalizedColor` imports
   - Ensures proper enum usage in error system

6. **File Consistency Check**
   - Verifies all required files exist:
     - `design_tokens.json`
     - `LocalizedColor.kt`
     - `LocalizedIcon.kt`
     - `GlobalErrorUseCase.kt`

**Exit Codes**:
- `0` - All validations passed ✅
- `1` - One or more validations failed ❌

**Example Output**:
```bash
🔍 Running Comprehensive Pre-Commit Validation...

[1/6] String Validation...
✅ All 247 strings validated and in use

[2/6] Design System Validation...
✅ 88/88 colors synchronized with design_tokens.json
✅ 105/105 icons synchronized with design_tokens.json
✅ GlobalErrorUseCase uses enum-based design system

[3/6] Zero Comments Policy Check...
✅ 0 comments found in auto-generated files

[4/6] Hardcoded String Detection...
✅ No hardcoded strings found in GlobalErrorUseCase

[5/6] Enum Import Verification...
✅ All required enum imports present in GlobalErrorUseCase

[6/6] File Consistency Check...
✅ All required files present

✅ All validations passed! Safe to commit.
```

---

### 2. **String Validation**

**Script**: `localization/scripts/validate_strings.py`

**Purpose**: Validate string usage and consistency

**Usage**:
```bash
cd /Users/yehia/AndroidStudioProjects/MomProjKmp/localization/scripts
python3 validate_strings.py
```

**Checks**:
- All strings in CSV are properly used in code
- No missing translations
- CSV format correctness
- String key naming conventions

---

### 3. **Design System Validation**

**Script**: `localization/scripts/validate_design_system.py`

**Purpose**: Validate design system consistency

**Usage**:
```bash
cd /Users/yehia/AndroidStudioProjects/MomProjKmp/localization/scripts
python3 validate_design_system.py
```

**Checks**:
- **Colors**: 88 colors in `LocalizedColor.kt` match `design_tokens.json`
- **Icons**: 105 icons in `LocalizedIcon.kt` match `design_tokens.json`
- **Error System**: `GlobalErrorUseCase` uses enum-based system (no hardcoded strings)
- **Enum Imports**: Proper `LocalizedIcon` and `LocalizedColor` imports

**Validation Logic**:
```python
def validate_colors():
    # Read design_tokens.json colors section
    # Parse LocalizedColor.kt enum cases
    # Compare: design_tokens colors == LocalizedColor enum count
    # Return: success/failure with detailed report

def validate_icons():
    # Read design_tokens.json icons section
    # Parse LocalizedIcon.kt enum cases
    # Compare: design_tokens icons == LocalizedIcon enum count
    # Return: success/failure with detailed report

def validate_error_system_usage():
    # Parse GlobalErrorUseCase.kt
    # Check for LocalizedIcon/LocalizedColor enum usage
    # Detect any hardcoded strings like "system_error"
    # Return: success/failure with violations list
```

---

## 📋 Validation Workflow Best Practices

### **When to Run Manual Validations**

1. **Before Committing Design System Changes**:
   ```bash
   ./localization/scripts/validate_design_system.py
   ```

2. **Before Committing String Changes**:
   ```bash
   ./localization/scripts/validate_strings.py
   ```

3. **Comprehensive Pre-Commit Check** (recommended before any commit):
   ```bash
   ./localization/scripts/pre_commit_validation.sh
   ```

### **CI/CD Integration**

The validation scripts are designed for CI/CD integration:

```yaml
# GitHub Actions example
- name: Run Comprehensive Validation
  run: |
    cd localization/scripts
    ./pre_commit_validation.sh
```

**Exit Codes** ensure CI/CD fails on validation errors:
- `0` = Pass (continue build)
- `1` = Fail (block build)

---

## 🔧 Script Dependencies

### Required Python Packages
- Python 3.7+
- Standard library only (no external dependencies)

### File Dependencies
```
localization/
├── strings_master.csv              # Master string file
└── scripts/
    ├── validate_strings.py         # String validation
    ├── validate_design_system.py   # Design system validation
    └── pre_commit_validation.sh    # Comprehensive validation

shared/src/commonMain/
├── resources/
│   └── design_tokens.json          # Design system tokens
└── kotlin/shared/
    ├── localization/
    │   ├── LocalizedColor.kt       # Color enum (88 cases)
    │   └── LocalizedIcon.kt        # Icon enum (105 cases)
    └── error/
        └── domain/usecases/
            └── GlobalErrorUseCase.kt  # Error mapping logic
```

---

## 🎯 Design System Validation Details

### Color Validation (88 colors)

**Source**: `design_tokens.json` → `colors` section

**Target**: `LocalizedColor.kt` enum cases

**Validation**:
```kotlin
// ✅ CORRECT: Enum-based design system
DeferredColor.resource(LocalizedColor.ERROR_SYSTEM_COLOR.key)

// ❌ INCORRECT: Hardcoded color reference
DeferredColor.resource("error_system_color")
```

### Icon Validation (105 icons)

**Source**: `design_tokens.json` → `icons` section

**Target**: `LocalizedIcon.kt` enum cases

**Validation**:
```kotlin
// ✅ CORRECT: Enum-based design system
DeferredIcon.resource(LocalizedIcon.SYSTEM_ERROR.key)

// ❌ INCORRECT: Hardcoded icon reference
DeferredIcon.resource("system_error")
```

### Error System Usage Validation

**Target**: `GlobalErrorUseCase.kt`

**Required Imports**:
```kotlin
import shared.localization.LocalizedIcon
import shared.localization.LocalizedColor
```

**Validation Logic**:
1. **Check Imports**: Verify `LocalizedIcon` and `LocalizedColor` imports exist
2. **Check Enum Usage**: Ensure all icon/color references use `.key` pattern
3. **Detect Hardcoded Strings**: Flag any direct string literals in icon/color creation

**Example Valid Usage**:
```kotlin
private fun getSystemError(): GlobalErrorUiState {
    return GlobalErrorUiState(
        title = DeferredText.resource(LocalizedString.ERROR_SYSTEM_TITLE.key),
        message = DeferredText.resource(LocalizedString.ERROR_SYSTEM_MESSAGE.key),
        icon = DeferredIcon.resource(LocalizedIcon.SYSTEM_ERROR.key),
        iconColor = DeferredColor.resource(LocalizedColor.ERROR_SYSTEM_COLOR.key),
        isRetriable = true
    )
}
```

---

## 📊 Validation Summary

| Validation Type | Script | Trigger | Exit on Failure |
|----------------|--------|---------|-----------------|
| **String Consistency** | `validate_strings.py` | Manual / Pre-commit hook | No (background) |
| **Design System Sync** | `validate_design_system.py` | Manual | Yes |
| **Comprehensive Check** | `pre_commit_validation.sh` | Manual | Yes |
| **Auto-Regeneration** | `.git/hooks/pre-commit` | Git commit | Yes (on generation failure) |

---

## 🚀 Quick Reference

### Generate All Resources
```bash
./localization/scripts/build_all_resources.sh
```

### Validate Before Commit
```bash
./localization/scripts/pre_commit_validation.sh
```

### Individual Validations
```bash
# Strings only
python3 localization/scripts/validate_strings.py

# Design system only
python3 localization/scripts/validate_design_system.py
```

### Translation Workflow
```bash
# Start translation
./localization/scripts/translation_workflow.sh csv-to-excel

# After editing Excel, convert back
./localization/scripts/translation_workflow.sh excel-to-csv

# Check status
./localization/scripts/translation_workflow.sh status
```

---

**Last Updated**: October 5, 2025  
**Maintainer**: MomProj KMP Team
