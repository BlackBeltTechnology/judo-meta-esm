# Flock Model Migration Language

Flock enables updating models when metamodels change. It reduces repetitive code by automatically copying compliant elements while handling renamed/removed features through explicit rules.

## Purpose

When metamodels evolve, existing conforming models may fail to conform due to:
- Abstract classes becoming instantiable
- Feature renames/removals
- New mandatory features
- Type changes
- Cardinality changes

Flock provides a rule-based approach to specify how models should be migrated to conform to evolved metamodels.

## Execution Phases

1. Execute pre-blocks
2. Process type mappings (retypings/deletions)
3. Build ignored property sets from migrate rules
4. Run conservative copy algorithm
5. Execute migrate rules on original/migrated element pairs
6. Execute post-blocks

## Language Constructs

### Retype

Maps original type to evolved type:

```flock
retype <originalType> to <evolvedType>
(when (:<eolExpression>)|({<eolStatement>+}))?
```

Example:
```flock
retype Shape to Figure

retype Element to NewElement
when : original.version >= 2
```

### Delete

Removes type from evolved metamodel:

```flock
delete <originalType>
(when (:<eolExpression>)|({<eolStatement>+}))?
```

Example:
```flock
delete DeprecatedClass

delete TempData
when : not original.isPersistent
```

### Migrate Rules

Custom migration logic:

```flock
migrate <originalType>
(ignoring <featureList>)?
(when (:<eolExpression>)|({<eolStatement>+}))?
{ <eolStatement>+ }
```

Example:
```flock
migrate Person
ignoring middleName {
    migrated.fullName = original.firstName + " " + 
                        original.middleName + " " + 
                        original.lastName;
}
```

### Package Operations

```flock
retype package <originalPackage> to <evolvedPackage>
delete package <originalPackage>
```

Example:
```flock
retype package oldmodel to newmodel
delete package deprecated
```

### Pre/Post Blocks

```flock
(pre|post) <name> {
    statement+
}
```

## Modifiers

| Modifier | Description |
|----------|-------------|
| `@strict` | Exact type matching (not subtypes) |
| `@cascade` | Elements contained in applicable parents |
| `ignoring` | Features conservative copy skips |
| `when` | Guard conditions |

## Available Variables in Rules

| Variable | Description |
|----------|-------------|
| `original` | Original model element |
| `migrated` | Equivalent migrated element |
| `equivalent()` | Operation accessing migrated equivalents |

## Conservative Copy Algorithm

The algorithm handles elements in three ways:

1. **Skip:** Type non-instantiable in evolved metamodel (e.g., abstract types)
2. **Full copy:** Unaffected types copied completely
3. **Partial copy:** Affected features skipped; others copied

## Basic Examples

### Simple Retype

```flock
// Class renamed from Shape to Figure
retype Shape to Figure
```

### Conditional Retype

```flock
// Port split into InputPort and OutputPort
retype Port to InputPort
when : original.direction = Direction#IN

retype Port to OutputPort
when : original.direction = Direction#OUT
```

### Feature Migration

```flock
// firstName and lastName merged into name
migrate Person
ignoring firstName, lastName {
    migrated.name = original.firstName + " " + original.lastName;
}
```

### Delete with Condition

```flock
// Delete test data elements
delete TestElement

// Only delete drafts
delete Document
when : original.status = Status#DRAFT
```

## Complete Example: Port Type Evolution

```flock
// Delete ports that are neither input nor output
delete Port
when : not (original.isInput() xor original.isOutput())

// Retype based on port direction
retype Port to InputPort
when : original.isInput()

retype Port to OutputPort
when : original.isOutput()

// Migrate connectors to use new port types
migrate Connector
ignoring from, to {
    migrated.in = original.from.equivalent();
    migrated.out = original.to.equivalent();
}

// Helper operations
operation Original!Port isInput() : Boolean {
    return Original!Connector.all.exists(c | c.from = self);
}

operation Original!Port isOutput() : Boolean {
    return Original!Connector.all.exists(c | c.to = self);
}
```

## Using equivalent()

The `equivalent()` operation accesses migrated counterparts:

```flock
migrate Container {
    // Copy elements, resolving references
    for (e in original.elements) {
        migrated.elements.add(e.equivalent());
    }
}

migrate Reference
ignoring target {
    // Resolve reference to migrated element
    migrated.target = original.target.equivalent();
}
```

## Strict Modifier

```flock
// Only exact Port type, not subtypes
@strict
retype Port to GenericPort

// Subtypes handled separately
retype InputPort to InputPort
retype OutputPort to OutputPort
```

## Cascade Modifier

```flock
// Apply to contained elements too
@cascade
migrate Package {
    migrated.version = original.version + 1;
}
```

## Complex Migration Scenarios

### Splitting a Type

```flock
// Person split into Individual and Organization
retype Person to Individual
when : original.isNatural

retype Person to Organization
when : not original.isNatural

migrate Individual
ignoring companyName {
    // Individual-specific migration
}

migrate Organization
ignoring firstName, lastName {
    migrated.name = original.companyName;
}
```

### Merging Types

```flock
// Address and Contact merged into ContactInfo
retype Address to ContactInfo
retype Contact to ContactInfo

migrate ContactInfo {
    // Handle both source types
    if (original.isKindOf(Original!Address)) {
        migrated.address = original.street + ", " + original.city;
    }
    if (original.isKindOf(Original!Contact)) {
        migrated.phone = original.phoneNumber;
        migrated.email = original.emailAddress;
    }
}
```

### Adding Required Features

```flock
migrate Entity
ignoring id {
    // Generate ID if not present
    if (original.id.isUndefined()) {
        migrated.id = Native("java.util.UUID").randomUUID().toString();
    } else {
        migrated.id = original.id;
    }
}
```

### Changing Cardinality

```flock
// author changed from single to collection
migrate Book
ignoring author {
    if (original.author.isDefined()) {
        migrated.authors.add(original.author.equivalent());
    }
}
```

### Changing Type

```flock
// count changed from String to Integer
migrate Item
ignoring count {
    if (original.count.isDefined()) {
        migrated.count = original.count.asInteger();
    } else {
        migrated.count = 0;
    }
}
```

## Pre and Post Blocks

```flock
pre {
    "Starting migration".println();
    var startTime = Native("java.lang.System").currentTimeMillis();
}

// Migration rules...

post {
    var endTime = Native("java.lang.System").currentTimeMillis();
    var duration = endTime - startTime;
    ("Migration completed in " + duration + "ms").println();
    ("Migrated " + Migrated!Element.all.size() + " elements").println();
}
```

## Applicability Rules

Constructs apply when:
- Original element instantiates specified type (or subtype for non-strict)
- Guard condition satisfied (if present)
- For packages: element contained in same-named package

Strict constructs use `isTypeOf` (exact match); non-strict use `isKindOf` (inheritance).

## Key Limitations

- No rule inheritance (reuses metamodel hierarchy instead)
- Limited scheduling control (file order only)
- Single original/migrated model focus
- Requires EMC drivers implementing `IReflectiveModel` interface
- Best suited for similar metamodel pairs, not large-scale revisions

## Comparison with Alternatives

Flock is a manual specification approach suited for flexible model migration needs. Automated approaches like Edapt provide more automation but less flexibility.

| Aspect | Flock | Edapt |
|--------|-------|-------|
| Control | Full manual | Partially automated |
| Learning curve | Lower | Higher |
| Reuse | Limited | Operation library |
| Traceability | Manual | Built-in |
