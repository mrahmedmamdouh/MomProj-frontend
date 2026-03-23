#!/usr/bin/env python3
"""
Master Script - Generate All Localized Resources
This script runs all necessary resource generation in the correct order:
1. LocalizedString enum from strings_master.csv  
2. LocalizedColor + LocalizedIcon enums from design_tokens.json
3. All platform-specific mappers and extensions
"""

import subprocess
import sys
import os


def run_script(script_name, description):
    """Run a Python script and report results"""
    print(f"\n🔄 {description}...")
    try:
        result = subprocess.run([sys.executable, script_name], 
                               capture_output=True, text=True, check=True)
        print(result.stdout)
        if result.stderr:
            print(f"⚠️  Warnings: {result.stderr}")
        return True
    except subprocess.CalledProcessError as e:
        print(f"❌ Failed: {e}")
        print(f"Error output: {e.stderr}")
        return False


def main():
    """Generate all localized resources in correct order"""
    print("🚀 Generating Complete Localized Resource System...")
    
    scripts = [
        ("generate_localization_string_resources.py", "Generating LocalizedString enum"),
        ("generate_complete_localized_resources.py", "Generating LocalizedColor + LocalizedIcon system")
    ]
    
    success_count = 0
    for script, description in scripts:
        if run_script(script, description):
            success_count += 1
    
    print(f"\n📊 Generation Summary:")
    print(f"✅ {success_count}/{len(scripts)} scripts completed successfully")
    
    if success_count == len(scripts):
        print("🎯 All localized resources generated successfully!")
        print("\n📦 Generated Files:")
        print("   Shared Enums:")
        print("     - shared/src/commonMain/kotlin/shared/localization/LocalizedString.kt")
        print("     - shared/src/commonMain/kotlin/shared/localization/LocalizedColor.kt") 
        print("     - shared/src/commonMain/kotlin/shared/localization/LocalizedIcon.kt")
        print("   Android Mappers:")
        print("     - composeApp/src/androidMain/kotlin/.../AndroidColorMappers.kt")
        print("     - composeApp/src/androidMain/kotlin/.../AndroidIconMappers.kt")
        print("     - composeApp/src/androidMain/kotlin/.../DeferredColorExtensions.kt")
        print("   iOS Extensions:")
        print("     - iosApp/iosApp/shared/extensions/LocalizedColor+Resolve.swift")
        print("     - iosApp/iosApp/shared/extensions/LocalizedIcon+Resolve.swift")
    else:
        print("⚠️  Some scripts failed. Check the errors above.")
        sys.exit(1)


if __name__ == '__main__':
    main()