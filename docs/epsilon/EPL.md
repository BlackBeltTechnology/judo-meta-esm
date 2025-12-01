# Epsilon Pattern Language (EPL)

EPL contributes pattern matching capabilities to Epsilon. It identifies specific patterns within models and is particularly useful for analyzing complex model structures like Java source code via MoDisco.

## Core Concepts

### Module Organization

Modules contain named patterns and optional pre/post statement blocks. EPL can import other EPL and EOL modules.

### Pattern Components

A pattern consists of:
- Named and typed roles
- Match conditions (EOL expressions)
- Optional `onmatch` and `nomatch` blocks
- `do` blocks for post-match operations

## Concrete Syntax

```epl
pattern <name>
    <role1> : <Type1>,
    <role2> : <Type2>,
    ... {

    (guard : <boolean-expression>)?
    (match : <boolean-expression>)?
    
    (onmatch {
        <statements>
    })?
    
    (nomatch {
        <statements>
    })?
    
    (do {
        <statements>
    })?
}
```

## Basic Examples

### Simple Pattern

```epl
pattern PublicClass
    class : Class {

    match : class.visibility = #public
}
```

### Multi-Role Pattern

```epl
pattern InheritanceRelation
    parent : Class,
    child : Class {

    match : child.superClass = parent
}
```

### PublicField Pattern (Java Analysis)

```epl
pattern PublicField
    class : ClassDeclaration,
    field : FieldDeclaration,
    setter : MethodDeclaration,
    getter : MethodDeclaration {

    match : class.bodyDeclarations.includes(field) and
            class.bodyDeclarations.includes(setter) and
            class.bodyDeclarations.includes(getter) and 
            setter.name = "set" + field.getName() and
            (getter.name = "get" + field.getName() or
             getter.name = "is" + field.getName()) 
}
```

## Role Features

### Static Domains (in keyword)

Computed once, independent of other role bindings:

```epl
pattern ClassWithManyAttributes
    class : Class in Class.all.select(c | c.attributes.size() > 10) {

    match : true
}
```

### Dynamic Domains (from keyword)

Recomputed per iteration, dependent on other roles:

```epl
pattern PublicField
    class : ClassDeclaration,
    field : FieldDeclaration
        from: class.bodyDeclarations,
    setter : MethodDeclaration
        from: class.bodyDeclarations
        guard: setter.name = "set" + field.getName(),
    getter : MethodDeclaration
        from: class.bodyDeclarations 
        guard : getter.name = "get" + field.getName() or
                getter.name = "is" + field.getName() { 
                
    // Empty match block - conditions in role guards
}
```

### Role Guards

Individual roles can have guards:

```epl
pattern GetterSetter
    class : Class,
    field : Attribute
        from: class.attributes
        guard: field.visibility = #private,
    getter : Method
        from: class.methods
        guard: getter.name = "get" + field.name.ftuc(),
    setter : Method
        from: class.methods
        guard: setter.name = "set" + field.name.ftuc() {
}
```

### Negative Roles

Roles prefixed with `no` keyword match absence of elements:

```epl
pattern OrphanAttribute
    class : Class,
    attr : Attribute
        from: class.attributes,
    no getter : Method
        from: class.methods
        guard: getter.name = "get" + attr.name.ftuc() {

    onmatch {
        ("Orphan attribute: " + class.name + "." + attr.name).println();
    }
}
```

### Optional Roles

```epl
pattern ClassWithOptionalDocs
    class : Class,
    docs : Documentation
        from: class.documentation
        optional: true {

    onmatch {
        if (docs.isDefined()) {
            "Class has docs".println();
        } else {
            "Class lacks docs".println();
        }
    }
}
```

Conditional optionality:

```epl
pattern FlexibleGetter
    field : Attribute,
    getter : Method
        optional: field.type.name = "Boolean" {
        
    // Getter optional only for Boolean fields
}
```

### Active Roles

Roles can be deactivated based on other bindings:

```epl
pattern GetterOrIs
    field : Attribute,
    getGetter : Method
        from: field.owner.methods
        guard: getGetter.name = "get" + field.name.ftuc(),
    isGetter : Method
        from: field.owner.methods
        guard: isGetter.name = "is" + field.name.ftuc()
        active: getGetter.isUndefined() {

    // isGetter only tried if getGetter not found
}
```

### Role Cardinality

Square bracket notation specifies bounds:

```epl
pattern ClassWithManyAttributes
    class : Class,
    attrs : Attribute[5..*]
        from: class.attributes {

    // Matches only if class has 5+ attributes
}

pattern SmallClass
    class : Class,
    attrs : Attribute[0..3]
        from: class.attributes {

    // Matches only if class has 0-3 attributes
}

pattern ExactlyThreeOperations
    class : Class,
    ops : Operation[3]
        from: class.operations {
}
```

Cardinality notations:
- `[*]` or `[0..*]` - Zero or more
- `[+]` or `[1..*]` - One or more
- `[n]` - Exactly n
- `[n..m]` - Between n and m

## Execution Semantics

### Process Order

1. Execute pre blocks
2. Iterate all pattern combinations
3. Evaluate match conditions
4. Execute `onmatch` (successful) or `nomatch` (failed) blocks
5. Execute `do` blocks for all successful matches
6. Execute post blocks

### Execution Modes

**One-off:** Patterns evaluated once

**Iterative:** Repeats until no new matches or max iterations reached

## Pattern Matching Output

Execution produces a **PatternMatchModel** implementing IModel interface, containing:
- Match instances for each pattern
- Type instances for each role

### Example Output Types

For pattern `PublicField`:
- `PublicField` (matches)
- `PublicFieldClass` (matched classes)
- `PublicFieldField` (matched fields)
- `PublicFieldSetter` (matched setters)
- `PublicFieldGetter` (matched getters)

## Memoization for Performance

```epl
pre {
    var methodMap = MethodDeclaration.all.mapBy(m | m.name);
}

operation getMethods(name : String) : Sequence(MethodDeclaration) {
    var methods = methodMap.get(name);
    if (methods.isDefined()) return methods;
    else return new Sequence;
}

pattern OptimizedPublicField
    class : ClassDeclaration,
    field : FieldDeclaration
        from: class.bodyDeclarations,
    setter : MethodDeclaration
        from: getMethods("set" + field.getName()),
    getter : MethodDeclaration
        from: getMethods("get" + field.getName()).
              includingAll(getMethods("is" + field.getName())) {
}
```

## Interoperability with Other Languages

### EVL Validation on Patterns

```evl
context Patterns!PublicField {
    guard : self.field.type.isDefined()
    
    constraint GetterAndFieldSameType { 
        check : self.getter.returnType.type = self.field.type.type
        
        message : "The getter of " + self.class.name + "." +
                  self.field.fragments.at(0).name +
                  " does not have the same type as the field itself"
    }
}
```

### ETL Transformation with Patterns

```etl
rule FieldDeclaration2Property
    transform s : Java!FieldDeclaration
    to t : Uml!Property {

    t.name = s.getName();
    
    if (s.instanceOf(Patterns!PublicFieldField)) {
        t.visibility = Uml!VisibilityKind#public;
    }
}
```

### Ant Workflow Integration

```xml
<project>
    <target name="analyze">
        <!-- Run pattern matching -->
        <epsilon.epl src="publicfield.epl" exportAs="Patterns">
            <model ref="Java"/>
        </epsilon.epl>
        
        <!-- Validate patterns -->
        <epsilon.evl src="constraints.evl"> 
            <model ref="Patterns"/>
            <model ref="Java"/>
        </epsilon.evl>
    </target>
</project>
```

## Complete Examples

### Design Pattern Detection

```epl
pre {
    "Detecting design patterns".println();
}

pattern Singleton
    class : Class,
    instance : Attribute
        from: class.attributes
        guard: instance.isStatic and 
               instance.type = class and
               instance.visibility = #private,
    getInstance : Method
        from: class.methods
        guard: getInstance.name = "getInstance" and
               getInstance.isStatic and
               getInstance.returnType = class {

    onmatch {
        ("Found Singleton: " + class.name).println();
    }
}

pattern Observer
    subject : Class,
    observer : Interface,
    observers : Attribute
        from: subject.attributes
        guard: observers.type.isCollection() and
               observers.type.elementType = observer,
    attach : Method
        from: subject.methods
        guard: attach.name.toLowerCase().contains("attach") or
               attach.name.toLowerCase().contains("register"),
    notify : Method
        from: subject.methods
        guard: notify.name.toLowerCase().contains("notify") {

    onmatch {
        ("Found Observer: subject=" + subject.name + 
         ", observer=" + observer.name).println();
    }
}

pattern Factory
    factory : Class,
    product : Class,
    create : Method
        from: factory.methods
        guard: create.name.startsWith("create") and
               create.returnType = product {

    match : product.isAbstract or product.isInterface
    
    onmatch {
        ("Found Factory: " + factory.name + 
         " creates " + product.name).println();
    }
}

post {
    var singletons = Patterns!Singleton.all.size();
    var observers = Patterns!Observer.all.size();
    var factories = Patterns!Factory.all.size();
    
    ("Summary:").println();
    ("  Singletons: " + singletons).println();
    ("  Observers: " + observers).println();
    ("  Factories: " + factories).println();
}
```

### Code Smell Detection

```epl
pattern LongParameterList
    method : Method,
    params : Parameter[6..*]
        from: method.parameters {

    onmatch {
        ("Long parameter list: " + method.owner.name + "." + 
         method.name + " has " + params.size() + " parameters").println();
    }
}

pattern GodClass
    class : Class,
    methods : Method[20..*]
        from: class.methods,
    attributes : Attribute[15..*]
        from: class.attributes {

    onmatch {
        ("God class detected: " + class.name).println();
    }
}

pattern FeatureEnvy
    class : Class,
    method : Method
        from: class.methods,
    other : Class
        in: Class.all.excluding(class) {

    match {
        var ownAccesses = method.accessedAttributes
            .select(a | a.owner = class).size();
        var otherAccesses = method.accessedAttributes
            .select(a | a.owner = other).size();
        return otherAccesses > ownAccesses * 2;
    }
    
    onmatch {
        ("Feature envy: " + class.name + "." + method.name +
         " envies " + other.name).println();
    }
}
```

### Accessing Match Results

```epl
post {
    // Access all pattern matches
    for (match in Patterns!PublicField.all) {
        ("Class: " + match.class.name).println();
        ("Field: " + match.field.name).println();
        ("Getter: " + match.getter.name).println();
        ("Setter: " + match.setter.name).println();
        "---".println();
    }
}
```
