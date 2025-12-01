# Epsilon Comparison Language (ECL)

ECL enables rule-based specification of comparison algorithms to identify matching element pairs between models of potentially different metamodels and technologies.

## Purpose

Model comparison is the task of identifying matching elements between models. Matching elements are those involved in relationships of interest, such as:
- Overlapping elements in model merging
- Input-output pairs in transformation testing
- Changed elements in model versioning

## Abstract Syntax

An ECLModule extends EolModule, containing:
- User-defined operations
- Imported library and ECL modules
- Match-rules (MatchRule)
- Pre and post blocks

### MatchRule Components

| Component | Description |
|-----------|-------------|
| `name` | Unique rule identifier |
| `leftParameter` | First element to compare |
| `rightParameter` | Second element to compare |
| `extends` | Optional parent rule(s) |
| `@abstract` | Cannot execute directly |
| `@lazy` | Only invoked explicitly |
| `@greedy` | Uses kind-of matching |
| `guard` | Condition for rule applicability |
| `compare` | Comparison expression |
| `do` | Post-match statements |

## Concrete Syntax

```ecl
(@lazy)?
(@greedy)?
(@abstract)?
rule <name>
    match <leftParameterName>:<leftParameterType> 
    with <rightParameterName>:<rightParameterType>
        (extends <ruleName>(, <ruleName>)*)? { 
    
    (guard (:expression)|({statementBlock}))?
    compare (:expression)|({statementBlock})
    (do {statementBlock})?
}
```

### Pre/Post Blocks

```ecl
(pre|post) <name> {
    statement+
}
```

## Basic Examples

### Simple Comparison

```ecl
rule Tree2Tree 
    match l : Left!Tree
    with r : Right!Tree {

    compare : l.label = r.label
}
```

### Comparison with Guard

```ecl
rule Class2Class
    match l : Left!Class
    with r : Right!Class {

    guard : l.isPublic and r.isPublic
    
    compare : l.name = r.name
}
```

### Comparison with Do Block

```ecl
rule Class2Class
    match l : Left!Class
    with r : Right!Class {

    compare : l.name = r.name
    
    do {
        ("Matched: " + l.name).println();
        matchInfo.put("matchedAt", Native("java.util.Date").new());
    }
}
```

## Execution Semantics

### Rule Overriding

Importing modules inherit rules and blocks from imported modules; local definitions override imported ones.

### Comparison Outcome

Results comprise a MatchTrace containing multiple Match objects, each holding:
- `left` and `right` objects
- `matching` boolean
- `rule` reference
- `info` map (accessible via `matchInfo` variable)

### Rule Scheduling

Non-abstract, non-lazy rules execute automatically in two passes:
1. **First pass:** Type-of relationships (exact type matching)
2. **Second pass:** Greedy rules on uncompared pairs with kind-of relationships

Guard evaluation precedes compare execution. Super-rules execute recursively before compare parts.

## matches() Operation

The built-in `matches()` operation queries traces for cached comparisons or invokes appropriate rules:

### On Objects

```ecl
rule Tree2Tree 
    match l : Left!Tree
    with r : Right!Tree {

    compare : l.label = r.label and 
        l.parent.matches(r.parent) and
        l.children.matches(r.children)
}
```

### On Collections

**Ordered collections** (Sequence, OrderedSet): size and index-based matching
**Unordered collections** (Bag, Set): index-independent matching

```ecl
rule Package2Package
    match l : Left!Package
    with r : Right!Package {

    compare : l.name = r.name and
        l.classes.matches(r.classes)  // Collection matching
}
```

## Cyclic Invocation Resolution

A temporary trace prevents infinite loops by recording matches before compare execution:

```ecl
rule Node2Node 
    match l : Left!Node
    with r : Right!Node {

    compare : l.name = r.name and 
        l.children.matches(r.children) and  // May cycle back
        l.parent.matches(r.parent)          // May cycle back
}
```

## Rule Inheritance

### Abstract Rules

```ecl
@abstract
rule NamedElement2NamedElement
    match l : Left!NamedElement
    with r : Right!NamedElement {

    compare : l.name = r.name
}

rule Class2Class
    match l : Left!Class
    with r : Right!Class
    extends NamedElement2NamedElement {

    compare : l.attributes.matches(r.attributes)
}
```

### Multiple Inheritance

```ecl
@abstract
rule Named2Named
    match l : Left!NamedElement
    with r : Right!NamedElement {
    compare : l.name = r.name
}

@abstract
rule Typed2Typed
    match l : Left!TypedElement
    with r : Right!TypedElement {
    compare : l.type.matches(r.type)
}

rule Attribute2Attribute
    match l : Left!Attribute
    with r : Right!Attribute
    extends Named2Named, Typed2Typed {
    
    // Inherits both name and type comparison
    compare : true
}
```

## Fuzzy String Matching

Integrate external tools (e.g., Simmetrics) for fuzzy comparison:

```ecl
pre {
    var simmetrics = new Native(
        "org.epsilon.ecl.tools.textcomparison.simmetrics.SimMetricsTool"
    ); 
}

rule FuzzyTree2Tree 
    match l : Left!Tree
    with r : Right!Tree {

    compare : l.label.fuzzyMatch(r.label) and 
        l.parent.matches(r.parent) and
        l.children.matches(r.children)
}

operation String fuzzyMatch(other : String) : Boolean {
    return simmetrics.similarity(self, other, "Levenshtein") > 0.5;
}
```

### Available Similarity Metrics

Common metrics available through Simmetrics:
- Levenshtein
- Jaro-Winkler
- Soundex
- Cosine
- Jaccard

## Lazy Rules

Lazy rules only execute when explicitly invoked:

```ecl
@lazy
rule DetailedClass2Class
    match l : Left!Class
    with r : Right!Class {

    compare {
        if (l.name <> r.name) return false;
        if (l.attributes.size() <> r.attributes.size()) return false;
        if (l.operations.size() <> r.operations.size()) return false;
        return l.attributes.matches(r.attributes) and
               l.operations.matches(r.operations);
    }
}

// Must be explicitly invoked
rule Package2Package
    match l : Left!Package
    with r : Right!Package {

    compare {
        for (lc in l.classes) {
            var rc = r.classes.selectOne(c | c.name = lc.name);
            if (rc.isDefined()) {
                // Explicitly invoke lazy rule
                lc.matches(rc);
            }
        }
        return l.name = r.name;
    }
}
```

## Greedy Rules

Greedy rules use kind-of matching instead of type-of:

```ecl
@greedy
rule Element2Element
    match l : Left!Element
    with r : Right!Element {

    compare : l.id = r.id
}
```

## Match Trace Operations

### Accessing the Trace

```ecl
post {
    var trace = System.context.matchTrace;
    
    for (match in trace.matches) {
        if (match.matching) {
            (match.left + " matches " + match.right).println();
        }
    }
}
```

### Getting Reduced Trace

Use `matchTrace.getReduced()` to obtain reduced traces containing only successful matches:

```ecl
post {
    var reducedTrace = System.context.matchTrace.getReduced();
    
    ("Successful matches: " + reducedTrace.matches.size()).println();
}
```

## Complete Example

```ecl
pre {
    "Starting comparison".println();
    var startTime = Native("java.lang.System").currentTimeMillis();
}

@abstract
rule NamedElement2NamedElement
    match l : Left!NamedElement
    with r : Right!NamedElement {
    
    compare : l.name = r.name
}

rule Package2Package
    match l : Left!Package
    with r : Right!Package
    extends NamedElement2NamedElement {

    compare : l.classes.matches(r.classes)
    
    do {
        matchInfo.put("classCount", l.classes.size());
    }
}

rule Class2Class
    match l : Left!Class
    with r : Right!Class
    extends NamedElement2NamedElement {

    guard : not l.name.startsWith("_")
    
    compare {
        if (not l.attributes.matches(r.attributes)) {
            return false;
        }
        if (not l.operations.matches(r.operations)) {
            return false;
        }
        return l.superClass.matches(r.superClass);
    }
    
    do {
        matchInfo.put("attrCount", l.attributes.size());
    }
}

rule Attribute2Attribute
    match l : Left!Attribute
    with r : Right!Attribute
    extends NamedElement2NamedElement {

    compare : l.type.matches(r.type)
}

rule Operation2Operation
    match l : Left!Operation
    with r : Right!Operation
    extends NamedElement2NamedElement {

    compare : l.returnType.matches(r.returnType) and
              l.parameters.matches(r.parameters)
}

rule Parameter2Parameter
    match l : Left!Parameter
    with r : Right!Parameter
    extends NamedElement2NamedElement {

    compare : l.type.matches(r.type)
}

rule Type2Type
    match l : Left!Type
    with r : Right!Type
    extends NamedElement2NamedElement {

    compare : true  // Name comparison from parent
}

post {
    var endTime = Native("java.lang.System").currentTimeMillis();
    var duration = endTime - startTime;
    
    var trace = System.context.matchTrace;
    var successful = trace.matches.select(m | m.matching);
    var failed = trace.matches.select(m | not m.matching);
    
    ("Comparison complete in " + duration + "ms").println();
    ("Successful matches: " + successful.size()).println();
    ("Failed matches: " + failed.size()).println();
}
```

## Using matchInfo

The `matchInfo` map allows storing additional information about matches:

```ecl
rule Class2Class
    match l : Left!Class
    with r : Right!Class {

    compare : l.name = r.name
    
    do {
        matchInfo.put("similarity", 1.0);
        matchInfo.put("leftPath", l.getPath());
        matchInfo.put("rightPath", r.getPath());
        matchInfo.put("timestamp", Native("java.util.Date").new());
    }
}

post {
    for (match in System.context.matchTrace.matches) {
        if (match.matching) {
            var sim = match.info.get("similarity");
            (match.left.name + " matched with similarity " + sim).println();
        }
    }
}
```
