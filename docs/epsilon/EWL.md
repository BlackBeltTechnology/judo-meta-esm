# Epsilon Wizard Language (EWL)

EWL is a task-specific language designed for "update transformations in the small" — user-driven modifications to model elements explicitly selected by users, as opposed to batch transformations.

## Purpose

EWL automates recurring model construction and refactoring patterns. Existing transformation languages (QVT, ATL, ETL) operate in batch mode without human interaction, making them unsuitable for interactive refactoring tasks.

**Problem addressed:** Performing repetitive tasks manually is both counter-productive and error-prone.

## Wizard Structure

Wizards contain four components:

| Component | Description |
|-----------|-------------|
| `name` | Unique identifier within a module |
| `guard` | Optional condition determining applicability (must return true/false) |
| `title` | Human-readable description (static string or dynamic expression) |
| `do` | Statement block performing the transformation |

Variables defined in the guard are accessible to title and do sections.

## Concrete Syntax

```ewl
wizard <name> {
    (guard (:expression)|({statementBlock}))?
    (title (:expression)|({statementBlock}))?
    do {
        statementBlock
    }
}
```

## Execution Flow

1. When selection changes, all wizard guards evaluate
2. Matching wizards display titles to users
3. Selected wizard executes its `do` block transactionally
4. Ensures consistency if errors occur (rollback on failure)

## Basic Examples

### Simple Rename Wizard

```ewl
wizard RenameElement {
    guard : self.isKindOf(NamedElement)
    
    title : "Rename " + self.name
    
    do {
        var newName = UserInput.prompt("Enter new name:", self.name);
        if (newName.isDefined() and newName.length() > 0) {
            self.name = newName;
        }
    }
}
```

### Delete Wizard with Confirmation

```ewl
wizard DeleteElement {
    guard : self.isKindOf(ModelElement)
    
    title : "Delete " + self.eClass().name + " '" + self.name + "'"
    
    do {
        if (UserInput.confirm("Are you sure you want to delete " + self.name + "?")) {
            delete self;
        }
    }
}
```

## Complete Examples

### ClassToSingleton Wizard

Converts UML classes to singletons by adding stereotype, static instance attribute, and getInstance() method.

```ewl
wizard ClassToSingleton {
    guard : self.isTypeOf(Class)
    
    title : "Convert " + self.name + " to a singleton"
    
    do {
        // Create getInstance() operation
        var gi : new Operation;
        gi.owner = self;
        gi.name = "getInstance";
        gi.visibility = VisibilityKind#vk_public;
        gi.ownerScope = ScopeKind#sk_classifier;
        
        // Add return parameter
        var ret : new Parameter;
        ret.type = self;
        ret.kind = ParameterDirectionKind#pdk_return;
        gi.parameter = Sequence{ret};
        
        // Create private static instance attribute
        var ins : new Attribute;
        ins.name = "instance";
        ins.type = self;
        ins.visibility = VisibilityKind#vk_private;
        ins.ownerScope = ScopeKind#sk_classifier;
        ins.owner = self;
        
        // Attach singleton stereotype
        self.attachStereotype("singleton");
    }
}

operation ModelElement attachStereotype(name : String) {
    var stereotype : Stereotype;
    stereotype = Stereotype.allInstances.selectOne(s | s.name = name);
    
    if (not stereotype.isDefined()) {
        stereotype = Stereotype.createInstance();
        stereotype.name = name;
        stereotype.namespace = self.namespace;
    }
    self.stereotype.add(stereotype);
}
```

### RenameClass Wizard

Automatically renames classes and updates associated attributes/association ends following naming conventions.

```ewl
wizard RenameClass {
    guard : self.isKindOf(Class)
    
    title : "Rename class " + self.name
    
    do {
        var newName : String;
        newName = UserInput.prompt("New name for class " + self.name);
        
        if (newName.isDefined()) {
            // Find affected elements
            var affectedElements : Sequence;
            affectedElements.addAll(
                AssociationEnd.allInstances.select(ae | ae.participant = self));
            affectedElements.addAll(
                Attribute.allInstances.select(a | a.type = self));
            
            var oldNameToLower : String;
            oldNameToLower = self.name.firstToLowerCase();
            var newNameToLower : String;
            newNameToLower = newName.firstToLowerCase();
            
            // Update references
            for (ae in affectedElements) {
                ae.replaceInName(oldNameToLower, newNameToLower);
                ae.replaceInName(self.name, newName);
            }
            
            // Rename the class
            self.name = newName;
        }
    }
}

operation ModelElement replaceInName(oldString : String, newString : String) {
    if (oldString.isSubstringOf(self.name)) {
        var newName : String;
        newName = self.name.replace(oldString, newString);
        
        if (UserInput.confirm("Rename " + self.name + " to " + newName + "?")) {
            self.name = newName;
        }
    }
}
```

### MoveToPackage Wizard

Relocates multiple model elements to a target package and updates associated connections.

```ewl
wizard MoveToPackage {
    guard {
        var moveTo : Package;
        if (self.isKindOf(Collection)) {
            moveTo = self.select(e | e.isKindOf(Package)).last();
        }
        return moveTo.isDefined();
    }
    
    title : "Move " + (self.size() - 1) + " elements to " + moveTo.name
    
    do {
        for (me in self.excluding(moveTo)) {
            me.namespace = moveTo;
        }
        
        // Update associations
        for (a in Association.allInstances) {
            if (a.connection.forAll(c | self.includes(c.participant))) {
                a.namespace = moveTo;
            }
        }
    }
}
```

## Multi-Selection Wizards

Wizards can operate on multiple selected elements:

```ewl
wizard MakeAllPublic {
    guard {
        if (self.isKindOf(Collection)) {
            return self.forAll(e | e.isKindOf(Class));
        }
        return false;
    }
    
    title : "Make " + self.size() + " classes public"
    
    do {
        for (c in self) {
            c.visibility = VisibilityKind#vk_public;
        }
    }
}
```

## Wizards with Complex Guards

```ewl
wizard ExtractInterface {
    guard {
        if (not self.isTypeOf(Class)) {
            return false;
        }
        // Only for classes with public methods
        return self.operations.exists(o | o.visibility = VisibilityKind#vk_public);
    }
    
    title : "Extract interface from " + self.name
    
    do {
        var iface : new Interface;
        iface.name = "I" + self.name;
        iface.namespace = self.namespace;
        
        // Copy public method signatures
        for (op in self.operations.select(o | o.visibility = VisibilityKind#vk_public)) {
            var newOp : new Operation;
            newOp.name = op.name;
            newOp.returnType = op.returnType;
            newOp.owner = iface;
            
            for (param in op.parameters) {
                var newParam : new Parameter;
                newParam.name = param.name;
                newParam.type = param.type;
                newParam.owner = newOp;
            }
        }
        
        // Make class implement interface
        self.interfaces.add(iface);
    }
}
```

## Wizard with Dynamic Title

```ewl
wizard GenerateGetterSetter {
    guard : self.isTypeOf(Attribute) and 
            self.visibility = VisibilityKind#vk_private
    
    title {
        var hasGetter = self.owner.operations
            .exists(o | o.name = "get" + self.name.ftuc());
        var hasSetter = self.owner.operations
            .exists(o | o.name = "set" + self.name.ftuc());
        
        if (not hasGetter and not hasSetter) {
            return "Generate getter and setter for " + self.name;
        } else if (not hasGetter) {
            return "Generate getter for " + self.name;
        } else if (not hasSetter) {
            return "Generate setter for " + self.name;
        }
        return "Regenerate getter/setter for " + self.name;
    }
    
    do {
        var className = self.owner.name;
        var attrName = self.name;
        var attrType = self.type;
        
        // Generate getter
        var getter : new Operation;
        getter.name = "get" + attrName.ftuc();
        getter.visibility = VisibilityKind#vk_public;
        getter.owner = self.owner;
        
        var retParam : new Parameter;
        retParam.type = attrType;
        retParam.kind = ParameterDirectionKind#pdk_return;
        getter.parameters.add(retParam);
        
        // Generate setter
        var setter : new Operation;
        setter.name = "set" + attrName.ftuc();
        setter.visibility = VisibilityKind#vk_public;
        setter.owner = self.owner;
        
        var setParam : new Parameter;
        setParam.name = attrName;
        setParam.type = attrType;
        setParam.kind = ParameterDirectionKind#pdk_in;
        setter.parameters.add(setParam);
    }
}
```

## User Input Operations

EWL provides access to user input facilities:

| Operation | Description |
|-----------|-------------|
| `UserInput.prompt(message, default)` | Prompt for string input |
| `UserInput.confirm(message)` | Yes/No confirmation |
| `UserInput.promptInteger(message, default)` | Prompt for integer |
| `UserInput.promptReal(message, default)` | Prompt for real number |
| `UserInput.choose(message, options, default)` | Single selection from list |
| `UserInput.chooseMany(message, options, default)` | Multiple selection from list |

### Example with Multiple Inputs

```ewl
wizard AddAttribute {
    guard : self.isTypeOf(Class)
    
    title : "Add attribute to " + self.name
    
    do {
        var name = UserInput.prompt("Attribute name:");
        if (not name.isDefined()) return;
        
        var types = Sequence{"String", "Integer", "Boolean", "Real"};
        var typeName = UserInput.choose("Select type:", types, "String");
        
        var visibility = UserInput.choose("Visibility:",
            Sequence{"public", "private", "protected"}, "private");
        
        var attr : new Attribute;
        attr.name = name;
        attr.owner = self;
        
        // Set visibility
        switch (visibility) {
            case "public": attr.visibility = VisibilityKind#vk_public;
            case "private": attr.visibility = VisibilityKind#vk_private;
            case "protected": attr.visibility = VisibilityKind#vk_protected;
        }
        
        // Set type
        attr.type = PrimitiveType.allInstances.selectOne(t | t.name = typeName);
        
        if (UserInput.confirm("Generate getter and setter?")) {
            self.generateGetterSetter(attr);
        }
    }
}

operation Class generateGetterSetter(attr : Attribute) {
    // Generate getter
    var getter : new Operation;
    getter.name = "get" + attr.name.ftuc();
    getter.owner = self;
    // ... (parameter setup)
    
    // Generate setter
    var setter : new Operation;
    setter.name = "set" + attr.name.ftuc();
    setter.owner = self;
    // ... (parameter setup)
}
```

## Reusable Operations

Define helper operations for common patterns:

```ewl
wizard ApplyDesignPattern {
    guard : self.isTypeOf(Class)
    
    title : "Apply design pattern to " + self.name
    
    do {
        var patterns = Sequence{"Singleton", "Factory", "Observer", "Decorator"};
        var pattern = UserInput.choose("Select pattern:", patterns);
        
        switch (pattern) {
            case "Singleton": self.applySingleton();
            case "Factory": self.applyFactory();
            case "Observer": self.applyObserver();
            case "Decorator": self.applyDecorator();
        }
    }
}

operation Class applySingleton() {
    // Singleton implementation
}

operation Class applyFactory() {
    // Factory implementation
}

operation Class applyObserver() {
    // Observer implementation
}

operation Class applyDecorator() {
    // Decorator implementation
}
```

## Key Features

- **User Input:** Built-in `UserInput.prompt()` and `UserInput.confirm()` for interactive refinement
- **Transactional Execution:** Changes roll back on errors
- **Variable Scope:** Guard variables accessible in title and do sections
- **Model Querying:** EOL expression capabilities for navigation and filtering
- **Reusable Operations:** Define helper operations for common patterns
