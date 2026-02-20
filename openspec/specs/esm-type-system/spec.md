# esm-type-system Specification

## Purpose
Defines the primitive type system of the ESM metamodel — the leaf data types that attributes and parameters are typed with. This includes string, numeric, boolean, temporal, binary, enumeration, password, XML, and custom types, plus the cardinality abstraction used by relations and parameters.

## Architecture

```
Type (abstract, NamespaceElement)
└── DataType (abstract)
    └── Primitive (abstract)
        ├── FlatPrimitiveType (abstract)
        │   ├── StringType        maxLength, regExp
        │   ├── NumericType       precision, scale
        │   ├── BooleanType       (no extra attributes)
        │   ├── PasswordType      (no extra attributes)
        │   ├── DateType          (no extra attributes)
        │   ├── TimestampType     baseUnit (DurationType)
        │   ├── TimeType          baseUnit (DurationType)
        │   ├── BinaryType        maxFileSize, mimeTypes
        │   ├── XMLType           xmlNamespace, xmlElement
        │   └── CustomType        (no extra attributes)
        └── EnumerationType       members: EnumerationMember [1..*]
```

### Relationship to Other Packages
- `PrimitiveTypedElement` (structure package) has `dataType → Primitive` — this is how attributes get their type
- `MeasuredType` (measure package) extends `NumericType` — measured types ARE numeric types with units
- `TimestampType.baseUnit` and `TimeType.baseUnit` reference `DurationType` from the measure package
- `BinaryType.mimeTypes` references `MimeType` from the namespace package

## Requirements

### Requirement: Type hierarchy
All types SHALL extend `NamespaceElement` (they live in packages). The hierarchy `Type → DataType → Primitive → FlatPrimitiveType` provides progressive specialization. `FlatPrimitiveType` represents types that map directly to a single storage value, while `EnumerationType` maps to a finite set of named values.

### Requirement: Cardinality
The `Cardinality` abstract class SHALL define multiplicity bounds used by `ReferenceTypedElement` (relations, parameters, access points).

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `lower` | EInt | 1..1 | 0 | Minimum multiplicity |
| `upper` | EInt | 1..1 | -1 | Maximum multiplicity (-1 = unbounded) |

#### Scenario: Lower bound must be non-negative
- **GIVEN** any element with Cardinality
- **THEN** `lower` SHALL be >= 0 (EVL: `CardinalityLowerIsGreaterThanOrEqualToZero`)

#### Scenario: Lower must not exceed upper
- **GIVEN** any element with Cardinality
- **THEN** `lower` SHALL be <= `upper` (when upper != -1) (EVL: `LowerMustBeLessOrEqualToUpper`)

#### Scenario: Upper bound must be positive or unbounded
- **GIVEN** any element with Cardinality
- **THEN** `upper` SHALL be > 0 or equal to -1 (unbounded) (EVL: `CardinalityUpperIsAtLeastOne`)

### Requirement: StringType
The `StringType` class SHALL represent textual values with optional length and pattern constraints.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `maxLength` | EInt | 1..1 | - | Maximum string length |
| `regExp` | RegExp | 0..1 | - | Optional regular expression pattern |

#### Scenario: MaxLength must be positive
- **GIVEN** a StringType
- **THEN** `maxLength` SHALL be > 0 (EVL: `ValidMaxLength`)

#### Scenario: MaxLength should not be excessively large
- **GIVEN** a StringType
- **THEN** `maxLength` SHOULD be <= 4000 (EVL critique: `MaxLengthIsNotTooLarge`)

#### Scenario: RegExp must be valid
- **GIVEN** a StringType with a non-null `regExp`
- **THEN** the value SHALL be a valid Java regular expression (EVL: `ValidRegex`)

### Requirement: NumericType
The `NumericType` class SHALL represent numeric values with precision and scale.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `precision` | EInt | 1..1 | - | Total number of significant digits |
| `scale` | EInt | 1..1 | - | Number of digits after the decimal point |

#### Scenario: Scale must be non-negative
- **GIVEN** a NumericType
- **THEN** `scale` SHALL be >= 0 (EVL: `ValidScale`)

#### Scenario: Scale must be less than precision
- **GIVEN** a NumericType
- **THEN** `scale` SHALL be < `precision` (EVL: `ScaleIsLowerThanPrecision`)

### Requirement: BooleanType
The `BooleanType` class SHALL represent boolean (true/false) values. It has no additional attributes beyond those inherited from `FlatPrimitiveType`.

### Requirement: DateType
The `DateType` class SHALL represent calendar date values (no time component). It has no additional attributes.

### Requirement: TimestampType
The `TimestampType` class SHALL represent date+time values with a configurable base temporal unit.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `baseUnit` | DurationType | 1..1 | `second` | Base temporal resolution |

#### Scenario: Base unit must be valid
- **GIVEN** a TimestampType
- **THEN** `baseUnit` SHALL be a valid DurationType value from microsecond to day (EVL: `TimeStampBaseUnitIsValid`)

### Requirement: TimeType
The `TimeType` class SHALL represent time-of-day values with a configurable base temporal unit.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `baseUnit` | DurationType | 1..1 | `second` | Base temporal resolution |

#### Scenario: Base unit must be valid
- **GIVEN** a TimeType
- **THEN** `baseUnit` SHALL be a valid DurationType value from microsecond to second (EVL: `TimeBaseUnitIsValid`)

### Requirement: PasswordType
The `PasswordType` class SHALL represent password values. It has no additional attributes. Password fields receive special treatment in UI generation (masked input).

### Requirement: BinaryType
The `BinaryType` class SHALL represent binary data (files, images) with size limits and allowed MIME types.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `maxFileSize` | ELong | 1..1 | 0 | Maximum file size in bytes (0 = unlimited) |

#### References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `mimeTypes` | MimeType | no | 1..* | Allowed MIME types |

### Requirement: XMLType
The `XMLType` class SHALL represent XML content with namespace and element constraints.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `xmlNamespace` | XmlNamespace | 1..1 | - | XML namespace URI |
| `xmlElement` | XmlElement | 1..1 | - | XML root element name |

### Requirement: CustomType
The `CustomType` class SHALL represent user-defined types with custom serialization. It has no additional attributes beyond FlatPrimitiveType.

### Requirement: EnumerationType
The `EnumerationType` class SHALL represent a type with a fixed set of named values (enum literals). Unlike FlatPrimitiveType subtypes, it extends `Primitive` directly.

#### References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `members` | EnumerationMember | yes | 1..* | The enumeration literals |

#### Scenario: Enumerations should have at least two members
- **GIVEN** an EnumerationType
- **THEN** it SHOULD have more than one member (EVL critique: `EnumerationContainsAtLeastTwoMembers`)

### Requirement: EnumerationMember
The `EnumerationMember` class SHALL represent a single named value within an EnumerationType.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `name` | EString | 1..1 | - | Member name (inherited) |
| `ordinal` | EInt | 1..1 | - | Numeric value of this member |

#### Scenario: Ordinal values must be unique
- **GIVEN** an EnumerationType with multiple members
- **THEN** each member's `ordinal` SHALL be unique within the enumeration (EVL: `EnumerationMemberValueIsUnique`)

### Requirement: Default icon mapping for data types
The system SHALL provide default icon name mappings for each data type, used in designer UI to visually distinguish field types.

| DataType | Default Icon |
|----------|-------------|
| StringType | text icon |
| NumericType | numeric icon |
| BooleanType | boolean icon |
| DateType | date icon |
| TimestampType | timestamp icon |
| TimeType | time icon |
| PasswordType | password icon |
| EnumerationType | enumeration icon |
| BinaryType | binary icon |
