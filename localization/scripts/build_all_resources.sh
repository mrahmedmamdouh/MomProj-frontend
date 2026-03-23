#!/usr/bin/env bash
# Build All Resources - Master Build Script
# This script runs the complete resource generation pipeline

set -e  # Exit on any error

echo "🚀 Building Complete Localized Resource System..."

# Change to scripts directory
cd "$(dirname "$0")"

# Run the master Python script  
python3 generate_all_resources.py

# Verify critical files exist
echo ""
echo "🔍 Verifying generated files..."

EXPECTED_FILES=(
    "../../shared/src/commonMain/kotlin/shared/localization/LocalizedString.kt"
    "../../shared/src/commonMain/kotlin/shared/localization/LocalizedColor.kt"
    "../../shared/src/commonMain/kotlin/shared/localization/LocalizedIcon.kt"
    "../../composeApp/src/androidMain/kotlin/com/evelolvetech/momproj/shared/localization/AndroidColorMappers.kt"
    "../../composeApp/src/androidMain/kotlin/com/evelolvetech/momproj/shared/localization/AndroidIconMappers.kt"
    "../../composeApp/src/androidMain/kotlin/com/evelolvetech/momproj/shared/extensions/DeferredColorExtensions.kt"
    "../../iosApp/iosApp/shared/extensions/LocalizedColor+Resolve.swift"
    "../../iosApp/iosApp/shared/extensions/LocalizedIcon+Resolve.swift"
)

MISSING_FILES=0
for file in "${FILES_TO_CHECK[@]}"; do
    if [[ -f "$file" ]]; then
        echo "✅ $file"
    else
        echo "❌ Missing: $file" 
        MISSING_FILES=$((MISSING_FILES + 1))
    fi
done

if [[ $MISSING_FILES -eq 0 ]]; then
    echo ""
    echo "🎯 All localized resources built successfully!"
    echo "📦 Ready to build Android and iOS projects"
else
    echo ""
    echo "⚠️  $MISSING_FILES files are missing. Check the generation scripts."
    exit 1
fi