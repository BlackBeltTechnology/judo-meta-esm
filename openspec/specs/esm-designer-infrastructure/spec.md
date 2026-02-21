# esm-designer-infrastructure Specification

## Purpose
Documents the designer module's infrastructure — the Eclipse/Sirius plumbing that makes the visual editor work. This includes the Model Explorer (virtual folders, navigator providers, label providers), model change adapters, Sirius session management, custom EEF widgets (color picker, icon picker), and Eclipse runtime integration (project natures, launch configurations, perspective).

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Designer Layers                          │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ UI Layer (esm.odesign)                                │   │
│  │  Diagrams, Trees, Tables, Properties, EEF Widgets     │   │
│  │  Calls Services.java for model manipulation           │   │
│  └───────────────────┬──────────────────────────────────┘   │
│                      │                                       │
│  ┌───────────────────▼──────────────────────────────────┐   │
│  │ Navigator Layer                                       │   │
│  │  EsmNavigatorContentProvider (pipelined)               │   │
│  │  EsmNavigatorLabelProvider (styled text + MDI icons)   │   │
│  │  VirtualFolderNode (Attributes/Relations/Operations/   │   │
│  │    Columns/Filters/Actions grouping)                   │   │
│  │  EsmItemProviderAdapterFactory                        │   │
│  └───────────────────┬──────────────────────────────────┘   │
│                      │                                       │
│  ┌───────────────────▼──────────────────────────────────┐   │
│  │ Adapter Layer                                         │   │
│  │  JudoDesignerResourceAdapter (model change listener)  │   │
│  │  JudoResourceAdapterSessionListener (session mgmt)    │   │
│  └───────────────────┬──────────────────────────────────┘   │
│                      │                                       │
│  ┌───────────────────▼──────────────────────────────────┐   │
│  │ Runtime Layer                                         │   │
│  │  JudoProjectNature (Eclipse project nature)           │   │
│  │  JudoModelingProjectWorkspaceConfigurator             │   │
│  │  Launch configurations (backend, build, generator)    │   │
│  │  EsmDesignerPerspective                               │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

## Requirements

### Requirement: Virtual Folder System
The `VirtualFolderNode` class SHALL group related child elements of a type into named virtual folders in the Model Explorer tree, rather than showing a flat list.

#### Folder Types
| FolderType | Parent Element | Children |
|-----------|---------------|----------|
| `ATTRIBUTES` | EntityType, TransferObjectType | DataFeature instances (own, non-query) |
| `RELATIONS` | EntityType, TransferObjectType | RelationFeature instances (own, non-query) |
| `OPERATIONS` | EntityType, TransferObjectType | Operation instances + InheritedOperationReferences |
| `QUERIES` | TransferObjectType | Query DataFeatures + query RelationFeatures |
| `COLUMNS` | TransferObjectTable, TabularReferenceField | DataColumn instances |
| `FILTERS` | TransferObjectTable, TabularReferenceField | DataFilter instances |
| `TABLE_ACTIONS` | TransferObjectTable, TabularReferenceField | TableOperation instances (table-level) |
| `ROW_ACTIONS` | TransferObjectTable, TabularReferenceField | TableOperation instances (row-level) |

#### Scenario: Virtual folders created for type elements
- **GIVEN** an EntityType or TransferObjectType in the Model Explorer
- **THEN** its children SHALL be organized into Attributes, Relations, Operations virtual folders
- **AND** each folder SHALL only show elements of the appropriate type

#### Scenario: Inherited elements shown separately
- **GIVEN** a type with inherited features
- **THEN** inherited features (InheritedDataFeatureReference, InheritedRelationFeatureReference, InheritedOperationReference) SHALL appear under their respective folders
- **AND** self-referencing inherited elements (where the reference points to own class) SHALL be excluded

### Requirement: Navigator Content Provider
The `EsmNavigatorContentProvider` SHALL implement Eclipse's `IPipelinedTreeContentProvider2` to intercept Sirius's default tree and inject virtual folder nodes.

#### Scenario: Pipelined children modification
- **WHEN** the navigator requests children of a type element
- **THEN** the content provider SHALL replace direct feature children with VirtualFolderNode wrappers
- **AND** shall filter out inherited reference objects from the direct children list

### Requirement: Navigator Label Provider
The `EsmNavigatorLabelProvider` SHALL provide styled text labels and icons for all ESM elements in the Model Explorer.

#### Scenario: MDI icon support
- **GIVEN** an element with a non-empty `iconName` property
- **THEN** the label provider SHALL display the corresponding MDI icon from the MdiIconRegistry

#### Scenario: Styled text for features
- **GIVEN** a DataMember in the tree
- **THEN** the label SHALL include the member name, data type, and member type (STORED/DERIVED/MAPPED/TRANSIENT) in styled format

### Requirement: Model Change Adapter
The `JudoDesignerResourceAdapter` SHALL extend `EContentAdapter` to recursively listen to every EMF model change within a resource and maintain model integrity through automated cascade updates.

#### Adapter Characteristics

| Property | Value |
|----------|-------|
| Base class | `EContentAdapter` (recursive — auto-attaches to all EObjects in the containment tree) |
| Statefulness | Stateless — obtains `TransactionalEditingDomain` from the notified object per notification |
| Threading | All model mutations wrapped in `RecordingCommand` on the `TransactionalEditingDomain` command stack |
| Scope | One adapter instance per semantic `Resource` |

#### Guard Conditions
The adapter SHALL skip processing when any of the following conditions hold:
- The notification's notifier is not an `EObject`
- The notified EObject's resource is `null` (orphaned element)
- The notified EObject's resource is not yet loaded (deserialization in progress)

#### Trigger 1: Relation Target Change

- **WHEN** a `RelationFeature`'s `target` EReference is SET (event type `Notification.SET`)
- **THEN** the adapter SHALL execute `purifyRelation(relation)` which:
  1. Calls `fixRelationProperties(relation)` — applies the relation property fixup rules (see table below)
  2. Finds all cross-references to the relation AND its inherited reference in the resource via `EcoreUtil.UsageCrossReferencer`
  3. For each `OneWayRelationMember` that binds to this relation, calls `fixRelationProperties()` on that member
  4. For each `TabularReferenceField` that references this relation:
     - If the relation is no longer reachable from the owner type → removes the `TabularReferenceField` entirely
     - Otherwise, updates the `relationFeature` reference (to own or inherited variant)
     - Removes any `DataColumn` whose referenced attribute is no longer reachable through the new target
     - Removes any `DataFilter` whose referenced attribute is no longer reachable through the new target

- **AND** if the relation is a `TwoWayRelationMember` and the new target is non-null:
  - The adapter SHALL add the partner relation to `target.getRelations()` (bidirectional link propagation)

#### Relation Property Fixup Rules (`fixRelationProperties`)

Applied to `OneWayRelationMember` instances. Evaluated top-to-bottom; multiple rules may apply:

| Condition | Effect |
|-----------|--------|
| Source TransferObjectType is not mapped | Set `relationKind` to `AGGREGATION` |
| Target TransferObjectType is not mapped | Set `memberType` to `TRANSIENT`, set `relationKind` to `AGGREGATION`, clear `binding` |
| Source is not mapped AND memberType is `MAPPED` | Set `memberType` to `TRANSIENT`, set `relationKind` to `AGGREGATION`, clear `binding` |
| MemberType is `MAPPED` AND binding is set AND binding target doesn't contain the bound relation | Clear `binding` |
| MemberType is `TRANSIENT` | Set `createable`, `updateable`, `deleteable` all to `false` |
| Relation is a query AND contained in owner's queries list | Remove from queries list |

#### Trigger 2: Relation Added to TransferObjectType

- **WHEN** a `RelationFeature` is ADDed to a `TransferObjectType`'s `relations` EReference (event type `Notification.ADD`)
- **THEN** the adapter SHALL execute `purifyRelation(newRelation)` — applying the same cascade as Trigger 1

#### Trigger 3: TransferObjectType Name Change

- **WHEN** a `TransferObjectType`'s `name` EAttribute is changed (any SET event)
- **THEN** the adapter SHALL execute `updateRepresentations(transfer)` which:
  1. Calls `fixTransferUi(self)` to ensure View, Form, and Table page elements exist and updates their names/labels:
     - View: name = `"<name>_View_Edit"`, label = `"<name> View / Edit"`
     - Form: name = `"<name>_Form"`, label = `"<name> Form"`
     - Table: name = `"<name>_Table"`, label = `"<name> Table"`
  2. Renames the Sirius `"ClassTree"` representation to `"<name> Structure"`
  3. Renames the Sirius `"TransferObjectViewTree"` representation to `"<name> View/Edit Page"`
  4. Renames the Sirius `"TransferObjectFormTree"` representation to `"<name> Form Page"`
  5. Renames the Sirius `"TransferObjectTableTree"` representation to `"<name> Table Page"`

#### Notification Types NOT Handled
The adapter does NOT react to `REMOVE`, `REMOVE_MANY`, `ADD_MANY`, `UNSET`, `MOVE`, or `RESOLVE` event types. Only `SET` (for EReference `target` and EAttribute `name`) and `ADD` (for EReference `relations`) are handled.

### Requirement: Navigator Tree Refresh Listener
The `EsmNavigatorContentProvider` SHALL install a `ResourceSetListenerImpl` on the active Sirius session's `TransactionalEditingDomain` to keep the Model Explorer tree synchronized with model changes.

#### Scenario: Model change triggers tree refresh
- **WHEN** any `EObject` in the model is modified (any notification type)
- **THEN** the listener SHALL schedule an asynchronous tree refresh on the SWT Display thread
- **AND** SHALL coalesce rapid successive changes via a `refreshPending` flag to avoid UI thread flooding

#### Scenario: Lazy installation
- **WHEN** the navigator content provider's `getPipelinedChildren` is first called
- **THEN** the listener SHALL be lazily installed on the first active Sirius session's editing domain
- **AND** SHALL be removed and re-installed if the editing domain changes

### Requirement: Session Lifecycle
The `JudoResourceAdapterSessionListener` SHALL implement `SessionManagerListener` to manage the lifecycle of model change adapters across Sirius sessions.

#### State Management
| State | Type | Purpose |
|-------|------|---------|
| `sessions` | `Set<Session>` (ConcurrentHashMap-backed) | Tracks all sessions that have been initialized |
| `trackedResources` | `Map<Session, Set<Resource>>` (ConcurrentHashMap-backed) | Tracks which resources per session have had adapters attached |

Both collections use ConcurrentHashMap-backed structures for thread safety, as Sirius sessions may be opened/closed from background threads.

#### Scenario: Session opened or changed
- **WHEN** a new Sirius session is opened (`notifyAddSession`) or any session change occurs (`notify`)
- **THEN** the listener SHALL (idempotently):
  1. **Inject the `EsmItemProviderAdapterFactory`** at the front of the `ComposedAdapterFactory` chain in the session's editing domain — this ensures `VirtualFolderNode` objects are handled before other factories
  2. **For each untracked semantic resource** in the session:
     - Attach a `JudoDesignerResourceAdapter` to the resource (via `Services.buildListeners`) — only if not already attached
     - Update the `Model` element's `metaVersion` to match the current plugin version (obtained from a default factory-created Model instance)

#### Scenario: Session closed
- **WHEN** a Sirius session is removed (`notifyRemoveSession`)
- **THEN** the listener SHALL:
  1. Detach the `JudoDesignerResourceAdapter` from each tracked resource (via `Services.removeListeners`)
  2. Remove the session from both `sessions` and `trackedResources` tracking collections

#### Scenario: Meta version migration
- **WHEN** a resource is first tracked and contains a `Model` element
- **AND** the model's `metaVersion` is null, empty, or differs from the current plugin's default
- **THEN** the listener SHALL update `metaVersion` within a `RecordingCommand` transaction

### Requirement: Plugin Activation Lifecycle
The `Activator` (extending `AbstractUIPlugin`) SHALL register and unregister the `JudoResourceAdapterSessionListener` with the Sirius `SessionManager`.

#### Scenario: Plugin start
- **WHEN** the designer plugin is activated
- **THEN** the Activator SHALL:
  1. Register Sirius viewpoints from `esm.odesign`
  2. Create a `JudoResourceAdapterSessionListener`
  3. Bootstrap all currently open sessions by calling `notifyAddSession` for each
  4. Register the listener with `SessionManager.INSTANCE.addSessionsListener()`

#### Scenario: Plugin stop
- **WHEN** the designer plugin is deactivated
- **THEN** the Activator SHALL:
  1. Unregister the session listener from `SessionManager`
  2. Dispose registered viewpoints
  3. Dispose all cached SWT images

### Requirement: Custom EEF Widgets

#### Color Picker
The color picker widget SHALL provide a text field with a color swatch button for editing color properties (ActorType theme colors).

- `ColorPickerController`: EEF controller bridging widget and model
- `ColorPicker`: SWT composite with text input + color button
- `ColorHelper`: Parses/formats color strings (#RRGGBBAA format)

#### Icon Picker
The icon picker widget SHALL provide a text field with a browse button for selecting MDI icons.

- `IconPickerController`: EEF controller bridging widget and model
- `IconBrowserDialog`: Searchable grid dialog for 7000+ MDI icons
- `MdiIconRegistry`: Singleton registry loading icon metadata and SWT images

### Requirement: Eclipse Runtime Integration

#### Project Nature
The `JudoProjectNature` SHALL identify Eclipse projects as Judo modeling projects via the nature ID `hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.JudoProjectNature`.

#### Workspace Configurator
The `JudoModelingProjectWorkspaceConfigurator` SHALL handle project creation and configuration:
- Create/load ESM model files
- Configure project natures and filters
- Create Sirius session and initial representations

#### Launch Configurations
The runtime SHALL provide launch configurations for:
- **Backend**: Start/stop application backend
- **Build**: Build application from model
- **Generator**: Generate code from model
- **Version Update**: Update project versions

#### Perspective
The `EsmDesignerPerspective` SHALL define the Eclipse workbench layout for ESM modeling.
