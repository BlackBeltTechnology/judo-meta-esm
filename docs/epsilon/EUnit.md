# EUnit: Epsilon Unit Testing Framework

EUnit is a unit testing framework designed specifically for model management tasks. It is built on EOL and Apache Ant workflow tasks, providing assertions for comparing models, files, and directories, with support for test reuse across different model sets and data values.

## Key Problems Addressed

EUnit tackles common testing challenges:
- Managing large numbers of models from various sources
- Reusing single models across multiple tasks
- Complex test oracles comparing entire model graphs rather than scalar values
- Technology diversity across modelling platforms
- Integration with continuous integration systems

## Test Organization Structure

### Test Suites

Tests are organized as trees with:
- **Inner nodes:** Group related test cases and define data bindings
- **Leaf nodes:** Define model bindings and run test cases

**Data bindings** repeat all test cases with different values in one or more variables, enabling parametric testing.

**Model bindings** allow developers to repeat a single test case with different subsets of models.

### Test Case Execution Steps

1. Apply ancestor data bindings
2. Run user-defined model setup sections
3. Apply model bindings
4. Run regular setup sections
5. Execute the test case
6. Run teardown sections
7. Tear down data and model bindings

Test results include: SUCCESS, FAILURE, ERROR, or SKIPPED.

## Ant Buildfile Configuration

### EUnit Task Invocation

```xml
<epsilon.eunit src="..."
    [failOnErrors="..."]
    [package=".."]
    [toDir="..."]
    [report="yes|no"]
    [saveModelDeltas="yes|no"]>
    
  (<model ref="OldName" [as="NewName"]/>)*
  (<uses ref="x" [as="y"] />)*
  (<exports ref="z" [as="w"] />)*
  (<parameter name="myparam" value="myvalue" />)*
  (<modelTasks><!-- Zero or more Ant tasks --></modelTasks>)?
</epsilon.eunit>
```

**Key Attributes:**

| Attribute | Description |
|-----------|-------------|
| `src` | Path to EOL file |
| `failOnErrors` | Control build failure behavior (default: true) |
| `package` | Set test package name |
| `toDir` | Output directory for XML reports |
| `report` | Generate JUnit-compatible XML reports (default: yes) |
| `saveModelDeltas` | Save model comparison differences (since v2.4.0) |

Models are implicitly reloaded after each test case ensuring isolation.

## EOL Script Annotations

### Test Annotations

| Annotation | Purpose |
|-----------|---------|
| `@test` / `@Test` | Test case |
| `@setup` / `@Before` | Setup before each test |
| `@teardown` / `@After` | Teardown after each test |
| `@suitesetup` / `@BeforeClass` | Suite-level setup |
| `@suiteteardown` / `@AfterClass` | Suite-level teardown |
| `@model` / `@Model` | Additional model setup sections |

### Data Bindings

Tag with `@data` or `@Data` to repeat tests with different variable values:

```eol
@data x
operation firstLevel() {
    return 1.to(2);
}

@data y
operation secondLevel() {
    return 5.to(6);
}

@setup
operation generateModel() {
    // use x and y
}

@test
operation mytest() {
    // test with generated model
}
```

Multiple `@data` annotations on the same operation create combined parameter sets.

### Model Bindings

Use `$with` or `$onlyWith` Map expressions before test operations:

```eol
$with Map {"" = "A", "Other" = "B"}
$with Map {"" = "B", "Other" = "A"}
@test
operation mytest() {
    // use default and Other models
}

$onlyWith Map { "Model" = "A" }
$onlyWith Map { "Model" = "B" }
@test
operation mytest2() {
    // restricts available models
}
```

Difference: `$with` preserves unlisted models; `$onlyWith` makes them unavailable.

## Built-in Variables and Operations

| Operation | Description |
|-----------|-------------|
| `runTarget(name : String)` | Invoke Ant buildfile target |
| `exportVariable(name : String)` | Export variable for other modules |
| `useVariable(name : String)` | Import previously exported variable |
| `loadHutn(name : String, hutn : String)` | Parse HUTN fragment into EMF model |
| `antProject` | Reference to org.apache.tools.ant.Project |

## Assertion Methods

### Model, File, and Directory Assertions

```eol
// Model equality
assertEqualModels([msg : String,] expectedModel : String, 
                  obtainedModel : String[, options : Map])

assertNotEqualModels([msg : String,] expectedModel : String, 
                     obtainedModel : String)

// File equality
assertEqualFiles(expectedPath : String, obtainedPath : String)

assertEqualFilesIgnoringLineEndings(expectedPath : String, 
                                    obtainedPath : String)

assertNotEqualFiles(expectedPath : String, obtainedPath : String)

assertNotEqualFilesIgnoringLineEndings(expectedPath : String, 
                                       obtainedPath : String)

// Directory equality
assertEqualDirectories(expectedPath : String, obtainedPath : String)

assertNotEqualDirectories(expectedPath : String, obtainedPath : String)
```

### Equality Assertions

```eol
assertEquals([msg : String,] expected : Any, obtained : Any)

assertEquals([msg : String,] expected : Real, obtained : Real, 
             ulps : Integer)

assertNotEquals([msg : String,] expected : Any, obtained : Any)

assertNotEquals([msg : String,] expected : Real, obtained : Real, 
                ulps : Integer)
```

### Boolean and Exception Assertions

```eol
assertTrue([msg : String,] cond : Boolean)

assertFalse([msg : String,] cond : Boolean)

assertError(expr : Any)

assertLineWithMatch([msg : String,] path : String, regexp : String)

assertMatchingLine([msg : String,] path : String, regexp : String)

fail(msg : String)
```

### Model Comparison Options

EMF comparator options:

| Option | Description |
|--------|-------------|
| `"whitespace"` | Set to "ignore" to ignore whitespace in EString values |
| `"ignoreAttributeValueChanges"` | Collection of "package.class.attribute" strings to ignore |
| `"unorderedMoves"` | Set to "ignore" to ignore element order (enabled by default) |

Model comparison is implemented by EMC drivers. EMF models use EMF Compare as their comparison engine.

## Basic Examples

### Simple Test Suite

```eol
@test
operation testAddition() {
    assertEquals(4, 2 + 2);
}

@test
operation testStringLength() {
    assertEquals(5, "hello".length());
}

@test
operation testCollection() {
    var list = Sequence{1, 2, 3};
    assertEquals(3, list.size());
    assertTrue(list.includes(2));
}
```

### Test with Setup and Teardown

```eol
var testModel;

@setup
operation setUp() {
    testModel = new Model!Element;
    testModel.name = "Test";
}

@teardown
operation tearDown() {
    delete testModel;
}

@test
operation testElementCreation() {
    assertTrue(testModel.isDefined());
    assertEquals("Test", testModel.name);
}
```

## Practical Examples

### Example 1: Models and Tasks in Buildfile

Ant buildfile structure:
```xml
<project>
  <target name="run-tests">
    <epsilon.eunit src="test-external.eunit">
      <modelTasks>
        <epsilon.emf.loadModel name="Tree"
            modelfile="tree.model"
            metamodelfile="tree.ecore"
            read="true" store="false"/>
        <epsilon.emf.loadModel name="GraphExpected"
            modelfile="graph.model"
            metamodelfile="graph.ecore"
            read="true" store="false"/>
        <epsilon.emf.loadModel name="Graph"
            modelfile="transformed.model"
            metamodelfile="graph.ecore"
            read="false" store="false"/>
      </modelTasks>
    </epsilon.eunit>
  </target>
  
  <target name="tree2graph">
    <epsilon.etl src="${basedir}/resources/Tree2Graph.etl">
      <model ref="Tree"/>
      <model ref="Graph"/>
    </epsilon.etl>
  </target>
</project>
```

EOL test script:
```eol
@test
operation transformationWorksAsExpected() {
    runTarget("tree2graph");
    assertEqualModels("GraphExpected", "Graph");
}
```

### Example 2: Inlined Models and Tasks

Simplified buildfile:
```xml
<project>
  <target name="run-tests">
    <epsilon.emf.register file="tree.ecore"/>
    <epsilon.emf.register file="graph.ecore"/>
    <epsilon.eunit src="test-inlined.eunit"/>
  </target>
</project>
```

EOL script with HUTN:
```eol
@model
operation loadModels() {
    loadHutn("Tree", '
        @Spec {Metamodel {nsUri: "Tree"}}
        Model {
            Tree "t1" { label : "t1" }
            Tree "t2" {
                label : "t2"
                parent : Tree "t1" 
            }
        }
    ');

    loadHutn("GraphExpected", '
        @Spec {Metamodel {nsUri: "Graph"}}
        Graph { 
            nodes :
                Node "t1" {
                    name : "t1"
                    outgoing : Edge { source : Node "t1" target : Node "t2" }
                },
                Node "t2" {
                    name : "t2"
                }
        }
    ');

    loadHutn("Graph", '@Spec {Metamodel {nsUri: "Graph"}}');
}

@test
operation transformationWorksAsExpected() {
    runETL();
    assertEqualModels("GraphExpected", "Graph");
}

operation runETL() {
    var etlTask = antProject.createTask("epsilon.etl");
    etlTask.setSrc(new Native('java.io.File')(
        antProject.getBaseDir(), 'resources/etl/Tree2Graph.etl'));
    etlTask.createModel().setRef("Tree");
    etlTask.createModel().setRef("Graph");
    etlTask.execute();
}
```

## Data-Driven Tests

```eol
@data input
operation inputValues() {
    return Sequence{1, 2, 3, 4, 5};
}

@data expected
operation expectedValues() {
    return Sequence{1, 4, 9, 16, 25};
}

@test
operation testSquare() {
    assertEquals(expected, input * input);
}
```

## Model Comparison with Options

```eol
@test
operation testModelWithOptions() {
    runTarget("transform");
    
    var options = Map{
        "whitespace" = "ignore",
        "ignoreAttributeValueChanges" = Sequence{
            "mypackage.MyClass.timestamp"
        }
    };
    
    assertEqualModels("Expected", "Actual", options);
}
```

## EVL Results Export

The EVL Ant task allows for exporting its results as a model by setting `exportAsModel` to `true`:

```eol
@test
operation testValidation() {
    var tree = new Tree!Tree;
    tree.label = '1n';
    runTarget('validate-tree');
    
    var errors = EVL!EvlUnsatisfiedConstraint.allInstances;
    assertEquals(1, errors.size);
    
    var error = errors.first;
    assertEquals(tree, error.instance);
    assertEquals(false, error.constraint.isCritique);
    assertEquals('LabelsStartWithT', error.constraint.name);
}
```

## JUnit Integration

EUnit generates reports in the XML format of the Ant `<junit>` task, compatible with:
- Jenkins
- TestNG
- Eclipse JUnit plug-ins

Test naming follows: package (customizable) + filename as class + operation name as method.

## Key Design Characteristics

| Feature | Description |
|---------|-------------|
| Snapshot-based comparison | Model, file and directory comparisons take a snapshot before comparing |
| Pluggable difference viewers | Automatically selected based on operand types |
| CPU and wallclock timing | Logged for performance analysis |
| Preorder tree traversal | Executes tests in defined order with inherited bindings |

## Extending EUnit

### EMC Driver Implementation

Adding support for different modelling technologies requires implementing another driver for EMC. Optional services include model comparison, caching, and reflection.

### Ant Task Integration

Model management tasks should be exposed through Ant tasks and ideally be "EMC-aware," using the EMC model repository directly. This avoids model serialization/deserialization overhead.
