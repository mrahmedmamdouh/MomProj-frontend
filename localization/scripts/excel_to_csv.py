#!/usr/bin/env python3
"""
Excel to CSV Converter
Converts strings_master.xlsx back to strings_master.csv
"""

import pandas as pd
import os

def excel_to_csv(excel_file, csv_file):
    """Convert Excel back to CSV with proper formatting"""
    
    print(f"🔄 Converting {excel_file} to {csv_file}...")
    
    # Read Excel file
    df = pd.read_excel(excel_file, sheet_name='Strings')
    
    # Clean up any NaN values
    df = df.fillna('')
    
    # Add comment rows back for sections
    result_rows = []
    current_section = ""
    
    # Add header as comment
    result_rows.append({
        'section': 'section',
        'ios_key': 'ios_key', 
        'android_key': 'android_key',
        'english': 'english',
        'arabic': 'arabic'
    })
    
    for _, row in df.iterrows():
        section = str(row['section']).strip()
        if section and section != current_section:
            current_section = section
            # Add comment row for section
            comment_row = {
                'section': f'# {section}',
                'ios_key': '',
                'android_key': '',
                'english': '',
                'arabic': ''
            }
            result_rows.append(comment_row)
        
        # Add the actual data row
        result_rows.append({
            'section': str(row['section']).strip(),
            'ios_key': str(row['ios_key']).strip(),
            'android_key': str(row['android_key']).strip(), 
            'english': str(row['english']).strip(),
            'arabic': str(row['arabic']).strip()
        })
    
    # Create new DataFrame and save
    result_df = pd.DataFrame(result_rows)
    result_df.to_csv(csv_file, index=False)
    
    print(f"✅ CSV file updated: {csv_file}")
    
    # Show statistics
    data_rows = len([r for r in result_rows if not r['section'].startswith('#')])
    print(f"📊 Converted {data_rows} strings back to CSV format")
    
    return csv_file

if __name__ == "__main__":
    # Paths
    script_dir = os.path.dirname(os.path.abspath(__file__))
    localization_dir = os.path.dirname(script_dir)
    
    excel_file = os.path.join(localization_dir, "strings_master.xlsx")
    csv_file = os.path.join(localization_dir, "strings_master.csv")
    
    # Convert Excel to CSV
    if os.path.exists(excel_file):
        excel_to_csv(excel_file, csv_file)
    else:
        print(f"❌ Error: {excel_file} not found")