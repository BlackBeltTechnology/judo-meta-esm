#!/usr/bin/env python3
"""
Universal Ecore to Mermaid Converter

Works with ANY Ecore file using PyEcore's native navigation.
Simply iterates through packages, classes, attributes, references, enums, etc.
"""

import argparse
import sys
import os
import glob

try:
    from pyecore.resources import ResourceSet, URI
    from pyecore.ecore import EClass, EDataType, EEnum, EPackage
except ImportError:
    print("Error: pyecore is not installed. Please install it with: pip install pyecore")
    sys.exit(1)


def load_ecore_files(path):
    """
    Load Ecore file(s) from a path (file or directory).
    Returns list of loaded EPackage root objects.
    """
    rset = ResourceSet()
    
    if path.endswith('.ecore'):
        ecore_files = [path]
    else:
        root = os.path.abspath(path)
        found = glob.glob('**/*.ecore', root_dir=root, recursive=True)
        ecore_files = [os.path.join(root, f) for f in found]
    
    if not ecore_files:
        raise FileNotFoundError(f"No .ecore files found in {path}")
    
    roots = []
    for filepath in ecore_files:
        resource = rset.get_resource(URI(filepath))
        root = resource.contents[0]
        rset.metamodel_registry[root.nsURI] = root
        roots.append(root)
    
    return roots


def generate_mermaid_for_package(package):
    """Generate complete Mermaid diagram for a package with all classes and enums."""
    lines = ["classDiagram"]
    
    classes = []
    enums = []
    referenced_classes = set()
    referenced_enums = set()
    
    for classifier in package.eClassifiers:
        if isinstance(classifier, EClass):
            classes.append(classifier)
            for super_type in classifier.eSuperTypes:
                referenced_classes.add(super_type)
            for ref in classifier.eReferences:
                if ref.eType and isinstance(ref.eType, EClass):
                    referenced_classes.add(ref.eType)
            for attr in classifier.eAttributes:
                if attr.eType and isinstance(attr.eType, EEnum):
                    referenced_enums.add(attr.eType)
        elif isinstance(classifier, EEnum):
            enums.append(classifier)
    
    for ref_cls in referenced_classes:
        for attr in ref_cls.eAttributes:
            if attr.eType and isinstance(attr.eType, EEnum):
                referenced_enums.add(attr.eType)
    
    all_enums = set(enums).union(referenced_enums)
    for enum in sorted(all_enums, key=lambda e: e.name):
        lines.append(f"\tclass {enum.name} {{")
        lines.append(f"\t\t<<enumeration>>")
        for literal in enum.eLiterals:
            lines.append(f"\t\t{literal.name}")
        lines.append("\t}")
    
    all_classes = set(classes).union(referenced_classes)
    for cls in sorted(all_classes, key=lambda c: c.name):
        lines.append(f"\tclass {cls.name} {{")
        
        if cls.abstract:
            lines.append(f"\t\t<<abstract>>")
        elif cls.interface:
            lines.append(f"\t\t<<interface>>")
        
        for attr in cls.eAttributes:
            attr_type = attr.eType.name if attr.eType else "Unknown"
            multiplicity = "[]" if attr.many else ""
            lines.append(f"\t\t+{attr_type}{multiplicity} {attr.name}")
        
        for oper in cls.eOperations:
            params = []
            for param in oper.eParameters:
                param_type = param.eType.name if param.eType else "Unknown"
                param_multiplicity = "[]" if param.many else ""
                params.append(f"{param_type}{param_multiplicity} {param.name}")
            param_str = ", ".join(params)
            
            return_type = oper.eType.name if oper.eType else "void"
            return_multiplicity = "[]" if oper.many else ""
            
            lines.append(f"\t\t+{oper.name}({param_str}) {return_type}{return_multiplicity}")
        
        lines.append("\t}")
    
    for cls in classes:
        for super_type in cls.eSuperTypes:
            lines.append(f"\t{super_type.name} <|-- {cls.name}")
        
        for ref in cls.eReferences:
            if ref.eType and isinstance(ref.eType, EClass):
                if ref.containment:
                    lines.append(f"\t{cls.name} *-- {ref.eType.name} : {ref.name}")
                else:
                    lines.append(f"\t{cls.name} --> {ref.eType.name} : {ref.name}")
    
    return "\n".join(lines)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(
        description='Universal Ecore to Mermaid converter'
    )
    parser.add_argument(
        '--ecore-path',
        type=str,
        required=True,
        help='Path to .ecore file or directory'
    )
    parser.add_argument(
        '--output',
        required=False,
        type=str,
        help='Output directory for .mmd files (default: ./diagrams or print to stdout)'
    )
    parser.add_argument(
        '--package',
        required=False,
        type=str,
        help='Generate diagram for specific package only'
    )
    parser.add_argument(
        '--class',
        required=False,
        type=str,
        help='Generate diagram for specific class only'
    )
    
    args = parser.parse_args()
    
    roots = load_ecore_files(args.ecore_path)
    
    output_dir = args.output if args.output else os.path.join(os.path.dirname(__file__), 'diagrams')
    
    for root in roots:
        model_name = root.name
        model_file = os.path.splitext(os.path.basename(args.ecore_path if args.ecore_path.endswith('.ecore') else 'model'))[0]
        
        if args.class_name:
            def find_classifier(pkg):
                for classifier in pkg.eClassifiers:
                    if isinstance(classifier, (EClass, EEnum)) and classifier.name == args.class_name:
                        return classifier
                for subpkg in pkg.eSubpackages:
                    result = find_classifier(subpkg)
                    if result:
                        return result
                return None
            
            found = find_classifier(root)
            if found:
                temp_pkg = EPackage(name='temp')
                temp_pkg.eClassifiers.append(found)
                diagram = generate_mermaid_for_package(temp_pkg)
                
                if output_dir:
                    os.makedirs(os.path.join(output_dir, model_file), exist_ok=True)
                    filepath = os.path.join(output_dir, model_file, f"{found.name}.mmd")
                    with open(filepath, 'w') as f:
                        f.write(f"---\ntitle: {found.name}\n---\n{diagram}")
                else:
                    print(f"---\ntitle: {args.class_name}\n---")
                    print(diagram)
            continue
        
        if args.package:
            def find_package(pkg):
                if pkg.name == args.package:
                    return pkg
                for subpkg in pkg.eSubpackages:
                    result = find_package(subpkg)
                    if result:
                        return result
                return None
            
            found = find_package(root)
            if found:
                diagram = generate_mermaid_for_package(found)
                
                if output_dir:
                    os.makedirs(os.path.join(output_dir, model_file), exist_ok=True)
                    filepath = os.path.join(output_dir, model_file, f"{args.package}.mmd")
                    with open(filepath, 'w') as f:
                        f.write(f"---\ntitle: {model_name}.{args.package}\n---\n{diagram}")
                else:
                    print(f"---\ntitle: {model_name}.{args.package}\n---")
                    print(diagram)
            continue
        
        def generate_all(pkg):
            if not any(isinstance(c, (EClass, EEnum)) for c in pkg.eClassifiers):
                return
            
            diagram = generate_mermaid_for_package(pkg)
            pkg_path = pkg.name
            
            if output_dir:
                os.makedirs(os.path.join(output_dir, model_file), exist_ok=True)
                filepath = os.path.join(output_dir, model_file, f"{pkg_path}.mmd")
                with open(filepath, 'w') as f:
                    f.write(f"---\ntitle: {model_name}.{pkg_path}\n---\n{diagram}")
            else:
                print(f"---\ntitle: {model_name}.{pkg_path}\n---")
                print(diagram)
        
        def process_packages(pkg):
            generate_all(pkg)
            for subpkg in pkg.eSubpackages:
                process_packages(subpkg)
        
        process_packages(root)
    