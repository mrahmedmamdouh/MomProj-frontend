#!/usr/bin/env python3
"""
String Validation Script
Validates that all strings are used and no orphaned strings exist
"""

import csv
import os
import re
import glob

def find_string_usage(project_root, string_key):
    """Find where a string key is used in the codebase"""
    usage_patterns = [
        # Android patterns
        rf'R\.string\.{re.escape(string_key)}',
        rf'getString\s*\(\s*R\.string\.{re.escape(string_key)}\s*\)',
        rf'stringResource\s*\(\s*R\.string\.{re.escape(string_key)}\s*\)',
        
        # iOS patterns
        rf'NSLocalizedString\s*\(\s*"{re.escape(string_key)}"',
        rf'Text\s*\(\s*"{re.escape(string_key)}"\.localized\s*\)',
        rf'LocalizedStringKey\s*\(\s*"{re.escape(string_key)}"\s*\)',
    ]
    
    usage_found = []
    
    # Search in Kotlin files
    for kt_file in glob.glob(f"{project_root}/**/*.kt", recursive=True):
        try:
            with open(kt_file, 'r', encoding='utf-8') as f:
                content = f.read()
                for pattern in usage_patterns[:3]:  # Android patterns
                    if re.search(pattern, content):
                        usage_found.append(f"Android: {os.path.relpath(kt_file, project_root)}")
                        break
        except Exception as e:
            continue
    
    # Search in Swift files
    for swift_file in glob.glob(f"{project_root}/**/*.swift", recursive=True):
        try:
            with open(swift_file, 'r', encoding='utf-8') as f:
                content = f.read()
                for pattern in usage_patterns[3:]:  # iOS patterns
                    if re.search(pattern, content):
                        usage_found.append(f"iOS: {os.path.relpath(swift_file, project_root)}")
                        break
        except Exception as e:
            continue
    
    return usage_found

def validate_strings(csv_file, project_root):
    """Validate string usage across the project"""
    
    print("🔍 Validating string usage...")
    
    unused_strings = []
    total_strings = 0
    
    with open(csv_file, 'r', encoding='utf-8') as f:
        reader = csv.DictReader(f)
        for row in reader:
            # Skip comments and empty rows
            if row['section'].startswith('#') or not row['section'].strip():
                continue
            
            total_strings += 1
            android_key = row['android_key'].strip()
            ios_key = row['ios_key'].strip()
            section = row['section'].strip()
            
            # Find usage for both Android and iOS keys
            android_usage = find_string_usage(project_root, android_key)
            ios_usage = find_string_usage(project_root, ios_key)
            
            if not android_usage and not ios_usage:
                unused_strings.append((f"{android_key}/{ios_key}", section))
            else:
                total_usage = len(android_usage) + len(ios_usage)
                print(f"✅ {android_key}/{ios_key}: {total_usage} usage(s)")
    
    # Report results
    print(f"\n📊 Validation Results:")
    print(f"   Total strings: {total_strings}")
    print(f"   Used strings: {total_strings - len(unused_strings)}")
    print(f"   Unused strings: {len(unused_strings)}")
    
    if unused_strings:
        print(f"\n⚠️  Unused strings:")
        for key, context in unused_strings:
            print(f"   - {key} ({context})")
    else:
        print(f"\n🎉 All strings are being used!")
    
    return len(unused_strings) == 0

if __name__ == "__main__":
    # Paths
    script_dir = os.path.dirname(os.path.abspath(__file__))
    project_root = os.path.dirname(os.path.dirname(script_dir))  # Go up two levels
    csv_file = os.path.join(os.path.dirname(script_dir), "strings_master.csv")
    
    # Validate strings
    validate_strings(csv_file, project_root)