# esm-ui-model Specification

## Purpose
Defines the UI modeling capabilities of the ESM metamodel — the component hierarchy for views, forms, and tables, the widget types, layout system, data binding between UI components and domain features, action handling, and tabular representations. This package generates the front-end structure of the application.

## Architecture

### Page Types (owned by TransferObjectType)

```
TransferObjectType
├── view: TransferObjectView [0..1]     ── read-only display page
├── form: TransferObjectForm [0..1]     ── editable creation page
└── table: TransferObjectTable [0..1]   ── list/grid page
```

### Component Hierarchy

```
VisualElement (abstract, NamedElement)
│  label, iconName, customImplementation, subTheme
│
├── FormElement (abstract)
│   ├── Container (abstract)
│   │   ├── layout, horizontal, vertical, frame
│   │   ├── components: Component [0..*]     (containment)
│   │   ├── performableActions: PerformableAction [0..*]
│   │   │
│   │   ├── TransferObjectView (concrete)    ── titleFrom, titleAttribute, dialog
│   │   ├── TransferObjectForm (concrete)    ── dialogSize, autoOpenAfterCreate
│   │   └── Group (concrete, also a Component)
│   │
│   └── Component (abstract)
│       ├── col, row, stretch, fit
│       ├── hiddenBy → DataFeature, enabledBy → DataFeature
│       │
│       ├── Widget (abstract)
│       │   ├── requiredBy, minValueBy, maxValueBy → DataFeature
│       │   │
│       │   ├── DataField            ── bound to DataFeatureReference
│       │   ├── TextField            ── static text content
│       │   ├── ActionButton         ── SUBMIT / CANCEL / VIRTUAL
│       │   ├── Divider              ── visual separator
│       │   ├── Placeholder          ── empty space
│       │   ├── Icon                 ── decorative icon
│       │   ├── OperationForm        ── operation trigger (also PerformableAction)
│       │   ├── ActionGroup          ── groups PerformableActions
│       │   └── ReferenceField (abstract, also PerformableAction)
│       │       └── TabularReferenceField  (also extends Tabular)
│       │
│       └── SwitchView (abstract)
│           ├── TabBar               ── tabbed container
│           └── Stepper              ── wizard-style steps
│               └── tabs: Group [0..*]  (containment)
│
├── Tabular (abstract)
│   ├── columns: Column [0..*]          (containment)
│   ├── filters: Filter [0..*]          (containment)
│   ├── rowOperations: TableOperation [0..*]  (containment)
│   ├── tableOperations: TableOperation [0..*] (containment)
│   ├── countRows, checkboxSelection, isInlineEditable
│   │
│   ├── TransferObjectTable (concrete)
│   │   ├── masterDetail, rowsPerPage
│   │   └── representationComponent
│   │
│   └── TabularReferenceField (also extends ReferenceField/Widget)
│
├── Column (abstract)
│   └── DataColumn
│       ├── dataFeature → DataFeatureReference
│       ├── relationFeature → RelationFeatureReference  (for aggregated cols)
│       └── dataFeatureOfRelationFeature → DataFeatureReference
│
├── Filter (abstract)
│   └── DataFilter
│       ├── dataFeature → DataFeatureReference
│       └── defaultOperation: FilterOperationType
│
├── MenuItem (abstract) ── see esm-access-control
├── TableOperation      ── operation bound to table row/bulk actions
└── ActionGroup         ── groups of performable actions
```

### Layout Model

```
Container
├── layout: Layout (HORIZONTAL / VERTICAL / DEFAULT)
├── horizontal: Horizontal (LEFT / RIGHT / CENTER / SPACE_BETWEEN / SPACE_AROUND)
├── vertical: Vertical (TOP / BOTTOM / CENTER / SPACE_BETWEEN / SPACE_AROUND)
└── frame: EBoolean (whether to render a border/frame)

Component
├── col: EInt (grid columns, 1-12, default 12)
├── row: EInt (grid row, default 1)
├── stretch: Stretch (NONE / HORIZONTAL / VERTICAL / BOTH)
└── fit: Fit (LOOSE / TIGHT)
```

The layout uses a 12-column grid system. Components specify their width via `col` (1-12) and their row via `row`. Containers arrange their children according to `layout` direction and alignment.

## Requirements

### Requirement: TransferObjectView (view page)
The `TransferObjectView` class SHALL represent a read-only display page for a TransferObjectType.

#### Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `titleFrom` | TitleFrom | LABEL | Source of page title (LABEL or ATTRIBUTE) |
| `openInDialog` | EBoolean | - | Whether to open in a modal dialog |
| `dialogSize` | DialogSize | - | Dialog size (XS/SM/MD/LG/XL) |
| `autoCloseOnSave` | EBoolean | - | Whether to auto-close after save |
| `generateActionsHook` | EBoolean | false | Generate actions customization hook |
| `generateVisualPropertiesHook` | EBoolean | false | Generate visual properties hook |

#### Scenario: Title attribute required when titleFrom is ATTRIBUTE
- **GIVEN** a TransferObjectView with `titleFrom = ATTRIBUTE`
- **THEN** `titleAttribute` SHALL be set (EVL: `TitleAttributeIsSetWhenTitleFromIsAttribute`)

### Requirement: TransferObjectForm (form page)
The `TransferObjectForm` class SHALL represent an editable creation/editing page.

#### Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `dialogSize` | DialogSize | - | Dialog size |
| `autoOpenAfterCreate` | EBoolean | - | Whether to open view after creation |
| `generateActionsHook` | EBoolean | false | Generate actions customization hook |
| `generateVisualPropertiesHook` | EBoolean | false | Generate visual properties hook |

### Requirement: TransferObjectTable (table page)
The `TransferObjectTable` class SHALL represent a tabular list page with columns, filters, and actions.

#### Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `masterDetail` | EBoolean | false | Master-detail layout |
| `rowsPerPage` | EIntegerObject | 10 | Rows per page |
| `representationComponent` | EString | - | Custom component name |
| `actionColumnWidth` | EIntegerObject | - | Action column width |
| `selectorRowsPerPage` | EIntegerObject | - | Rows per page in selector dialog |
| `selectorDialogSize` | DialogSize | - | Selector dialog size |

#### Scenario: Exposed tables must have columns
- **GIVEN** a TransferObjectTable exposed by a HUMAN actor
- **THEN** it SHALL have at least one column (EVL: `ExposedTransferObjectTableHasColumns`)

#### Scenario: Exposed table target must have attributes
- **GIVEN** a TransferObjectTable exposed by a HUMAN actor
- **THEN** the owning TransferObjectType SHALL have at least one attribute (EVL: `ExposedTableTargetHasAttributes`)

### Requirement: DataField (attribute widget)
The `DataField` class SHALL bind a UI widget to a data attribute via `DataFeatureReference`.

#### Key Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `enumWidget` | EnumWidget | COMBO | Widget for enum types (COMBO/RADIO/TOGGLE_BUTTONBAR) |
| `textMultiLine` | EBoolean | false | Multi-line text input |
| `textWidget` | TextWidget | INPUT | Text display mode (TEXT/INPUT) |
| `booleanWidget` | BooleanWidget | CHECKBOX | Boolean display (CHECKBOX/COMBO/SWITCH) |
| `formatValue` | EBoolean | true | Whether to format the displayed value |
| `isTypeAheadField` | EBoolean | false | Enable type-ahead search |
| `textCountCharacters` | EBoolean | false | Show character count |
| `tooltipText` | EString | - | Tooltip text |

#### Scenario: Data feature must be valid
- **GIVEN** a DataField
- **THEN** its `dataFeature` SHALL reference an attribute belonging to the owning TransferObjectType's hierarchy (EVL: `DataFeatureIsValid`)

### Requirement: DataColumn (table column)
The `DataColumn` class SHALL define a column in a Tabular element, bound to a data feature or a relation feature with a display attribute.

#### Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `visible` | EBoolean | true | Whether column is visible |
| `sort` | ColumnSort | NONE | Default sort direction (NONE/ASC/DESC) |
| `sortPrecedence` | EIntegerObject | 0 | Sort priority |
| `width` | EString | - | Column width |
| `formatValue` | EBoolean | true | Whether to format the displayed value |

#### References
| Reference | Target | Description |
|-----------|--------|-------------|
| `dataFeature` | DataFeatureReference | Direct attribute column |
| `relationFeature` | RelationFeatureReference | Aggregated relation column |
| `dataFeatureOfRelationFeature` | DataFeatureReference | Display attribute of the relation target |

#### Scenario: Must have exactly one data source
- **GIVEN** a DataColumn
- **THEN** it SHALL have either `dataFeature` or `relationFeature` set, but not both (EVL: `DataColumnOnlyHasDataFeatureOrRelationFeature`)

#### Scenario: Relation feature column must have display attribute
- **GIVEN** a DataColumn with `relationFeature` set
- **THEN** `dataFeatureOfRelationFeature` SHALL be set (EVL: `DataFeatureOfRelationFeatureIsProvidedForRelationFeature`)
- **AND** it SHALL reference an attribute of the relation target type (EVL: `DataFeatureOfRelationFeatureIsValid`)

#### Scenario: Relation must be aggregated collection
- **GIVEN** a DataColumn with `relationFeature` set
- **THEN** the relation SHALL have upper > 1 (EVL: `RelationFeatureIsCollection`)
- **AND** the relation SHALL be aggregation or composition (EVL: `RelationFeatureIsAggregated`)

#### Scenario: Data feature must belong to owner type
- **GIVEN** a DataColumn with `dataFeature` set
- **THEN** the feature SHALL belong to the owning type's hierarchy (EVL: `DataFeatureInTableIsValid`)

#### Scenario: Columns should have labels
- **GIVEN** a DataColumn
- **THEN** it SHOULD have a label defined (EVL critique: `DataColumnHasLabel`)

### Requirement: DataFilter (table filter)
The `DataFilter` class SHALL define a filter criterion for a Tabular element.

#### Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `multiValue` | EBoolean | false | Multi-value filter |
| `range` | EBoolean | false | Range filter (from/to) |
| `alwaysShown` | EBoolean | false | Always visible (not collapsible) |
| `defaultOperation` | FilterOperationType | - | Default comparison operation |
| `col` | EInt | 12 | Grid width |
| `row` | EInt | 1 | Grid row |

#### FilterOperationType Enum
`EQUAL`, `NOT_EQUAL`, `IS_EMPTY`, `IS_NOT_EMPTY`, `LESS`, `LESS_OR_EQUAL`, `GREATER`, `GREATER_OR_EQUAL`, `LIKE`

### Requirement: OperationForm (action trigger)
The `OperationForm` class SHALL bind a UI action button to an Operation.

#### Key Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `operation` | EString | - | Operation name |
| `confirmationType` | ConfirmationType | NONE | Confirmation requirement (NONE/CONDITIONAL/MANDATORY) |
| `confirmationMessage` | EString | - | Confirmation dialog text |

#### Scenario: Operation must belong to owner type
- **GIVEN** an OperationForm
- **THEN** its `operation` SHALL resolve to an operation on the owning TransferObjectType (EVL: `OperationIsValid`)

#### Scenario: Operations in forms must be static
- **GIVEN** an OperationForm in a TransferObjectForm
- **THEN** the operation SHALL be STATIC (EVL: `OperationMustBeStaticInForm`)

#### Scenario: Confirmation conditions
- **GIVEN** an OperationForm with `confirmationType = CONDITIONAL`
- **THEN** `confirmationCondition` SHALL be set (EVL: `ConfirmationConditionIsSet`)
- **AND** it SHALL be a boolean attribute (EVL: `ConfirmationConditionIsBooleanType`)
- **AND** `confirmationMessage` SHALL be set (EVL: `ConfirmationMessageIsSetForConditional`)

#### Scenario: Mandatory confirmation
- **GIVEN** an OperationForm with `confirmationType = MANDATORY`
- **THEN** `confirmationMessage` SHALL be set (EVL: `ConfirmationMessageIsSetForMandatory`)

### Requirement: TabularReferenceField
The `TabularReferenceField` class SHALL represent an inline table within a form/view, bound to a relation. It extends both `ReferenceField` (widget) and `Tabular` (table functionality).

#### Key Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `smallTable` | EBoolean | false | Compact display |
| `rowsPerPage` | EIntegerObject | 10 | Rows per page |
| `representationComponent` | EString | - | Custom component |

#### Scenario: Exposed target must have columns
- **GIVEN** a TabularReferenceField exposed by a HUMAN actor
- **THEN** its target's TransferObjectTable SHALL have columns (EVL: `ExposedTargetDefinedTableHasColumns`)
- **AND** the TabularReferenceField itself SHALL have columns (EVL: `ExposedTableHasColumns`)

### Requirement: TableOperation (table/row actions)
The `TableOperation` class SHALL bind an operation to a table-level or row-level action.

#### Attributes
| Attribute | Type | Description |
|-----------|------|-------------|
| `isBulk` | EBoolean | Whether this is a bulk (multi-select) operation |

#### References
| Reference | Target | Containment | Description |
|-----------|--------|-------------|-------------|
| `operation` | Operation | no | The operation to invoke |
| `operationForm` | OperationForm | yes | Contained trigger UI |

#### Scenario: Table operations must be static
- **GIVEN** a TableOperation in a TransferObjectTable
- **THEN** the operation SHALL be STATIC (EVL: `TransferObjectTableHasStaticTableOperation`)

#### Scenario: Row operations must be instance or mapped
- **GIVEN** a TableOperation used as a row operation
- **THEN** the operation SHALL be INSTANCE or MAPPED (EVL: `TabularHasInstanceOrMappedRowOperation`)

#### Scenario: Bulk operations must be instance or mapped
- **GIVEN** a bulk TableOperation
- **THEN** the operation SHALL be INSTANCE or MAPPED (EVL: `TabularHasInstanceOrMappedBulkTableOperation`)
- **AND** it SHALL NOT have input or output parameters (EVL: `TabularBulkTableOperationDoesntHaveInputAndOutput`)

### Requirement: ActionGroup
The `ActionGroup` class SHALL group PerformableActions together, optionally collapsing overflow into a menu.

#### Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `featuredActions` | EInt | 0 | Number of actions shown inline (rest overflow) |
| `isFloatingActionButton` | EBoolean | false | Whether rendered as FAB |

#### Scenario: Only one FAB per page
- **GIVEN** a Container hierarchy
- **THEN** at most one ActionGroup SHALL have `isFloatingActionButton = true` (EVL: `OnlyOneFloatingActionButtonPerPageOrForm`)

### Requirement: ActionButton
The `ActionButton` class SHALL represent a standalone action button.

#### Action Enum
| Value | Meaning |
|-------|---------|
| `SUBMIT` | Submit/save action |
| `CANCEL` | Cancel/close action |
| `VIRTUAL` | Custom action (requires custom implementation) |

### Requirement: Component visibility and enablement
Components MAY be conditionally shown or enabled based on boolean attributes of the owning TransferObjectType.

#### Scenario: hiddenBy must be valid boolean attribute
- **GIVEN** a Component with `enabledBy` set
- **THEN** the referenced attribute SHALL belong to the root TransferObjectType (EVL: `EnabledByIsValid`)
- **AND** it SHALL be of BooleanType (EVL: `EnabledByIsBooleanType`)

### Requirement: Container framing rules
Containers MAY have a visual frame (border), but framed containers SHALL NOT be nested.

#### Scenario: No nested frames
- **GIVEN** a Container with `frame = true`
- **THEN** it SHALL NOT contain another Container with `frame = true` (EVL: `FrameContainerCannotContainFrameContainer`)

### Requirement: Widget name uniqueness
Widget names SHALL be unique within their immediate container.

#### Scenario: Unique widget names
- **GIVEN** a Widget in a Container
- **THEN** its name SHALL be unique among all widgets in the same container (EVL: `WidgetNameIsUniqueInContainer`)

### Requirement: SwitchView (tabs/stepper)
The `SwitchView` abstract class SHALL represent a container that shows one child Group at a time, either as tabs (`TabBar`) or wizard steps (`Stepper`).

#### Attributes
| Attribute | Type | Description |
|-----------|------|-------------|
| `orientation` | TabOrientation | HORIZONTAL or VERTICAL tab/step layout |

#### References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `tabs` | Group | yes | 0..* | Child groups (one shown at a time) |

#### Scenario: Tab groups should have labels
- **GIVEN** a Group inside a SwitchView
- **THEN** it SHOULD have a label or iconName (EVL critique: `GroupHasLabelOrIcon`)
