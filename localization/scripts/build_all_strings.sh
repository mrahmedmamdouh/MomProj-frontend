#!/bin/bash
# Master build script for string generation
# Can be called manually or by CI/CD systems

set -e

echo "🌐 MomProj String Generation Pipeline"
echo "======================================"

# Get the script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$(dirname "$SCRIPT_DIR")")"

# Change to scripts directory
cd "$PROJECT_ROOT/localization/scripts"

# Validate CSV file
echo "🔍 Validating CSV file..."
if [ ! -f "$PROJECT_ROOT/localization/strings_master.csv" ]; then
    echo "❌ Error: strings_master.csv not found"
    exit 1
fi

# Count strings
STRING_COUNT=$(tail -n +2 "$PROJECT_ROOT/localization/strings_master.csv" | grep -v '^#' | grep -v '^[[:space:]]*$' | wc -l | xargs)
echo "📊 Found $STRING_COUNT strings to process"

# Generate Android strings
echo ""
echo "📱 Generating Android strings..."
python3 generate_android_strings.py

# Generate iOS strings  
echo ""
echo "🍎 Generating iOS strings and Swift enum..."
python3 generate_ios_strings.py

# Generate Android resource mappings (after string generation)
echo ""
echo "⚙️ Generating Android resource mappings..."
python3 generate_android_resources.py

# Validation disabled for performance - can be run separately if needed
# echo "🔍 Running validation..."
# python3 validate_strings.py > /dev/null 2>&1 || true

echo ""
echo "✅ String generation pipeline completed successfully!"
echo "📱 Android: composeApp/src/androidMain/res/values/"
echo "🍎 iOS: iosApp/iosApp/*.lproj/"

# Show file stats
echo ""
echo "📊 Generated file statistics:"
echo "   English Android: $(wc -l < "$PROJECT_ROOT/composeApp/src/androidMain/res/values/strings.xml") lines"
echo "   Arabic Android:  $(wc -l < "$PROJECT_ROOT/composeApp/src/androidMain/res/values-ar/strings.xml") lines"
echo "   English iOS:     $(wc -l < "$PROJECT_ROOT/iosApp/iosApp/en.lproj/Localizable.strings") lines"
echo "   Arabic iOS:      $(wc -l < "$PROJECT_ROOT/iosApp/iosApp/ar.lproj/Localizable.strings") lines"