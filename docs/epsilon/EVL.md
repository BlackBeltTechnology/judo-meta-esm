# Epsilon Validation Language (EVL)

EVL enables specification and evaluation of constraints and critiques on models across arbitrary metamodels and modeling technologies. It produces human-readable error messages and executable quick fixes.

## Core Concepts

### Context

Specifies instance types for contained constraints. Optional guards limit applicability to narrower instance subsets. When a guard fails, no contained constraints evaluate.

### Constraint

Defines a name and body (check block). Features:
- Optional guard limiting applicability to specific instances
- Optional message block returning String descriptions of failures
- Optional fixes

### Critique

Captures non-critical model quality issues that don't invalidate models but warrant user attention. Has the same structure as constraints but represents warnings rather than errors.

### Fix

Defines dynamic titles via ExecutableBlock for context-aware messaging. The `do` body contains EOL statements for repair functionality.

### Pre and Post Blocks

Named blocks containing EOL statements executed before constraint evaluation (pre) and after (post).

## Concrete Syntax

### Context and Constraint Structure

```evl
(@lazy)?
context <name> {
    (guard (:expression)|({statementBlock}))?
    (constraint|critique)* 
}

(@lazy)?
(constraint|critique) <name> {
    (guard (:expression)|({statementBlock}))?
    (check (:expression)|({statementBlock}))?
    (message (:expression)|({statementBlock}))? 
    (fix)*
}

fix {
    (guard (:expression)|({statementBlock}))?
    (title (:expression)|({statementBlock}))
    do {
        statementBlock
    } 
}
```

### Pre/Post Blocks

```evl
(pre|post) <name> {
    statement+
}
```

## Execution Semantics

EVL execution proceeds in four phases:

### Phase 1: Pre Blocks
Pre blocks execute in specified order, allowing initialization of shared variables.

### Phase 2: Constraint Evaluation
For each non-lazy context with non-lazy constraints:
1. Collect metamodel class instances
2. Evaluate context guard
3. If satisfied, evaluate each constraint's guard
4. If satisfied, evaluate check body
5. Failed checks add message, instance, constraint, and fixes to ValidationTrace
6. Variables in check are accessible from message and fix guards
7. Guard variables are discarded after evaluation

### Phase 3: Trace Examination
ValidationTrace examination presents unsatisfied constraint messages. Users select fixes for transactional execution via model connectivity framework, preventing model corruption from fix errors.

### Phase 4: Post Blocks
Post section executes for tasks like serializing validation traces or producing result summaries.

## Examples

### Basic Constraint

```evl
context Class {
    constraint HasName {
        check : self.name.isDefined() and self.name.length() > 0
        message : "Class must have a name"
    }
}
```

### Constraint with Guard

```evl
context Class {
    constraint AbstractClassNoInstances {
        guard : self.isAbstract
        check : self.instances.isEmpty()
        message : "Abstract class " + self.name + " cannot have instances"
    }
}
```

### Constraint with Fix

```evl
context Class {
    constraint HasName {
        check : self.name.isDefined() and self.name.length() > 0
        message : "Class must have a name"
        
        fix {
            title : "Set name to 'UnnamedClass'"
            do {
                self.name = "UnnamedClass";
            }
        }
        
        fix {
            title : "Delete the class"
            do {
                delete self;
            }
        }
    }
}
```

### Dynamic Fix Title

```evl
context Attribute {
    constraint ValidType {
        check : self.type.isDefined()
        message : "Attribute " + self.name + " has no type"
        
        fix {
            title : "Set type of " + self.name + " to String"
            do {
                self.type = Type.allInstances.selectOne(t | t.name = "String");
            }
        }
    }
}
```

### Critique (Warning)

```evl
context Class {
    critique ShouldHaveComment {
        check : self.comment.isDefined() and self.comment.length() > 0
        message : "Class " + self.name + " should have a comment"
    }
}
```

### Context-Level Guard

```evl
context Class {
    guard : self.isPublic
    
    constraint PublicClassMustHavePublicConstructor {
        check : self.operations.exists(o | o.isConstructor and o.isPublic)
        message : "Public class " + self.name + " must have a public constructor"
    }
    
    constraint PublicClassMustBeDocumented {
        check : self.documentation.isDefined()
        message : "Public class " + self.name + " must be documented"
    }
}
```

### Lazy Constraints

```evl
context Class {
    @lazy
    constraint HasValidName {
        check : self.name.matches("[A-Z][a-zA-Z0-9]*")
        message : "Class name must start with uppercase letter"
    }
}
```

## Constraint Dependencies

EVL provides built-in operations for capturing conceptual dependencies:

| Operation | Description |
|-----------|-------------|
| `satisfies(constraint : String) : Boolean` | Check if constraint is satisfied |
| `satisfiesAll(constraints : Sequence(String)) : Boolean` | Check if all constraints are satisfied |
| `satisfiesOne(constraints : Sequence(String)) : Boolean` | Check if at least one constraint is satisfied |

When invoked, cached results return if constraints evaluated for instances; otherwise engine evaluates and returns results.

### Example with Dependencies

```evl
context Movie {
    constraint ValidActors {
        guard : self.persons.size() > apm    
        check : self.persons.forAll(p | p.satisfies("HasValidName"))
    }
}

context Person {
    @lazy
    constraint HasValidName {
        check : self.name.isPlain()
    } 

    constraint ValidMovieYears {
        check : self.movies.forAll(m | m.year + 1 > self.birthYear)
    }
}
```

## Comprehensive Example

```evl
pre {
    var numMovies = Movie.all.size();
    var numActors = Person.all.size();
    var apm = numActors / numMovies;
}

context Movie {
    constraint ValidActors {
        guard : self.persons.size() > apm    
        check : self.persons.forAll(p | p.satisfies("HasValidName"))
        message : "Movie " + self.title + " has invalid actor names"
    }
    
    constraint HasTitle {
        check : self.title.isDefined() and self.title.length() > 0
        message : "Movie must have a title"
        
        fix {
            title : "Set title to 'Untitled'"
            do {
                self.title = "Untitled";
            }
        }
    }
    
    constraint ValidYear {
        check : self.year > 1888 and self.year <= 2024
        message : "Movie year must be between 1888 and 2024"
    }
}

context Person {
    @lazy
    constraint HasValidName {
        check : self.name.isPlain()
        message : "Person name contains invalid characters"
    } 

    constraint ValidMovieYears {
        check : self.movies.forAll(m | m.year + 1 > self.birthYear)
        message : "Person " + self.name + " appears in movies before birth"
    }
    
    critique ShouldHaveBio {
        check : self.biography.isDefined()
        message : "Person " + self.name + " should have a biography"
    }
}

operation String isPlain() : Boolean {
    return self.matches("[A-Za-z\\s]+");
}

post {
    ("Actors per Movie=" + apm).println();
    ("# Movies=" + numMovies).println();
    ("# Actors=" + numActors).println();
}
```

## Fix with Guard

```evl
context Attribute {
    constraint UniqueNameInClass {
        check {
            var siblings = self.owner.attributes.excluding(self);
            return not siblings.exists(a | a.name = self.name);
        }
        message : "Attribute " + self.name + " is duplicated in class " + self.owner.name
        
        fix {
            guard : self.usages.isEmpty()
            title : "Delete duplicate attribute " + self.name
            do {
                delete self;
            }
        }
        
        fix {
            title : "Rename attribute to " + self.name + "_copy"
            do {
                self.name = self.name + "_copy";
            }
        }
    }
}
```

## Multi-Line Check Blocks

```evl
context Package {
    constraint NoCyclicDependencies {
        check {
            var visited = Set{};
            var stack = Sequence{self};
            
            while (not stack.isEmpty()) {
                var current = stack.removeAt(0);
                if (visited.includes(current)) {
                    if (current = self) {
                        return false;
                    }
                    continue;
                }
                visited.add(current);
                stack.addAll(current.dependencies);
            }
            return true;
        }
        message : "Package " + self.name + " has cyclic dependencies"
    }
}
```

## Using External Operations

```evl
context Class {
    constraint WellFormedInheritance {
        check : not self.hasCyclicInheritance()
        message : "Class " + self.name + " has cyclic inheritance"
    }
}

operation Class hasCyclicInheritance() : Boolean {
    return self.allSuperClasses().includes(self);
}

operation Class allSuperClasses() : Set {
    var result = Set{};
    if (self.superClass.isDefined()) {
        result.add(self.superClass);
        result.addAll(self.superClass.allSuperClasses());
    }
    return result;
}
```

## Message with Computed Details

```evl
context Method {
    constraint ParameterCountLimit {
        check : self.parameters.size() <= 7
        message {
            return "Method " + self.name + " has " + self.parameters.size() + 
                   " parameters (maximum allowed: 7). Consider refactoring.";
        }
    }
}
```

## Accessing Validation Results

After validation, you can access results in post blocks:

```evl
post {
    var errors = EVL!EvlUnsatisfiedConstraint.allInstances
        .select(e | not e.constraint.isCritique);
    var warnings = EVL!EvlUnsatisfiedConstraint.allInstances
        .select(e | e.constraint.isCritique);
    
    ("Errors: " + errors.size()).println();
    ("Warnings: " + warnings.size()).println();
    
    for (error in errors) {
        ("  - " + error.message).println();
    }
}
```
