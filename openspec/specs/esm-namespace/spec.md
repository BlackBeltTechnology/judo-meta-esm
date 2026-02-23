# esm-namespace Specification

## Purpose
Defines the foundational namespace and naming infrastructure of the ESM metamodel. All named elements, packages, and the root model element derive from this package. It establishes containment hierarchies, naming rules, and annotation support that every other ESM package depends on.

## Architecture

```
Model (root)
├── annotations: Annotation [0..*]        (containment)
├── mimeTypes: MimeType [0..*]            (containment)
└── elements: NamespaceElement [0..*]     (containment)
    ├── Package
    │   └── elements: NamespaceElement [0..*]  (recursive containment)
    ├── EntityType, TransferObjectType, ActorType, ...
    ├── Measure, StaticNavigation, StaticData, ...
    └── NamespaceSequence
```

### Inheritance Hierarchy

```
Element (abstract)
├── NamedElement (abstract)
│   ├── NamespaceElement (abstract)    ── lives inside a Namespace
│   └── (also base for EnumerationMember, Unit, Operation, etc.)
└── Namespace (abstract)               ── can contain NamespaceElements
    ├── Model                          ── also a NamedElement
    └── Package                        ── also a NamespaceElement
```

Key design: `Model` and `Package` are both `Namespace` (can contain elements) AND `NamedElement` (have names). `Package` is also a `NamespaceElement` (can be contained in a Namespace), making packages recursively nestable.

## Requirements

### Requirement: Model as root container
The `Model` class SHALL be the root container of an ESM model instance. It extends both `Namespace` (can contain elements) and `NamedElement` (has a name).

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `name` | EString | 1..1 | - | Model name (inherited from NamedElement) |
| `documentation` | EString | 0..1 | - | Documentation text (inherited from NamedElement) |
| `metaVersion` | EString | 1..1 | `$VERSION_PLACEHOLDER$` | Metamodel version |
| `advanced` | EBoolean | 1..1 | `true` | Whether advanced mode is enabled |
| `version` | EString | 1..1 | `$MODEL_VERSION_PLACEHOLDER$` | Model version |

#### References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `elements` | NamespaceElement | yes | 0..* | Top-level model elements (inherited from Namespace) |
| `annotations` | Annotation | yes | 0..* | Model-level annotations |
| `mimeTypes` | MimeType | yes | 0..* | MIME type definitions |

#### Scenario: Only standalone models supported
- **GIVEN** a Model instance
- **THEN** only standalone model loading SHALL be supported (EVL: `StandaloneModelLoadedOnly`)

#### Scenario: At least one actor should be defined
- **GIVEN** a Model instance
- **THEN** the model SHOULD have at least one ActorType defined (EVL critique: `AtLeastOneActorIsDefined`)

### Requirement: Package as namespace container
The `Package` class SHALL serve as a nestable organizational container within a Model. It extends both `Namespace` (can contain elements) and `NamespaceElement` (can be contained).

#### Scenario: Packages can nest recursively
- **GIVEN** a Package P1
- **WHEN** a Package P2 is added to P1's elements
- **THEN** P2 SHALL be contained within P1
- **AND** P2 can itself contain further packages and elements

### Requirement: NamedElement naming rules
All elements extending `NamedElement` SHALL comply with the following naming constraints. These are enforced as EVL constraints.

#### Scenario: Name must not be empty
- **GIVEN** any NamedElement
- **THEN** its `name` attribute SHALL contain at least one character (EVL: `ElementNameNotEmpty`)

#### Scenario: Name must contain valid characters
- **GIVEN** any NamedElement
- **THEN** `name` SHALL contain only letters, digits, and underscores (EVL: `NamedElementNameContainsValidCharacters`)

#### Scenario: Name must start with a letter
- **GIVEN** any NamedElement
- **THEN** `name` SHALL begin with a letter (EVL: `NamedElementNameFirstCharacterMustBeALetter`)

#### Scenario: Name must not end with underscore
- **GIVEN** any NamedElement
- **THEN** `name` SHALL end with a letter or digit (EVL: `NamedElementNameLastCharacterCannotBeUnderscore`)

#### Scenario: Name must not contain consecutive underscores
- **GIVEN** any NamedElement
- **THEN** `name` SHALL NOT contain two consecutive underscores (EVL: `NamedElementNameCannotContainSubsequentUnderscores`)

#### Scenario: Name must be unique in container
- **GIVEN** any NamedElement
- **THEN** its `name` SHALL be unique among all NamedElements in the same container (EVL: `NamedElementIsUniqueInItsContainer`)

#### Scenario: NamedElement must have a container
- **GIVEN** any NamedElement
- **THEN** it SHALL have a non-null container (EVL: `NamedElementHasContainer`)

### Requirement: Fully Qualified Names
The system SHALL resolve fully qualified names (FQNames) for `NamespaceElement` instances by traversing the containment hierarchy from the element to the root Model, joining names with the `::` separator.

#### Scenario: Top-level element FQName
- **GIVEN** a TransferObjectType named "Order" directly in a Model
- **THEN** its FQName SHALL be `"Order"`

#### Scenario: Nested element FQName
- **GIVEN** a TransferObjectType named "Order" in Package "sales" in Package "com"
- **THEN** its FQName SHALL be `"com::sales::Order"`

### Requirement: Annotation support
The `Annotation` class SHALL provide a tagging mechanism for model elements. Annotations are contained by the Model and referenced by NamedElements via a bidirectional association.

#### Attributes
| Attribute | Type | Multiplicity | Description |
|-----------|------|--------------|-------------|
| `name` | EString | 1..1 | Annotation name |
| `className` | EString | 0..1 | Associated class name |

#### References
| Reference | Target | Containment | Multiplicity | eOpposite | Description |
|-----------|--------|-------------|--------------|-----------|-------------|
| `elements` | NamedElement | no | 0..* | `appliedAnnotations` | Elements tagged with this annotation |

NamedElement has the inverse:
| Reference | Target | Containment | Multiplicity | eOpposite | Description |
|-----------|--------|-------------|--------------|-----------|-------------|
| `appliedAnnotations` | Annotation | no | 0..* | `elements` | Annotations applied to this element |

### Requirement: MIME type definitions
The `MimeType` class SHALL define MIME types available to the model (used by BinaryType attributes).

#### Attributes
| Attribute | Type | Multiplicity | Description |
|-----------|------|--------------|-------------|
| `type` | EString | 1..1 | MIME major type (e.g., "image") |
| `subType` | EString | 1..1 | MIME subtype (e.g., "png") |
