#!/usr/bin/env python3
"""
CSV to Excel Converter
Converts strings_master.csv to strings_master.xlsx with enhanced formatting
"""

import pandas as pd
import os
from openpyxl import load_workbook
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils.dataframe import dataframe_to_rows

def csv_to_excel(csv_file, excel_file):
    """Convert CSV to formatted Excel file"""
    
    print(f"🔄 Converting {csv_file} to {excel_file}...")
    
    # Read CSV file
    df = pd.read_csv(csv_file)
    
    # Remove comment rows (starting with #)
    df = df[~df['section'].str.startswith('#', na=False)]
    
    # Create Excel file
    with pd.ExcelWriter(excel_file, engine='openpyxl') as writer:
        df.to_excel(writer, sheet_name='Strings', index=False)
        
        # Get the workbook and worksheet
        workbook = writer.book
        worksheet = workbook['Strings']
        
        # Apply formatting
        apply_excel_formatting(worksheet, df)
    
    print(f"✅ Excel file created: {excel_file}")
    return excel_file

def apply_excel_formatting(worksheet, df):
    """Apply professional formatting to Excel worksheet"""
    
    # Define styles
    header_font = Font(bold=True, color="FFFFFF")
    header_fill = PatternFill(start_color="366092", end_color="366092", fill_type="solid")
    section_fill = PatternFill(start_color="E7E6E6", end_color="E7E6E6", fill_type="solid")
    english_fill = PatternFill(start_color="F2F2F2", end_color="F2F2F2", fill_type="solid")
    arabic_fill = PatternFill(start_color="FFF2CC", end_color="FFF2CC", fill_type="solid")
    
    thin_border = Border(
        left=Side(style='thin'),
        right=Side(style='thin'),
        top=Side(style='thin'),
        bottom=Side(style='thin')
    )
    
    # Apply header formatting
    for col in range(1, len(df.columns) + 1):
        cell = worksheet.cell(row=1, column=col)
        cell.font = header_font
        cell.fill = header_fill
        cell.alignment = Alignment(horizontal='center', vertical='center')
        cell.border = thin_border
    
    # Apply column widths
    column_widths = {
        'A': 20,  # Section
        'B': 30,  # iOS Key
        'C': 30,  # Android Key
        'D': 40,  # English
        'E': 40   # Arabic
    }
    
    for col, width in column_widths.items():
        worksheet.column_dimensions[col].width = width
    
    # Apply row formatting
    current_section = ""
    for row in range(2, len(df) + 2):  # Start from row 2 (after header)
        section = worksheet.cell(row=row, column=1).value
        
        # Section highlighting
        if section != current_section:
            current_section = section
            for col in range(1, len(df.columns) + 1):
                worksheet.cell(row=row, column=col).fill = section_fill
        
        # Column-specific formatting
        for col in range(1, len(df.columns) + 1):
            cell = worksheet.cell(row=row, column=col)
            cell.border = thin_border
            cell.alignment = Alignment(vertical='top', wrap_text=True)
            
            # English column background
            if col == 4:  # English column
                if cell.fill.start_color.rgb != section_fill.start_color.rgb:
                    cell.fill = english_fill
            
            # Arabic column background
            elif col == 5:  # Arabic column
                if cell.fill.start_color.rgb != section_fill.start_color.rgb:
                    cell.fill = arabic_fill
                cell.alignment = Alignment(horizontal='right', vertical='top', wrap_text=True)
    
    # Freeze panes (header row)
    worksheet.freeze_panes = 'A2'
    
    # Add data validation for sections (optional)
    # This could be enhanced to provide dropdown lists
    
    print("✅ Excel formatting applied successfully!")

def excel_to_csv(excel_file, csv_file):
    """Convert Excel back to CSV (for round-trip compatibility)"""
    
    print(f"🔄 Converting {excel_file} back to {csv_file}...")
    
    # Read Excel file
    df = pd.read_excel(excel_file, sheet_name='Strings')
    
    # Add comment rows back for sections
    result_rows = []
    current_section = ""
    
    for _, row in df.iterrows():
        section = row['section']
        if section != current_section:
            current_section = section
            # Add comment row
            comment_row = {
                'section': f'# {section}',
                'ios_key': '',
                'android_key': '',
                'english': '',
                'arabic': ''
            }
            result_rows.append(comment_row)
        
        result_rows.append(row.to_dict())
    
    # Create new DataFrame and save
    result_df = pd.DataFrame(result_rows)
    result_df.to_csv(csv_file, index=False)
    
    print(f"✅ CSV file updated: {csv_file}")
    return csv_file

if __name__ == "__main__":
    # Paths
    script_dir = os.path.dirname(os.path.abspath(__file__))
    localization_dir = os.path.dirname(script_dir)
    
    csv_file = os.path.join(localization_dir, "strings_master.csv")
    excel_file = os.path.join(localization_dir, "strings_master.xlsx")
    
    # Convert CSV to Excel
    if os.path.exists(csv_file):
        csv_to_excel(csv_file, excel_file)
        
        # Show statistics
        df = pd.read_csv(csv_file)
        df_clean = df[~df['section'].str.startswith('#', na=False)]
        
        print(f"\n📊 Conversion Statistics:")
        print(f"   Total strings: {len(df_clean)}")
        print(f"   Sections: {df_clean['section'].nunique()}")
        print(f"   Languages: English + Arabic")
        print(f"   Excel file size: {os.path.getsize(excel_file) / 1024:.1f} KB")
        
    else:
        print(f"❌ Error: {csv_file} not found")