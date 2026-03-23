#!/usr/bin/env python3
"""
Generate Android localization enum from strings_master.csv
This script creates LocalizedString enum in shared module for consistent string access.
Note: AndroidStringMappers.kt is maintained manually for clean code structure.
"""

import csv
import os
import re


def to_snake_case_upper(text):
    """Convert iOS key to SNAKE_CASE_UPPER for enum case names"""
    # Convert dots to underscores and make uppercase
    result = text.replace('.', '_').upper()
    # Replace any other special characters with underscores
    result = re.sub(r'[^A-Z0-9_]', '_', result)
    return result


def read_strings_from_csv():
    """Read all strings from the CSV file"""
    script_dir = os.path.dirname(os.path.abspath(__file__))
    csv_path = os.path.join(script_dir, '..', 'strings_master.csv')
    
    strings = []
    with open(csv_path, 'r', encoding='utf-8') as file:
        reader = csv.DictReader(file)
        for row in reader:
            if row['ios_key'] and not row['ios_key'].startswith('#') and row['section'].strip():
                strings.append({
                    'ios_key': row['ios_key'],
                    'android_key': row['android_key'],
                    'english': row['english'],
                    'section': row['section']
                })
    
    return strings


def generate_localized_string_enum():
    """Generate LocalizedString enum with iOS keys"""
    strings = read_strings_from_csv()
    
    enum_cases = []
    for string_item in strings:
        ios_key = string_item['ios_key']
        case_name = to_snake_case_upper(ios_key)
        enum_cases.append(f'    {case_name}("{ios_key}"),')
    
    kotlin_code = f'''package shared.localization

enum class LocalizedString(val key: String) {{
{chr(10).join(enum_cases[:-1])}
    {enum_cases[-1][:-1]};

    companion object {{
        fun fromKey(key: String): LocalizedString? = values().find {{ it.key == key }}
    }}
}}
'''

    return kotlin_code, len(enum_cases)


def generate_android_string_mappers():
    """Generate AndroidStringMappers.kt that uses LocalizedString enum"""
    strings = read_strings_from_csv()
    
    # Generate mapping cases using enum
    mapping_cases = []
    for string_item in strings:
        ios_key = string_item['ios_key']
        android_key = string_item['android_key']
        case_name = to_snake_case_upper(ios_key)
        mapping_cases.append(f'        LocalizedString.{case_name}.key -> R.string.{android_key}')
    
    kotlin_code = f'''package com.evelolvetech.momproj.shared.localization

import com.evelolvetech.momproj.R
import shared.localization.LocalizedString

fun getAndroidStringResourceId(key: String): Int {{
    return when (key) {{
{chr(10).join(mapping_cases)}
        else -> R.string.error_sys_010
    }}
}}
'''

    return kotlin_code


def main():
    """Generate LocalizedString enum only (AndroidStringMappers maintained manually)"""
    print("🔄 Generating Android LocalizedString enum...")
    
    # Generate LocalizedString enum only
    localized_string_enum, enum_count = generate_localized_string_enum()
    
    # Write LocalizedString enum to shared module
    script_dir = os.path.dirname(os.path.abspath(__file__))
    shared_localization_dir = os.path.join(script_dir, '..', '..', 'shared', 'src', 'commonMain', 'kotlin', 'shared', 'localization')
    os.makedirs(shared_localization_dir, exist_ok=True)
    
    localized_string_file = os.path.join(shared_localization_dir, 'LocalizedString.kt')
    with open(localized_string_file, 'w', encoding='utf-8') as file:
        file.write(localized_string_enum)
    
    print(f"✅ Generated LocalizedString enum:")
    print(f"   - {localized_string_file}")
    print(f"📊 LocalizedString enum with {enum_count} cases")
    print(f"📝 Note: AndroidStringMappers.kt is maintained manually for clean code structure")
    print(f"📦 Package: shared.localization (standardized with design system)")


if __name__ == '__main__':
    main()