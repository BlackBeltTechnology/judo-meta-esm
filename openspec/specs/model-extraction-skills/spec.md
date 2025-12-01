# model-extraction-skills Specification

## Purpose
TBD - created by archiving change add-model-extraction-skills. Update Purpose after archive.
## Requirements
### Requirement: AQL Expression Extraction Skill

The system SHALL provide a Claude skill named `extract-aql` that extracts AQL (Acceleo Query Language) expressions from Sirius odesign files.

The skill SHALL:
- Parse XML-based odesign files to locate AQL expressions
- Extract expressions from attributes ending in `Expression` (e.g., `labelExpression`, `preconditionExpression`, `candidatesExpression`)
- Provide context for each expression including: element name, attribute name, parent element type
- Output results in a structured format suitable for agent processing

#### Scenario: Extract AQL expressions from odesign file

- **WHEN** the skill is invoked with an odesign file path
- **THEN** all AQL expressions (prefixed with `aql:`) are extracted
- **AND** each expression includes its context (element name, attribute type, line number)
- **AND** results are formatted as a structured list or table

#### Scenario: Filter expressions by attribute type

- **WHEN** the skill is invoked with an optional filter parameter
- **THEN** only expressions from matching attribute types are returned
- **AND** common filters include: `labelExpression`, `preconditionExpression`, `valueExpression`, `candidatesExpression`

### Requirement: Ecore Model Element Extraction Skill

The system SHALL provide a Claude skill named `extract-ecore` that extracts model elements from EMF Ecore metamodel files.

The skill SHALL:
- Parse XML-based ecore files to extract model structure
- Extract EClass definitions with their properties (abstract, superTypes)
- Extract EAttribute definitions with their types and constraints
- Extract EReference definitions with their targets and cardinality
- Extract EOperation definitions with their parameters and return types
- Provide package hierarchy context for each element

#### Scenario: Extract all classes from ecore file

- **WHEN** the skill is invoked with an ecore file path
- **THEN** all EClass elements are extracted with their names and properties
- **AND** inheritance relationships (eSuperTypes) are included
- **AND** results show the package hierarchy

#### Scenario: Extract class members

- **WHEN** the skill is invoked requesting details for a specific class or package
- **THEN** all attributes (EAttribute) are listed with their types
- **AND** all references (EReference) are listed with their targets and cardinality
- **AND** all operations (EOperation) are listed with their signatures

#### Scenario: Extract package structure

- **WHEN** the skill is invoked requesting package overview
- **THEN** all packages (eSubpackages) are listed hierarchically
- **AND** class counts per package are provided
- **AND** package URIs and prefixes are included

### Requirement: Services Method Extraction Skill

The system SHALL provide a Claude skill named `extract-services` that extracts Java service methods from Services.java and maps them to their AQL usage in odesign files.

The skill SHALL:
- Parse Java source file to extract public static method signatures
- Extract method name, parameters (types and names), and return type
- Identify which methods are callable from AQL expressions in odesign
- Explain the AQL-to-Java mapping convention (e.g., `aql:self.createAttribute()` calls `Services.createAttribute(self)`)
- Group methods by functionality (create, delete, get, update, navigate, etc.)

#### Scenario: Extract all service methods

- **WHEN** the skill is invoked with Services.java file path
- **THEN** all public static methods are extracted with their signatures
- **AND** each method includes: name, parameters, return type, and brief description from JavaDoc if available
- **AND** results are formatted as a structured list or table

#### Scenario: Map service methods to AQL usage

- **WHEN** the skill is invoked requesting AQL mapping
- **THEN** each service method shows how it is called from AQL expressions
- **AND** the first parameter type indicates which model elements can call the method
- **AND** examples of actual AQL calls from esm.odesign are provided where available

#### Scenario: Filter methods by category

- **WHEN** the skill is invoked with a category filter (e.g., "create", "delete", "navigate")
- **THEN** only methods matching the category prefix are returned
- **AND** common categories include: create*, delete*, get*, add*, update*, navigate*, show*, set*, purify*

