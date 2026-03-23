#!/bin/bash
# Translation Workflow Management Script
# Manages the Excel ↔ CSV conversion and string generation workflow

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Get script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOCALIZATION_DIR="$(dirname "$SCRIPT_DIR")"

CSV_FILE="$LOCALIZATION_DIR/strings_master.csv"
EXCEL_FILE="$LOCALIZATION_DIR/strings_master.xlsx"

echo -e "${BLUE}🌐 MomProj Translation Workflow Manager${NC}"
echo "==========================================="

# Function to show usage
show_usage() {
    echo "Usage: $0 [command]"
    echo ""
    echo "Commands:"
    echo "  csv-to-excel    Convert CSV to Excel for editing"
    echo "  excel-to-csv    Convert Excel back to CSV and regenerate strings"
    echo "  generate-all    Generate all string files from current CSV"
    echo "  status          Show current file status"
    echo "  help            Show this help message"
    echo ""
    echo "Workflow:"
    echo "  1. csv-to-excel  → Edit Excel file → excel-to-csv"
    echo "  2. String files are automatically generated"
}

# Function to check file status
check_status() {
    echo -e "${BLUE}📊 File Status:${NC}"
    
    if [ -f "$CSV_FILE" ]; then
        CSV_SIZE=$(wc -l < "$CSV_FILE")
        CSV_TIME=$(stat -f "%Sm" -t "%Y-%m-%d %H:%M:%S" "$CSV_FILE")
        echo -e "  📄 CSV:   ${GREEN}✓${NC} $CSV_SIZE lines (Modified: $CSV_TIME)"
    else
        echo -e "  📄 CSV:   ${RED}✗ Missing${NC}"
    fi
    
    if [ -f "$EXCEL_FILE" ]; then
        EXCEL_TIME=$(stat -f "%Sm" -t "%Y-%m-%d %H:%M:%S" "$EXCEL_FILE")
        EXCEL_SIZE=$(python3 -c "import pandas as pd; df=pd.read_excel('$EXCEL_FILE'); print(len(df))" 2>/dev/null || echo "?")
        echo -e "  📊 Excel: ${GREEN}✓${NC} $EXCEL_SIZE strings (Modified: $EXCEL_TIME)"
    else
        echo -e "  📊 Excel: ${YELLOW}✗ Not found${NC}"
    fi
    
    # Check generated files
    ANDROID_EN="$LOCALIZATION_DIR/../composeApp/src/androidMain/res/values/strings.xml"
    ANDROID_AR="$LOCALIZATION_DIR/../composeApp/src/androidMain/res/values-ar/strings.xml"
    IOS_EN="$LOCALIZATION_DIR/../iosApp/iosApp/en.lproj/Localizable.strings"
    IOS_AR="$LOCALIZATION_DIR/../iosApp/iosApp/ar.lproj/Localizable.strings"
    
    echo -e "\n${BLUE}📱 Generated Files:${NC}"
    
    for file in "$ANDROID_EN" "$ANDROID_AR" "$IOS_EN" "$IOS_AR"; do
        if [ -f "$file" ]; then
            BASENAME=$(basename "$file")
            SIZE=$(wc -l < "$file")
            echo -e "  ${GREEN}✓${NC} $BASENAME ($SIZE lines)"
        else
            BASENAME=$(basename "$file")
            echo -e "  ${RED}✗${NC} $BASENAME (Missing)"
        fi
    done
}

# Command handling
case "${1:-status}" in
    "csv-to-excel")
        echo -e "${YELLOW}🔄 Converting CSV to Excel...${NC}"
        cd "$SCRIPT_DIR"
        python3 csv_to_excel.py
        echo -e "${GREEN}✅ Ready for translation!${NC}"
        echo -e "📝 Edit: $EXCEL_FILE"
        echo -e "💡 When done, run: $0 excel-to-csv"
        ;;
        
    "excel-to-csv")
        echo -e "${YELLOW}🔄 Converting Excel to CSV and regenerating strings...${NC}"
        cd "$SCRIPT_DIR"
        
        # Convert Excel to CSV
        python3 excel_to_csv.py
        
        # Regenerate all string files
        echo -e "${YELLOW}🔄 Regenerating string files...${NC}"
        ./build_all_strings.sh
        
        echo -e "${GREEN}✅ Translation workflow complete!${NC}"
        ;;
        
    "generate-all")
        echo -e "${YELLOW}🔄 Generating all string files...${NC}"
        cd "$SCRIPT_DIR"
        ./build_all_strings.sh
        ;;
        
    "status")
        check_status
        ;;
        
    "help"|"--help"|"-h")
        show_usage
        ;;
        
    *)
        echo -e "${RED}❌ Unknown command: $1${NC}"
        echo ""
        show_usage
        exit 1
        ;;
esac