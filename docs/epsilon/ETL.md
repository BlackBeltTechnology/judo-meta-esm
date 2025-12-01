# Epsilon Transformation Language (ETL)

ETL is a rule-based model-to-model transformation language that can transform an arbitrary number of input models into an arbitrary number of output models.

## Abstract Syntax

ETL modules organize transformations through these core components:

- **TransformRule**: Contains name, source parameter, target parameters, optional guard, and body
- **EtlModule**: Contains multiple TransformRule instances
- Optional `pre` and `post` named statement blocks execute before/after rules
- Rules can extend other rules hierarchically

## Concrete Syntax

### Standard Rule Structure

```
(@abstract)?
(@lazy)?
(@primary)?
rule <name>
    transform <sourceParameterName>:<sourceParameterType>
    to <targetParameterName>:<targetParameterType>
        (= <initializerExpression>)?
        (,<targetParameterName>:<targetParameterType>
          (= <initializerExpression>)?)*
    (extends <ruleName> (, <ruleName>*)?)? {

    (guard (:expression)|({statementBlock}))?

    statement+
}
```

### Pre/Post Block Syntax

```
(pre|post) <name> {
    statement+
}
```

## Rule Types and Modifiers

### Abstract Rules

Declared with `@abstract` annotation; cannot execute independently but serve as base templates for inheritance.

```etl
@abstract
rule NamedElement2NamedElement
    transform s : Source!NamedElement
    to t : Target!NamedElement {
    
    t.name = s.name;
}

rule Class2Class
    transform s : Source!Class
    to t : Target!Class
    extends NamedElement2NamedElement {
    
    // t.name already set by parent rule
    t.isAbstract = s.isAbstract;
}
```

### Lazy Rules

Marked with `@lazy`; execute only when explicitly invoked via `equivalents()` or `equivalent()` operations rather than during standard scheduling.

```etl
@lazy
rule Attribute2Column
    transform a : Source!Attribute
    to c : Target!Column {
    
    c.name = a.name;
    c.type = a.type.equivalent();
}
```

**Warning:** Lazy rules are computationally expensive and should be used with caution.

### Primary Rules

Annotated with `@primary`; their results precede all other rule results when using equivalence operations.

```etl
@primary
rule MainClass2Class
    transform s : Source!Class
    to t : Target!Class {
    
    guard : s.isMain
    t.name = s.name;
}

rule Class2Class
    transform s : Source!Class
    to t : Target!Class {
    
    t.name = s.name;
}
```

### Greedy Rules

Marked with `@greedy`; use "kind-of relationship" for element matching instead of "type-of relationship."

```etl
@greedy
rule Element2Element
    transform s : Source!Element
    to t : Target!Element {
    
    // Matches Element and all subtypes
    t.id = s.id;
}
```

## Execution Semantics

### Rule Execution Scheduling

Execution follows this sequence:

1. **Pre-blocks execute** in declaration order
2. **Non-abstract, non-lazy rules execute** for applicable elements
   - Applicability: Element matches source parameter type AND satisfies guard conditions
   - Target elements instantiate via initializer expressions or type instantiation
   - Body statements populate target properties
3. **Post-blocks execute** in declaration order

### Rule Extension and Overriding

An ETL module can import other ETL modules. Importing modules inherit all rules and pre/post blocks. Local definitions override imported ones with matching names.

```etl
import "base-transformation.etl";

// Override rule from base
rule Class2Class
    transform s : Source!Class
    to t : Target!Class {
    
    // Custom implementation
}
```

## Source Elements Resolution

### equivalents() Operation

On single elements:
- Inspects transformation trace
- Invokes applicable rules to calculate target counterparts

On collections:
- Returns `Bag` containing `Bag`s of element counterparts

Optional parameters accept rule names to invoke/return only specific rule equivalents.

**Ordering:** Results appear in rule execution order; `@primary` rule results precede others.

```etl
// Get all equivalents
var allTargets = sourceElement.equivalents();

// Get equivalents from specific rule
var specificTargets = sourceElement.equivalents("Class2Class");
```

### equivalent() Operation

- **Single element variant:** Returns first result from corresponding `equivalents()` call
- **Collection variant:** Returns flattened `Bag` of model elements (vs. nested `Bag`s)
- Supports parameterization like `equivalents()`

```etl
// Get first equivalent
var target = sourceElement.equivalent();

// Get equivalent from specific rule
var specificTarget = sourceElement.equivalent("Class2Class");

// Collection equivalent
var targets = sourceCollection.equivalent();
```

## Complete Example

### Source Metamodels

**Tree metamodel:**
- `Tree`: Contains `label`, `parent`, `children` properties

**Graph metamodel:**
- `Node`: Contains `label`, `incoming`, `outgoing`
- `Edge`: Contains `source`, `target`

### Transformation Rule

```etl
pre {
    "Starting transformation".println();
}

rule Tree2Node
    transform t : Tree!Tree
    to n : Graph!Node {

    n.label = t.label;

    if (t.parent.isDefined()) {
        var edge = new Graph!Edge;
        edge.source = n;
        edge.target = t.parent.equivalent();
    }
}

post {
    "Transformation complete".println();
    ("Created " + Graph!Node.all.size() + " nodes").println();
}
```

## Special Assignment Operator

ETL overrides the `::=` operator to automatically resolve equivalents:

**Standard approach:**
```etl
edge.target = t.parent.equivalent();
```

**ETL shorthand:**
```etl
edge.target ::= t.parent;
```

This makes transformation specifications more readable.

## Multiple Target Elements

Rules can create multiple target elements:

```etl
rule Class2TableAndView
    transform c : Source!Class
    to t : Target!Table, v : Target!View {

    t.name = c.name;
    v.name = c.name + "View";
    v.baseTable = t;
    
    for (attr in c.attributes) {
        var col = new Target!Column;
        col.name = attr.name;
        t.columns.add(col);
    }
}
```

## Target Initializers

Target elements can be initialized with expressions:

```etl
rule Class2Table
    transform c : Source!Class
    to t : Target!Table = createTable(c.name) {

    // t is already created and named
    for (attr in c.attributes) {
        t.columns.add(attr.equivalent());
    }
}

operation createTable(name : String) : Target!Table {
    var t = new Target!Table;
    t.name = name;
    t.createdAt = Native("java.util.Date").new();
    return t;
}
```

## Interactive Transformations

Transformations can incorporate user interaction via EOL facilities:

```etl
rule Tree2Node
    transform t : Tree!Tree
    to n : Graph!Node {

    guard : UserInput.confirm
        ("Transform tree " + t.label + "?", true)

    n.label = t.label;
    var target : Graph!Node ::= t.parent;
    if (target.isDefined()) {
        var edge = new Graph!Edge;
        edge.source = n;
        edge.target = target;
    }
}
```

Guards enable runtime user selection of which elements transform.

## Transformation Trace

ETL does not provide built-in support for persisting the transformation trace, however, you can access it through `System.context.transformationTrace` and persist parts in your chosen format within `post` blocks.

```etl
post {
    var trace = System.context.transformationTrace;
    for (entry in trace.entries) {
        (entry.source + " -> " + entry.targets).println();
    }
}
```

The trace maintains transformations mapping source elements to their corresponding target elements created by specific rules.

## Guards with Complex Logic

```etl
rule ImportantClass2Table
    transform c : Source!Class
    to t : Target!Table {

    guard {
        // Multi-line guard logic
        if (c.name.startsWith("_")) {
            return false;
        }
        if (c.attributes.isEmpty()) {
            return false;
        }
        return c.isPublic;
    }

    t.name = c.name;
}
```

## Using Operations

```etl
rule Class2Table
    transform c : Source!Class
    to t : Target!Table {

    t.name = c.getQualifiedName();
    t.columns.addAll(c.getAllAttributes().equivalent());
}

operation Source!Class getQualifiedName() : String {
    if (self.package.isDefined()) {
        return self.package.name + "." + self.name;
    }
    return self.name;
}

operation Source!Class getAllAttributes() : Sequence {
    var attrs = self.attributes.clone();
    if (self.superClass.isDefined()) {
        attrs.addAll(self.superClass.getAllAttributes());
    }
    return attrs;
}
```
