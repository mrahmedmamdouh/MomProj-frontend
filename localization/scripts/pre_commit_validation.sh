#!/bin/bash

# Pre-Commit Validation Script
# Run this before committing design system or localization changes

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

echo "======================================================================"
echo "🔍 PRE-COMMIT VALIDATION CHECKLIST"
echo "======================================================================"

# Track validation status
VALIDATION_FAILED=0

# 1. Validate Strings
echo ""
echo "1️⃣  Validating Strings..."
echo "----------------------------------------------------------------------"
if python3 "$SCRIPT_DIR/validate_strings.py"; then
    echo "✅ String validation passed"
else
    echo "❌ String validation failed"
    VALIDATION_FAILED=1
fi

# 2. Validate Design System (Colors & Icons)
echo ""
echo "2️⃣  Validating Design System (Colors & Icons)..."
echo "----------------------------------------------------------------------"
if python3 "$SCRIPT_DIR/validate_design_system.py"; then
    echo "✅ Design system validation passed"
else
    echo "❌ Design system validation failed"
    VALIDATION_FAILED=1
fi

# 3. Check for comments in auto-generated files
echo ""
echo "3️⃣  Checking for comments in auto-generated files..."
echo "----------------------------------------------------------------------"

AUTO_GEN_FILES=(
    "$PROJECT_ROOT/shared/src/commonMain/kotlin/shared/localization/LocalizedString.kt"
    "$PROJECT_ROOT/shared/src/commonMain/kotlin/shared/localization/LocalizedIcon.kt"
    "$PROJECT_ROOT/shared/src/commonMain/kotlin/shared/localization/LocalizedColor.kt"
    "$PROJECT_ROOT/composeApp/src/androidMain/kotlin/shared/localization/AndroidStringMappers.kt"
    "$PROJECT_ROOT/composeApp/src/androidMain/kotlin/shared/localization/AndroidIconMappers.kt"
    "$PROJECT_ROOT/composeApp/src/androidMain/kotlin/shared/localization/AndroidColorMappers.kt"
    "$PROJECT_ROOT/iosApp/iosApp/LocalizedStrings.swift"
    "$PROJECT_ROOT/iosApp/iosApp/shared/extensions/DeferredText+Resolve.swift"
    "$PROJECT_ROOT/iosApp/iosApp/shared/extensions/DeferredIcon+Resolve.swift"
    "$PROJECT_ROOT/iosApp/iosApp/shared/extensions/DeferredColor+Resolve.swift"
)

COMMENTS_FOUND=0
for file in "${AUTO_GEN_FILES[@]}"; do
    if [ -f "$file" ]; then
        # Check for comments (// or /* or */)
        if grep -E "^\s*(//|/\*|\*)" "$file" > /dev/null 2>&1; then
            if [ $COMMENTS_FOUND -eq 0 ]; then
                echo "❌ Comments found in auto-generated files:"
                COMMENTS_FOUND=1
            fi
            echo "   - $(basename "$file")"
            VALIDATION_FAILED=1
        fi
    fi
done

if [ $COMMENTS_FOUND -eq 0 ]; then
    echo "✅ No comments found in auto-generated files (ZERO TOLERANCE policy enforced)"
fi

# 4. Check for hardcoded strings in GlobalErrorUseCase
echo ""
echo "4️⃣  Checking for hardcoded strings in GlobalErrorUseCase..."
echo "----------------------------------------------------------------------"

GLOBAL_ERROR_FILE="$PROJECT_ROOT/shared/src/commonMain/kotlin/com/evelolvetech/momproj/shared/error/domain/usecases/GlobalErrorUseCase.kt"

if [ -f "$GLOBAL_ERROR_FILE" ]; then
    HARDCODED=0
    
    # Check for hardcoded icon strings
    if grep -E 'DeferredIcon\.resource\("[^"]+"\)' "$GLOBAL_ERROR_FILE" | grep -v '.key' > /dev/null 2>&1; then
        echo "❌ Found hardcoded icon strings (should use LocalizedIcon.XXX.key)"
        HARDCODED=1
        VALIDATION_FAILED=1
    fi
    
    # Check for hardcoded color strings
    if grep -E 'DeferredColor\.resource\("[^"]+"\)' "$GLOBAL_ERROR_FILE" | grep -v '.key' > /dev/null 2>&1; then
        echo "❌ Found hardcoded color strings (should use LocalizedColor.XXX.key)"
        HARDCODED=1
        VALIDATION_FAILED=1
    fi
    
    if [ $HARDCODED -eq 0 ]; then
        echo "✅ No hardcoded strings found (using enum-based design system)"
    fi
else
    echo "⚠️  GlobalErrorUseCase.kt not found (skipping check)"
fi

# 5. Verify enum imports
echo ""
echo "5️⃣  Verifying enum imports in error system..."
echo "----------------------------------------------------------------------"

if [ -f "$GLOBAL_ERROR_FILE" ]; then
    IMPORTS_OK=1
    
    if ! grep -q "import shared.localization.LocalizedIcon" "$GLOBAL_ERROR_FILE"; then
        echo "❌ Missing import: shared.localization.LocalizedIcon"
        IMPORTS_OK=0
        VALIDATION_FAILED=1
    fi
    
    if ! grep -q "import shared.localization.LocalizedColor" "$GLOBAL_ERROR_FILE"; then
        echo "❌ Missing import: shared.localization.LocalizedColor"
        IMPORTS_OK=0
        VALIDATION_FAILED=1
    fi
    
    if [ $IMPORTS_OK -eq 1 ]; then
        echo "✅ All required enum imports present"
    fi
fi

# 6. Check file consistency
echo ""
echo "6️⃣  Checking file generation consistency..."
echo "----------------------------------------------------------------------"

REQUIRED_FILES=(
    "$PROJECT_ROOT/shared/src/commonMain/kotlin/shared/localization/LocalizedString.kt"
    "$PROJECT_ROOT/shared/src/commonMain/kotlin/shared/localization/LocalizedIcon.kt"
    "$PROJECT_ROOT/shared/src/commonMain/kotlin/shared/localization/LocalizedColor.kt"
    "$PROJECT_ROOT/composeApp/src/androidMain/res/values/strings.xml"
    "$PROJECT_ROOT/composeApp/src/androidMain/res/values-ar/strings.xml"
    "$PROJECT_ROOT/iosApp/iosApp/en.lproj/Localizable.strings"
    "$PROJECT_ROOT/iosApp/iosApp/ar.lproj/Localizable.strings"
)

MISSING_FILES=0
for file in "${REQUIRED_FILES[@]}"; do
    if [ ! -f "$file" ]; then
        if [ $MISSING_FILES -eq 0 ]; then
            echo "❌ Required files missing:"
            MISSING_FILES=1
        fi
        echo "   - $(basename "$file")"
        VALIDATION_FAILED=1
    fi
done

if [ $MISSING_FILES -eq 0 ]; then
    echo "✅ All required generated files present"
fi

# Summary
echo ""
echo "======================================================================"
echo "📊 VALIDATION SUMMARY"
echo "======================================================================"

if [ $VALIDATION_FAILED -eq 0 ]; then
    echo "✅ All validations passed!"
    echo ""
    echo "🎉 Safe to commit!"
    echo ""
    echo "Suggested commit message:"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "feat: standardize global error bottom sheet with design system enums"
    echo ""
    echo "- Updated Android GlobalErrorBottomSheet to use uiState icon/iconColor"
    echo "- Updated GlobalErrorUseCase to use LocalizedIcon/LocalizedColor enums"
    echo "- Updated GlobalErrorUiState defaults to use enum-based design system"
    echo "- iOS GlobalErrorBottomSheet already using proper resolve() extensions"
    echo "- Complete standardization: strings, icons, colors all enum-based"
    echo "- Cross-platform consistency with zero hardcoded values"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    exit 0
else
    echo "❌ Some validations failed!"
    echo ""
    echo "⚠️  Please fix the issues above before committing."
    echo ""
    echo "Common fixes:"
    echo "  • Run: python3 localization/scripts/generate_complete_localized_resources.py"
    echo "  • Run: python3 localization/scripts/generate_localization_string_resources.py"
    echo "  • Run: python3 localization/scripts/generate_ios_strings.py"
    echo "  • Run: python3 localization/scripts/generate_android_strings.py"
    echo "  • Remove comments from auto-generated files"
    echo "  • Replace hardcoded strings with enum references"
    exit 1
fi
