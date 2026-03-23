#!/usr/bin/env python3
"""
Generate complete LocalizedIcon and LocalizedColor enum systems with mappers
This script creates type-safe enums and mapper functions from design_tokens.json.
"""

import json
import os
import re


def to_snake_case_upper(text):
    """Convert key to SNAKE_CASE_UPPER for enum case names"""
    result = text.replace('.', '_').replace('-', '_').upper()
    result = re.sub(r'[^A-Z0-9_]', '_', result)
    return result


def to_camel_case(text):
    """Convert snake_case to camelCase for iOS SKIE enum names"""
    parts = text.lower().split('_')
    return parts[0] + ''.join(word.capitalize() for word in parts[1:])


def load_design_tokens():
    """Load design tokens from JSON file"""
    script_dir = os.path.dirname(os.path.abspath(__file__))
    json_path = os.path.join(script_dir, '..', 'design_tokens.json')
    
    with open(json_path, 'r', encoding='utf-8') as f:
        return json.load(f)


def generate_localized_color_enum():
    """Generate LocalizedColor enum with all colors from design_tokens.json"""
    tokens = load_design_tokens()
    
    # Collect all color keys from all categories
    color_keys = []
    for category in tokens['colors'].values():
        color_keys.extend(category.keys())
    
    # Generate enum cases
    enum_cases = []
    for color_key in sorted(color_keys):
        case_name = to_snake_case_upper(color_key)
        enum_cases.append(f'    {case_name}("{color_key}"),')
    
    kotlin_code = f'''package shared.localization

enum class LocalizedColor(val key: String) {{
{chr(10).join(enum_cases[:-1])}
    {enum_cases[-1][:-1]};

    companion object {{
        fun fromKey(key: String): LocalizedColor? = values().find {{ it.key == key }}
    }}
}}
'''
    return kotlin_code, len(enum_cases)


def generate_localized_icon_enum():
    """Generate LocalizedIcon enum with all icons from design_tokens.json"""
    tokens = load_design_tokens()
    
    # Collect all icon keys from all categories
    icon_keys = []
    for category in tokens['icons'].values():
        icon_keys.extend(category.keys())
    
    # Generate enum cases
    enum_cases = []
    for icon_key in sorted(icon_keys):
        case_name = to_snake_case_upper(icon_key)
        enum_cases.append(f'    {case_name}("{icon_key}"),')
    
    kotlin_code = f'''package shared.localization

enum class LocalizedIcon(val key: String) {{
{chr(10).join(enum_cases[:-1])}
    {enum_cases[-1][:-1]};

    companion object {{
        fun fromKey(key: String): LocalizedIcon? = values().find {{ it.key == key }}
    }}
}}
'''
    return kotlin_code, len(enum_cases)


def generate_android_color_mappers():
    """Generate AndroidColorMappers.kt that uses LocalizedColor enum"""
    tokens = load_design_tokens()
    
    # Generate Material Design 3 colorScheme mappings
    md_mappings = []
    extended_mappings = []
    error_mappings = []
    
    for category_name, category in tokens['colors'].items():
        for color_key, hex_value in category.items():
            case_name = to_snake_case_upper(color_key)
            
            if category_name == 'material_design':
                # Map Material Design colors to colorScheme properties
                scheme_prop = color_key.replace('md_theme_light_', '').replace('md_theme_dark_', '')
                scheme_prop = scheme_prop.replace('_', '')  # Remove underscores for property names
                
                if 'light' in color_key:
                    md_mappings.append(f'        LocalizedColor.{case_name}.key -> colorScheme.{scheme_prop}')
                else:  # dark theme
                    md_mappings.append(f'        LocalizedColor.{case_name}.key -> colorScheme.{scheme_prop}')
            else:
                # Extended and error colors use hex values with androidx.core.graphics.toColorInt
                hex_color_line = f'        LocalizedColor.{case_name}.key -> Color("{hex_value}".toColorInt())'
                if category_name == 'extended':
                    extended_mappings.append(hex_color_line)
                elif category_name == 'error_categories':
                    error_mappings.append(hex_color_line)
    
    # Combine all mappings
    all_mappings = md_mappings + extended_mappings + error_mappings
    
    kotlin_code = f'''package com.evelolvetech.momproj.shared.localization

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import shared.localization.LocalizedColor

fun getAndroidColor(key: String, colorScheme: ColorScheme): Color {{
    return when (key) {{
{chr(10).join(all_mappings)}
        else -> colorScheme.primary
    }}
}}
'''
    return kotlin_code


def generate_android_icon_mappers():
    """Generate AndroidIconMappers.kt that uses LocalizedIcon enum"""
    tokens = load_design_tokens()
    
    # Generate mapping cases using enum
    mapping_cases = []
    for category in tokens['icons'].values():
        for icon_key, icon_data in category.items():
            case_name = to_snake_case_upper(icon_key)
            android_icon = icon_data['android']
            mapping_cases.append(f'        LocalizedIcon.{case_name}.key -> {android_icon}')
    
    kotlin_code = f'''package com.evelolvetech.momproj.shared.localization

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import shared.localization.LocalizedIcon

fun getAndroidIconVector(key: String): ImageVector {{
    return when (key) {{
{chr(10).join(mapping_cases)}
        else -> Icons.Default.Help
    }}
}}
'''
    return kotlin_code


def update_deferred_color_extensions():
    """Generate updated DeferredColorExtensions.kt using androidx.core.graphics.toColorInt"""
    kotlin_code = '''package com.evelolvetech.momproj.shared.extensions

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import com.evelolvetech.momproj.shared.design.color.DeferredColor
import com.evelolvetech.momproj.shared.localization.getAndroidColor

@Composable
fun DeferredColor.resolve(colorScheme: ColorScheme): Color {
    return when (this) {
        is DeferredColor.Resource -> getAndroidColor(name, colorScheme)
        is DeferredColor.Hex -> {
            Color(value.toColorInt())
        }
        is DeferredColor.ARGB -> {
            Color(red / 255f, green / 255f, blue / 255f, alpha / 255f)
        }
    }
}
'''
    return kotlin_code


def generate_ios_color_mappers():
    """Generate iOS color mapping extension"""
    tokens = load_design_tokens()
    
    # Generate mapping cases using LocalizedColor enum with camelCase names
    mapping_cases = []
    for category in tokens['colors'].values():
        for color_key, hex_value in category.items():
            camel_case_name = to_camel_case(color_key)
            mapping_cases.append(f'        case LocalizedColor.{camel_case_name}: return Color("{hex_value}")')
    
    swift_code = f'''import Foundation
import SwiftUI
import Shared

extension LocalizedColor {{
    func resolveColor() -> Color {{
        switch self {{
{chr(10).join(mapping_cases)}
        default:
            return .primary
        }}
    }}
}}
'''
    return swift_code


def generate_ios_icon_mappers():
    """Generate iOS icon mapping extension"""
    tokens = load_design_tokens()
    
    # Generate mapping cases using LocalizedIcon enum with camelCase names
    mapping_cases = []
    for category in tokens['icons'].values():
        for icon_key, icon_data in category.items():
            camel_case_name = to_camel_case(icon_key)
            ios_icon = icon_data['ios']
            mapping_cases.append(f'        case LocalizedIcon.{camel_case_name}: return "{ios_icon}"')
    
    swift_code = f'''import Foundation
import SwiftUI
import Shared

extension LocalizedIcon {{
    func resolveSystemName() -> String {{
        switch self {{
{chr(10).join(mapping_cases)}
        default:
            return "questionmark.circle"
        }}
    }}
}}
'''
    return swift_code


def generate_ios_deferred_text_extension():
    """Generate iOS DeferredText+Resolve.swift extension"""
    swift_code = '''import Foundation
import SwiftUI
import Shared

extension DeferredText {
    func resolve() -> String {
        if let resourceText = self as? DeferredText.Resource {
            return resolveTextResource(key: resourceText.key)
        } else if let textValue = self as? DeferredText.Text {
            return textValue.text
        } else if let formattedText = self as? DeferredText.Formatted {
            return resolveFormattedText(key: formattedText.key, args: formattedText.args)
        } else {
            return ""
        }
    }
}

private func resolveTextResource(key: String) -> String {
    let localizedString = NSLocalizedString(key, comment: "")
    return localizedString != key ? localizedString : key
}

private func resolveFormattedText(key: String, args: [Any]) -> String {
    let format = resolveTextResource(key: key)
    var result = format
    for (index, arg) in args.enumerated() {
        let placeholder = "%\\(index + 1)$@"
        result = result.replacingOccurrences(of: placeholder, with: "\\(arg)")
    }
    return result
}
'''
    return swift_code


def generate_ios_deferred_icon_extension():
    """Generate iOS DeferredIcon+Resolve.swift extension using LocalizedIcon enum"""
    swift_code = '''import Foundation
import SwiftUI
import Shared

extension DeferredIcon {
    func resolve() -> String {
        if let resourceIcon = self as? DeferredIcon.Resource {
            return resolveIconResource(key: resourceIcon.name)
        } else if let systemIcon = self as? DeferredIcon.SystemIcon {
            return systemIcon.systemName
        } else {
            return "questionmark.circle"
        }
    }
}

private func resolveIconResource(key: String) -> String {
    guard let iconEnum = LocalizedIcon.companion.fromKey(key: key) else {
        return "questionmark.circle"
    }
    return iconEnum.resolveSystemName()
}
'''
    return swift_code


def generate_ios_deferred_color_extension():
    """Generate iOS DeferredColor+Resolve.swift extension using LocalizedColor enum"""
    swift_code = '''import Foundation
import SwiftUI
import Shared

extension DeferredColor {
    func resolve() -> Color {
        if let resourceColor = self as? DeferredColor.Resource {
            return resolveColorResource(key: resourceColor.name)
        } else if let hexColor = self as? DeferredColor.Hex {
            return Color(hex: hexColor.value)
        } else if let argbColor = self as? DeferredColor.ARGB {
            return Color(
                red: Double(argbColor.red) / 255.0,
                green: Double(argbColor.green) / 255.0,
                blue: Double(argbColor.blue) / 255.0,
                opacity: Double(argbColor.alpha) / 255.0
            )
        } else {
            return .primary
        }
    }
}

private func resolveColorResource(key: String) -> Color {
    guard let colorEnum = LocalizedColor.companion.fromKey(key: key) else {
        return .primary
    }
    return colorEnum.resolveColor()
}
'''
    return swift_code


def main():
    """Generate complete LocalizedIcon and LocalizedColor system"""
    print("🔄 Generating complete LocalizedIcon and LocalizedColor system...")
    
    # Generate enums
    localized_color_enum, color_count = generate_localized_color_enum()
    localized_icon_enum, icon_count = generate_localized_icon_enum()
    
    # Generate Android mappers
    android_color_mappers = generate_android_color_mappers()
    android_icon_mappers = generate_android_icon_mappers()
    
    # Generate updated extensions
    updated_color_extensions = update_deferred_color_extensions()
    
    # Generate iOS mappers
    ios_color_mappers = generate_ios_color_mappers()
    ios_icon_mappers = generate_ios_icon_mappers()
    
    # Generate iOS Deferred* extensions
    ios_deferred_text = generate_ios_deferred_text_extension()
    ios_deferred_icon = generate_ios_deferred_icon_extension()
    ios_deferred_color = generate_ios_deferred_color_extension()
    
    # Setup paths
    script_dir = os.path.dirname(os.path.abspath(__file__))
    project_root = os.path.dirname(os.path.dirname(script_dir))
    
    # 1. Write LocalizedColor and LocalizedIcon enums to shared module
    shared_localization_dir = os.path.join(project_root, 'shared', 'src', 'commonMain', 'kotlin', 'shared', 'localization')
    os.makedirs(shared_localization_dir, exist_ok=True)
    
    # LocalizedColor enum
    localized_color_file = os.path.join(shared_localization_dir, 'LocalizedColor.kt')
    with open(localized_color_file, 'w', encoding='utf-8') as file:
        file.write(localized_color_enum)
    
    # LocalizedIcon enum
    localized_icon_file = os.path.join(shared_localization_dir, 'LocalizedIcon.kt')
    with open(localized_icon_file, 'w', encoding='utf-8') as file:
        file.write(localized_icon_enum)
    
    # 2. Write Android mappers
    android_localization_dir = os.path.join(project_root, 'composeApp', 'src', 'androidMain', 'kotlin', 'com', 'evelolvetech', 'momproj', 'shared', 'localization')
    os.makedirs(android_localization_dir, exist_ok=True)
    
    # AndroidColorMappers
    android_color_file = os.path.join(android_localization_dir, 'AndroidColorMappers.kt')
    with open(android_color_file, 'w', encoding='utf-8') as file:
        file.write(android_color_mappers)
    
    # AndroidIconMappers  
    android_icon_file = os.path.join(android_localization_dir, 'AndroidIconMappers.kt')
    with open(android_icon_file, 'w', encoding='utf-8') as file:
        file.write(android_icon_mappers)
    
    # 3. Write updated DeferredColorExtensions
    android_extensions_dir = os.path.join(project_root, 'composeApp', 'src', 'androidMain', 'kotlin', 'com', 'evelolvetech', 'momproj', 'shared', 'extensions')
    os.makedirs(android_extensions_dir, exist_ok=True)
    
    color_extensions_file = os.path.join(android_extensions_dir, 'DeferredColorExtensions.kt')
    with open(color_extensions_file, 'w', encoding='utf-8') as file:
        file.write(updated_color_extensions)
    
    # 4. Write iOS mappers
    ios_ext_dir = os.path.join(project_root, 'iosApp', 'iosApp', 'shared', 'extensions')
    os.makedirs(ios_ext_dir, exist_ok=True)
    
    # iOS Color mappers
    ios_color_file = os.path.join(ios_ext_dir, 'LocalizedColor+Resolve.swift')
    with open(ios_color_file, 'w', encoding='utf-8') as file:
        file.write(ios_color_mappers)
    
    # iOS Icon mappers
    ios_icon_file = os.path.join(ios_ext_dir, 'LocalizedIcon+Resolve.swift')
    with open(ios_icon_file, 'w', encoding='utf-8') as file:
        file.write(ios_icon_mappers)
    
    # iOS Deferred extensions
    ios_deferred_text_file = os.path.join(ios_ext_dir, 'DeferredText+Resolve.swift')
    with open(ios_deferred_text_file, 'w', encoding='utf-8') as file:
        file.write(ios_deferred_text)
    
    ios_deferred_icon_file = os.path.join(ios_ext_dir, 'DeferredIcon+Resolve.swift')
    with open(ios_deferred_icon_file, 'w', encoding='utf-8') as file:
        file.write(ios_deferred_icon)
    
    ios_deferred_color_file = os.path.join(ios_ext_dir, 'DeferredColor+Resolve.swift')
    with open(ios_deferred_color_file, 'w', encoding='utf-8') as file:
        file.write(ios_deferred_color)
    
    # Print results
    print(f"✅ Generated complete localized resources system:")
    print(f"📦 Shared Enums:")
    print(f"   - {localized_color_file}")
    print(f"   - {localized_icon_file}")
    print(f"🤖 Android Mappers:")
    print(f"   - {android_color_file}")
    print(f"   - {android_icon_file}")
    print(f"   - {color_extensions_file}")
    print(f"🍎 iOS Mappers:")
    print(f"   - {ios_color_file}")
    print(f"   - {ios_icon_file}")
    print(f"   - {ios_deferred_text_file}")
    print(f"   - {ios_deferred_icon_file}")
    print(f"   - {ios_deferred_color_file}")
    print(f"📊 Summary:")
    print(f"   - LocalizedColor enum with {color_count} color cases")
    print(f"   - LocalizedIcon enum with {icon_count} icon cases")
    print(f"   - Using androidx.core.graphics.toColorInt for hex parsing")
    print(f"🎯 Type-safe design token system complete!")


if __name__ == '__main__':
    main()