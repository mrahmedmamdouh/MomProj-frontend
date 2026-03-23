#!/usr/bin/env python3
"""
Android Strings Generator
Generates values/strings.xml and values-ar/strings.xml from master CSV file
"""

import csv
import os
import xml.etree.ElementTree as ET
from xml.dom import minidom
import html

def escape_android_string(text):
    """Escape special characters for Android strings.xml"""
    # First escape XML entities
    text = html.escape(text, quote=False)
    # Then escape Android-specific characters
    text = text.replace("'", "\\'")  # Escape apostrophes
    text = text.replace('"', '\\"')  # Escape quotes
    return text

def generate_android_strings(csv_file, output_dir):
    """Generate Android strings.xml files from CSV"""
    
    # Create output directories
    en_dir = os.path.join(output_dir, "values")
    ar_dir = os.path.join(output_dir, "values-ar")
    os.makedirs(en_dir, exist_ok=True)
    os.makedirs(ar_dir, exist_ok=True)
    
    # Create XML roots
    en_root = ET.Element("resources")
    ar_root = ET.Element("resources")
    
    # Read CSV and populate XML
    with open(csv_file, 'r', encoding='utf-8') as f:
        reader = csv.DictReader(f)
        for row in reader:
            # Skip comments and empty rows
            if row['section'].startswith('#') or not row['section'].strip():
                continue
                
            android_key = row['android_key'].strip()
            english = escape_android_string(row['english'].strip())
            arabic = escape_android_string(row['arabic'].strip())
            
            # Add to English strings
            en_string = ET.SubElement(en_root, "string", name=android_key)
            en_string.text = english
            
            # Add to Arabic strings
            ar_string = ET.SubElement(ar_root, "string", name=android_key)
            ar_string.text = arabic
    
    # Pretty print and save XML files
    def save_xml(root, filepath):
        xml_str = ET.tostring(root, encoding='utf-8')
        parsed = minidom.parseString(xml_str)
        pretty_xml = parsed.toprettyxml(indent="    ", encoding='utf-8')
        
        # Remove extra blank lines
        lines = pretty_xml.decode('utf-8').split('\n')
        clean_lines = [line for line in lines if line.strip()]
        
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write('\n'.join(clean_lines))
    
    # Save files
    save_xml(en_root, os.path.join(en_dir, "strings.xml"))
    save_xml(ar_root, os.path.join(ar_dir, "strings.xml"))
    
    print(f"✅ Generated Android strings:")
    print(f"   - {en_dir}/strings.xml")
    print(f"   - {ar_dir}/strings.xml")

if __name__ == "__main__":
    # Paths
    script_dir = os.path.dirname(os.path.abspath(__file__))
    project_root = os.path.dirname(os.path.dirname(script_dir))  # Go up to MomProjKmp root
    csv_file = os.path.join(os.path.dirname(script_dir), "strings_master.csv")
    output_dir = os.path.join(project_root, "composeApp", "src", "androidMain", "res")
    
    # Generate strings
    generate_android_strings(csv_file, output_dir)