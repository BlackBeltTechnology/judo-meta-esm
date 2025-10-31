# ESM Metamodel - Comprehensive Documentation

## Table of Contents

1. [Introduction](#introduction)
2. [Project Structure](#project-structure)
3. [Metamodel Architecture](#metamodel-architecture)
4. [Core Packages](#core-packages)
   - [Namespace Package](#namespace-package)
   - [Type Package](#type-package)
   - [Structure Package](#structure-package)
   - [Operation Package](#operation-package)
   - [Access Point Package](#access-point-package)
   - [Measure Package](#measure-package)
   - [UI Package](#ui-package)
5. [Model Manipulation API](#model-manipulation-api)
6. [Constraints and Validation](#constraints-and-validation)
7. [Usage Examples](#usage-examples)

---

## Introduction

The **ESM (Enterprise Service Model)** metamodel is a comprehensive modeling framework designed for building enterprise applications with full-stack capabilities. It provides a rich set of metaclasses for defining domain models, user interfaces, operations, security access points, and type systems within a unified modeling environment.

ESM is built as an Eclipse plugin with Eclipse Modeling Framework (EMF) and Sirius integration, but can also be used standalone in standard OSGi environments. The metamodel enables:

- **Domain Modeling**: Define entity types, transfer objects, and their relationships
- **UI Modeling**: Declarative UI definitions for forms, tables, and views
- **Operation Modeling**: Business logic and service operations
- **Security Modeling**: Actor-based access control and authentication
- **Type System**: Rich primitive and custom type definitions with measures and units
- **Validation**: Comprehensive constraint validation using Epsilon Validation Language (EVL)

### Key Features

- **Eclipse/Sirius Integration**: Visual modeling with graphical editors
- **Type Safety**: Strong typing with support for primitives, enumerations, and custom types
- **Inheritance Support**: Multiple inheritance for types with proper validation
- **Query Capabilities**: Built-in query features for data retrieval
- **UI Generation**: Declarative UI components automatically mapped to model
- **Validation Framework**: Over 200+ validation rules ensuring model consistency

---

## Project Structure

The project is organized into multiple Maven modules:

```
judo-meta-esm/
├── model/                          # Core metamodel (Eclipse plugin)
│   ├── model/esm.ecore            # EMF Ecore metamodel definition
│   ├── src/main/java/             # Generated Java classes & runtime utilities
│   └── src/main/epsilon/          # EVL validation constraints
├── designer/                       # Sirius visual designer
│   ├── description/esm.odesign    # Sirius viewpoint specification
│   └── src/main/java/             # Designer services & utilities
├── designer-*                      # Additional designer modules
├── osgi/                          # OSGi bundle repackaging
├── feature/                       # Eclipse feature definition
├── site/                          # Eclipse update site
├── generator-engine/              # Code generation engine
├── generator-maven-plugin/        # Maven plugin for generation
└── northwind-model/               # Example model (Northwind)
```

### Key Modules

- **model**: Contains the Ecore metamodel (`esm.ecore`), generated Java classes, and EVL validation rules
- **designer**: Sirius-based graphical modeling environment with custom services
- **generator-engine**: Transformation and code generation capabilities
- **osgi**: Standalone OSGi bundle for non-Eclipse usage

---

## Metamodel Architecture

The ESM metamodel is structured into eight primary packages, each addressing specific modeling concerns:

```mermaid
graph 
    A[esm Root Package] --> B[namespace]
    A --> C[type]
    A --> D[structure]
    A --> E[operation]
    A --> F[accesspoint]
    A --> G[measure]
    A --> H[ui]
    A --> I[expression/script]
```

### Package Dependencies

- **namespace**: Foundation package (no dependencies)
- **type**: Depends on namespace
- **structure**: Depends on namespace, type
- **operation**: Depends on structure
- **accesspoint**: Depends on structure
- **measure**: Depends on type
- **ui**: Depends on structure, operation, accesspoint

---

## Core Packages

### Namespace Package

The namespace package provides the foundational elements for organizing and structuring models.

```mermaid
---
title: esm.namespace
---
classDiagram
	class Annotation {
		+EString name
		+EString className
	}
	class Element {
		<<abstract>>
		+isIdentical(Element other) EBoolean
		+getDescription() EString
	}
	class MimeType {
		+EString type
		+EString subType
	}
	class Model {
		+EString metaVersion
		+EBoolean advanced
		+EString version
		+getDefaultPrimitive() Primitive
	}
	class NamedElement {
		<<abstract>>
		+EString name
		+EString documentation
		+getDisplayLabel() EString
		+getFQName() EString
		+getSeparator() EString
		+getElementByName(EString name) NamedElement
		+getUniqueName(EString namePrefix) EString
		+getAnnotationList() EString
		+getDescription() EString
	}
	class Namespace {
		<<abstract>>
	}
	class NamespaceElement {
		<<abstract>>
	}
	class Package {
	}
	Element <|-- NamedElement
	NamedElement --> Annotation : appliedAnnotations
	Element <|-- Namespace
	Namespace *-- NamespaceElement : elements
	Namespace <|-- Model
	NamedElement <|-- Model
	Model *-- Annotation : annotations
	Model *-- MimeType : mimeTypes
	Namespace <|-- Package
	NamespaceElement <|-- Package
	NamedElement <|-- NamespaceElement
	Annotation --> NamedElement : elements
```

#### Key Classes

- **Element**: Abstract root of all metamodel elements with identity and description
- **NamedElement**: Abstract class for all named elements with name, documentation, and FQN support
- **Namespace**: Abstract container for organizing elements hierarchically
- **Model**: Root container representing an entire ESM model with version info
- **Package**: Namespace element for logical grouping (similar to Java packages)
- **Annotation**: Extensibility mechanism for attaching metadata to elements

#### Operations

- `getFQName()`: Returns fully qualified name using `::` separator (e.g., `com::example::MyEntity`)
- `getUniqueName(prefix)`: Generates unique names within container
- `getElementByName(name)`: Resolves elements by name within namespace

---

### Type Package

Defines the type system including primitives, enumerations, and custom types.

```mermaid
---
title: esm.type
---
classDiagram
	class DurationType {
		<<enumeration>>
		week
		day
		hour
		minute
		second
		millisecond
		microsecond
		nanosecond
	}
	class BinaryType {
		+ELong maxFileSize
	}
	class BooleanType {
	}
	class Cardinality {
		<<abstract>>
		+EInt lower
		+EInt upper
		+getCardinalityLabel() EString
		+getUpperLabel() EString
		+getLowerLabel() EString
	}
	class CustomType {
	}
	class DataType {
		<<abstract>>
	}
	class DateType {
	}
	class Element {
		<<abstract>>
		+isIdentical(Element other) EBoolean
		+getDescription() EString
	}
	class EnumerationMember {
		+EInt ordinal
		+getSeparator() EString
		+getDisplayLabel() EString
	}
	class EnumerationType {
	}
	class FlatPrimitiveType {
		<<abstract>>
		+getClassDisplayLabel() EString
	}
	class MimeType {
		+EString type
		+EString subType
	}
	class NamedElement {
		<<abstract>>
		+EString name
		+EString documentation
		+getDisplayLabel() EString
		+getFQName() EString
		+getSeparator() EString
		+getElementByName(EString name) NamedElement
		+getUniqueName(EString namePrefix) EString
		+getAnnotationList() EString
		+getDescription() EString
	}
	class NamespaceElement {
		<<abstract>>
	}
	class NumericType {
		+EInt precision
		+EInt scale
	}
	class PasswordType {
	}
	class Primitive {
		<<abstract>>
	}
	class StringType {
		+EInt maxLength
		+RegExp regExp
	}
	class TimeType {
		+DurationType baseUnit
		+getClassDisplayLabel() EString
	}
	class TimestampType {
		+DurationType baseUnit
		+getClassDisplayLabel() EString
	}
	class Type {
		<<abstract>>
	}
	class XMLType {
		+XmlNamespace xmlNamespace
		+XmlElement xmlElement
	}
	DataType <|-- Primitive
	FlatPrimitiveType <|-- CustomType
	FlatPrimitiveType <|-- StringType
	FlatPrimitiveType <|-- NumericType
	FlatPrimitiveType <|-- BooleanType
	Primitive <|-- EnumerationType
	EnumerationType *-- EnumerationMember : members
	NamedElement <|-- EnumerationMember
	NamespaceElement <|-- Type
	Type <|-- DataType
	FlatPrimitiveType <|-- XMLType
	Element <|-- Cardinality
	FlatPrimitiveType <|-- PasswordType
	FlatPrimitiveType <|-- DateType
	FlatPrimitiveType <|-- TimestampType
	Primitive <|-- FlatPrimitiveType
	FlatPrimitiveType <|-- BinaryType
	BinaryType --> MimeType : mimeTypes
	FlatPrimitiveType <|-- TimeType
```

#### Primitive Types

- **StringType**: Text with `maxLength` and `regExp` validation
- **NumericType**: Numbers with `precision` and `scale` (for decimals)
- **BooleanType**: True/false values
- **DateType**: Calendar dates (no time component)
- **TimeType**: Time of day with configurable base unit
- **TimestampType**: Date and time with configurable precision
- **BinaryType**: Binary data with MIME type restrictions and max file size
- **PasswordType**: Secure password storage
- **XMLType**: XML data with namespace and element validation
- **CustomType**: User-defined types
- **EnumerationType**: Enumeration with named members

#### Cardinality

The `Cardinality` class (inherited by many elements) defines multiplicity:

- `lower`: Minimum occurrences (0 = optional)
- `upper`: Maximum occurrences (-1 = unbounded)

---

### Structure Package

The structure package is the heart of the domain model, defining entities, transfer objects, and their relationships.

```mermaid
---
title: esm.structure
---
classDiagram
	class AccessType {
		<<enumeration>>
		ALL
		DERIVED
	}
	class ActorKind {
		<<enumeration>>
		HUMAN
		SYSTEM
	}
	class DialogSize {
		<<enumeration>>
		UNDEFINED
		XS
		SM
		MD
		LG
		XL
	}
	class MemberType {
		<<enumeration>>
		STORED
		DERIVED
		MAPPED
		TRANSIENT
	}
	class MenuOrientation {
		<<enumeration>>
		VERTICAL
		HORIZONTAL
	}
	class OperationType {
		<<enumeration>>
		INSTANCE
		ABSTRACT
		MAPPED
		STATIC
		INITIALIZER
	}
	class RangeType {
		<<enumeration>>
		ANY
		DERIVED
	}
	class RelationKind {
		<<enumeration>>
		ASSOCIATION
		COMPOSITION
		AGGREGATION
	}
	class TitleFrom {
		<<enumeration>>
		LABEL
		ATTRIBUTE
	}
	class Access {
		+ReferenceExpression getterExpression
		+AccessType accessType
		+getLineDisplayLabel() EString
		+getSeparator() EString
	}
	class ActorType {
		+EString realm
		+EBoolean anonymous
		+ActorKind kind
		+EBoolean managed
		+LogicalExpression isActiveExpression
		+EString defaultLanguage
		+EString applicationLogo
		+EString textPrimaryColor
		+EString textSecondaryColor
		+EString primaryColor
		+EString subtitleColor
		+EString secondaryColor
		+EString backgroundColor
		+EString paperBackgroundColor
		+EString applicationBackgroundImage
		+EString applicationIcon
		+EString applicationTitle
		+EBoolean supportGuestAccess
		+MenuOrientation menuOrientation
		+getIdentifierClaim() Claim
		+isEffectiveAnonymous() EBoolean
		+isEffectiveManaged() EBoolean
	}
	class Cardinality {
		<<abstract>>
		+EInt lower
		+EInt upper
		+getCardinalityLabel() EString
		+getUpperLabel() EString
		+getLowerLabel() EString
	}
	class Class {
		<<abstract>>
		+EBoolean createable
		+EBoolean updateable
		+EBoolean deleteable
		+isMapped() EBoolean
		+isAbstract() EBoolean
		+getAllAttributes() DataFeature[]
		+getInheritedAttributes() DataFeature[]
		+getSuperClasses() Class[]
		+getAllAttributeReferences() DataFeatureReference[]
		+getAllInheritedAttributeReferences() DataFeatureReference[]
		+getAllRelations() RelationFeature[]
		+getInheritedRelations() RelationFeature[]
		+getAllRelationReferences() RelationFeatureReference[]
		+getAllInheritedRelationReferences() RelationFeatureReference[]
		+getAllSuperClasses() Class[]
		+getSelfAndAllSuperClasses() Class[]
		+getSubClasses() Class[]
		+getAllSubClasses() Class[]
		+getSelfAndAllSubClasses() Class[]
		+addGeneralization(Class superClass) Generalization
		+getAllFeatures() NamedElement[]
		+getDescription() EString
	}
	class ClassReference {
		<<abstract>>
	}
	class DataFeature {
		<<abstract>>
		+DataExpression defaultExpression
		+getSeparator() EString
		+isReadOnly() EBoolean
		+moveDown() DataFeature
		+moveUp() DataFeature
		+isIdentifier() EBoolean
		+getDataTypeName() EString
	}
	class DataFeatureReference {
		<<abstract>>
		+getMember() DataMember
		+isEnabled() EBoolean
	}
	class DataMember {
		+DataExpression getterExpression
		+EBoolean identifier
		+MemberType memberType
		+getDisplayLabel() EString
		+isReadOnly() EBoolean
		+getMember() DataMember
		+isValidMapping() EBoolean
		+getDescription() EString
	}
	class Element {
		<<abstract>>
		+isIdentical(Element other) EBoolean
		+getDescription() EString
	}
	class EntitySequence {
	}
	class EntityType {
		+EBoolean abstract
	}
	class Generalization {
	}
	class InheritedDataFeatureReference {
		+isEnabled() EBoolean
		+getMember() DataMember
	}
	class InheritedRelationFeatureReference {
		+getMember() RelationFeature
		+isEnabled() EBoolean
	}
	class InvariantConstraint {
		+LogicalExpression expression
	}
	class MappedEntityInterface {
		<<abstract>>
	}
	class Mapping {
		+LogicalExpression filter
	}
	class NamedElement {
		<<abstract>>
		+EString name
		+EString documentation
		+getDisplayLabel() EString
		+getFQName() EString
		+getSeparator() EString
		+getElementByName(EString name) NamedElement
		+getUniqueName(EString namePrefix) EString
		+getAnnotationList() EString
		+getDescription() EString
	}
	class NamespaceElement {
		<<abstract>>
	}
	class NamespaceSequence {
	}
	class OneWayRelationMember {
		+ReferenceExpression getterExpression
		+isValidMapping() EBoolean
		+isDerived() EBoolean
		+isCreateAllowed() EBoolean
		+isComposition() EBoolean
	}
	class Operation {
		+EBoolean customImplementation
		+Script body
		+EBoolean stateful
		+OperationType operationType
		+EString binding
		+EBoolean initializer
		+getDisplayLabel() EString
		+getParametersDisplayLabel() EString
		+getSeparator() EString
		+getLineDisplayLabel() EString
		+getInputDisplayLabel() EString
		+moveDown() Operation
		+moveUp() Operation
		+getMember() Operation
		+isValidMapping() EBoolean
		+areParametersIdentical(Operation operation) EBoolean
		+isOperationCompatible(Operation operation) EBoolean
		+isOperationIdentical(Operation operation) EBoolean
		+getInputType() TransferObjectType
		+setInputType(TransferObjectType newInputType) void
		+getOutputType() TransferObjectType
		+setOutputType(TransferObjectType newOutputType) void
		+getDescription() EString
	}
	class Primitive {
		<<abstract>>
	}
	class PrimitiveTypedElement {
		<<abstract>>
		+EBoolean required
		+EString dataTypeName
		+getDisplayLabel() EString
		+getQueryDisplayLabel() EString
	}
	class QueryFeature {
		<<abstract>>
		+EBoolean isQuery
		+getQueryDisplayLabel() EString
	}
	class ReferenceTypedElement {
		<<abstract>>
		+EBoolean createable
		+EBoolean updateable
		+EBoolean deleteable
		+EBoolean exportable
		+getCRUDLabel() EString
		+isCreateAllowed() EBoolean
		+isUpdateAllowed() EBoolean
		+isDeleteAllowed() EBoolean
		+getQueryDisplayLabel() EString
		+isExportAllowed() EBoolean
	}
	class RelationFeature {
		<<abstract>>
		+EBoolean reverseCascadeDelete
		+ReferenceExpression defaultExpression
		+ReferenceExpression rangeExpression
		+RelationKind relationKind
		+MemberType memberType
		+RangeType rangeType
		+getBinding() RelationFeature
		+containerIsEntity() EBoolean
		+getDisplayLabel() EString
		+getLineDisplayLabel() EString
		+getSeparator() EString
		+isReadOnly() EBoolean
		+moveDown() RelationFeature
		+moveUp() RelationFeature
		+getSimpleDisplayLabel() EString
		+isVisible() EBoolean
		+getMember() RelationFeature
		+isComposition() EBoolean
		+isAggregation() EBoolean
		+isAssociation() EBoolean
		+isValidMapping() EBoolean
		+getDescription() EString
	}
	class RelationFeatureReference {
		<<abstract>>
		+getMember() RelationFeature
		+isEnabled() EBoolean
	}
	class Sequence {
		<<abstract>>
		+EInt initialValue
		+EInt increment
		+EInt maximumValue
		+EBoolean cyclic
	}
	class StaticData {
		+DataExpression getterExpression
	}
	class StaticNavigation {
		+ReferenceExpression getterExpression
		+getDisplayLabel() EString
	}
	class TransferObjectForm {
		+DialogSize dialogSize
		+EBoolean autoOpenAfterCreate
		+EBoolean generateVisualPropertiesHook
		+EBoolean generateActionsHook
		+getRoot() VisualElement
		+getEffectiveLayout() Layout
		+getDisplayLabel() EString
	}
	class TransferObjectTable {
		+EBoolean masterDetail
		+EIntegerObject rowsPerPage
		+EIntegerObject crudOperationsDisplayed
		+EIntegerObject transferOperationsDisplayed
		+EIntegerObject selectorRowsPerPage
		+DialogSize selectorDialogSize
		+EString representationComponent
		+EBoolean generateVisualPropertiesHook
		+EBoolean generateActionsHook
		+EIntegerObject actionColumnWidth
		+getDisplayLabel() EString
		+getColumnsOwner() TransferObjectType
		+getRoot() VisualElement
		+includesFeature(Element element) EBoolean
		+isTable() EBoolean
		+isTag() EBoolean
		+isCard() EBoolean
		+getFiltersOwner() TransferObjectType
	}
	class TransferObjectType {
		+isMapped() EBoolean
		+getOperationReferenceByName(EString name) OperationReference
		+isAccesspoint() EBoolean
		+isAbstract() EBoolean
		+setMappedEntity(EntityType newMappedEntity) void
		+getMappedEntity() EntityType
		+getInheritedOperations() Operation[]
		+getVisibleInheritedOperations() Operation[]
		+getAllOperations() Operation[]
		+getAllFeatures() NamedElement[]
		+getVisibleInheritedOperationReferences() OperationReference[]
		+getMappableAttributes() DataFeature[]
		+getMappableRelations() RelationFeature[]
		+getMappableOperations() Operation[]
	}
	class TransferObjectView {
		+TitleFrom titleFrom
		+EBoolean openInDialog
		+DialogSize dialogSize
		+EBoolean autoCloseOnSave
		+EBoolean generateActionsHook
		+EBoolean generateVisualPropertiesHook
		+getRoot() VisualElement
		+getEffectiveLayout() Layout
		+getDisplayLabel() EString
	}
	class TwoWayRelationMember {
		+EBoolean primary
		+getBinding() RelationFeature
		+getMemberType() MemberType
		+isVisible() EBoolean
	}
	class Type {
		<<abstract>>
	}
	TransferObjectType <|-- EntityType
	EntityType *-- InvariantConstraint : constraints
	EntityType *-- EntitySequence : sequences
	RelationFeature <|-- TwoWayRelationMember
	TwoWayRelationMember --> TwoWayRelationMember : partner
	QueryFeature <|-- PrimitiveTypedElement
	PrimitiveTypedElement --> Primitive : dataType
	Cardinality <|-- ReferenceTypedElement
	ClassReference <|-- ReferenceTypedElement
	QueryFeature <|-- ReferenceTypedElement
	ReferenceTypedElement --> Access : staticCreateAccess
	NamespaceElement <|-- StaticNavigation
	ReferenceTypedElement <|-- StaticNavigation
	StaticNavigation --> TransferObjectType : getterParameterType
	NamespaceElement <|-- StaticData
	PrimitiveTypedElement <|-- StaticData
	StaticData --> TransferObjectType : getterParameterType
	Type <|-- Class
	Class *-- RelationFeature : relations
	Class *-- DataFeature : attributes
	Class *-- Generalization : generalizations
	Class --> QueryFeature : queries
	ReferenceTypedElement <|-- RelationFeature
	RelationFeatureReference <|-- RelationFeature
	RelationFeature *-- InheritedRelationFeatureReference : inherited
	PrimitiveTypedElement <|-- DataFeature
	DataFeatureReference <|-- DataFeature
	DataFeature *-- InheritedDataFeatureReference : inherited
	DataFeature <|-- DataMember
	DataMember --> DataFeature : binding
	RelationFeature <|-- OneWayRelationMember
	OneWayRelationMember --> RelationFeature : binding
	ClassReference <|-- Generalization
	Element <|-- ClassReference
	ClassReference --> Class : target
	ClassReference <|-- Mapping
	Class <|-- TransferObjectType
	MappedEntityInterface <|-- TransferObjectType
	TransferObjectType *-- Mapping : mapping
	TransferObjectType *-- Operation : operations
	TransferObjectType *-- TransferObjectForm : form
	TransferObjectType *-- TransferObjectTable : table
	TransferObjectType *-- TransferObjectView : view
	TransferObjectType --> ActorType : actorType
	NamedElement <|-- InvariantConstraint
	NamedElement <|-- Sequence
	Sequence <|-- EntitySequence
	Sequence <|-- NamespaceSequence
	NamespaceElement <|-- NamespaceSequence
	DataFeatureReference <|-- InheritedDataFeatureReference
	RelationFeatureReference <|-- InheritedRelationFeatureReference
	MappedEntityInterface --> EntityType : mappedEntity
	NamedElement <|-- QueryFeature
	QueryFeature --> TransferObjectType : input
```

#### Key Classes

##### Class (Abstract)

The abstract base for all structured types with:

- **Attributes**: `DataMember` instances (data features)
- **Relations**: `RelationFeature` instances (associations to other classes)
- **Generalizations**: Inheritance relationships
- **CRUD Flags**: `createable`, `updateable`, `deleteable`

##### EntityType

Represents persistent domain entities (database tables):

- Can be marked `abstract` for inheritance hierarchies
- Must have a self-referencing `Mapping`
- Contains invariant constraints
- Contains entity sequences for ID generation
- **Validation**: Must have at least one identifier attribute (if not abstract)

##### TransferObjectType

Represents data transfer objects (DTOs) for API boundaries:

- Can map to an `EntityType` via `Mapping` with optional filter
- Contains operations (business logic)
- Has UI representations (form, table, view)
- Can be used as input/output parameters
- **Validation**: Mapping target must be EntityType

##### DataMember

Attributes with primitive types:

- **MemberType**:
  - `STORED`: Persisted directly
  - `DERIVED`: Calculated via expression
  - `MAPPED`: Bound to entity attribute
  - `TRANSIENT`: Not persisted
- `identifier`: Marks as primary key component
- `getterExpression`: For derived/calculated values

##### RelationFeature (OneWay/TwoWay)

Associations between classes:

- **OneWayRelationMember**: Unidirectional association
- **TwoWayRelationMember**: Bidirectional with `partner` reference
- **RelationKind**:
  - `ASSOCIATION`: Loose coupling
  - `COMPOSITION`: Strong ownership (cascade delete)
  - `AGGREGATION`: Shared ownership
- **MemberType**: STORED, DERIVED, MAPPED, TRANSIENT
- **RangeType**: 
  - `ANY`: Any instance
  - `DERIVED`: Filtered by range expression
- `reverseCascadeDelete`: Delete source when target is deleted

##### Generalization

Inheritance relationship:

- Points to `target` superclass
- Supports multiple inheritance
- **Validation**: No recursive inheritance allowed

##### Mapping

Maps TransferObjectType to EntityType:

- `target`: The EntityType being mapped
- `filter`: Optional constraint expression
- Enables CRUD operations on entities via transfers

---

### Operation Package

Defines business logic operations that can be attached to transfer objects.

```mermaid
---
title: esm.operation
---
classDiagram
	class OperationType {
		<<enumeration>>
		INSTANCE
		ABSTRACT
		MAPPED
		STATIC
		INITIALIZER
	}
	class RangeType {
		<<enumeration>>
		ANY
		DERIVED
	}
	class InheritedOperationReference {
		+isEnabled() EBoolean
		+getMember() Operation
	}
	class NamedElement {
		<<abstract>>
		+EString name
		+EString documentation
		+getDisplayLabel() EString
		+getFQName() EString
		+getSeparator() EString
		+getElementByName(EString name) NamedElement
		+getUniqueName(EString namePrefix) EString
		+getAnnotationList() EString
		+getDescription() EString
	}
	class Operation {
		+EBoolean customImplementation
		+Script body
		+EBoolean stateful
		+OperationType operationType
		+EString binding
		+EBoolean initializer
		+getDisplayLabel() EString
		+getParametersDisplayLabel() EString
		+getSeparator() EString
		+getLineDisplayLabel() EString
		+getInputDisplayLabel() EString
		+moveDown() Operation
		+moveUp() Operation
		+getMember() Operation
		+isValidMapping() EBoolean
		+areParametersIdentical(Operation operation) EBoolean
		+isOperationCompatible(Operation operation) EBoolean
		+isOperationIdentical(Operation operation) EBoolean
		+getInputType() TransferObjectType
		+setInputType(TransferObjectType newInputType) void
		+getOutputType() TransferObjectType
		+setOutputType(TransferObjectType newOutputType) void
		+getDescription() EString
	}
	class OperationReference {
		<<abstract>>
		+getMember() Operation
		+isEnabled() EBoolean
	}
	class Parameter {
		+RangeType rangeType
		+ReferenceExpression rangeExpression
		+EBoolean wrapAsOptional
		+getDisplayLabel() EString
	}
	class ParameterTypesInterface {
		<<abstract>>
	}
	class ReferenceTypedElement {
		<<abstract>>
		+EBoolean createable
		+EBoolean updateable
		+EBoolean deleteable
		+EBoolean exportable
		+getCRUDLabel() EString
		+isCreateAllowed() EBoolean
		+isUpdateAllowed() EBoolean
		+isDeleteAllowed() EBoolean
		+getQueryDisplayLabel() EString
		+isExportAllowed() EBoolean
	}
	class TransferObjectType {
		+isMapped() EBoolean
		+getOperationReferenceByName(EString name) OperationReference
		+isAccesspoint() EBoolean
		+isAbstract() EBoolean
		+setMappedEntity(EntityType newMappedEntity) void
		+getMappedEntity() EntityType
		+getInheritedOperations() Operation[]
		+getVisibleInheritedOperations() Operation[]
		+getAllOperations() Operation[]
		+getAllFeatures() NamedElement[]
		+getVisibleInheritedOperationReferences() OperationReference[]
		+getMappableAttributes() DataFeature[]
		+getMappableRelations() RelationFeature[]
		+getMappableOperations() Operation[]
	}
	ReferenceTypedElement <|-- Parameter
	NamedElement <|-- Operation
	OperationReference <|-- Operation
	ParameterTypesInterface <|-- Operation
	Operation *-- Parameter : faults
	Operation *-- Parameter : input
	Operation *-- Parameter : output
	Operation *-- InheritedOperationReference : inherited
	OperationReference <|-- InheritedOperationReference
	ParameterTypesInterface --> TransferObjectType : inputType
	ParameterTypesInterface --> TransferObjectType : outputType
```

#### Operation Types

- **INSTANCE**: Operates on a specific instance (requires context)
- **STATIC**: Class-level operation (no instance required)
- **ABSTRACT**: Must be implemented by subclasses
- **MAPPED**: Maps to entity operation
- **INITIALIZER**: Special operation for object initialization

#### Parameters

Operations have typed parameters:

- `input`: Input parameters (collection)
- `output`: Output parameter (single)
- `faults`: Exception/error types

#### Key Features

- **Custom Implementation**: Can be marked for manual coding
- **Script Body**: Inline scripting for implementation
- **Stateful**: Indicates state modification
- **Binding**: Maps to entity operation for MAPPED types
- **Range Expressions**: Constrains parameter values

---

### Access Point Package

Security and access control modeling.

```mermaid
---
title: esm.accesspoint
---
classDiagram
	class AccessType {
		<<enumeration>>
		ALL
		DERIVED
	}
	class ActorKind {
		<<enumeration>>
		HUMAN
		SYSTEM
	}
	class ClaimType {
		<<enumeration>>
		UNDEFINED
		EMAIL
		USERNAME
	}
	class MemberType {
		<<enumeration>>
		STORED
		DERIVED
		MAPPED
		TRANSIENT
	}
	class MenuOrientation {
		<<enumeration>>
		VERTICAL
		HORIZONTAL
	}
	class Access {
		+ReferenceExpression getterExpression
		+AccessType accessType
		+getLineDisplayLabel() EString
		+getSeparator() EString
	}
	class ActorType {
		+EString realm
		+EBoolean anonymous
		+ActorKind kind
		+EBoolean managed
		+LogicalExpression isActiveExpression
		+EString defaultLanguage
		+EString applicationLogo
		+EString textPrimaryColor
		+EString textSecondaryColor
		+EString primaryColor
		+EString subtitleColor
		+EString secondaryColor
		+EString backgroundColor
		+EString paperBackgroundColor
		+EString applicationBackgroundImage
		+EString applicationIcon
		+EString applicationTitle
		+EBoolean supportGuestAccess
		+MenuOrientation menuOrientation
		+getIdentifierClaim() Claim
		+isEffectiveAnonymous() EBoolean
		+isEffectiveManaged() EBoolean
	}
	class Claim {
		+ClaimType claimType
	}
	class DataMember {
		+DataExpression getterExpression
		+EBoolean identifier
		+MemberType memberType
		+getDisplayLabel() EString
		+isReadOnly() EBoolean
		+getMember() DataMember
		+isValidMapping() EBoolean
		+getDescription() EString
	}
	class Element {
		<<abstract>>
		+isIdentical(Element other) EBoolean
		+getDescription() EString
	}
	class MenuItem {
		<<abstract>>
		+EBoolean hidden
		+getTargetName() EString
		+getRelationName() EString
		+moveUp() MenuItem
		+moveDown() MenuItem
		+getRoot() VisualElement
	}
	class NamespaceElement {
		<<abstract>>
	}
	class ReferenceTypedElement {
		<<abstract>>
		+EBoolean createable
		+EBoolean updateable
		+EBoolean deleteable
		+EBoolean exportable
		+getCRUDLabel() EString
		+isCreateAllowed() EBoolean
		+isUpdateAllowed() EBoolean
		+isDeleteAllowed() EBoolean
		+getQueryDisplayLabel() EString
		+isExportAllowed() EBoolean
	}
	class TransferObjectType {
		+isMapped() EBoolean
		+getOperationReferenceByName(EString name) OperationReference
		+isAccesspoint() EBoolean
		+isAbstract() EBoolean
		+setMappedEntity(EntityType newMappedEntity) void
		+getMappedEntity() EntityType
		+getInheritedOperations() Operation[]
		+getVisibleInheritedOperations() Operation[]
		+getAllOperations() Operation[]
		+getAllFeatures() NamedElement[]
		+getVisibleInheritedOperationReferences() OperationReference[]
		+getMappableAttributes() DataFeature[]
		+getMappableRelations() RelationFeature[]
		+getMappableOperations() Operation[]
	}
	NamespaceElement <|-- ActorType
	ActorType *-- Claim : claims
	ActorType --> TransferObjectType : principal
	ActorType *-- Access : accesses
	ActorType *-- MenuItem : menuItems
	Element <|-- Claim
	Claim --> DataMember : attribute
	ReferenceTypedElement <|-- Access
	Access --> TransferObjectType : getterParameterType
```

#### ActorType

Represents security principals (users/systems):

- **Kind**: HUMAN (user) or SYSTEM (service account)
- **Realm**: Authentication realm/domain
- **Anonymous**: Allow unauthenticated access
- **Managed**: Lifecycle managed by system
- **Principal**: TransferObjectType representing user data
- **Claims**: Identity attributes (email, username, etc.)
- **Accesses**: Collection of access permissions
- **Theme Colors**: UI customization per actor

#### Access

Defines what data an actor can access:

- **Target**: TransferObjectType the actor can interact with
- **AccessType**:
  - `ALL`: All instances
  - `DERIVED`: Filtered by getter expression
- **CRUD Permissions**: createable, updateable, deleteable flags
- **Getter Expression**: Filter logic for DERIVED access

#### Claims

Identity attributes:

- **ClaimType**: EMAIL, USERNAME, UNDEFINED
- **Attribute**: DataMember holding the claim value

---

### Measure Package

Physical measurements and units.

```mermaid
---
title: esm.measure
---
classDiagram
	class DurationType {
		<<enumeration>>
		week
		day
		hour
		minute
		second
		millisecond
		microsecond
		nanosecond
	}
	class DurationUnit {
		+DurationType unitType
	}
	class Measure {
		+EString symbol
	}
	class MeasureDefinitionTerm {
		+EInt exponent
	}
	class MeasuredType {
		+getLabel() EString
		+getClassDisplayLabel() EString
	}
	class NamedElement {
		<<abstract>>
		+EString name
		+EString documentation
		+getDisplayLabel() EString
		+getFQName() EString
		+getSeparator() EString
		+getElementByName(EString name) NamedElement
		+getUniqueName(EString namePrefix) EString
		+getAnnotationList() EString
		+getDescription() EString
	}
	class NamespaceElement {
		<<abstract>>
	}
	class NumericType {
		+EInt precision
		+EInt scale
	}
	class Unit {
		+EDouble rateDividend
		+EDouble rateDivisor
		+EString symbol
		+getSeparator() EString
	}
	NamespaceElement <|-- Measure
	Measure *-- Unit : units
	Measure *-- MeasureDefinitionTerm : terms
	NumericType <|-- MeasuredType
	MeasuredType --> Unit : storeUnit
	NamedElement <|-- Unit
	MeasureDefinitionTerm --> Unit : unit
	Unit <|-- DurationUnit
```

#### Measure

Defines measurement dimensions (length, weight, temperature):

- Contains multiple `Unit` instances
- Has a symbol (e.g., "m" for meters)

#### Unit

Specific unit within a measure:

- **Rate**: Conversion factor (dividend/divisor)
- **Symbol**: Unit abbreviation
- **Example**: kilometer = {rateDividend: 1000, rateDivisor: 1, symbol: "km"}

#### MeasuredType

NumericType with associated unit:

- `storeUnit`: Default storage unit
- Enables automatic unit conversions

#### DurationUnit

Special unit for time durations with `DurationType` enum.

---

### UI Package

```mermaid
---
title: esm.ui
---
classDiagram
	class AccessType {
		<<enumeration>>
		ALL
		DERIVED
	}
	class Action {
		<<enumeration>>
		SUBMIT
		CANCEL
	}
	class Align {
		<<enumeration>>
		DEFAULT
		STRETCH
		START
		END
		CENTER
	}
	class BooleanWidget {
		<<enumeration>>
		CHECKBOX
		COMBO
	}
	class CheckboxSelection {
		<<enumeration>>
		AUTO
		ENABLED
		DISABLED
	}
	class ColumnSort {
		<<enumeration>>
		NONE
		ASC
		DESC
	}
	class ConfirmationType {
		<<enumeration>>
		NONE
		CONDITIONAL
		MANDATORY
	}
	class DialogSize {
		<<enumeration>>
		UNDEFINED
		XS
		SM
		MD
		LG
		XL
	}
	class EnumWidget {
		<<enumeration>>
		COMBO
		RADIO
		TOGGLE_BUTTONBAR
	}
	class FilterOperationType {
		<<enumeration>>
		EQUAL
		NOT_EQUAL
		IS_EMPTY
		IS_NOT_EMPTY
		LESS
		LESS_OR_EQUAL
		GREATER
		GREATER_OR_EQUAL
		LIKE
	}
	class Fit {
		<<enumeration>>
		LOOSE
		TIGHT
	}
	class Horizontal {
		<<enumeration>>
		LEFT
		RIGHT
		CENTER
		SPACE_BETWEEN
		SPACE_AROUND
	}
	class Justify {
		<<enumeration>>
		DEFAULT
		START
		END
		CENTER
		SPACE_BETWEEN
		SPACE_AROUND
	}
	class Layout {
		<<enumeration>>
		HORIZONTAL
		VERTICAL
		DEFAULT
	}
	class MenuOrientation {
		<<enumeration>>
		VERTICAL
		HORIZONTAL
	}
	class OperationType {
		<<enumeration>>
		INSTANCE
		ABSTRACT
		MAPPED
		STATIC
		INITIALIZER
	}
	class Padding {
		<<enumeration>>
		YES
		NO
	}
	class Placement {
		<<enumeration>>
		TOP
		START
		BOTTOM
		END
		DEFAULT
	}
	class Stretch {
		<<enumeration>>
		NONE
		HORIZONTAL
		VERTICAL
		BOTH
	}
	class TabOrientation {
		<<enumeration>>
		HORIZONTAL
		VERTICAL
	}
	class TextWidget {
		<<enumeration>>
		TEXT
		INPUT
	}
	class TitleFrom {
		<<enumeration>>
		LABEL
		ATTRIBUTE
	}
	class Vertical {
		<<enumeration>>
		TOP
		BOTTOM
		CENTER
		SPACE_BETWEEN
		SPACE_AROUND
	}
	class AbstractColumnReference {
		<<abstract>>
		+getColumn() Column
	}
	class AbstractFilterReference {
		<<abstract>>
		+getFilter() Filter
	}
	class Access {
		+ReferenceExpression getterExpression
		+AccessType accessType
		+getLineDisplayLabel() EString
		+getSeparator() EString
	}
	class ActionButton {
		+Action action
	}
	class ActionGroup {
		+EInt featuredActions
		+includesFeature(Element element) EBoolean
	}
	class Column {
		<<abstract>>
		+EBoolean visible
		+ColumnSort sort
		+EIntegerObject sortPrecedence
		+moveDown() Column
		+moveUp() Column
		+getDisplayLabel() EString
		+getColumn() Column
	}
	class ColumnReference {
		+getColumn() Column
	}
	class Component {
		<<abstract>>
		+EInt col
		+Stretch stretch
		+EInt row
		+Fit fit
		+moveUp() Component
		+moveDown() Component
		+getEffectiveBasis() EInt
		+getEffectiveAlignSelf() Align
		+getContainerLayout() Layout
		+getContainerAlign() Align
		+isVerticalGrow() EBoolean
		+isHorizontalGrow() EBoolean
	}
	class Container {
		<<abstract>>
		+Layout layout
		+Horizontal horizontal
		+Vertical vertical
		+EBoolean frame
		+includesFeature(Element element) EBoolean
		+getDisplayLabel() EString
		+getEffectiveLayout() Layout
		+getEffectiveJustify() Justify
		+getEffectiveAlign() Align
		+getEffectiveFrame() EBoolean
	}
	class DataColumn {
		+EString width
		+EBoolean formatValue
		+getDisplayLabel() EString
		+getName() EString
		+includesFeature(Element element) EBoolean
	}
	class DataFeature {
		<<abstract>>
		+DataExpression defaultExpression
		+getSeparator() EString
		+isReadOnly() EBoolean
		+moveDown() DataFeature
		+moveUp() DataFeature
		+isIdentifier() EBoolean
		+getDataTypeName() EString
	}
	class DataFeatureReference {
		<<abstract>>
		+getMember() DataMember
		+isEnabled() EBoolean
	}
	class DataField {
		+EnumWidget enumWidget
		+EBoolean textMultiLine
		+EString textMask
		+TextWidget textWidget
		+BooleanWidget booleanWidget
		+Placement valueLabelPlacement
		+EBoolean formatValue
		+EBoolean isTypeAheadField
		+EString tooltipText
		+EBoolean textCountCharacters
		+getDisplayLabel() EString
		+includesFeature(Element element) EBoolean
		+getName() EString
	}
	class DataFilter {
		+getDisplayLabel() EString
		+getName() EString
		+includesFeature(Element element) EBoolean
	}
	class Divider {
	}
	class Filter {
		<<abstract>>
		+Fit fit
		+EBoolean multiValue
		+Stretch stretch
		+EInt col
		+EBoolean range
		+EBoolean alwaysShown
		+EInt row
		+FilterOperationType defaultOperation
		+getDisplayLabel() EString
		+moveDown() Filter
		+getFilter() Filter
		+moveUp() Filter
	}
	class FilterReference {
		+getFilter() Filter
	}
	class FormElement {
		<<abstract>>
	}
	class Group {
		+getDisplayLabel() EString
		+getContainerLayout() Layout
		+getContainerAlign() Align
	}
	class Icon {
	}
	class MenuItem {
		<<abstract>>
		+EBoolean hidden
		+getTargetName() EString
		+getRelationName() EString
		+moveUp() MenuItem
		+moveDown() MenuItem
		+getRoot() VisualElement
	}
	class MenuItemAccess {
		+getRelationName() EString
		+getTargetName() EString
		+getEffectiveLabel() EString
	}
	class MenuItemGroup {
	}
	class MenuItemOperation {
		+getOperationName() EString
		+getTargetName() EString
		+getEffectiveLabel() EString
	}
	class NamedElement {
		<<abstract>>
		+EString name
		+EString documentation
		+getDisplayLabel() EString
		+getFQName() EString
		+getSeparator() EString
		+getElementByName(EString name) NamedElement
		+getUniqueName(EString namePrefix) EString
		+getAnnotationList() EString
		+getDescription() EString
	}
	class Operation {
		+EBoolean customImplementation
		+Script body
		+EBoolean stateful
		+OperationType operationType
		+EString binding
		+EBoolean initializer
		+getDisplayLabel() EString
		+getParametersDisplayLabel() EString
		+getSeparator() EString
		+getLineDisplayLabel() EString
		+getInputDisplayLabel() EString
		+moveDown() Operation
		+moveUp() Operation
		+getMember() Operation
		+isValidMapping() EBoolean
		+areParametersIdentical(Operation operation) EBoolean
		+isOperationCompatible(Operation operation) EBoolean
		+isOperationIdentical(Operation operation) EBoolean
		+getInputType() TransferObjectType
		+setInputType(TransferObjectType newInputType) void
		+getOutputType() TransferObjectType
		+setOutputType(TransferObjectType newOutputType) void
		+getDescription() EString
	}
	class OperationForm {
		+EString operation
		+EString confirmationMessage
		+ConfirmationType confirmationType
		+EBoolean generateActionsHook
		+EBoolean generateVisualPropertiesHook
		+EString tooltipText
		+getDisplayLabel() EString
		+includesFeature(Element element) EBoolean
		+getOperationReference() OperationReference
		+getName() EString
	}
	class PerformableAction {
		<<abstract>>
		+isPerformable() EBoolean
	}
	class Placeholder {
	}
	class ReferenceField {
		<<abstract>>
		+getDisplayLabel() EString
		+includesFeature(Element element) EBoolean
		+getName() EString
	}
	class RelationFeatureReference {
		<<abstract>>
		+getMember() RelationFeature
		+isEnabled() EBoolean
	}
	class Stepper {
	}
	class SwitchView {
		<<abstract>>
		+TabOrientation orientation
		+includesFeature(Element element) EBoolean
		+getDisplayLabel() EString
	}
	class TabBar {
	}
	class TableOperation {
		+EBoolean isBulk
		+isTableOperation() EBoolean
		+isRowOperation() EBoolean
		+getRoot() VisualElement
		+getFQName() EString
	}
	class Tabular {
		<<abstract>>
		+EBoolean countRows
		+CheckboxSelection checkboxSelection
		+EBoolean isInlineEditable
		+getColumnsOwner() TransferObjectType
		+unsortAll() void
		+getFiltersOwner() TransferObjectType
	}
	class TabularReferenceField {
		+EBoolean smallTable
		+EString representationComponent
		+EString buttonStyle
		+EIntegerObject rowsPerPage
		+EIntegerObject crudOperationsDisplayed
		+EIntegerObject transferOperationsDisplayed
		+EIntegerObject selectorRowsPerPage
		+EIntegerObject autocompleteRows
		+DialogSize selectorDialogSize
		+EIntegerObject actionColumnWidth
		+getColumnsOwner() TransferObjectType
		+isNavigation() EBoolean
		+isTable() EBoolean
		+isButton() EBoolean
		+isPerformable() EBoolean
		+isTag() EBoolean
		+isCard() EBoolean
		+getFiltersOwner() TransferObjectType
	}
	class TextField {
		+EString text
	}
	class TransferObjectForm {
		+DialogSize dialogSize
		+EBoolean autoOpenAfterCreate
		+EBoolean generateVisualPropertiesHook
		+EBoolean generateActionsHook
		+getRoot() VisualElement
		+getEffectiveLayout() Layout
		+getDisplayLabel() EString
	}
	class TransferObjectTable {
		+EBoolean masterDetail
		+EIntegerObject rowsPerPage
		+EIntegerObject crudOperationsDisplayed
		+EIntegerObject transferOperationsDisplayed
		+EIntegerObject selectorRowsPerPage
		+DialogSize selectorDialogSize
		+EString representationComponent
		+EBoolean generateVisualPropertiesHook
		+EBoolean generateActionsHook
		+EIntegerObject actionColumnWidth
		+getDisplayLabel() EString
		+getColumnsOwner() TransferObjectType
		+getRoot() VisualElement
		+includesFeature(Element element) EBoolean
		+isTable() EBoolean
		+isTag() EBoolean
		+isCard() EBoolean
		+getFiltersOwner() TransferObjectType
	}
	class TransferObjectType {
		+isMapped() EBoolean
		+getOperationReferenceByName(EString name) OperationReference
		+isAccesspoint() EBoolean
		+isAbstract() EBoolean
		+setMappedEntity(EntityType newMappedEntity) void
		+getMappedEntity() EntityType
		+getInheritedOperations() Operation[]
		+getVisibleInheritedOperations() Operation[]
		+getAllOperations() Operation[]
		+getAllFeatures() NamedElement[]
		+getVisibleInheritedOperationReferences() OperationReference[]
		+getMappableAttributes() DataFeature[]
		+getMappableRelations() RelationFeature[]
		+getMappableOperations() Operation[]
	}
	class TransferObjectView {
		+TitleFrom titleFrom
		+EBoolean openInDialog
		+DialogSize dialogSize
		+EBoolean autoCloseOnSave
		+EBoolean generateActionsHook
		+EBoolean generateVisualPropertiesHook
		+getRoot() VisualElement
		+getEffectiveLayout() Layout
		+getDisplayLabel() EString
	}
	class VisualElement {
		<<abstract>>
		+EString label
		+EString iconName
		+EBoolean customImplementation
		+EString subTheme
		+getRoot() VisualElement
		+includesFeature(Element element) EBoolean
		+getEffectiveLabel() EString
	}
	class Widget {
		<<abstract>>
		+EBoolean onBlur
	}
	Container <|-- Group
	Component <|-- Group
	FormElement <|-- Container
	Container *-- Component : components
	Container --> PerformableAction : performableActions
	FormElement <|-- Component
	Component --> DataFeature : hiddenBy
	Component --> DataFeature : enabledBy
	Component <|-- Widget
	Widget --> DataFeature : requiredBy
	Widget --> DataFeature : minValueBy
	Widget --> DataFeature : maxValueBy
	Widget <|-- DataField
	DataField --> DataFeatureReference : dataFeature
	Widget <|-- OperationForm
	PerformableAction <|-- OperationForm
	OperationForm --> DataFeature : confirmationCondition
	OperationForm --> Access : postCallAccessNavigation
	Tabular <|-- TransferObjectTable
	VisualElement <|-- TransferObjectTable
	VisualElement <|-- Column
	AbstractColumnReference <|-- Column
	Column *-- ColumnReference : columnReference
	Widget <|-- ReferenceField
	PerformableAction <|-- ReferenceField
	ReferenceField --> RelationFeatureReference : relationFeature
	Container <|-- TransferObjectView
	TransferObjectView --> DataFeature : titleAttribute
	TransferObjectView --> DataFeature : additionalMaskFeatures
	Container <|-- TransferObjectForm
	Column <|-- DataColumn
	DataColumn --> DataFeatureReference : dataFeature
	VisualElement <|-- Tabular
	Tabular *-- Column : columns
	Tabular --> DataFeature : additionalMaskFeatures
	Tabular *-- TableOperation : rowOperations
	Tabular *-- TableOperation : tableOperations
	Tabular *-- Filter : filters
	Component <|-- SwitchView
	SwitchView *-- Group : tabs
	Tabular <|-- TabularReferenceField
	ReferenceField <|-- TabularReferenceField
	NamedElement <|-- VisualElement
	VisualElement <|-- FormElement
	Widget <|-- TextField
	Widget <|-- ActionButton
	Widget <|-- Divider
	Widget <|-- Placeholder
	Widget <|-- Icon
	SwitchView <|-- TabBar
	SwitchView <|-- Stepper
	VisualElement <|-- MenuItem
	MenuItem --> MenuItemGroup : menuGroup
	MenuItem --> DataFeature : enabledBy
	MenuItem --> DataFeature : hiddenBy
	MenuItem <|-- MenuItemAccess
	MenuItemAccess --> Access : access
	AbstractColumnReference <|-- ColumnReference
	MenuItem <|-- MenuItemGroup
	MenuItemGroup --> MenuItem : menuItems
	Widget <|-- ActionGroup
	ActionGroup *-- OperationForm : actions
	PerformableAction --> Container : actionContainer
	VisualElement <|-- TableOperation
	TableOperation *-- OperationForm : operationForm
	TableOperation --> Operation : operation
	VisualElement <|-- Filter
	AbstractFilterReference <|-- Filter
	Filter *-- FilterReference : filterReference
	AbstractFilterReference <|-- FilterReference
	Filter <|-- DataFilter
	DataFilter --> DataFeatureReference : dataFeature
	MenuItem <|-- MenuItemOperation
	MenuItemOperation *-- OperationForm : operationForm
	MenuItemOperation --> Operation : targetOperation
	MenuItemOperation --> Access : targetAccess
	MenuItemOperation --> TransferObjectType : targetTransferObjectType
```

#### UI Components

- **TransferObjectForm**: Input form for creating/editing instances
- **TransferObjectTable**: Tabular display with columns, filters, sorting
- **TransferObjectView**: Read-only detail view
- **Container**: Layout container (horizontal/vertical)
- **DataField**: Field for primitive attributes (text, combo, checkbox, etc.)
- **TabularReferenceField**: Table for relations (master-detail)
- **OperationForm**: Button/form for executing operations
- **ActionGroup**: Group of related operations

#### Layout System

- **Layout**: HORIZONTAL, VERTICAL, DEFAULT
- **Horizontal**: LEFT, RIGHT, CENTER, SPACE_BETWEEN, SPACE_AROUND
- **Vertical**: TOP, BOTTOM, CENTER, SPACE_BETWEEN, SPACE_AROUND
- **Stretch**: NONE, HORIZONTAL, VERTICAL, BOTH

#### Widget Types

- **TextWidget**: TEXT (display) or INPUT (editable)
- **EnumWidget**: COMBO, RADIO, TOGGLE_BUTTONBAR
- **BooleanWidget**: CHECKBOX, COMBO

---

## Model Manipulation API

ESM provides a rich Java API for programmatic model manipulation.

### EsmUtils

Core utility class for model operations (see `EsmUtils.java`).

#### Namespace Operations

```java
// Get fully qualified name
String fqn = EsmUtils.getNamespaceElementFQName(element);
// Example: "com::example::entities::Customer"

// Get root model
Model model = EsmUtils.getModel(element);

// Separator constant
EsmUtils.NAMESPACE_SEPARATOR; // "::"
```

#### Type Hierarchy Operations

```java
// Get all super types (including indirect)
EList<Class> superTypes = EsmUtils.getAllSuperTypes(entityType);

// Get all attributes (own + inherited)
EList<DataFeature> allAttrs = EsmUtils.getAllDataMembers(entityType);

// Get all relations (own + inherited)
EList<RelationFeature> allRels = EsmUtils.getAllRelationFeatures(entityType);
```

#### Operation Queries

```java
// Get all operations (instance + static)
EList<Operation> allOps = EsmUtils.getAllOperations(transferObject);

// Get inherited operations
EList<Operation> inheritedOps = EsmUtils.getInheritedOperations(transferObject);

// Get visible inherited operations (enabled only)
EList<Operation> visibleOps = EsmUtils.getVisibleInheritedOperations(transferObject);
```

#### Mapping Utilities

```java
// Get mappable attributes for transfer object
EList<DataFeature> mappableAttrs = EsmUtils.getMappableAttributes(transferObject);

// Get mappable relations
EList<RelationFeature> mappableRels = EsmUtils.getMappableRelations(transferObject);

// Get mappable operations
EList<Operation> mappableOps = EsmUtils.getMappableOperations(transferObject);
```

#### Validation Helpers

```java
// Check if regex pattern is valid
boolean isRegex = EsmUtils.isRegex("^[A-Z].*$");

// Get unbound required features
EList<NamedElement> unbound = EsmUtils.getUnboundRequiredFeaturesOfMappingTarget(transfer);
```

---

### EsmClassOperations

Cached operations for `Class` instances with performance optimization (see `EsmClassOperations.java`).

#### Usage Pattern

```java
Class myClass = ...; // EntityType or TransferObjectType
EsmClassOperations ops = new EsmClassOperations(myClass);

// All methods are cached for performance
EList<DataFeature> allAttrs = ops.getAllAttributes();
EList<DataFeature> inheritedAttrs = ops.getInheritedAttributes();
EList<Class> superClasses = ops.getSuperClasses();
EList<Class> allSuperClasses = ops.getAllSuperClasses();
EList<Class> subClasses = ops.getSubClasses();
EList<Class> allSubClasses = ops.getAllSubClasses();
```

#### Inheritance Queries

```java
// Get immediate super classes
EList<Class> supers = ops.getSuperClasses();

// Get all super classes (transitive)
EList<Class> allSupers = ops.getAllSuperClasses();

// Get self + all super classes
EList<Class> selfAndSupers = ops.getSelfAndAllSuperClasses();

// Get immediate sub classes
EList<Class> subs = ops.getSubClasses();

// Get all sub classes (transitive)
EList<Class> allSubs = ops.getAllSubClasses();

// Get self + all sub classes
EList<Class> selfAndSubs = ops.getSelfAndAllSubClasses();
```

#### Attribute Operations

```java
// Get all attributes (own + inherited)
EList<DataFeature> allAttrs = ops.getAllAttributes();

// Get only inherited attributes
EList<DataFeature> inheritedAttrs = ops.getInheritedAttributes();

// Get attribute references (for inherited tracking)
EList<DataFeatureReference> allAttrRefs = ops.getAllAttributeReferences();
EList<DataFeatureReference> inheritedAttrRefs = ops.getAllInheritedAttributeReferences();
```

#### Relation Operations

```java
// Get all relations (own + inherited)
EList<RelationFeature> allRels = ops.getAllRelations();

// Get only inherited relations
EList<RelationFeature> inheritedRels = ops.getInheritedRelations();

// Get relation references (for inherited tracking)
EList<RelationFeatureReference> allRelRefs = ops.getAllRelationReferences();
EList<RelationFeatureReference> inheritedRelRefs = ops.getAllInheritedRelationReferences();
```

#### Caching Mechanism

`EsmClassOperations` uses a resource-scoped cache (`EsmModelCache`) to avoid redundant computations:

- Cache is shared across all operations on the same `ResourceSet`
- Automatic cache invalidation on model changes
- Significant performance improvement for large models

---

### Services (Designer API)

The `Services` class provides higher-level operations for the Sirius designer but can also be used for model manipulation (see `Services.java`).

#### Model Creation

```java
// Create actor in namespace
ActorType actor = Services.createActor(namespace);

// Create entity
EntityType entity = Services.createEntity(namespace);

// Create transfer object
TransferObjectType transfer = Services.createTransferObject(namespace);

// Create access from actor to transfer
Access access = Services.createAccess(actorType, transferObjectType);
```

#### Unique Name Generation

```java
// Get unique name starting with element's metaclass name
String uniqueName = Services.getUniqueName(namedElement);
// Example: "EntityType", "EntityType_1", "EntityType_2", etc.

// Get unique name with custom target
String uniqueName = Services.getUniqueName(namedElement, targetName);
```

#### Model Queries

```java
// Get root model
Model model = Services.getModel(element);

// Get all instances of a metaclass
UniqueEList<EObject> allEntities = Services.getAllInstancesOf(
    element, 
    StructurePackage.Literals.ENTITY_TYPE
);
```

#### Representation Management

```java
// Update transfer object representations (form, table, view)
Services.updateRepresentations(transferObjectType);

// Navigate to actor menu
Services.navigateToActorMenu(actorType);

// Navigate to specific tree
Services.navigateToClassTree(element);
Services.navigateToViewTree(element);
Services.navigateToFormTree(element);
Services.navigateToTableTree(element);
```

#### Color Theme Updates

```java
// Update actor theme colors
Services.updatePrimaryColor(actorType, "#1976d2");
Services.updateSecondaryColor(actorType, "#dc004e");
Services.updateTextPrimaryColor(actorType, "#ffffff");
Services.updateBackgroundColor(actorType, "#f5f5f5");
```

---

## Constraints and Validation

ESM includes over 200 validation constraints defined in Epsilon Validation Language (EVL) under `model/src/main/epsilon/validations/`.

### Validation Structure

```
validations/
├── esm.evl                    # Main entry point (imports all)
├── namespace/
│   ├── _importNamespace.evl
│   ├── model.evl
│   └── namedElement.evl
├── structure/
│   ├── _importStructure.evl
│   ├── class.evl
│   ├── entityType.evl
│   ├── transferObjectType.evl
│   ├── dataMember.evl
│   ├── relationFeature.evl
│   └── ...
├── operation/
├── type/
├── accesspoint/
├── measure/
└── ui/
```

### Key Constraint Categories

#### 1. Naming Constraints

```evl
// Named elements must be unique within container
constraint NamedElementIsUniqueInItsContainer {
    check: container's elements have unique names
    message: "Duplicate name found"
}
```

#### 2. Inheritance Constraints

```evl
// No recursive inheritance
constraint InheritanceIsNotRecursive {
    check: not getAllSuperTypes(self).contains(self)
    message: "Class has recursive inheritance"
}

// No duplicate inherited element names
constraint InheritingNamedElementsOfTheSameNameIsNotAllowed {
    check: inherited elements have unique names
    message: "Inheriting duplicate element names"
}
```

#### 3. Type Constraints

```evl
// Entity must have identifier
critique NonAbstractTypeHasNoIdentifier {
    guard: not self.abstract
    check: attributes.exists(a | a.identifier)
    message: "Entity should have identifier"
}

// Abstract types need concrete subclasses
constraint RequiredAbstractTypeHasNonAbstractSubType {
    guard: isAbstract() and isTargetOfRequiredRelation()
    check: getSubClasses().exists(c | not c.isAbstract())
    message: "Required abstract type must have concrete subclass"
}
```

#### 4. Mapping Constraints

```evl
// Entity must map to itself
constraint EntityTypeHasMapping {
    check: mapping.isDefined() and mapping.target == self
    message: "Entity must have self-mapping"
}

// Transfer mapping target must be entity
constraint TargetOfMappingMustBeEntityType {
    guard: mapping.isDefined()
    check: mapping.target.isKindOf(EntityType)
    message: "Transfer mapping must target entity"
}

// All required features must be bound
constraint AllRequiredFeaturesHaveBindingIfCreatable {
    guard: isUsedByCreateOperation()
    check: getUnboundRequiredFeaturesOfMappingTarget().isEmpty()
    message: "Creatable transfer must bind all required features"
}
```

#### 5. Operation Constraints

```evl
// Abstract operations require abstract type
constraint EntityTypeMustBeAbstractIfAnOperationIsAbstract {
    check: hasAbstractOperations() implies self.abstract
    message: "Type with abstract operations must be abstract"
}

// Inherited operations must have compatible parameters
constraint InheritedOperationParametersAreValid {
    check: inherited operations with same name have compatible parameters
    message: "Inherited operations must have same parameters"
}

// Multiple implementations require override
constraint NeedToOverrideMultipleOperationImplementations {
    check: operations with multiple inherited impls must be overridden
    message: "Must override operations with multiple implementations"
}
```

#### 6. UI Constraints

```evl
// Input types need form
constraint FormIsDefinedIfInputType {
    guard: isUiInputType(self)
    check: form.isDefined()
    message: "Input type must have form"
}

// Output types need table
constraint TableIsDefinedIfOutputType {
    guard: isUiOutputType(self)
    check: table.isDefined()
    message: "Output type must have table"
}
```

#### 7. Cardinality Constraints

```evl
// Required fields must have proper cardinality
constraint RequiredFeatureHasProperCardinality {
    check: required implies lower >= 1
    message: "Required feature must have lower >= 1"
}
```

### Constraint Severity Levels

- **Constraint**: Must be satisfied (error)
- **Critique**: Should be satisfied (warning)

### Validation Guards

Constraints use `guard` clauses to conditionally apply validation:

```evl
constraint Example {
    guard: self.satisfies("PrerequisiteConstraint")
    check: validation logic
    message: error message
}
```

---

## Usage Examples

### Example 1: Creating a Simple Domain Model

```java
// Get or create model
Model model = NamespaceFactory.eINSTANCE.createModel();
model.setName("MyApplication");
model.setVersion("1.0.0");

// Create package
Package pkg = NamespaceFactory.eINSTANCE.createPackage();
pkg.setName("entities");
model.getElements().add(pkg);

// Create entity type
EntityType customer = StructureFactory.eINSTANCE.createEntityType();
customer.setName("Customer");
customer.setAbstract(false);
pkg.getElements().add(customer);

// Create self-mapping for entity
Mapping mapping = StructureFactory.eINSTANCE.createMapping();
mapping.setTarget(customer);
customer.setMapping(mapping);

// Add identifier attribute
DataMember id = StructureFactory.eINSTANCE.createDataMember();
id.setName("id");
id.setIdentifier(true);
id.setRequired(true);
id.setDataType(/* NumericType instance */);
customer.getAttributes().add(id);

// Add name attribute
DataMember name = StructureFactory.eINSTANCE.createDataMember();
name.setName("name");
name.setRequired(true);
name.setDataType(/* StringType instance */);
customer.getAttributes().add(name);
```

### Example 2: Creating Transfer Object with Mapping

```java
// Create transfer object
TransferObjectType customerTO = StructureFactory.eINSTANCE.createTransferObjectType();
customerTO.setName("CustomerTO");
pkg.getElements().add(customerTO);

// Map to entity
Mapping toMapping = StructureFactory.eINSTANCE.createMapping();
toMapping.setTarget(customer);
customerTO.setMapping(toMapping);

// Add mapped attribute
DataMember mappedName = StructureFactory.eINSTANCE.createDataMember();
mappedName.setName("name");
mappedName.setMemberType(MemberType.MAPPED);
mappedName.setRequired(true);
mappedName.setDataType(/* StringType */);
mappedName.setBinding(name); // Bind to entity attribute
customerTO.getAttributes().add(mappedName);
```

### Example 3: Adding Relations

```java
// Create Order entity
EntityType order = StructureFactory.eINSTANCE.createEntityType();
order.setName("Order");
pkg.getElements().add(order);

// Create bidirectional relation: Customer <-> Order
TwoWayRelationMember customerOrders = StructureFactory.eINSTANCE.createTwoWayRelationMember();
customerOrders.setName("orders");
customerOrders.setTarget(order);
customerOrders.setLower(0);
customerOrders.setUpper(-1); // Unbounded
customerOrders.setRelationKind(RelationKind.COMPOSITION);
customerOrders.setPrimary(true);
customer.getRelations().add(customerOrders);

TwoWayRelationMember orderCustomer = StructureFactory.eINSTANCE.createTwoWayRelationMember();
orderCustomer.setName("customer");
orderCustomer.setTarget(customer);
orderCustomer.setLower(1);
orderCustomer.setUpper(1); // Required
orderCustomer.setRelationKind(RelationKind.COMPOSITION);
orderCustomer.setPrimary(false);
orderCustomer.setPartner(customerOrders);
customerOrders.setPartner(orderCustomer);
order.getRelations().add(orderCustomer);
```

### Example 4: Creating Operations

```java
// Create operation on transfer object
Operation createCustomer = OperationFactory.eINSTANCE.createOperation();
createCustomer.setName("createCustomer");
createCustomer.setOperationType(OperationType.STATIC);
createCustomer.setStateful(true);
customerTO.getOperations().add(createCustomer);

// Add input parameter
Parameter input = OperationFactory.eINSTANCE.createParameter();
input.setName("customerData");
input.setTarget(customerTO);
input.setLower(1);
input.setUpper(1);
createCustomer.getInput().add(input);

// Add output parameter
Parameter output = OperationFactory.eINSTANCE.createParameter();
output.setName("result");
output.setTarget(customerTO);
output.setLower(1);
output.setUpper(1);
createCustomer.getOutput().add(output);
```

### Example 5: Creating Actor with Access

```java
// Create actor
ActorType admin = AccesspointFactory.eINSTANCE.createActorType();
admin.setName("Admin");
admin.setKind(ActorKind.HUMAN);
admin.setManaged(true);
admin.setRealm("application");
pkg.getElements().add(admin);

// Create access to customer transfer
Access customerAccess = AccesspointFactory.eINSTANCE.createAccess();
customerAccess.setName("customerAccess");
customerAccess.setTarget(customerTO);
customerAccess.setAccessType(AccessType.ALL);
customerAccess.setCreateable(true);
customerAccess.setUpdateable(true);
customerAccess.setDeleteable(true);
admin.getAccesses().add(customerAccess);
```

### Example 6: Querying Model

```java
// Using EsmUtils
EList<Class> allSupers = EsmUtils.getAllSuperTypes(customer);
EList<DataFeature> allAttrs = EsmUtils.getAllDataMembers(customer);
String fqn = EsmUtils.getNamespaceElementFQName(customer);

// Using EsmClassOperations (cached)
EsmClassOperations ops = new EsmClassOperations(customer);
EList<Class> superClasses = ops.getAllSuperClasses();
EList<DataFeature> inheritedAttrs = ops.getInheritedAttributes();
EList<RelationFeature> allRelations = ops.getAllRelations();
```

### Example 7: Creating UI Components

```java
// Create form for transfer object
TransferObjectForm form = UiFactory.eINSTANCE.createTransferObjectForm();
form.setDialogSize(DialogSize.MD);
customerTO.setForm(form);

// Create container
Group container = UiFactory.eINSTANCE.createGroup();
container.setLabel("Customer Details");
container.setLayout(Layout.VERTICAL);
form.getComponents().add(container);

// Add data field for name
DataField nameField = UiFactory.eINSTANCE.createDataField();
nameField.setLabel("Customer Name");
nameField.setDataFeature(mappedName);
nameField.setRequired(true);
container.getComponents().add(nameField);

// Create table
TransferObjectTable table = UiFactory.eINSTANCE.createTransferObjectTable();
table.setRowsPerPage(10);
customerTO.setTable(table);

// Add column
DataColumn nameColumn = UiFactory.eINSTANCE.createDataColumn();
nameColumn.setLabel("Name");
nameColumn.setDataFeature(mappedName);
nameColumn.setVisible(true);
table.getColumns().add(nameColumn);
```

---

## Best Practices

### 1. Naming Conventions

- **Entities**: PascalCase singular nouns (e.g., `Customer`, `Order`)
- **Attributes**: camelCase (e.g., `firstName`, `createdAt`)
- **Relations**: camelCase plural for collections (e.g., `orders`, `items`)
- **Operations**: camelCase verbs (e.g., `createCustomer`, `calculateTotal`)
- **Packages**: lowercase with dots (e.g., `com.example.entities`)

### 2. Inheritance Design

- Keep inheritance hierarchies shallow (max 3-4 levels)
- Use abstract types for common behavior
- Avoid diamond inheritance problems
- Always check for recursive inheritance

### 3. Mapping Strategy

- Map transfer objects to single entities
- Use filters for subset access
- Bind all required entity attributes
- Consider read-only transfers for queries

### 4. Operation Design

- Use STATIC for factory/utility operations
- Use INSTANCE for entity behavior
- Keep operations focused (single responsibility)
- Define clear input/output contracts

### 5. UI Organization

- One form per transfer object
- One table per transfer object
- Group related fields in containers
- Use appropriate widget types
- Set sensible defaults for rowsPerPage, dialog sizes

### 6. Performance

- Use `EsmClassOperations` for repeated queries
- Leverage caching mechanisms
- Avoid deep navigation in expressions
- Index frequently queried attributes

### 7. Validation

- Run validation early and often
- Fix constraints before critiques
- Address guards in constraint dependencies
- Use meaningful validation messages

---

## Tooling and Integration

### Eclipse/Sirius Designer

The visual designer provides:

- **Class Diagrams**: Visualize entities, relations, inheritance
- **Actor Diagrams**: Model security and access control
- **UI Diagrams**: Design forms and tables
- **Tree Editors**: Hierarchical model navigation
- **Properties View**: Detailed element configuration

### Maven Build

```bash
# Build entire project
mvn clean install

# Build specific module
mvn clean install -f model/pom.xml

# Skip tests
mvn clean install -DskipTests

# Update target platform versions
mvn clean install -P update-target-versions -f targetdefinition/pom.xml
```

### Code Generation

ESM supports code generation via:

- **generator-engine**: Core transformation engine
- **generator-maven-plugin**: Maven integration
- **MWE2 Workflows**: Eclipse-based generation

```bash
# Generate from Maven
mvn hu.blackbelt.judo.meta:judo-esm-generator-maven-plugin:generate

# Generate in Eclipse
Right-click generateModel.mwe2 → Run As → MWE2 Workflow
```

### Validation Execution

```bash
# Validate model programmatically
EsmEpsilonValidator validator = new EsmEpsilonValidator();
Collection<EvlProblem> problems = validator.validate(model);
```

---

## Advanced Topics

### Custom Type Extensions

Define custom types by extending `CustomType`:

```java
CustomType phoneNumber = TypeFactory.eINSTANCE.createCustomType();
phoneNumber.setName("PhoneNumber");
// Add validation regex, etc.
```

### Expression Language

ESM supports expressions in:

- `DataExpression`: For calculated attributes
- `ReferenceExpression`: For filtered relations
- `LogicalExpression`: For constraints and conditions

Expressions are typically written in a scripting language (configured per model).

### Sequence Management

Auto-increment ID generation:

```java
EntitySequence seq = StructureFactory.eINSTANCE.createEntitySequence();
seq.setName("customerIdSeq");
seq.setInitialValue(1000);
seq.setIncrement(1);
entity.getSequences().add(seq);
```

### Annotations

Extend model with custom metadata:

```java
Annotation audit = NamespaceFactory.eINSTANCE.createAnnotation();
audit.setName("Auditable");
audit.getElements().add(customer);
customer.getAppliedAnnotations().add(audit);
```


---

## Appendix: Complete Package Diagrams

- [Namespace package](./diagrams/esm/namespace.mmd)

- [Structure package](./diagrams/esm/structure.mmd)

- [Type package](./diagrams/esm/type.mmd)

- [Operation package](./diagrams/esm/operation.mmd)

- [Access Point package](./diagrams/esm/accesspoint.mmd)

- [Measure package](./diagrams/esm/measure.mmd)

- [UI package](./diagrams/esm/ui.mmd)
