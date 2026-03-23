#!/usr/bin/env python3
"""
iOS Strings Generator - Uses Kotlin LocalizedString Enum
Generates:
1. en.lproj/Localizable.strings and ar.lproj/Localizable.strings from master CSV file
2. LocalizationUtils.swift (Swift extensions for Kotlin LocalizedString enum)

Note: The LocalizedString enum is defined in shared/src/commonMain/kotlin/shared/localization/LocalizedString.kt
      and accessed in iOS via the Shared framework (just like LocalizedIcon and LocalizedColor).
"""

import csv
import os

def generate_localization_utils(output_dir):
    """Generate LocalizationUtils.swift with extensions for Kotlin LocalizedString enum"""
    utils_content = [
        "import Foundation\n",
        "import Shared\n\n",
        "extension LocalizedString {\n",
        "    var localized: String {\n",
        "        return NSLocalizedString(self.key, comment: \"\")\n",
        "    }\n\n",
        "    func localized(with arguments: CVarArg...) -> String {\n",
        "        return String(format: self.localized, arguments: arguments)\n",
        "    }\n\n",
        "    func localized(for language: String) -> String {\n",
        "        guard let path = Bundle.main.path(forResource: language, ofType: \"lproj\"),\n",
        "              let bundle = Bundle(path: path) else {\n",
        "            return self.localized\n",
        "        }\n",
        "        return NSLocalizedString(self.key, bundle: bundle, comment: \"\")\n",
        "    }\n",
        "}\n"
    ]
    
    utils_file_path = os.path.join(output_dir, "utils", "LocalizationUtils.swift")
    os.makedirs(os.path.dirname(utils_file_path), exist_ok=True)
    
    with open(utils_file_path, 'w', encoding='utf-8') as f:
        f.writelines(utils_content)
    
    return utils_file_path

def generate_ios_strings(csv_file, output_dir):
    """Generate iOS Localizable.strings files from CSV"""
    
    en_dir = os.path.join(output_dir, "en.lproj")
    ar_dir = os.path.join(output_dir, "ar.lproj")
    os.makedirs(en_dir, exist_ok=True)
    os.makedirs(ar_dir, exist_ok=True)
    
    en_content = []
    ar_content = []
    current_section = ""
    
    with open(csv_file, 'r', encoding='utf-8') as f:
        reader = csv.DictReader(f)
        for row in reader:
            if row['section'].startswith('#') or not row['section'].strip():
                continue
            
            section = row['section'].strip()
            ios_key = row['ios_key'].strip()
            english = row['english'].strip()
            arabic = row['arabic'].strip()
            
            if section != current_section:
                current_section = section
                en_content.append("\n")
                ar_content.append("\n")
            
            english_escaped = english.replace('"', '\\"')
            arabic_escaped = arabic.replace('"', '\\"')
            
            en_content.append(f'"{ios_key}" = "{english_escaped}";\n')
            ar_content.append(f'"{ios_key}" = "{arabic_escaped}";\n')
    
    with open(os.path.join(en_dir, "Localizable.strings"), 'w', encoding='utf-8') as f:
        f.writelines(en_content)
    
    with open(os.path.join(ar_dir, "Localizable.strings"), 'w', encoding='utf-8') as f:
        f.writelines(ar_content)
    
    utils_file_path = generate_localization_utils(output_dir)
    
    en_lines = len([line for line in en_content if '=' in line])
    ar_lines = len([line for line in ar_content if '=' in line])
    
    print(f"✅ Generated iOS localization files:")
    print(f"   - {en_dir}/Localizable.strings ({en_lines} strings)")
    print(f"   - {ar_dir}/Localizable.strings ({ar_lines} strings)")
    print(f"   - {utils_file_path} (Swift extensions for Kotlin LocalizedString)")
    print(f"   📝 Note: Using shared/localization/LocalizedString.kt enum via Shared framework")

if __name__ == "__main__":
    script_dir = os.path.dirname(os.path.abspath(__file__))
    project_root = os.path.dirname(os.path.dirname(script_dir))
    csv_file = os.path.join(os.path.dirname(script_dir), "strings_master.csv")
    output_dir = os.path.join(project_root, "iosApp", "iosApp")
    
    generate_ios_strings(csv_file, output_dir)