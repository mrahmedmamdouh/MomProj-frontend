# 📦 Localized Resources Generation Scripts

This directory contains **clean, focused scripts** for generating type-safe localized resources across Android and iOS platforms.

## 🎯 Core Architecture

### **Master Generation Script**
- `build_all_resources.sh` - **Use this for complete generation**
- Generates all LocalizedString, LocalizedColor, and LocalizedIcon enums
- Creates all platform-specific mappers and extensions
- Verifies output files

### **Translation Workflow Management**
- `translation_workflow.sh` - **Use this for translation updates**
- Handles Excel ↔ CSV conversion for translators
- Provides file status checking and integrated builds
- Supports: `csv-to-excel`, `excel-to-csv`, `generate-all`, `status`

### **Core Generation Scripts** (called by masters)
- `generate_localization_string_resources.py` - LocalizedString enum from CSV
- `generate_complete_localized_resources.py` - LocalizedColor + LocalizedIcon from JSON

### **Utility Scripts**
- `csv_to_excel.py` - CSV → Excel conversion for translators
- `excel_to_csv.py` - Excel → CSV conversion after translation
- `validate_strings.py` - String validation and consistency checks

## 🚀 Usage

### **Complete Resource Generation** (Recommended for builds)
```bash
./build_all_resources.sh
```

This generates:
- ✅ `LocalizedString.kt` (from strings_master.csv)
- ✅ `LocalizedColor.kt` (88 colors from design_tokens.json)  
- ✅ `LocalizedIcon.kt` (105 icons from design_tokens.json)
- ✅ Android mappers and extensions
- ✅ iOS Swift extensions

### **Translation Workflow** (For updating strings)
```bash
# Start translation workflow
./translation_workflow.sh csv-to-excel
# Edit strings_master.xlsx with translations
./translation_workflow.sh excel-to-csv

# Check translation status
./translation_workflow.sh status

# Just regenerate strings (after direct CSV edits)
./translation_workflow.sh generate-all
```

### **Individual Script Usage** (Advanced)
```bash
# Only strings (if updating translations)
python3 generate_localization_string_resources.py

# Only colors and icons (if updating design tokens)
python3 generate_complete_localized_resources.py

# Utility operations
python3 csv_to_excel.py      # Create Excel for translators
python3 excel_to_csv.py      # Convert back after translation
python3 validate_strings.py  # Check string consistency
```

## 📁 Generated File Structure

```
shared/src/commonMain/kotlin/shared/localization/
├── LocalizedString.kt     # 128+ string keys with fromKey companion
├── LocalizedColor.kt      # 88 color enum cases with Material Design mapping
└── LocalizedIcon.kt       # 105 icon enum cases with drawable mapping

composeApp/src/androidMain/kotlin/shared/localization/
├── AndroidColorMappers.kt # Material Design + hex color mapping
└── AndroidIconMappers.kt  # Drawable resource mapping

composeApp/src/androidMain/kotlin/shared/extensions/
└── DeferredColorExtensions.kt  # Color resolution with toColorInt()

iosApp/iosApp/shared/extensions/
├── LocalizedColor+Resolve.swift  # iOS color resolution
└── LocalizedIcon+Resolve.swift   # iOS SF Symbols mapping
```

## 🔧 Source Data Files

### Input Files
- `../strings_master.csv` - All app strings in English/Arabic
- `../../shared/src/commonMain/resources/design_tokens.json` - Design system colors and icons

### Output Pattern
1. **Enums Generated**: Type-safe enum classes in shared common code
2. **Android Mappers**: Platform-specific resource mapping
3. **iOS Extensions**: Swift extensions for native resource access

## 🎨 Design System Integration

### Colors (88 total)
- Material Design colors (primary, secondary, surface, etc.)
- Custom brand colors with hex values
- Semantic colors (success, warning, error)
- Uses `androidx.core.graphics.toColorInt()` for hex parsing

### Icons (105 total)  
- Material Design icons mapped to Android drawables
- SF Symbols mapped for iOS
- Semantic naming (add, delete, settings, etc.)

### Strings (128+ total)
- Organized by feature sections (auth, profile, dashboard, etc.)
- Dual-key system with English and Arabic translations
- Version parameterization for dynamic content

## 🧹 Cleanup History

**September 29, 2025 - Script Consolidation:**
- ❌ Removed: `generate_design_system.py` (over-engineered, created 64 excessive iOS asset files)
- ❌ Removed: `generate_localized_resources.py` (partial implementation)
- ❌ Removed: 28 iOS `.colorset` directories (unnecessary asset catalog bloat)
- ✅ **Preserved**: `translation_workflow.sh` (essential for translator workflow)
- ✅ Simplified: 2 focused generation scripts + 1 master orchestrator + 1 translation manager

**Previous Issues Fixed:**
- Redundant script files creating overlapping functionality
- Excessive iOS Contents.json files (64 total removed)
- Over-engineered asset catalog generation
- Script naming inconsistencies

## 📋 Script Overview

### **Active Scripts (Keep These)**
- ✅ `build_all_resources.sh` - Master resource generation
- ✅ `translation_workflow.sh` - Translation workflow management  
- ✅ `generate_all_resources.py` - Python orchestrator
- ✅ `generate_localization_string_resources.py` - String generation
- ✅ `generate_complete_localized_resources.py` - Color/Icon generation
- ✅ `csv_to_excel.py` - Translation preparation
- ✅ `excel_to_csv.py` - Translation processing
- ✅ `validate_strings.py` - Quality assurance

### **Removed/Archived**
- ❌ `generate_design_system.py.backup` - Over-engineered, created asset bloat
- ❌ `generate_localized_resources.py` - Superseded by complete version

## 🔍 Verification

After running generation, check these files exist:
```bash
# Verify shared enums
ls -la ../../shared/src/commonMain/kotlin/shared/localization/

# Verify Android mappers  
ls -la ../../composeApp/src/androidMain/kotlin/shared/localization/

# Verify iOS extensions
ls -la ../../iosApp/iosApp/shared/extensions/
```

## 📚 Architecture Benefits

### Type Safety
- **Compile-time validation** for all color, icon, and string references
- **Enum-based architecture** prevents typos and missing resources
- **Cross-platform consistency** with shared enum definitions

### Performance
- **Direct resource mapping** without runtime string lookups
- **Optimized hex color parsing** with Android core graphics
- **Minimal file generation** (no bloated asset catalogs)

### Maintainability  
- **Single source of truth** for design tokens and strings
- **Clean script architecture** with focused responsibilities
- **Automated verification** of generated files

## 🚀 Build Integration

The master script is designed for integration with CI/CD:
```yaml
- name: Generate Localized Resources
  run: |
    cd localization/scripts
    ./build_all_resources.sh
```

**Exit Codes:**
- `0` - Success, all resources generated
- `1` - Failure, missing files or generation errors

---

**🎯 Use `./build_all_resources.sh` for all your localized resource generation needs!**