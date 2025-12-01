# Epsilon Merging Language (EML)

EML enables merging of multiple input models with diverse metamodels and technologies into unified outputs. It extends ETL (Epsilon Transformation Language) with merge-specific constructs.

## Purpose

EML addresses the need to combine models, such as:
- Merging different versions of a model
- Combining overlapping models from different sources
- Unifying partial models into complete models

## Abstract Syntax

EML modules extend ETL modules and organize specifications around:
- **MergeRule**: Rules for merging matching elements
- **TransformRule**: ETL rules for unmatched elements
- Pre/post named statement blocks
- Rule inheritance and extension capabilities

## Concrete Syntax

### Merge Rules

```eml
(@abstract)?
(@lazy)?
(@primary)?
(@greedy)?
rule <name>
    merge <leftParameter>
    with <rightParameter>
    into (<targetParameter>,*)? 
    (extends <ruleName>(,*)*)? {
    
    (guard (:expression)|({statementBlock}))?
    
    statementBlock
}
```

### Transformation Rules

Standard ETL syntax for handling unmatched elements:

```eml
rule <name>
    transform <sourceParameter>
    to <targetParameter> {
    
    statementBlock
}
```

### Pre/Post Blocks

```eml
(pre|post) <name> {
    statement+
}
```

## Execution Semantics

### Rule Scheduling Flow

1. Execute pre blocks sequentially
2. Apply non-abstract, non-lazy merge rules to matches
3. Execute transformation rules on unmerged elements
4. Execute post blocks

### Rule Applicability

- Default behavior requires type-of relationships
- `@greedy` annotation relaxes this to kind-of relationships
- Guards further filter which elements rules apply to

### Source Element Resolution

The `equivalents()` operation examines both transformation traces and merge traces, with `@primary` rules prepending results to return lists.

## Integration with ECL

EML typically works with ECL (Epsilon Comparison Language) to identify matching elements before merging:

1. **ECL Phase**: Identify matching element pairs
2. **EML Phase**: Merge matching pairs and transform unmatched elements

## Basic Examples

### Simple Merge Rule

```eml
rule MergeClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class {

    t.name = l.name;  // Take name from left
    t.documentation = r.documentation;  // Take docs from right
}
```

### Merge with Guard

```eml
rule MergePublicClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class {

    guard : l.isPublic and r.isPublic
    
    t.name = l.name;
    t.visibility = l.visibility;
}
```

### Handling Unmatched Elements

```eml
// Merge matching classes
rule MergeClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class {

    t.name = l.name;
    t.attributes.addAll(l.attributes.equivalent());
    t.attributes.addAll(r.attributes.equivalent());
}

// Transform unmatched left classes
rule LeftClass2Class
    transform l : Left!Class
    to t : Target!Class {

    t.name = l.name;
    t.attributes.addAll(l.attributes.equivalent());
}

// Transform unmatched right classes
rule RightClass2Class
    transform r : Right!Class
    to t : Target!Class {

    t.name = r.name;
    t.attributes.addAll(r.attributes.equivalent());
}
```

## Complete Graph Merging Example

This example demonstrates homogeneous graph merging where two Graph models are unified:

### ECL - Matching Rules

```ecl
// Two nodes match if they have the same label
rule Node2Node
    match l : Left!Node
    with r : Right!Node {

    compare : l.label = r.label
}

// Edges match when source and target nodes correspond
rule Edge2Edge
    match l : Left!Edge
    with r : Right!Edge {

    compare : l.source.matches(r.source) and
              l.target.matches(r.target)
}
```

### EML - Merge Rules

```eml
pre {
    "Starting merge".println();
}

// Merge matching nodes
rule MergeNode
    merge l : Left!Node
    with r : Right!Node
    into t : Target!Node {

    t.label = l.label;
    // Combine properties from both
    t.weight = l.weight + r.weight;
}

// Merge matching edges
rule MergeEdge
    merge l : Left!Edge
    with r : Right!Edge
    into t : Target!Edge {

    t.source ::= l.source;  // Resolves to merged node
    t.target ::= l.target;
    t.label = l.label + "/" + r.label;
}

// Transform unmatched left nodes
rule LeftNode2Node
    transform l : Left!Node
    to t : Target!Node {

    t.label = l.label;
    t.weight = l.weight;
}

// Transform unmatched right nodes  
rule RightNode2Node
    transform r : Right!Node
    to t : Target!Node {

    t.label = r.label;
    t.weight = r.weight;
}

// Transform unmatched left edges
rule LeftEdge2Edge
    transform l : Left!Edge
    to t : Target!Edge {

    t.source ::= l.source;
    t.target ::= l.target;
    t.label = l.label;
}

// Transform unmatched right edges
rule RightEdge2Edge
    transform r : Right!Edge
    to t : Target!Edge {

    t.source ::= r.source;
    t.target ::= r.target;
    t.label = r.label;
}

post {
    ("Merged into " + Target!Node.all.size() + " nodes").println();
    ("Merged into " + Target!Edge.all.size() + " edges").println();
}
```

## Rule Inheritance

### Abstract Merge Rules

```eml
@abstract
rule MergeNamedElement
    merge l : Left!NamedElement
    with r : Right!NamedElement
    into t : Target!NamedElement {

    t.name = l.name;  // Default: take name from left
}

rule MergeClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class
    extends MergeNamedElement {

    // Name already set by parent
    t.isAbstract = l.isAbstract or r.isAbstract;
}
```

## Primary Rules

```eml
@primary
rule MergeMainClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class {

    guard : l.isMain or r.isMain
    
    t.name = l.name;
    t.isMain = true;
}

rule MergeClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class {

    t.name = l.name;
    t.isMain = false;
}
```

The `@primary` rule's results are prepended when using `equivalents()`.

## Lazy Rules

```eml
@lazy
rule MergeDetailedAttribute
    merge l : Left!Attribute
    with r : Right!Attribute
    into t : Target!Attribute {

    t.name = l.name;
    t.type = l.type.equivalent();
    t.defaultValue = r.defaultValue;
}
```

Lazy rules only execute when explicitly invoked via `equivalent()` or `equivalents()`.

## Multiple Target Elements

```eml
rule MergeClassWithHistory
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class, h : Target!MergeHistory {

    t.name = l.name;
    t.history = h;
    
    h.leftSource = l.id;
    h.rightSource = r.id;
    h.mergedAt = Native("java.util.Date").new();
}
```

## Conflict Resolution Strategies

### Left-Preference

```eml
rule MergeClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class {

    // Always prefer left values
    t.name = l.name;
    t.documentation = l.documentation;
    t.visibility = l.visibility;
}
```

### Right-Preference

```eml
rule MergeClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class {

    // Always prefer right values (newer)
    t.name = r.name;
    t.documentation = r.documentation;
    t.visibility = r.visibility;
}
```

### Conditional Preference

```eml
rule MergeClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class {

    // Prefer non-null values
    t.name = l.name ?: r.name;
    t.documentation = l.documentation ?: r.documentation;
    
    // Prefer more restrictive visibility
    if (l.visibility.isMoreRestrictive(r.visibility)) {
        t.visibility = l.visibility;
    } else {
        t.visibility = r.visibility;
    }
}
```

### Union Strategy

```eml
rule MergePackage
    merge l : Left!Package
    with r : Right!Package
    into t : Target!Package {

    t.name = l.name;
    
    // Union of all classes
    t.classes.addAll(l.classes.equivalent());
    t.classes.addAll(r.classes.equivalent());
}
```

## Using Operations

```eml
rule MergeClass
    merge l : Left!Class
    with r : Right!Class
    into t : Target!Class {

    t.name = resolveNameConflict(l.name, r.name);
    t.attributes.addAll(mergeAttributes(l.attributes, r.attributes));
}

operation resolveNameConflict(left : String, right : String) : String {
    if (left = right) {
        return left;
    }
    return left + "_merged_" + right;
}

operation mergeAttributes(left : Collection, right : Collection) : Collection {
    var result = Sequence{};
    result.addAll(left.equivalent());
    
    for (r in right) {
        var match = left.selectOne(l | l.name = r.name);
        if (match.isUndefined()) {
            result.add(r.equivalent());
        }
    }
    
    return result;
}
```

## Complete Workflow

### Ant Integration

```xml
<project>
    <!-- Compare models -->
    <target name="compare">
        <epsilon.ecl src="compare.ecl" exportMatchTrace="matches">
            <model ref="Left"/>
            <model ref="Right"/>
        </epsilon.ecl>
    </target>
    
    <!-- Merge models -->
    <target name="merge" depends="compare">
        <epsilon.eml src="merge.eml" useMatchTrace="matches">
            <model ref="Left"/>
            <model ref="Right"/>
            <model ref="Target" type="Target"/>
        </epsilon.eml>
    </target>
</project>
```
