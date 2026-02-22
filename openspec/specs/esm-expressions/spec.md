# esm-expressions Specification

## Purpose
Defines the expression and script types used throughout the ESM metamodel. These are string-typed values (not structured ASTs) that carry domain-specific expressions for computed fields, filters, access control, and operation implementations.

## Architecture

The `expression` and `script` packages define EDataTypes (not EClasses). They are simple string wrappers that provide semantic typing — distinguishing a "data expression" from a "reference expression" from a "logical expression" at the metamodel level.

```
expression package
├── DataExpression        (java.lang.String)
├── ReferenceExpression   (java.lang.String)
└── LogicalExpression     (java.lang.String)

script package
└── Script                (java.lang.String)
```

## Requirements

### Requirement: Expression types
The expression package SHALL define three EDataType aliases for `java.lang.String`, each representing a semantically distinct expression category.

| EDataType | Semantic Meaning | Used By |
|-----------|------------------|---------|
| `DataExpression` | Expression that resolves to a primitive value | `DataFeature.defaultExpression`, `DataMember.getterExpression`, `StaticData.getterExpression` |
| `ReferenceExpression` | Expression that resolves to an entity/transfer object reference | `RelationFeature.defaultExpression`, `RelationFeature.rangeExpression`, `OneWayRelationMember.getterExpression`, `StaticNavigation.getterExpression`, `Access.getterExpression`, `Parameter.rangeExpression` |
| `LogicalExpression` | Expression that resolves to a boolean value | `Mapping.filter`, `InvariantConstraint.expression`, `ActorType.isActiveExpression` |

### Requirement: Script type
The script package SHALL define one EDataType alias for `java.lang.String` representing executable script content.

| EDataType | Semantic Meaning | Used By |
|-----------|------------------|---------|
| `Script` | Implementation body for an operation | `Operation.body` |

### Requirement: Expression usage patterns
Expressions appear in three main contexts across the metamodel:

#### Scenario: Computed value expressions
- **GIVEN** a DataMember with `memberType = DERIVED`
- **THEN** its `getterExpression` (DataExpression) SHALL define how the value is computed
- **AND** a `defaultExpression` (DataExpression) MAY define the initial value

#### Scenario: Navigation expressions
- **GIVEN** a OneWayRelationMember with `memberType = DERIVED`
- **THEN** its `getterExpression` (ReferenceExpression) SHALL define how the target is resolved
- **AND** a `rangeExpression` (ReferenceExpression) MAY constrain the selectable targets

#### Scenario: Filter and guard expressions
- **GIVEN** a Mapping on a TransferObjectType
- **THEN** its `filter` (LogicalExpression) MAY restrict which entity instances are visible
- **GIVEN** an InvariantConstraint on an EntityType
- **THEN** its `expression` (LogicalExpression) SHALL define the boolean invariant to enforce

#### Scenario: Operation body
- **GIVEN** an Operation with `customImplementation = false`
- **THEN** its `body` (Script) SHALL contain the implementation logic
