#!/bin/bash
# iOS Build Script for String Generation
# This script is called by Xcode build phases

set -e  # Exit on any error

echo "🔄 Generating iOS strings from CSV..."

# Get the script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$(dirname "$SCRIPT_DIR")")"

# Change to scripts directory
cd "$PROJECT_ROOT/localization/scripts"

# Check if Python 3 is available
if ! command -v python3 &> /dev/null; then
    echo "❌ Error: python3 is required but not installed"
    exit 1
fi

# Check if CSV file exists
if [ ! -f "$PROJECT_ROOT/localization/strings_master.csv" ]; then
    echo "❌ Error: strings_master.csv not found"
    exit 1
fi

# Generate iOS strings
python3 generate_ios_strings.py

echo "✅ iOS strings generated successfully!"