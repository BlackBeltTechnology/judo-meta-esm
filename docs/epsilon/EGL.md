# Epsilon Generation Language (EGL)

EGL is a model-to-text transformation (M2T) language that can be used to transform models into various types of textual artifacts, including code (e.g., Java), reports (e.g., in HTML/LaTeX), images (e.g., using Graphviz).

## Core Concepts

### Abstract Syntax

EGL programs comprise sections:
- **Static sections**: emitted verbatim to output
- **Dynamic sections**: executed to control text generation
- **Dynamic output sections**: shorthand for outputting from dynamic sections

## Concrete Syntax

### Basic Template Structure

EGL uses `[%` and `%]` delimiters to separate dynamic sections from static content:

```egl
[% for (i in Sequence{1..5}) { %]
i is [%=i%]
[% } %]
```

The `[%=expr%]` construct appends expression results to output.

### Model-Based Example

```egl
[% for (c in Class.all) { %]
[%=c.name%]
[% } %]
```

### Comments and Markers

Standard EOL comments work in dynamic sections:

```egl
[% // This is a comment %]
[* This is a comment block *]
[*- This is a highlighted marker *]
```

## User-Defined Operations

Standard operations append directly to output:

```egl
[% c.declaration(); %]

[% operation Class declaration() { %]
[%=self.visibility%] class [%=self.name%] {}
[% } %]
```

### @template Annotation

The `@template` annotation returns text instead of appending:

```egl
[%=c.declaration()%]

[% @template
   operation Class declaration() { %]
[%=self.visibility%] class [%=self.name%] {}
[% } %]
```

Operations can be non-generative (queries or model modifications).

## OutputBuffer Operations

The `out` variable provides text management:

| Operation | Purpose |
|-----------|---------|
| `print(object)` | Append string representation |
| `println(object)` | Append with newline |
| `chop(numberOfChars)` | Remove characters from end |
| `setContentType(contentType)` | Set target language |
| `preserve(...)` | Create protected regions |
| `startPreserve()` / `stopPreserve()` | Bracket protected regions |
| `setIndenters(collection)` | Configure indentation characters |

### Example

```egl
[%
out.println("// Generated code");
out.print("public class ");
out.print(c.name);
out.println(" {");
out.println("}");
%]
```

## Co-ordination Engine

### Template Type Operations

```egl
[%
var t : Template = TemplateFactory.load("ClassNames.egl");
t.generate("Output.txt");
%]
```

| Operation | Function |
|-----------|----------|
| `populate(name, value)` | Pass variables to template |
| `process()` | Execute, return generated text |
| `generate(destination)` | Execute, write to destination |
| `append(destination)` | Append to existing file |
| `setFormatter(formatter)` | Apply formatting |

### TemplateFactory Operations

```egl
[%
TemplateFactory.setTemplateRoot("/usr/franz/templates");
TemplateFactory.setOutputRoot("/tmp/output");

var interface : Template = 
    TemplateFactory.prepare("public interface [%=root.name%] {}");
var implementation : Template = 
    TemplateFactory.load("Class2Impl.egl");

for (c in Class.all) {
    interface.populate("root", c);    
    interface.generate("I" + c.name + ".java");
    implementation.populate("root", c);
    implementation.generate(c.name + ".java");
}
%]
```

| Operation | Purpose |
|-----------|---------|
| `load(path)` | Load template from file |
| `prepare(code)` | Create template from string |
| `setOutputRoot(path)` | Set default output directory |
| `setTemplateRoot(path)` | Set default template directory |
| `setDefaultFormatter(formatter)` | Apply default formatting |

## Complete Examples

### Java Class Generator

```egl
[% import "operations.eol"; %]
package [%=c.package.name%];

[% for (imp in c.getImports()) { %]
import [%=imp%];
[% } %]

/**
 * [%=c.documentation%]
 */
public [%=c.isAbstract ? "abstract " : ""%]class [%=c.name%][% if (c.superClass.isDefined()) { %] extends [%=c.superClass.name%][% } %] {

[% for (attr in c.attributes) { %]
    private [%=attr.type.name%] [%=attr.name%];
[% } %]

[% for (attr in c.attributes) { %]
    public [%=attr.type.name%] get[%=attr.name.ftuc()%]() {
        return this.[%=attr.name%];
    }
    
    public void set[%=attr.name.ftuc()%]([%=attr.type.name%] [%=attr.name%]) {
        this.[%=attr.name%] = [%=attr.name%];
    }

[% } %]
}
```

### HTML Report Generator

```egl
<!DOCTYPE html>
<html>
<head>
    <title>Model Report</title>
    <style>
        table { border-collapse: collapse; width: 100%; }
        th, td { border: 1px solid black; padding: 8px; text-align: left; }
        th { background-color: #f2f2f2; }
    </style>
</head>
<body>
    <h1>Classes in Model</h1>
    <table>
        <tr>
            <th>Name</th>
            <th>Attributes</th>
            <th>Operations</th>
        </tr>
[% for (c in Class.all.sortBy(c | c.name)) { %]
        <tr>
            <td>[%=c.name%]</td>
            <td>[%=c.attributes.size()%]</td>
            <td>[%=c.operations.size()%]</td>
        </tr>
[% } %]
    </table>
    <p>Generated on [%=Native("java.util.Date").new()%]</p>
</body>
</html>
```

## Merge Engine

Protected regions preserve hand-written code across regenerations:

### Single-Line Protected Region

```egl
[%=out.preserve("/*", "*/", "anId", true, "System.out.println(foo);")%]
```

### Multi-Line Protected Region

```egl
[%=out.startPreserve("/*", "*/", "anId", true)%]
System.out.println(foo);
[%=out.stopPreserve()%]
```

### Content Type Shorthand

After setting the content type:

```egl
[% out.setContentType("Java"); %]
[%=out.preserve("anId", true, "System.out.println(foo);")%]
```

### Static Section Syntax

```egl
[% out.setContentType("Java"); %]
// protected region anId [on|off] begin
System.out.println(foo);
// protected region anId end
```

### Merge Logic

| Generated | Existing | Source |
|-----------|----------|--------|
| On | On | Existing |
| On | Off | Generated |
| On | Absent | Generated |
| Off | On | Existing |
| Off | Off | Generated |
| Off | Absent | Generated |

### Complete Protected Region Example

```egl
package [%=c.package.name%];

public class [%=c.name%] {

[% for (attr in c.attributes) { %]
    private [%=attr.type.name%] [%=attr.name%];
[% } %]

    // protected region customFields on begin
    // Add your custom fields here
    // protected region customFields end

[% for (attr in c.attributes) { %]
    public [%=attr.type.name%] get[%=attr.name.ftuc()%]() {
        return this.[%=attr.name%];
    }
    
    public void set[%=attr.name.ftuc()%]([%=attr.type.name%] [%=attr.name%]) {
        // protected region set[%=attr.name.ftuc()%] on begin
        this.[%=attr.name%] = [%=attr.name%];
        // protected region set[%=attr.name.ftuc()%] end
    }
[% } %]

    // protected region customMethods on begin
    // Add your custom methods here
    // protected region customMethods end
}
```

## Formatters

### Using Built-in Formatters

```egl
[%
var f = new Native("org.eclipse.epsilon.egl.formatter.language.XmlFormatter");
var t = TemplateFactory.load("generate_some_xml.egl");
t.setFormatter(f);
t.generate("formatted.xml");
%]
```

### Custom Formatter Implementation (Java)

```java
import org.eclipse.epsilon.egl.formatter.Formatter;

public class UppercaseFormatter implements Formatter {
    @Override
    public String format(String text) {
        return text.toUpperCase();
    }
}
```

## Outdentation

The `-%]` syntax removes indentation from nested block content:

```egl
digraph G {
    [%for (t in Transition.all){-%]
        [%=t.from.name%] -> [%=t.to.name%]
    [%}%]
}
```

Works with `if`, `switch`, `while` statements.

### Without Outdentation

```egl
digraph G {
    [%for (t in Transition.all){%]
    [%=t.from.name%] -> [%=t.to.name%]
    [%}%]
}
```

Output:
```
digraph G {
        A -> B
        B -> C
}
```

### With Outdentation

```egl
digraph G {
    [%for (t in Transition.all){-%]
    [%=t.from.name%] -> [%=t.to.name%]
    [%}%]
}
```

Output:
```
digraph G {
    A -> B
    B -> C
}
```

## Calling Sub-Templates

### Basic Template Invocation

```egl
[%
var classTemplate = TemplateFactory.load("class.egl");

for (c in Class.all) {
    classTemplate.populate("theClass", c);
    classTemplate.generate(c.name + ".java");
}
%]
```

### Passing Multiple Variables

```egl
[%
var template = TemplateFactory.load("method.egl");
template.populate("method", m);
template.populate("owner", c);
template.populate("config", config);
var result = template.process();
%]
[%=result%]
```

### Template with Return Value

```egl
[% // main.egl %]
[% for (c in Class.all) { %]
[%=c.generateClass()%]
[% } %]

[% @template
operation Class generateClass() { %]
public class [%=self.name%] {
[% for (attr in self.attributes) { %]
    [%=attr.generateField()%]
[% } %]
}
[% } %]

[% @template
operation Attribute generateField() { %]
    private [%=self.type.name%] [%=self.name%];
[% } %]
```

## Traceability API

Access transformation audit information programmatically:

```java
EglTemplateFactoryModuleAdapter module = 
    new EglTemplateFactoryModuleAdapter(new EglTemplateFactory());
boolean parsed = module.parse(new File("myTemplate.egl"));

if (parsed && module.getParseProblems().isEmpty()) {
    module.execute();
    Template base = module.getContext().getBaseTemplate();
    // traverse template hierarchy
}
```

## Whitespace Control

### Trimming Leading Whitespace

Use `[%-` to trim leading whitespace:

```egl
[% for (c in Class.all) { -%]
    [%=c.name%]
[% } %]
```

### Trimming Trailing Whitespace

Use `-%]` to trim trailing whitespace:

```egl
[% for (c in Class.all) {%]
[%=c.name-%]
[% } %]
```

### Complete Whitespace Control

```egl
[%- for (c in Class.all) { -%]
[%=c.name%]
[%- } -%]
```
