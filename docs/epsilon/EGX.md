# Epsilon Generation Language Co-Ordination (EGX)

EGX is a rule-based co-ordination language designed for automating the parametrised execution of model-to-text template transformations. It works in conjunction with EGL (Epsilon Generation Language) to coordinate the generation of multiple files from models.

## Core Components

EGX is built on top of EGL and orchestrates template execution through generation rules.

## GenerationRule Structure

A GenerationRule consists of optional blocks executed in order:

| Block | Purpose |
|-------|---------|
| `transform` | Parameter binding to iterate over element collections |
| `guard` | Conditional execution (default: true) |
| `pre` | Setup and preprocessing code |
| `overwrite` / `merge` / `append` / `patch` | File handling options |
| `template` | Path to EGL template file |
| `parameters` | Key-value variable mappings for templates |
| `target` | Output file path specification |
| `formatter` | Post-processing implementation |
| `post` | Cleanup and aggregation logic |

## Concrete Syntax

```egx
rule <name> 
    transform <variable> : <type> {
    
    guard : <boolean-expression>
    
    pre {
        <statements>
    }
    
    template : <template-path-expression>
    
    parameters : Map {
        <key> = <value>,
        ...
    }
    
    target : <target-path-expression>
    
    overwrite : <boolean-expression>
    
    formatter : <formatter-expression>
    
    post {
        <statements>
    }
}
```

## Complete Examples

### Basic Class to Java File Generation

```egx
rule Class2Java
    transform c : Class {
    
    guard : c.name.length() > 2
    
    template : "templates/class2java.egl"
    
    parameters : Map {
        "class" = c,
        "package" = c.package
    }
    
    target : "src/" + c.package.name.replace(".", "/") + "/" + c.name + ".java"
}
```

### Generation with Preprocessing

```egx
rule Entity2Repository
    transform e : Entity {
    
    guard : e.isPersistent
    
    pre {
        var imports = e.getRequiredImports();
        var tableName = e.name.camelToSnake();
    }
    
    template : "templates/repository.egl"
    
    parameters : Map {
        "entity" = e,
        "imports" = imports,
        "tableName" = tableName
    }
    
    target : "src/main/java/" + e.package.path() + "/" + e.name + "Repository.java"
    
    post {
        ("Generated repository for " + e.name).println();
    }
}
```

### Conditional Template Selection

```egx
rule Class2File
    transform c : Class {
    
    template {
        if (c.isInterface) {
            return "templates/interface.egl";
        } else if (c.isAbstract) {
            return "templates/abstractClass.egl";
        } else {
            return "templates/class.egl";
        }
    }
    
    target : "output/" + c.name + ".java"
}
```

### File Handling Options

```egx
// Overwrite existing files (default behavior)
rule OverwriteExample
    transform c : Class {
    
    template : "class.egl"
    target : c.name + ".java"
    overwrite : true
}

// Append to existing files
rule AppendExample
    transform c : Class {
    
    template : "classEntry.egl"
    target : "all-classes.txt"
    
    // Use append instead of overwrite
    append : true
}

// Merge with protected regions
rule MergeExample
    transform c : Class {
    
    template : "classWithProtected.egl"
    target : c.name + ".java"
    merge : true
}
```

### Using Formatters

```egx
rule Class2Java
    transform c : Class {
    
    template : "class.egl"
    target : c.name + ".java"
    
    formatter : new Native("org.eclipse.epsilon.egl.formatter.language.JavaFormatter")
}

rule Model2Xml
    transform m : Model {
    
    template : "model.egl"
    target : m.name + ".xml"
    
    formatter : new Native("org.eclipse.epsilon.egl.formatter.language.XmlFormatter")
}
```

### Aggregation in Post Block

```egx
pre {
    var totalSize = 0;
    var generatedFiles = Sequence{};
}

rule Class2Java
    transform c : Class {
    
    template : "class.egl"
    target : "output/" + c.name + ".java"
    
    post {
        var file = new Native("java.io.File")(target);
        totalSize = totalSize + file.length();
        generatedFiles.add(target);
    }
}

post {
    ("Total generated: " + generatedFiles.size() + " files").println();
    ("Total size: " + totalSize + " bytes").println();
}
```

## Parallel Execution

EGX supports parallel execution via the `@parallel` annotation:

```egx
@parallel
rule Class2Java
    transform c : Class {
    
    template : "class.egl"
    target : c.name + ".java"
}
```

**Note:** When using parallel execution, ensure your templates are thread-safe and don't share mutable state.

## Multiple Rules

```egx
pre {
    "Starting generation".println();
}

rule Class2Interface
    transform c : Class {
    
    guard : c.isPublic
    
    template : "interface.egl"
    
    parameters : Map {
        "class" = c
    }
    
    target : "src/main/java/" + c.packagePath() + "/I" + c.name + ".java"
}

rule Class2Implementation
    transform c : Class {
    
    guard : c.isPublic
    
    template : "implementation.egl"
    
    parameters : Map {
        "class" = c
    }
    
    target : "src/main/java/" + c.packagePath() + "/" + c.name + "Impl.java"
}

rule Class2Test
    transform c : Class {
    
    guard : c.isPublic and not c.isAbstract
    
    template : "test.egl"
    
    parameters : Map {
        "class" = c
    }
    
    target : "src/test/java/" + c.packagePath() + "/" + c.name + "Test.java"
    
    overwrite : false  // Don't overwrite existing tests
}

post {
    "Generation complete".println();
}
```

## Dynamic Parameters

```egx
rule Entity2Crud
    transform e : Entity {
    
    pre {
        var config = new Tuple;
        config.generateCreate = true;
        config.generateRead = true;
        config.generateUpdate = e.isEditable;
        config.generateDelete = e.isDeletable;
    }
    
    template : "crud.egl"
    
    parameters : Map {
        "entity" = e,
        "config" = config,
        "timestamp" = Native("java.time.LocalDateTime").now()
    }
    
    target : e.name + "Controller.java"
}
```

## Guard with Complex Logic

```egx
rule Class2Dto
    transform c : Class {
    
    guard {
        // Skip internal classes
        if (c.name.startsWith("_")) {
            return false;
        }
        // Skip classes without attributes
        if (c.attributes.isEmpty()) {
            return false;
        }
        // Only generate for annotated classes
        return c.annotations.exists(a | a.name = "GenerateDto");
    }
    
    template : "dto.egl"
    target : c.name + "Dto.java"
}
```

## Using Operations

```egx
rule Class2File
    transform c : Class {
    
    template : "class.egl"
    target : c.getOutputPath()
}

operation Class getOutputPath() : String {
    var base = "output/";
    if (self.package.isDefined()) {
        base = base + self.package.name.replace(".", "/") + "/";
    }
    return base + self.name + ".java";
}

operation Class packagePath() : String {
    if (self.package.isDefined()) {
        return self.package.name.replace(".", "/");
    }
    return "";
}
```

## Template Caching

EGX automatically caches templates to optimize performance when the same template is used for multiple elements. The execution algorithm iterates through rules sequentially, caching templates as they are loaded.

## Variable Scope

Variables defined in earlier blocks remain accessible in later blocks:

```egx
rule Class2Java
    transform c : Class {
    
    pre {
        var className = c.name;
        var hasAttributes = c.attributes.notEmpty();
    }
    
    // className and hasAttributes are available here
    guard : hasAttributes
    
    template : "class.egl"
    
    // Still available in parameters
    parameters : Map {
        "name" = className
    }
    
    // And in target
    target : className + ".java"
    
    // And in post
    post {
        (className + " generated").println();
    }
}
```
