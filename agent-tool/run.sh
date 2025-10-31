#!/bin/bash
# Convenience wrapper to run ecore_to_mermaid.py with automatic venv activation

set -e

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
VENV_DIR="${SCRIPT_DIR}/venv"

# Check if virtual environment exists
if [ ! -d "${VENV_DIR}" ]; then
    echo "Virtual environment not found. Running setup..."
    "${SCRIPT_DIR}/setup.sh"
fi

# Activate virtual environment and run the script
source "${VENV_DIR}/bin/activate"
python3 "${SCRIPT_DIR}/ecore_to_mermaid.py" "$@"
