# Epsilon Model Generation Language (EMG)

EMG is a model generation language designed to automate the creation of test models that conform to specific metamodels and constraints. It enables scriptable, repeatable model generation for testing model management activities.

## Purpose

EMG addresses the need for test data in model management by enabling:
- Creating type instances from metamodels
- Assigning values to instance attributes
- Establishing links between instances

Each task can be configured for static or dynamic (randomized) execution.

## Syntax and Annotations

### EOL Operation Annotations

| Annotation | Purpose |
|-----------|---------|
| `$instances` | Specifies instance count (integer or `Sequence{min, max}` for random range) |
| `$list` | Creates placeholder identifier for accessing created elements |
| `$parameters` | Provides constructor arguments as a Sequence |

All are executable (prefix with `$`).

### EPL Pattern Annotations

| Annotation | Purpose |
|-----------|---------|
| `$number` | Limits pattern matches (integer or sequence range) |
| `$probability` | Sets execution probability (0.0-1.0) for pattern body |
| `@noRepeat` | Prevents re-linking previously matched elements |

First two are executable (`$`); last is simple (`@`).

## Creating Model Elements

Elements are created using EOL operations with signature: `create <OutputType>() { ... }`

```emg
$instances 1
@list net
operation PetriNet create() {
    self.name = nextCamelCaseWords("LETTER_LOWER", 15, 10);
}

$instances num_p
operation Place create() {
    self.name = "P_" + nextString("LETTER_LOWER", 15);
    nextFromList("net").places.add(self);
}
```

The `create` operation name is mandatory; context type determines instance type; list annotation stores references for later access.

## Random Generation Operations

### Integer Values

| Operation | Description |
|-----------|-------------|
| `nextInt()` | Random integer |
| `nextInt(upper)` | Random integer 0 to upper-1 |
| `nextInteger(lower, upper)` | Random integer in range |

### Real Values

| Operation | Description |
|-----------|-------------|
| `nextReal()` | Random real 0.0 to 1.0 |
| `nextReal(upper)` | Random real 0.0 to upper |
| `nextReal(lower, upper)` | Random real in range |

### Boolean Values

| Operation | Description |
|-----------|-------------|
| `nextBoolean()` | Random true/false |

### String Values

| Operation | Description |
|-----------|-------------|
| `nextString()` | Random string |
| `nextString(length)` | Random string of specified length |
| `nextString(charSet, length)` | String from character set |
| `nextCamelCaseString(length, minWordLength)` | CamelCase formatted string |
| `nextCapitalisedString(charSet, length)` | Capitalized string |
| `nextUUID()` | Type 4 UUID |
| `nextURI()` | Random URI |
| `nextHttpURI(addPort, addPath, addQuery, addFragment)` | HTTP-specific URI |

### Character Sets

| Identifier | Content |
|-----------|---------|
| `ID` | Letters, numbers |
| `NUMERIC` | Digits only |
| `LETTER` | Letters only |
| `LETTER_UPPER` | Uppercase letters |
| `LETTER_LOWER` | Lowercase letters |
| `UPPER_NUM` | Uppercase + numbers |
| `LOWER_NUM` | Lowercase + numbers |
| `ID_SYMBOL` | Letters, numbers, symbols |
| `HEX_LOWER` | Lowercase hexadecimal |
| `HEX_UPPER` | Uppercase hexadecimal |

## Collection Operations

| Operation | Description |
|-----------|-------------|
| `nextFromCollection(c)` | Random element from sequence |
| `nextFromList(listID)` | Random from named list |
| `nextFromListAsSample(listID)` | Unique sampling without replacement |
| `nextSample(c, k)` | k random elements from collection |
| `nextSample(listID, k)` | Sampling from named list |
| `nextAddTo(n, m)` | Sequence of n integers summing to m |

## Distribution Operations

| Operation | Description |
|-----------|-------------|
| `nextValue()` | Value from configured distribution |
| `nextValue(d, p)` | Value from specified distribution |
| `setNextValueDistribution(d, p)` | Configure default distribution |

Available distributions:
- Binomial
- Exponential
- Uniform

## Basic Examples

### Simple Model Generation

```emg
$instances 10
operation Person create() {
    self.name = nextString("LETTER", 10);
    self.age = nextInteger(18, 80);
    self.active = nextBoolean();
}

$instances 5
operation Company create() {
    self.name = nextCamelCaseString(20, 5);
    self.founded = nextInteger(1900, 2024);
}
```

### Using Lists

```emg
$instances 1
@list company
operation Company create() {
    self.name = "Acme Corp";
}

$instances 20
operation Employee create() {
    self.name = nextString("LETTER", 15);
    self.employer = nextFromList("company");
}
```

### Random Instance Count

```emg
$instances Sequence{5, 15}
operation Product create() {
    self.name = "Product_" + nextString("NUMERIC", 5);
    self.price = nextReal(10.0, 1000.0);
}
```

## Creating Model Links with Patterns

EPL patterns manage complex reference relationships:

```emg
$instances 1
@list net
operation PetriNet create() {
    self.name = "Net";
}

$instances 10
@list places
operation Place create() {
    self.name = "P" + nextString("NUMERIC", 3);
    nextFromList("net").places.add(self);
}

$instances 8
@list transitions
operation Transition create() {
    self.name = "T" + nextString("NUMERIC", 3);
    nextFromList("net").transitions.add(self);
}

$probability 0.7
pattern PlaceToTransition
    net : PetriNet,
    place : Place from: net.places,
    trans : Transition from: net.transitions {
    
    onmatch {
        var arc : new Arc;
        arc.source = place;
        arc.target = trans;
        arc.weight = nextInteger(1, 10);
        net.arcs.add(arc);
    }
}
```

The probability annotation restricts execution to 70% of matches.

## Complete Example: Petri Net Generation

```emg
pre {
    var num_p = 10;
    var num_t = 8;
}

$instances 1
@list net
operation PetriNet create() {
    self.name = nextCamelCaseString(15, 5);
}

$instances num_p
@list places
operation Place create() {
    self.name = "P_" + loopCount;
    self.tokens = nextInteger(0, 5);
    nextFromList("net").places.add(self);
}

$instances num_t
@list transitions
operation Transition create() {
    self.name = "T_" + loopCount;
    nextFromList("net").transitions.add(self);
}

// Create input arcs (Place -> Transition)
$probability 0.6
@noRepeat
pattern InputArc
    net : PetriNet,
    place : Place from: net.places,
    trans : Transition from: net.transitions {
    
    guard : place.outgoing.size() < 3
    
    onmatch {
        var arc = new Arc;
        arc.source = place;
        arc.target = trans;
        arc.weight = nextInteger(1, 3);
        place.outgoing.add(arc);
        trans.incoming.add(arc);
        net.arcs.add(arc);
    }
}

// Create output arcs (Transition -> Place)
$probability 0.6
@noRepeat
pattern OutputArc
    net : PetriNet,
    trans : Transition from: net.transitions,
    place : Place from: net.places {
    
    guard : trans.outgoing.size() < 3
    
    onmatch {
        var arc = new Arc;
        arc.source = trans;
        arc.target = place;
        arc.weight = nextInteger(1, 3);
        trans.outgoing.add(arc);
        place.incoming.add(arc);
        net.arcs.add(arc);
    }
}

post {
    ("Generated PetriNet: " + PetriNet.all.first().name).println();
    ("  Places: " + Place.all.size()).println();
    ("  Transitions: " + Transition.all.size()).println();
    ("  Arcs: " + Arc.all.size()).println();
}
```

## Meaningful Strings

### Parameter-Based Values

Runtime parameters support comma-separated lists or file paths:

```emg
// With parameter: names=John,Rose,Juan,Xiang,Joe
$instances 5
operation Person create() {
    self.name = nextFromList("names");
}
```

File-based parameter:
```
// With parameter: names=/path/to/names.txt
// File contains one name per line
```

### Model-Based Values

External models (CSV recommended) serve as attribute sources:

```emg
$instances num_p
operation Person create() {
    var p = nextFromCollection(DataModel!Row.all);
    self.name = p.name;
    self.lastName = p.lastName;
    self.email = p.email;
}
```

## Advanced Patterns

### Conditional Generation

```emg
$instances 100
operation Order create() {
    self.orderNumber = "ORD-" + nextString("NUMERIC", 8);
    self.total = nextReal(10.0, 10000.0);
    
    // Only some orders are completed
    if (nextReal() < 0.7) {
        self.status = OrderStatus#COMPLETED;
        self.completedAt = nextDate();
    } else {
        self.status = OrderStatus#PENDING;
    }
}
```

### Using Distributions

```emg
pre {
    // Configure binomial distribution
    setNextValueDistribution("Binomial", Sequence{10, 0.5});
}

$instances 50
operation Dice create() {
    // Values follow binomial distribution
    self.value = nextValue().asInteger();
}

$instances 30
operation ExponentialEvent create() {
    // Use exponential distribution for this specific case
    self.delay = nextValue("Exponential", Sequence{2.0});
}
```

### Sampling Without Replacement

```emg
$instances 10
@list candidates
operation Candidate create() {
    self.name = nextString("LETTER", 10);
}

// Select exactly 3 winners, each candidate can win only once
$instances 3
operation Winner create() {
    self.candidate = nextFromListAsSample("candidates");
}
```

## Generation with Constraints

```emg
$instances 20
@list nodes
operation Node create() {
    self.id = loopCount;
    self.label = "N" + loopCount;
}

// Create edges ensuring no self-loops
$number Sequence{30, 50}
@noRepeat
pattern CreateEdge
    source : Node,
    target : Node {
    
    guard : source <> target
    
    onmatch {
        var edge = new Edge;
        edge.source = source;
        edge.target = target;
        edge.weight = nextReal(0.1, 1.0);
    }
}
```

## Tree Structure Generation

```emg
$instances 1
@list root
operation TreeNode create() {
    self.name = "Root";
    self.depth = 0;
}

// Generate tree levels
$instances Sequence{3, 5}
operation TreeNode createLevel1() {
    self.name = "L1_" + loopCount;
    self.depth = 1;
    self.parent = nextFromList("root");
}

$instances Sequence{10, 20}  
operation TreeNode createLevel2() {
    self.name = "L2_" + loopCount;
    self.depth = 2;
    var parent = TreeNode.all.select(n | n.depth = 1).random();
    self.parent = parent;
}
```
