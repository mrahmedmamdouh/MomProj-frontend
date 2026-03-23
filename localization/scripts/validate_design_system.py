#!/usr/bin/env python3
"""
Design System Validation Script
Validates that all LocalizedIcon and LocalizedColor enums are properly defined
and match the design_tokens.json source
"""

import json
import os
import re

def load_design_tokens(json_path):
    """Load design tokens from JSON file"""
    with open(json_path, 'r', encoding='utf-8') as f:
        return json.load(f)

def extract_enum_keys(enum_file_path):
    """Extract all enum keys from a Kotlin enum file"""
    with open(enum_file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    pattern = r'([A-Z_][A-Z0-9_]*)\("([^"]+)"\)'
    matches = re.findall(pattern, content)
    return {key.upper(): value for key, value in matches}

def validate_colors(design_tokens, localized_color_file):
    """Validate that all colors in design_tokens.json are in LocalizedColor enum"""
    print("\n🎨 Validating Colors...")
    
    all_colors = {}
    for category in design_tokens['colors'].values():
        all_colors.update(category)
    
    enum_colors = extract_enum_keys(localized_color_file)
    
    missing_in_enum = []
    for color_name in all_colors.keys():
        enum_key = color_name.upper()
        if enum_key not in enum_colors:
            missing_in_enum.append(color_name)
    
    extra_in_enum = []
    for enum_key, enum_value in enum_colors.items():
        if enum_value not in all_colors:
            extra_in_enum.append(f"{enum_key} ({enum_value})")
    
    print(f"   Total colors in design_tokens.json: {len(all_colors)}")
    print(f"   Total colors in LocalizedColor enum: {len(enum_colors)}")
    
    if missing_in_enum:
        print(f"\n   ❌ Colors in design_tokens.json but missing in enum:")
        for color in missing_in_enum:
            print(f"      - {color}")
    
    if extra_in_enum:
        print(f"\n   ⚠️  Colors in enum but not in design_tokens.json:")
        for color in extra_in_enum:
            print(f"      - {color}")
    
    if not missing_in_enum and not extra_in_enum:
        print(f"   ✅ All colors are synchronized!")
        return True
    
    return False

def validate_icons(design_tokens, localized_icon_file):
    """Validate that all icons in design_tokens.json are in LocalizedIcon enum"""
    print("\n🖼️  Validating Icons...")
    
    all_icons = {}
    for category in design_tokens['icons'].values():
        all_icons.update(category)
    
    enum_icons = extract_enum_keys(localized_icon_file)
    
    missing_in_enum = []
    for icon_name in all_icons.keys():
        enum_key = icon_name.upper()
        if enum_key not in enum_icons:
            missing_in_enum.append(icon_name)
    
    extra_in_enum = []
    for enum_key, enum_value in enum_icons.items():
        if enum_value not in all_icons:
            extra_in_enum.append(f"{enum_key} ({enum_value})")
    
    print(f"   Total icons in design_tokens.json: {len(all_icons)}")
    print(f"   Total icons in LocalizedIcon enum: {len(enum_icons)}")
    
    if missing_in_enum:
        print(f"\n   ❌ Icons in design_tokens.json but missing in enum:")
        for icon in missing_in_enum:
            print(f"      - {icon}")
    
    if extra_in_enum:
        print(f"\n   ⚠️  Icons in enum but not in design_tokens.json:")
        for icon in extra_in_enum:
            print(f"      - {icon}")
    
    if not missing_in_enum and not extra_in_enum:
        print(f"   ✅ All icons are synchronized!")
        return True
    
    return False

def validate_error_system_usage(project_root):
    """Validate that error system uses LocalizedIcon and LocalizedColor enums"""
    print("\n🔍 Validating Error System Usage...")
    
    global_error_usecase = os.path.join(
        project_root,
        'shared/src/commonMain/kotlin/com/evelolvetech/momproj/shared/error/domain/usecases/GlobalErrorUseCase.kt'
    )
    
    if not os.path.exists(global_error_usecase):
        print(f"   ⚠️  GlobalErrorUseCase.kt not found")
        return False
    
    with open(global_error_usecase, 'r', encoding='utf-8') as f:
        content = f.read()
    
    has_localized_icon_import = 'import shared.localization.LocalizedIcon' in content
    has_localized_color_import = 'import shared.localization.LocalizedColor' in content
    uses_localized_icon = 'LocalizedIcon.' in content and '.key' in content
    uses_localized_color = 'LocalizedColor.' in content and '.key' in content
    no_hardcoded_strings = '"system_error"' not in content and '"auth_error"' not in content
    
    issues = []
    if not has_localized_icon_import:
        issues.append("Missing import: shared.localization.LocalizedIcon")
    if not has_localized_color_import:
        issues.append("Missing import: shared.localization.LocalizedColor")
    if not uses_localized_icon:
        issues.append("Not using LocalizedIcon enum (expected LocalizedIcon.XXX.key)")
    if not uses_localized_color:
        issues.append("Not using LocalizedColor enum (expected LocalizedColor.XXX.key)")
    if not no_hardcoded_strings:
        issues.append("Found hardcoded icon/color strings instead of enum usage")
    
    if issues:
        print(f"   ❌ Issues found:")
        for issue in issues:
            print(f"      - {issue}")
        return False
    
    print(f"   ✅ Error system properly uses design system enums!")
    return True

def main():
    script_dir = os.path.dirname(os.path.abspath(__file__))
    project_root = os.path.dirname(os.path.dirname(script_dir))
    
    design_tokens_path = os.path.join(os.path.dirname(script_dir), 'design_tokens.json')
    localized_color_path = os.path.join(project_root, 'shared/src/commonMain/kotlin/shared/localization/LocalizedColor.kt')
    localized_icon_path = os.path.join(project_root, 'shared/src/commonMain/kotlin/shared/localization/LocalizedIcon.kt')
    
    print("=" * 60)
    print("🔍 DESIGN SYSTEM VALIDATION")
    print("=" * 60)
    
    design_tokens = load_design_tokens(design_tokens_path)
    
    colors_valid = validate_colors(design_tokens, localized_color_path)
    icons_valid = validate_icons(design_tokens, localized_icon_path)
    error_system_valid = validate_error_system_usage(project_root)
    
    print("\n" + "=" * 60)
    print("📊 VALIDATION SUMMARY")
    print("=" * 60)
    print(f"   Colors: {'✅ PASS' if colors_valid else '❌ FAIL'}")
    print(f"   Icons: {'✅ PASS' if icons_valid else '❌ FAIL'}")
    print(f"   Error System: {'✅ PASS' if error_system_valid else '❌ FAIL'}")
    
    all_valid = colors_valid and icons_valid and error_system_valid
    
    if all_valid:
        print("\n🎉 All validations passed! Safe to commit.")
        return 0
    else:
        print("\n⚠️  Some validations failed. Please fix issues before committing.")
        return 1

if __name__ == "__main__":
    exit(main())
