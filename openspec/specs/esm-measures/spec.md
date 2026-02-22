# esm-measures Specification

## Purpose
Defines the measurement system for the ESM metamodel — measures, units, duration types, and measured numeric types. This package enables modeling of quantities with physical units (e.g., weight in kg, duration in seconds) and unit conversions within the type system.

## Architecture

```
Measure (NamespaceElement)
├── units: Unit [0..*]                    (containment)
│   └── DurationUnit                      (specialized for temporal units)
└── terms: MeasureDefinitionTerm [0..*]   (containment, for derived measures)
    └── unit → Unit                       (reference to a unit from another measure)

MeasuredType (extends NumericType)
└── storeUnit → Unit                      (reference to storage unit)
```

### Relationship to Type System
`MeasuredType` extends `NumericType` (from the type package), adding a `storeUnit` reference. This means measured types inherit precision and scale from NumericType while adding unit semantics.

### Derived Measures
Measures can be derived from other measures via `MeasureDefinitionTerm`, which references a unit from another measure with an exponent (e.g., speed = distance / time).

## Requirements

### Requirement: Measure definition
The `Measure` class SHALL define a named measurement concept (e.g., "Mass", "Length", "Duration") that contains units and optionally definition terms.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `name` | EString | 1..1 | - | Measure name (inherited) |
| `symbol` | EString | 0..1 | - | Measure symbol |

#### References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `units` | Unit | yes | 0..* | Units belonging to this measure |
| `terms` | MeasureDefinitionTerm | yes | 0..* | Terms for derived measures |

#### Scenario: Measure names should be unique
- **GIVEN** two Measures in the same model
- **THEN** their names SHOULD be unique globally (EVL critique: `MeasureNameIsUnique`)

#### Scenario: Measure symbols must be unique
- **GIVEN** two Measures in the same model with non-null symbols
- **THEN** their symbols SHALL be unique (EVL: `MeasureSymbolIsUnique`)

#### Scenario: Base unit should be defined
- **GIVEN** a Measure
- **THEN** it SHOULD have at least one unit defined as the base unit (EVL critique: `BaseUnitShouldBeDefined`)

#### Scenario: No circular derived measures
- **GIVEN** a Measure with definition terms
- **THEN** the term chain SHALL NOT be recursive (EVL: `NoCircularReferencesOfMeasureWithTerms`)

### Requirement: Unit definition
The `Unit` class SHALL define a named unit within a measure, with a conversion rate relative to a base unit.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `name` | EString | 1..1 | - | Unit name (inherited) |
| `rateDividend` | EDouble | 1..1 | 1.0 | Conversion rate dividend |
| `rateDivisor` | EDouble | 1..1 | 1.0 | Conversion rate divisor |
| `symbol` | EString | 0..1 | - | Unit symbol |

The conversion formula: `value_in_base = value_in_unit * (rateDividend / rateDivisor)`

#### Scenario: Unit names should be globally unique
- **GIVEN** two Units anywhere in the model
- **THEN** their names SHOULD be unique (EVL critique: `UnitNameIsUnique`)

#### Scenario: Unit symbols should be globally unique
- **GIVEN** two Units anywhere in the model with non-null symbols
- **THEN** their symbols SHOULD be unique (EVL critique: `UnitSymbolIsUnique`)

#### Scenario: Unit symbols must be unique within measure
- **GIVEN** two Units in the same Measure
- **THEN** their symbols SHALL be unique (EVL: `UnitSymbolIsUniqueInMeasure`)

### Requirement: Duration units
The `DurationUnit` class SHALL specialize `Unit` for temporal durations, adding a `unitType` attribute mapping to the `DurationType` enum.

#### DurationType enum values
`nanosecond`, `microsecond`, `millisecond`, `second`, `minute`, `hour`, `day`, `week`

#### Scenario: Duration unit rates must be valid
- **GIVEN** a DurationUnit of any type
- **THEN** its rateDividend/rateDivisor SHALL be consistent with the temporal hierarchy
- **AND** the rate SHALL correctly express conversion to smaller units (EVL: `*RateIsValid` constraints for each duration type)

### Requirement: Measure definition terms
The `MeasureDefinitionTerm` class SHALL enable defining derived measures as products/quotients of other measures' units.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `exponent` | EInt | 1..1 | 1 | Exponent for the unit (positive = multiply, negative = divide) |

#### References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `unit` | Unit | no | 1..1 | Reference to a unit from another measure |

### Requirement: Measured type
The `MeasuredType` class SHALL extend `NumericType` with unit semantics, linking a numeric type to a storage unit.

#### References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `storeUnit` | Unit | no | 1..1 | The unit used for storage |

#### Scenario: Scale must be valid
- **GIVEN** a MeasuredType
- **THEN** its scale SHALL be greater than 0 (EVL: `ValidScale`)

### Requirement: Duration type references in temporal types
The `DurationType` enum is also used by `TimestampType.baseUnit` and `TimeType.baseUnit` (in the type package) to define the base temporal resolution of those types.
