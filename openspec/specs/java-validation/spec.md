# java-validation Specification

## Purpose
TBD - created by archiving change add-java-validation-framework. Update Purpose after archive.
## Requirements
### Requirement: Annotation-Based Validation Rules

The system SHALL provide annotations to define validation rules on Java methods that return functional interfaces.

The annotations SHALL include:
- `@ValidationContext(EClass)` - Class-level annotation binding validators to EMF EClass types
- `@Constraint(name, message)` - Method-level annotation for error-severity rules
- `@Critique(name, message)` - Method-level annotation for warning-severity rules
- `@Guard(method)` - Method-level annotation referencing a guard predicate method
- `@Satisfies(constraints)` - Method-level annotation declaring dependencies on other constraints
- `@PreValidation` - Method-level annotation for pre-validation hooks
- `@PostValidation` - Method-level annotation for post-validation hooks

#### Scenario: Define constraint with annotation
- **WHEN** a method is annotated with `@Constraint(name = "EntityTypeHasMapping", message = "...")`
- **AND** the method returns a `ValidationRule` functional interface
- **THEN** the rule is registered as an error-level constraint

#### Scenario: Define critique with annotation
- **WHEN** a method is annotated with `@Critique(name = "EntityTypeNamesAreUnique", message = "...")`
- **AND** the method returns a `ValidationRule` functional interface
- **THEN** the rule is registered as a warning-level critique

#### Scenario: Guard condition prevents evaluation
- **WHEN** a constraint has `@Guard(method = "hasContainer")`
- **AND** the guard method returns `false` for an element
- **THEN** the constraint is skipped for that element

---

### Requirement: Guard with Multiple Satisfies and Cross-Object Dependencies

The system SHALL support guards that:
- Contain multiple `satisfies()` calls combined with logical operators (AND/OR)
- Invoke `satisfies()` on objects other than the current element (self)
- Check constraints on collections of related objects (e.g., supertypes, relation targets)

The `ValidationContext` SHALL provide:
- `satisfies(String constraintName)` - Check constraint on current element
- `satisfies(EObject element, String constraintName)` - Check constraint on any element
- `allSatisfy(Collection<EObject> elements, String constraintName)` - Check constraint on all elements in collection

#### Scenario: Guard with multiple satisfies on self
- **WHEN** a guard checks `ctx.satisfies("ConstraintA") && ctx.satisfies("ConstraintB") && ctx.satisfies("ConstraintC")`
- **AND** all three constraints pass for the current element
- **THEN** the guard returns true and the constraint is evaluated

#### Scenario: Guard with multiple satisfies where one fails
- **WHEN** a guard checks `ctx.satisfies("ConstraintA") && ctx.satisfies("ConstraintB")`
- **AND** ConstraintA passes but ConstraintB fails for the current element
- **THEN** the guard returns false and the constraint is skipped

#### Scenario: Satisfies on related objects (supertypes)
- **WHEN** a guard checks `ctx.satisfies("InheritanceIsNotRecursive") && ctx.allSatisfy(supertypes, "SomeConstraint")`
- **AND** supertypes is a collection of the element's parent types
- **THEN** the constraint "SomeConstraint" is evaluated on each supertype
- **AND** the guard returns true only if all supertypes satisfy the constraint

#### Scenario: Satisfies on collection of related objects
- **WHEN** a guard iterates over related objects like `relationFeatures.stream().allMatch(r -> ctx.satisfies(r, "BindingIsSetIfMapped"))`
- **THEN** the constraint is checked on each related object
- **AND** results are cached per (element, constraintName) pair

#### Scenario: Cross-object satisfies result caching
- **WHEN** `ctx.satisfies(elementA, "ConstraintX")` is called multiple times
- **THEN** the constraint is only evaluated once for elementA
- **AND** subsequent calls return the cached result

---

### Requirement: Functional Interface for Validation Logic

The system SHALL provide functional interfaces for validation rules and guards.

```java
@FunctionalInterface
public interface ValidationRule {
    ValidationResult validate(EObject element, ValidationContext ctx);
}

@FunctionalInterface
public interface Guard {
    boolean evaluate(EObject element, ValidationContext ctx);
}
```

#### Scenario: Lambda-based validation rule
- **WHEN** a validation method returns a lambda `(element, ctx) -> { ... }`
- **THEN** the lambda is invoked with the current element and context

#### Scenario: Method reference guard
- **WHEN** a guard references a method via `@Guard(method = "isMapped")`
- **THEN** the referenced method is invoked to determine if the constraint should run

---

### Requirement: Validation Result Model

The system SHALL provide an immutable `ValidationResult` class containing:
- `passed` - Boolean indicating if validation passed
- `constraintName` - Name of the constraint/critique
- `message` - Interpolated error/warning message
- `severity` - ERROR or WARNING enum value
- `context` - Reference to the validated EObject

#### Scenario: Validation passes
- **WHEN** a validation rule returns `ValidationResult.pass()`
- **THEN** no error or warning is recorded for that element

#### Scenario: Validation fails with message
- **WHEN** a validation rule returns `ValidationResult.fail("Entity {name} is invalid")`
- **THEN** an error is recorded with the interpolated message

---

### Requirement: Validation Registry with Classpath Scanning

The system SHALL provide a `ValidationRegistry` that:
- Scans specified packages for classes annotated with `@ValidationContext`
- Registers all constraint and critique methods
- Provides lookup by EClass type including inheritance hierarchy

#### Scenario: Scan packages for validators
- **WHEN** `registry.scan("hu.blackbelt.judo.meta.esm.validation.rules")` is called
- **THEN** all classes with `@ValidationContext` annotation are discovered and registered

#### Scenario: Lookup validators by EClass
- **WHEN** `registry.getValidatorsFor(EsmPackage.Literals.ENTITY_TYPE)` is called
- **THEN** validators for EntityType and its supertypes (NamedElement, etc.) are returned

---

### Requirement: Parallel Validation Executor

The system SHALL provide a `ValidationExecutor` that:
- Processes model elements in parallel using a thread pool
- Handles `@Satisfies` dependencies through phased execution
- Caches results for `satisfies()` lookups within a validation run

#### Scenario: Parallel element processing
- **WHEN** a model with 100 EntityType elements is validated
- **THEN** multiple elements are validated concurrently

#### Scenario: Satisfies dependency resolution
- **WHEN** constraint B has `@Satisfies("ConstraintA")`
- **AND** constraint A has not yet been evaluated for the element
- **THEN** constraint A is evaluated first, result cached, then constraint B runs

#### Scenario: Circular dependency detection
- **WHEN** constraint A satisfies B and constraint B satisfies A
- **THEN** a validation error is raised indicating circular dependency

---

### Requirement: Pre/Post Validation Hooks

The system SHALL support `@PreValidation` and `@PostValidation` hooks for setup and teardown.

#### Scenario: Pre-validation hook initializes context
- **WHEN** validation starts
- **THEN** methods annotated with `@PreValidation` are invoked before any constraints

#### Scenario: Post-validation hook performs cleanup
- **WHEN** validation completes
- **THEN** methods annotated with `@PostValidation` are invoked after all constraints

---

### Requirement: EsmValidator Entry Point

The system SHALL provide `EsmValidator` as the main entry point compatible with test patterns.

```java
public class EsmValidator {
    public static void validateEsm(Logger log, EsmModel esmModel);
    public static void validateEsm(Logger log, EsmModel esmModel, 
                                   Collection<String> expectedErrors,
                                   Collection<String> expectedWarnings);
}
```

#### Scenario: Validate model and report errors
- **WHEN** `EsmValidator.validateEsm(log, model)` is called
- **THEN** all registered validators are executed against model elements
- **AND** errors and warnings are logged

#### Scenario: Test with expected errors
- **WHEN** `validateEsm(log, model, expectedErrors, expectedWarnings)` is called
- **AND** actual errors/warnings match expected
- **THEN** validation completes successfully

#### Scenario: Test with unexpected errors
- **WHEN** `validateEsm(log, model, expectedErrors, expectedWarnings)` is called
- **AND** actual errors differ from expected
- **THEN** an exception is thrown with details of mismatches

---

### Requirement: Message Interpolation

The system SHALL support placeholder interpolation in validation messages.

Supported placeholders:
- `{name}` - Element name
- `{element.property}` - Property access on element
- `{container.name}` - Container's name

#### Scenario: Interpolate element name
- **WHEN** message is `"Entity type: {name} must have mapping"`
- **AND** element name is `"Customer"`
- **THEN** result message is `"Entity type: Customer must have mapping"`

---

### Requirement: EOL-Style Cached Extension Methods

The system SHALL support defining extension methods for EClass types with optional caching, similar to EOL's `@cached` operations.

The system SHALL provide:
- `@ExtensionMethod(EClass)` - Class-level annotation binding extension methods to an EClass type
- `@Cached` - Method-level annotation enabling result caching

The cache key SHALL be computed from:
- **EObject arguments**: Use XMI ID as key (stable across references)
- **Primitive arguments**: Use the value directly (String, Number, Boolean, Enum)
- **Collection arguments**: Create ordered list of key parts from elements
- **Map arguments**: Sort by key, then process entries as key-value pairs

#### Scenario: Define cached extension method
- **WHEN** a method is annotated with `@Cached` in an `@ExtensionMethod` class
- **AND** the method takes an EObject as first parameter (self)
- **THEN** the method result is cached based on the target object and arguments

#### Scenario: Cache hit on same EObject
- **WHEN** `getAllSuperTypes(entityA)` is called
- **AND** `getAllSuperTypes(entityA)` is called again with the same entityA
- **THEN** the second call returns the cached result without re-executing the method

#### Scenario: Cache miss on different EObject
- **WHEN** `getAllSuperTypes(entityA)` is called
- **AND** `getAllSuperTypes(entityB)` is called with a different entity
- **THEN** both calls execute the method and cache results separately

#### Scenario: Cache key with EObject argument uses XMI ID
- **WHEN** `findRelationsTo(entityA, targetEntity)` is called
- **THEN** the cache key includes `[xmiId(entityA), "findRelationsTo", xmiId(targetEntity)]`
- **AND** cache lookup uses XMI IDs, not object identity

#### Scenario: Cache key with primitive argument
- **WHEN** `getAllDataMembers(entityA, MemberType.STORED)` is called
- **THEN** the cache key includes `[xmiId(entityA), "getAllDataMembers", STORED]`
- **AND** different MemberType values produce different cache keys

#### Scenario: Cache key with Collection argument
- **WHEN** `filterByTypes(entityA, [type1, type2])` is called
- **THEN** the cache key includes `[xmiId(entityA), "filterByTypes", [xmiId(type1), xmiId(type2)]]`
- **AND** collection elements are processed in order

#### Scenario: Cache key with Map argument
- **WHEN** `lookup(entityA, {"key1": value1, "key2": value2})` is called
- **THEN** the cache key includes sorted entries `[xmiId(entityA), "lookup", [["key1", value1], ["key2", value2]]]`
- **AND** map entries are sorted by key for deterministic cache hits

#### Scenario: Cache cleared after validation run
- **WHEN** a validation run completes
- **THEN** the extension method cache is cleared
- **AND** subsequent validation runs start with empty cache

#### Scenario: Call extension method from validation rule
- **WHEN** a validation rule calls `ctx.call(element, "getAllSuperTypes")`
- **THEN** the extension method registry resolves and invokes the method
- **AND** caching is applied if the method has `@Cached` annotation

#### Scenario: Non-cached extension method
- **WHEN** a method in `@ExtensionMethod` class does NOT have `@Cached` annotation
- **THEN** the method is executed on every call without caching

---

### Requirement: Java Lambda and Stream API for EOL-Style Processing

The system SHALL use Java Stream API and lambda expressions to translate EOL/EVL collection operations, providing a functional programming style that matches Epsilon's approach.

The system SHALL provide an `EolStyleCollections` utility class with methods matching EOL semantics:
- `select(collection, predicate)` - Filter elements matching predicate
- `reject(collection, predicate)` - Filter elements NOT matching predicate
- `collect(collection, mapper)` - Transform elements
- `forAll(collection, predicate)` - Check if all match
- `exists(collection, predicate)` - Check if any match
- `one(collection, predicate)` - Check if exactly one matches
- `flatten(collections)` - Flatten nested collections
- `including(collection, element)` - Add single element
- `excluding(collection, element)` - Remove single element
- `includingAll(collection, other)` - Merge collections
- `excludingAll(collection, other)` - Remove all from other collection

#### Scenario: EOL select translates to Stream filter
- **WHEN** EOL code is `self.getAttributes().select(a | a.memberType == STORED)`
- **THEN** Java equivalent is `self.getAttributes().stream().filter(a -> a.getMemberType() == MemberType.STORED).collect(toList())`

#### Scenario: EOL collect translates to Stream map
- **WHEN** EOL code is `self.getRelations().collect(r | r.target)`
- **THEN** Java equivalent is `self.getRelations().stream().map(Relation::getTarget).collect(toList())`

#### Scenario: EOL forAll translates to Stream allMatch
- **WHEN** EOL code is `supertypes.forAll(s | s.satisfies("ConstraintX"))`
- **THEN** Java equivalent is `supertypes.stream().allMatch(s -> ctx.satisfies(s, "ConstraintX"))`

#### Scenario: EOL exists translates to Stream anyMatch
- **WHEN** EOL code is `self.getOperations().exists(o | o.isAbstract())`
- **THEN** Java equivalent is `self.getOperations().stream().anyMatch(Operation::isAbstract)`

#### Scenario: EOL nested operations translate to chained streams
- **WHEN** EOL code is `self.getAttributes().select(a | a.mapped).collect(a | a.binding).select(b | b.isDefined())`
- **THEN** Java equivalent is:
  ```java
  self.getAttributes().stream()
      .filter(DataMember::isMapped)
      .map(DataMember::getBinding)
      .filter(Objects::nonNull)
      .collect(toList())
  ```

#### Scenario: EOL flatten translates to flatMap
- **WHEN** EOL code is `models.collect(m | m.elements).flatten().select(e | e.isKindOf(EntityType))`
- **THEN** Java equivalent is:
  ```java
  models.stream()
      .flatMap(m -> m.getElements().stream())
      .filter(EntityType.class::isInstance)
      .collect(toList())
  ```

#### Scenario: Lambda-based validation rule
- **WHEN** a validation method returns `(element, ctx) -> { ... }`
- **THEN** the lambda has access to element as first parameter and ValidationContext as second
- **AND** can use Stream API on element's collections

#### Scenario: Method reference in stream operations
- **WHEN** validation logic uses `self.getRelations().stream().map(Relation::getTarget)`
- **THEN** method references are preferred over explicit lambdas for simple property access

#### Scenario: Parallel stream for large collections
- **WHEN** validation needs to check a large collection of related objects
- **THEN** `parallelStream()` can be used: `self.getRelations().parallelStream().allMatch(r -> ctx.satisfies(r, "RelationIsValid"))`

#### Scenario: Using EolStyleCollections utility
- **WHEN** developer prefers EOL-named methods
- **THEN** can use `EolStyleCollections.select(attrs, a -> a.isMapped())` instead of raw Stream API
- **AND** utility methods provide consistent EOL-like semantics

#### Scenario: Inline guard using lambda
- **WHEN** a simple guard condition is needed
- **THEN** can define inline using builder pattern:
  ```java
  ValidationRule.builder()
      .guard((self, ctx) -> ((EntityType) self).getMapping() != null)
      .check((self, ctx) -> { ... })
      .build()
  ```

---

### Requirement: Java Validation Test Classes

The system SHALL provide Java validation test classes that mirror existing EVL test classes exactly. Each Java test SHALL:
- Have the same test method names as the corresponding EVL test
- Use identical model setup (same entities, types, relationships)
- Validate the same constraints/critiques
- Expect the same error/warning messages

**Test Class Mapping:**

| EVL Test Class | Java Test Class | Test Count |
|----------------|-----------------|------------|
| `EsmValidationNamespaceTest` | `EsmValidationNamespaceTest` | 8 tests |
| `EsmValidationStructureTest` | `EsmValidationStructureTest` | 55+ tests |
| `EsmValidationTypeTest` | `EsmValidationTypeTest` | 13 tests |
| `EsmValidationMeasureTest` | `EsmValidationMeasureTest` | 15 tests |
| `EsmValidationOperationTest` | `EsmValidationOperationTest` | 14 tests |
| `EsmValidationAccesspointTest` | `EsmValidationAccesspointTest` | 8 tests |
| `EsmValidationUITest` | `EsmValidationUITest` | 14 tests |
| `EsmNorthwindValidationTest` | `EsmJavaNorthwindValidationTest` | 1 test |

**Total: ~130 test methods to migrate**

#### Scenario: Namespace test parity
- **WHEN** `EsmValidationNamespaceTest.testElementNameNotEmpty()` exists
- **THEN** `EsmValidationNamespaceTest.testElementNameNotEmpty()` SHALL exist
- **AND** both create the same model with empty-named StringType
- **AND** both expect error "ElementNameNotEmpty|Named element name must contain at least one character..."

#### Scenario: Structure test parity - EntityTypeNamesAreUnique
- **WHEN** `EsmValidationStructureTest.testEntityTypeNamesAreUnique()` exists
- **THEN** `EsmValidationStructureTest.testEntityTypeNamesAreUnique()` SHALL exist
- **AND** both create two entity types with case-different names ("entity", "Entity")
- **AND** both expect critique "EntityTypeNamesAreUnique|There are two or more entity types of the same name: entity"

#### Scenario: Structure test parity - InheritanceIsNotRecursive
- **WHEN** `EsmValidationStructureTest.testInheritanceIsNotRecursiveEntityType()` exists
- **THEN** `EsmValidationStructureTest.testInheritanceIsNotRecursiveEntityType()` SHALL exist
- **AND** both create recursive inheritance (E1 -> E2 -> E1, E3 -> E3)
- **AND** both expect errors "InheritanceIsNotRecursive|E1 is recursive", "InheritanceIsNotRecursive|E2 is recursive", "InheritanceIsNotRecursive|E3 is recursive"

#### Scenario: Type test parity
- **WHEN** `EsmValidationTypeTest.testEnumerationContainsAtLeastTwoMembers()` exists
- **THEN** `EsmValidationTypeTest.testEnumerationContainsAtLeastTwoMembers()` SHALL exist
- **AND** both create enumeration with single member
- **AND** both expect critique "EnumerationContainsAtLeastTwoMembers|..."

#### Scenario: Measure test parity
- **WHEN** `EsmValidationMeasureTest.testNoCircularReferencesOfMeasureWithTerms()` exists
- **THEN** `EsmValidationMeasureTest.testNoCircularReferencesOfMeasureWithTerms()` SHALL exist
- **AND** both create measures with circular term references
- **AND** both expect error "NoCircularReferencesOfMeasureWithTerms|..."

#### Scenario: Operation test parity
- **WHEN** `EsmValidationOperationTest.testAbstractOperationBelongsToAbstractEntityType()` exists
- **THEN** `EsmValidationOperationTest.testAbstractOperationBelongsToAbstractEntityType()` SHALL exist
- **AND** both create abstract operation in non-abstract entity type
- **AND** both expect same error message

#### Scenario: Accesspoint test parity
- **WHEN** `EsmValidationAccesspointTest.testClaimAttributesAreMembersOfPrincipal()` exists
- **THEN** `EsmValidationAccesspointTest.testClaimAttributesAreMembersOfPrincipal()` SHALL exist
- **AND** both create actor with claim referencing non-principal attribute
- **AND** both expect same error message

#### Scenario: UI test parity
- **WHEN** `EsmValidationUITest.testForms()` exists
- **THEN** `EsmValidationUITest.testForms()` SHALL exist
- **AND** both test form-related validations with identical model setup
- **AND** both expect same errors/warnings

#### Scenario: Northwind integration test parity
- **WHEN** `EsmNorthwindValidationTest.testExposedFeatures()` exists
- **THEN** `EsmJavaNorthwindValidationTest.testExposedFeatures()` SHALL exist
- **AND** both load the Northwind model
- **AND** both validate all constraints against the complete model

#### Scenario: Test base class provides common infrastructure
- **WHEN** `EsmValidationTestBase` is created
- **THEN** it SHALL provide `runJavaValidation(expectedErrors, expectedWarnings)` method
- **AND** the method SHALL mirror `runEpsilon()` behavior exactly
- **AND** it SHALL log unexpected errors/warnings in same format as EVL tests

#### Scenario: Test uses identical model builders
- **WHEN** a Java validation test creates a model
- **THEN** it SHALL use the same builder classes as EVL tests (e.g., `newEntityTypeBuilder()`, `newModelBuilder()`)
- **AND** the model structure SHALL be identical to the EVL test

#### Scenario: Test expects identical error messages
- **WHEN** a Java validator produces an error
- **THEN** the message format SHALL match EVL exactly: "ConstraintName|Error message text"
- **AND** variable substitution SHALL produce identical strings

### Requirement: DataFeature Validation Rules

The system SHALL provide Java validation rules for `DataFeature` elements that match the EVL implementation in `dataFeature.evl`.

The following constraint SHALL be implemented:
- `InheritedNamesAndOwnAttributeNamesAreUnique` - Ensures data feature names do not clash with inherited content names

#### Scenario: Data feature name clashes with inherited attribute
- **WHEN** an entity type `Child` extends `Parent`
- **AND** `Parent` has a data member named `name`
- **AND** `Child` defines a data feature also named `name` (case-insensitive)
- **THEN** the constraint fails with message "Data feature: Child.name has the same name as inherited content(s)"

#### Scenario: Data feature name is unique
- **WHEN** an entity type `Child` extends `Parent`
- **AND** `Parent` has a data member named `parentField`
- **AND** `Child` defines a data feature named `childField`
- **THEN** the constraint passes

---

### Requirement: QueryFeature Validation Rules

The system SHALL provide Java validation rules for `QueryFeature` elements that match the EVL implementation in `queryFeature.evl`.

The following constraint SHALL be implemented:
- `QueryMustHaveInputParameter` - Ensures query features have an input parameter defined

#### Scenario: Query without input parameter
- **WHEN** a query feature has `isQuery = true`
- **AND** the query has no input parameter defined
- **THEN** the constraint fails with message "Query Container.queryName must have input parameter."

#### Scenario: Query with input parameter
- **WHEN** a query feature has `isQuery = true`
- **AND** the query has an input parameter defined
- **THEN** the constraint passes

---

### Requirement: StaticNavigation Validation Rules

The system SHALL provide Java validation rules for `StaticNavigation` elements that match the EVL implementation in `staticNavigation.evl`.

The following constraints SHALL be implemented:
- `StaticNavigationGetterCannotBeEmpty` - Ensures getter expression is not empty
- `StaticNavigationTargetIsMappedTransferObejctType` - Ensures target is a mapped transfer object type

#### Scenario: Static navigation with empty getter
- **WHEN** a static navigation has an empty or null getter expression
- **THEN** the constraint fails with message "Getter expression of static navigation: navName cannot be empty."

#### Scenario: Static navigation with valid getter
- **WHEN** a static navigation has a non-empty getter expression
- **THEN** the `StaticNavigationGetterCannotBeEmpty` constraint passes

#### Scenario: Static navigation target not mapped
- **WHEN** a static navigation targets a transfer object type
- **AND** the target transfer object type has no mapping defined
- **THEN** the constraint fails with message "Target of static navigation: navName must be mapped transfer object type."

#### Scenario: Static navigation target is mapped
- **WHEN** a static navigation targets a transfer object type
- **AND** the target transfer object type has a mapping to an entity type
- **THEN** the `StaticNavigationTargetIsMappedTransferObejctType` constraint passes

---

### Requirement: ReferenceTypedElement Validation Rules

The system SHALL provide Java validation rules for `ReferenceTypedElement` elements that match the EVL implementation in `referenceTypedElement.evl`.

The following critiques SHALL be implemented:
- `NoTransientRelationInCreatableAndUpdateableType` - Warns about transient relations in creatable/updateable types
- `NoTransientAttributeInCreatableAndUpdateableType` - Warns about transient attributes in creatable/updateable types

#### Scenario: Creatable type with transient relation
- **WHEN** a reference typed element allows create operations
- **AND** its target transfer object type contains a transient relation
- **THEN** the critique produces warning "No transient relation should be in creatable or updateable type: TargetType"

#### Scenario: Updateable type with transient attribute
- **WHEN** a reference typed element allows update operations
- **AND** its target transfer object type contains a transient attribute
- **THEN** the critique produces warning "No transient attribute should be in creatable or updateable type: TargetType"

#### Scenario: Creatable type without transient members
- **WHEN** a reference typed element allows create operations
- **AND** its target transfer object type has no transient relations or attributes
- **THEN** both critiques pass without warnings

#### Scenario: Non-creatable non-updateable type with transient members
- **WHEN** a reference typed element does not allow create or update operations
- **AND** its target has transient members
- **THEN** the guard prevents critique evaluation (critiques are skipped)

