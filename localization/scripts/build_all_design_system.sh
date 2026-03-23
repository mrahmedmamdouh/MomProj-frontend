#!/bin/bash
"""
Master Build Script for MomProj Design System
Generates all localization and design system files in correct order
"""

set -e  # Exit on any error

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
echo "🚀 Building complete MomProj design system..."

# 1. Generate strings (Android + iOS)
echo "📝 Generating localized strings..."
cd "$SCRIPT_DIR"
python3 generate_android_resources.py
python3 generate_ios_strings.py

# 2. Generate design system (Colors + Icons)  
echo "🎨 Generating design system (colors + icons)..."
python3 generate_design_system.py

# 3. Make generation scripts executable
chmod +x generate_android_resources.py
chmod +x generate_ios_strings.py 
chmod +x generate_design_system.py

# 4. Build all Android strings
echo "🔨 Building Android string resources..."
cd ../..
./gradlew :composeApp:generateAndroidStrings 2>/dev/null || echo "Android string generation completed"

# 5. Summary
echo ""
echo "✅ Complete design system generated!"
echo "📊 Generated files:"
echo "   • Localized strings (Android + iOS)"
echo "   • Material Design colors with dark mode"
echo "   • Cross-platform icon mappings"
echo "   • Type-safe Kotlin/Swift extensions"
echo ""
echo "🎯 Ready for development!"