# Epsilon Object Language (EOL)

EOL is the core expression language of the Epsilon platform. It serves as the foundation for all other Epsilon languages and provides a rich set of features for model navigation, querying, and manipulation.

## Module Structure

EOL programs organize into `modules` with a `body` (statements evaluated at execution) and `operations` (reusable functions). Modules support imports via `import` statements to access external operations.

```eol
// file imported.eol
operation hello() {
  "Hello world!".println();
}

// file importer.eol
import "imported.eol";
hello();
```

## User-Defined Operations

Operations define a context type, name, parameters, and optional return type. Context enables fluent syntax where operations invoke on instances like native methods.

```eol
1.add1().add2().println();

operation Integer add1() : Integer {
  return self + 1;
}

operation Integer add2() : Integer {
  return self + 2;
}
```

### Polymorphism

Multiple operations with identical names but different context types support runtime dispatch:

```eol
"1".test();  // invokes String version
1.test();    // invokes Integer version

operation String test() {
  (self + " is a string").println();
}

operation Integer test() {
  (self + " is an integer").println();
}
```

### Annotations

**Simple annotations** specify name and string values:
```eol
@colors red, blue, green
```

**Executable annotations** contain expressions:
```eol
$pre i > 0
$post _result > self
operation Integer add(i : Integer) : Integer {
  return self + i;
}
```

### Operation Result Caching

The `@cached` annotation caches parameter-less operation results by reference:

```eol
@cached
operation Integer fibonacci() : Integer {
  if (self = 1 or self = 0) {
    return 1;
  }
  else {
    return (self-1).fibonacci() + (self-2).fibonacci();
  }
}
```

## Type System

### Primitive Types

#### String Operations

| Operation | Signature | Description |
|-----------|-----------|-------------|
| `characterAt` | `(index : Integer) : String` | Character at position |
| `concat` | `(str : String) : String` | Concatenate strings |
| `endsWith` | `(str : String) : Boolean` | Check suffix |
| `escapeXml` | `() : String` | Escape XML characters |
| `firstToLowerCase` | `() : String` | Lowercase first char (alias: `ftlc()`) |
| `firstToUpperCase` | `() : String` | Uppercase first char (alias: `ftuc()`) |
| `isInteger` | `() : Boolean` | Check if parseable as integer |
| `isReal` | `() : Boolean` | Check if parseable as real |
| `isSubstringOf` | `(str : String) : Boolean` | Check if substring |
| `length` | `() : Integer` | String length |
| `matches` | `(reg : String) : Boolean` | Regex match |
| `pad` | `(length : Integer, padding : String, right : Boolean) : String` | Pad string |
| `replace` | `(reg : String, replacement : String) : String` | Regex replace |
| `split` | `(reg : String) : Sequence(String)` | Split by regex |
| `startsWith` | `(str : String) : Boolean` | Check prefix |
| `substring` | `(index : Integer) : String` | Substring from index |
| `substring` | `(startIndex : Integer, endIndex : Integer) : String` | Substring range |
| `toCharSequence` | `() : Sequence(String)` | Convert to char sequence |
| `toLowerCase` | `() : String` | Convert to lowercase |
| `toUpperCase` | `() : String` | Convert to uppercase |
| `trim` | `() : String` | Remove whitespace |

#### Real Operations

| Operation | Signature | Description |
|-----------|-----------|-------------|
| `abs` | `() : Real` | Absolute value |
| `ceiling` | `() : Integer` | Round up |
| `floor` | `() : Integer` | Round down |
| `log` | `() : Real` | Natural logarithm |
| `log10` | `() : Real` | Base-10 logarithm |
| `max` | `(other : Real) : Real` | Maximum |
| `min` | `(other : Real) : Real` | Minimum |
| `pow` | `(exponent : Real) : Real` | Power |
| `round` | `() : Integer` | Round to nearest |

#### Integer Operations (extends Real)

| Operation | Signature | Description |
|-----------|-----------|-------------|
| `iota` | `(end : Integer, step : Integer) : Sequence(Integer)` | Generate sequence |
| `mod` | `(divisor : Integer) : Integer` | Modulo |
| `to` | `(other : Integer) : Sequence(Integer)` | Range sequence |
| `toBinary` | `() : String` | Binary representation |
| `toHex` | `() : String` | Hexadecimal representation |

### Collections

#### Collection Types

| Type | Unique | Ordered |
|------|--------|---------|
| `Bag` | No | No |
| `Sequence` | No | Yes |
| `Set` | Yes | No |
| `OrderedSet` | Yes | Yes |
| `ConcurrentBag` | No | No (thread-safe) |
| `ConcurrentSet` | Yes | No (thread-safe) |

#### Universal Collection Operations

| Operation | Signature | Description |
|-----------|-----------|-------------|
| `add` | `(item : Any) : Boolean` | Add item |
| `addAll` | `(col : Collection) : Boolean` | Add all items |
| `asBag` | `() : Bag` | Convert to Bag |
| `asOrderedSet` | `() : OrderedSet` | Convert to OrderedSet |
| `asSequence` | `() : Sequence` | Convert to Sequence |
| `asSet` | `() : Set` | Convert to Set |
| `clear` | `()` | Remove all items |
| `clone` | `() : Collection` | Create copy |
| `concat` | `() : String` | Join elements |
| `concat` | `(separator : String) : String` | Join with separator |
| `count` | `(item : Any) : Integer` | Count occurrences |
| `excludes` | `(item : Any) : Boolean` | Check not contains |
| `excludesAll` | `(col : Collection) : Boolean` | Check none contained |
| `excluding` | `(item : Any) : Collection` | Remove item (new collection) |
| `excludingAll` | `(col : Collection) : Collection` | Remove all (new collection) |
| `flatten` | `() : Collection` | Flatten nested collections |
| `includes` | `(item : Any) : Boolean` | Check contains |
| `includesAll` | `(col : Collection) : Boolean` | Check all contained |
| `including` | `(item : Any) : Collection` | Add item (new collection) |
| `includingAll` | `(col : Collection) : Collection` | Add all (new collection) |
| `isEmpty` | `() : Boolean` | Check if empty |
| `min` | `() : Real` | Minimum value |
| `min` | `(default : Real) : Real` | Minimum with default |
| `max` | `() : Real` | Maximum value |
| `max` | `(default : Real) : Real` | Maximum with default |
| `notEmpty` | `() : Boolean` | Check if not empty |
| `powerset` | `() : Set` | Power set |
| `product` | `() : Real` | Product of elements |
| `random` | `() : Any` | Random element |
| `remove` | `(item : Any) : Boolean` | Remove item |
| `removeAll` | `(col : Collection) : Boolean` | Remove all items |
| `size` | `() : Integer` | Collection size |
| `sum` | `() : Real` | Sum of elements |

#### Ordered Collection Operations (Sequence, OrderedSet)

| Operation | Signature | Description |
|-----------|-----------|-------------|
| `at` | `(index : Integer) : Any` | Element at index |
| `first` | `() : Any` | First element |
| `fourth` | `() : Any` | Fourth element |
| `indexOf` | `(item : Any) : Integer` | Index of item |
| `invert` | `() : Collection` | Reverse order |
| `last` | `() : Any` | Last element |
| `removeAt` | `(index : Integer) : Any` | Remove at index |
| `second` | `() : Any` | Second element |
| `third` | `() : Any` | Third element |

### First-Order Operations

First-order operations take an iterator and expression/condition. Most support parallel variants.

| Operation | Description |
|-----------|-------------|
| `atLeastNMatch(iterator \| condition, n)` | At least n elements satisfy condition |
| `atMostNMatch(iterator \| condition, n)` | At most n elements satisfy condition |
| `aggregate(iterator \| keyExpr, valueExpr)` | Group by key into Map |
| `closure(iterator \| expression)` | Transitive closure |
| `collect(iterator \| expression)` | Transform elements |
| `count(iterator \| condition)` | Count matching elements |
| `exists(iterator \| condition)` | Any element satisfies |
| `forAll(iterator \| condition)` | All elements satisfy |
| `mapBy(iterator \| expression)` | Group by key into Map |
| `nMatch(iterator \| condition, n)` | Exactly n elements satisfy |
| `none(iterator \| condition)` | No elements satisfy |
| `one(iterator \| condition)` | Exactly one satisfies |
| `reject(iterator \| condition)` | Filter out matching |
| `rejectOne(iterator \| condition)` | Reject first matching |
| `select(iterator \| condition)` | Filter matching |
| `selectByKind(Type)` | Filter by kind |
| `selectByType(Type)` | Filter by exact type |
| `selectOne(iterator \| condition)` | First matching |
| `sortBy(iterator \| expression)` | Sort by expression |

**Examples:**

```eol
// Select all classes with more than 5 attributes
Class.all.select(c | c.attributes.size() > 5)

// Collect all attribute names
Class.all.collect(c | c.name)

// Check if any class is abstract
Class.all.exists(c | c.isAbstract)

// Get transitive closure of superclasses
aClass.closure(c | c.superClass)

// Sort by name
Class.all.sortBy(c | c.name)
```

### Maps

| Operation | Signature | Description |
|-----------|-----------|-------------|
| `clear` | `()` | Remove all entries |
| `containsKey` | `(key : Any) : Boolean` | Check key exists |
| `containsValue` | `(value : Any) : Boolean` | Check value exists |
| `get` | `(key : Any) : Any` | Get value by key |
| `isEmpty` | `() : Boolean` | Check if empty |
| `keySet` | `() : Set` | Get all keys |
| `put` | `(key : Any, value : Any)` | Add/update entry |
| `putAll` | `(map : Map)` | Add all entries |
| `remove` | `(key : Any) : Any` | Remove entry |
| `size` | `() : Integer` | Number of entries |
| `values` | `() : Bag` | Get all values |

Concurrent variant: `ConcurrentMap`

### Tuples

Tuples compose arbitrary data structures:

```eol
var alice = new Tuple;
alice.name = "Alice";
alice.age = 32;

var bob = new Tuple(name = "Bob", age = 28);

var charlie = Tuple{"name" = "Charlie", "age" = 36};
```

### Native Types

Access underlying platform objects (e.g., Java classes):

```eol
var frame = new Native("javax.swing.JFrame");
frame.title = "Opened with EOL";
frame.setBounds(100,100,300,200);
frame.visible = true;

var file = new Native("java.io.File")("myfile.txt");
file.absolutePath.println();

var Collectors = Native("java.util.stream.Collectors");
```

### Model Element Types

Represent metamodel classifiers. Syntax uses `!` separator: `Model!Type` or `Model!Package::Class`.

| Operation | Description |
|-----------|-------------|
| `all()` | All instances |
| `allInstances()` | All instances (alias) |
| `getAllOfKind()` | All instances including subtypes |
| `getAllOfType()` | All instances of exact type |
| `createInstance()` | Create new instance |
| `isInstantiable()` | Check if can be instantiated |

### Creating and Deleting Model Elements

```eol
var t : new Tree;
var p : new Source!Person;
delete t;
```

## Expressions

### Literal Values

```eol
// Integers
42
999
42l  // long

// Reals
42.0
3.14
2f   // float
3D   // double
2e+1 // exponent

// Strings
'single quotes'
"double quotes"

// Boolean
true
false

// Collections
Sequence{}
Set{1, 2, 3}
Bag{1, 1, 2}
OrderedSet{3, 2, 1}

// Maps
Map{"a" = 1, "b" = 2}
```

### Feature Navigation

Use `.` for property access and operation invocation. `->` also available for OCL compatibility; `.` prioritizes user-defined operations, `->` prioritizes built-in.

```eol
"Something".println();

operation Any println() : Any {
  ("Printing : " + self)->println();
}
```

Escape reserved keywords with backticks:
```eol
var op = modelElement.`operation`;
```

### Operators

#### Arithmetical
- `+` (add/concat), `-`, `-` (unary), `*`, `/`
- `+=`, `-=`, `*=`, `/=`
- `++`, `--`

#### Comparison
- `=`, `==`, `<>`, `!=`, `>`, `<`, `>=`, `<=`

#### Logical
- `and`, `or`, `not`, `implies`, `xor`

**Note:** All logical operators have equal precedence (unlike Java).

### Ternary Operator

```eol
var result = 2+2==4 ? "Yes" else "No";
return ((result == "Yes" ? 1 : 0) * 2 == 2).mod(2) == 0;
```

### Safe Navigation and Elvis Operator

```eol
var a = null;
var result = a?.someProperty?.anotherProperty;

var b = a ?: "default";

a ?= "newValue";  // assign if null
```

### Enumerations

Access via `#` operator:
```eol
VisibilityEnum#vk_public
#vk_public           // since 2.5.0
Model!VisibilityEnum#vk_public
```

### Item Selector

For Collections (0-based index):
```eol
var item = x[i];
x[i] = newValue;
```

For Maps:
```eol
var value = map[key];
map[key] = newValue;
```

## Any Type Operations

| Operation | Signature | Description |
|-----------|-----------|-------------|
| `asBag` | `() : Bag` | Wrap in Bag |
| `asBoolean` | `() : Boolean` | Convert to Boolean |
| `asInteger` | `() : Integer` | Convert to Integer |
| `asOrderedSet` | `() : OrderedSet` | Wrap in OrderedSet |
| `asReal` | `() : Real` | Convert to Real |
| `asDouble` | `() : Double` | Convert to Double |
| `asFloat` | `() : Float` | Convert to Float |
| `asSequence` | `() : Sequence` | Wrap in Sequence |
| `asSet` | `() : Set` | Wrap in Set |
| `asString` | `() : String` | Convert to String |
| `asDate` | `(format : String) : java.util.Date` | Parse as date |
| `asVar` | `(name : String) : Any` | Store as variable |
| `err` | `([prefix : String]) : Any` | Print to stderr |
| `errln` | `([prefix : String]) : Any` | Print line to stderr |
| `format` | `([pattern : String]) : String` | Format string |
| `hasProperty` | `(name : String) : Boolean` | Check property exists |
| `ifUndefined` | `(alt : Any) : Any` | Default if undefined |
| `isDefined` | `() : Boolean` | Check if defined |
| `isKindOf` | `(type : Type) : Boolean` | Check kind (includes subtypes) |
| `instanceOf` | `(type : Type) : Boolean` | Alias for isKindOf |
| `isTypeOf` | `(type : Type) : Boolean` | Check exact type |
| `isUndefined` | `() : Boolean` | Check if undefined |
| `owningModel` | `() : Model` | Get containing model |
| `print` | `([prefix : String]) : Any` | Print to stdout |
| `println` | `([prefix : String]) : Any` | Print line to stdout |
| `type` | `() : Type` | Get type |

## Statements

### Variable Declaration

```eol
var i : Integer = 5;
var c : new Uml!Class;
var s1 : Sequence;
var s2 : Sequence<Integer>;
var m1 : Map;
var m2 : Map(String, Integer);
```

Default values: Integer=0, Boolean=false, String="", Real=0.0

**Scope:** Limited to declaring block and nested blocks; shadowing allowed.

### Assignment Statements

```eol
var a : new Uml!Class;
var b = a;
a.name = "Customer";
b.name.println();  // prints "Customer"
```

### Special Assignment Statement

```eol
c.owningTable ::= a.owningClass;
```

Task-specific semantics; used in ETL for automatic equivalent resolution.

### If Statement

```eol
if (a > 0) {
  "A is greater than 0".println();
}
else {
  "A is less equal than 0".println();
}
```

### Switch Statement

No implicit fall-through (unlike Java/C):

```eol
var i = "2";
switch (i) {
  case "1" : "1".println(); 
  case "2" : "2".println();
  case "3" : "3".println();
  default : "default".println(); 
}
// prints "2"
```

Force fall-through with `continue`:

```eol
switch (i) {
  case "2" : "2".println(); continue;
  case "3" : "3".println();
  default : "default".println();
}
// prints "2", "3", "default"
```

### While Statement

```eol
var i : Integer = 0;
while (i < 5) {
  i.println();
  (loopCount - 1).println();  // built-in read-only variable
  i = i+1;
}
```

Built-in `loopCount` variable tracks iterations (starts at 1).

### For Statement

```eol
var col : Sequence = Sequence{"a", 1, 2, 2.5, "b"};
for (r : Real in col) {
  r.print();
  if (hasMore) {",".print();}
}
```

Type-filtered iteration; modifying collections during iteration raises error. Built-in variables: `loopCount`, `hasMore`.

### Break, BreakAll, Continue

```eol
for (i in Sequence{1..3}) {
  if (i = 1) {continue;}
  for (j in Sequence{1..4}) {
    if (j = 2) {break;}
    if (j = 3) {breakAll;}
    (i + "," + j).println();
  }
}
```

- `break`: exit innermost loop
- `breakAll`: exit all outer loops
- `continue`: skip to next iteration

### Throw Statement

```eol
throw 42;
throw "Error!";
```

### Transaction Statement

```eol
transaction {
  var failedProcessors : Set;
  while (failedProcessors.size() < 10) {
    failedProcessors.add(system.processors.random());
  }
  for (processor in failedProcessors) {
    processor.failed = true;
  }
  abort;  // roll back changes
}
```

Commits changes if no errors; rolls back on error or explicit `abort`.

### Extended Properties

Store metadata not in metamodel using tilde prefix:

```eol
for (n in Tree.allInstances.select(t|not t.parent.isDefined())) {
  n.setDepth(0);
}

for (n in Tree.allInstances) {
  (n.name + " " + n.~depth).println();
}

operation Tree setDepth(depth : Integer) {
  self.~depth = depth;
  for (c in self.children) {
    c.setDepth(depth + 1);
  }
}
```

Returns `null` if accessed before assignment.

### Context-Independent User Input

`IUserInput` interface methods:
- `inform(message : String)`
- `confirm(message : String, [default : Boolean]) : Boolean`
- `prompt(message : String, [default : String]) : String`
- `promptInteger(message : String, [default : Integer]) : Integer`
- `promptReal(message : String, [default : Real]) : Real`
- `choose(message : String, options : Sequence, [default : Any]) : Any`
- `chooseMany(message : String, options : Sequence, [default : Sequence]) : Sequence`

Example:
```eol
System.user.promptInteger("Please enter a number", 1);
```
