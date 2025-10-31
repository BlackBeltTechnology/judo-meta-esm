# Ecore to Mermaid Converter

## Overview

Universal converter that works with **ANY** Ecore file using PyEcore's native navigation.

## Usage

```bash
source ~/.venvs/pyecore/bin/activate
python3 ecore_to_mermaid.py --ecore-path <path> [options]
```

### Arguments

- `--ecore-path` *(required)*: Path to .ecore file or directory
- `--output`: Output directory for .mmd files (default: ./diagrams, or stdout if --class/--package)
- `--package`: Generate diagram for specific package only
- `--class`: Generate diagram for specific class only

### Examples

**Generate all diagrams to default location:**
```bash
python3 ecore_to_mermaid.py --ecore-path model/model/esm.ecore
# Output: diagrams/esm/namespace.mmd, diagrams/esm/structure.mmd, etc.
```

**Generate to custom directory:**
```bash
python3 ecore_to_mermaid.py --ecore-path model/model/esm.ecore --output /tmp/diagrams
```

**Print specific class to stdout:**
```bash
python3 ecore_to_mermaid.py --ecore-path model/model/esm.ecore --class EntityType
```

**Print specific package to stdout:**
```bash
python3 ecore_to_mermaid.py --ecore-path model/model/esm.ecore --package structure
```

**Save specific package to file:**
```bash
python3 ecore_to_mermaid.py --ecore-path model/model/esm.ecore --package structure --output ./output
```

## Output Structure

Generated files are organized by model:
```
diagrams/
└── esm/                    # Model name from .ecore file
    ├── namespace.mmd       # One file per package
    ├── structure.mmd
    ├── operation.mmd
    └── ui.mmd
```

Each `.mmd` file includes:
- Title frontmatter
- Mermaid classDiagram syntax
- All classes with attributes and references

## Features

- **Universal**: Works with any Ecore metamodel
- **Flexible output**: File generation or stdout
- **Selective**: Generate all, specific package, or specific class
- **Organized**: Diagrams grouped by model name
- **Titled**: Each diagram includes descriptive title
- **Recursive**: Handles nested package structures
- **Native PyEcore**: Direct iteration over ECore objects

## Example: ESM Metamodel

```bash
python3 ecore_to_mermaid.py --ecore-path model/model/esm.ecore

# Generates:
# diagrams/esm/namespace.mmd (8 classes)
# diagrams/esm/structure.mmd (25 classes)
# diagrams/esm/ui.mmd (37 classes)
# ... and 5 more packages
```
