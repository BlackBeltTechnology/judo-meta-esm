#!/bin/bash
# Setup script for ESM Ecore to Mermaid converter
# This script creates a virtual environment and installs dependencies

set -e

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
VENV_DIR="${SCRIPT_DIR}/venv"

echo "Setting up Python environment for ESM Ecore to Mermaid converter..."

# Check if Python 3 is available
if ! command -v python3 &> /dev/null; then
    echo "Error: python3 is not installed. Please install Python 3.8 or later."
    exit 1
fi

# Create virtual environment if it doesn't exist
if [ ! -d "${VENV_DIR}" ]; then
    echo "Creating virtual environment in ${VENV_DIR}..."
    python3 -m venv "${VENV_DIR}"
else
    echo "Virtual environment already exists at ${VENV_DIR}"
fi

# Activate virtual environment
echo "Activating virtual environment..."
source "${VENV_DIR}/bin/activate"

# Upgrade pip
echo "Upgrading pip..."
pip install --upgrade pip

# Install dependencies
echo "Installing dependencies from requirements.txt..."
pip install -r "${SCRIPT_DIR}/requirements.txt"

echo ""
echo "✅ Setup complete!"
echo ""
echo "To use the converter, activate the virtual environment:"
echo "  source ${VENV_DIR}/bin/activate"
echo ""
echo "Then run the script:"
echo "  python ecore_to_mermaid.py --ecore-path ../model/model/esm.ecore"
echo ""
echo "Or use the convenience wrapper:"
echo "  ./run.sh --ecore-path ../model/model/esm.ecore"
