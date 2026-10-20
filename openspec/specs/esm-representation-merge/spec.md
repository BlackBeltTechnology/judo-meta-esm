# esm-representation-merge Specification

## Purpose

Compare and three-way merge ESM designer representation (`.aird`) files headless, file to file, so
that clients such as the model CLI can merge designer state from parallel branches like the model:
the result is saved to the mine file in Sirius format, and conflicts are reported read-only with
stable keys, classified by origin and linked to the model element they show.

## Requirements

### Requirement: Headless representation reading
The helper SHALL read `.aird` files without OSGi, Eclipse or a Sirius session, resolving ESM,
Sirius diagram, tree and table and GMF notation types without errors. Links into the ESM model
(`<model>#<xmi:id>`) SHALL be used by `xmi:id` and need not be resolved.

#### Scenario: Northwind representations are read
- **WHEN** `northwind-model/representations.aird` is diffed against itself
- **THEN** no error is reported and no difference is found

#### Scenario: Large file is read quickly
- **WHEN** an `.aird` with more than 100,000 objects is diffed or merged
- **THEN** reading completes in seconds, not minutes

### Requirement: Read-only difference report
The helper SHALL compare two `.aird` files (older, newer) and return their differences without
writing any file. Each difference SHALL carry its origin, its representation and, when there is
one, the `xmi:id` of the model element it shows.

#### Scenario: Moved box
- **WHEN** `newer` differs from `older` only by the bounds of one diagram node
- **THEN** one `USER` difference is returned, naming the diagram and the node's model element, and neither file is changed

#### Scenario: Equal files
- **WHEN** both files are equal
- **THEN** no difference is returned

### Requirement: Three-way merge saved to the mine file
The helper SHALL merge three `.aird` files (base, mine, theirs) like the model merge: theirs'
non-conflicting changes are applied to mine, conflicts keep mine's value unless resolved for
theirs, and the result is saved to the mine file. Conflicts left with mine's value SHALL be
reported as open.

#### Scenario: Clean merge is saved
- **WHEN** `mine` moves node A and `theirs` moves node B of the same diagram
- **THEN** the mine file is saved with both moves and no conflict is reported

#### Scenario: Open conflict keeps mine
- **WHEN** `mine` sets a node's x to 100 and `theirs` sets it to 200, from base 0
- **THEN** one open conflict is reported for that node's bounds, the mine file is saved with x = 100 and theirs' clean changes

### Requirement: Dry run
With dry run the merge SHALL report the merged change counts and every conflict exactly as a real
merge would, and SHALL NOT write any file.

#### Scenario: Dry run writes nothing
- **WHEN** the node conflict above is merged as a dry run
- **THEN** the same open conflict is reported and the mine file is byte-identical afterwards

### Requirement: Stable conflict keys
Every conflict SHALL have a key that stays the same across runs for the same conflict: the
conflicting element's identifier (Sirius `uid` or `xmi:id`) followed by `.<feature>` when the conflict
is on one feature, so a caller can name conflicts to resolve in a later run.

#### Scenario: Same key on the next run
- **WHEN** the node conflict above is reported by a dry run and then by a real merge
- **THEN** both report the same key, `<uid of the Bounds>.x`

### Requirement: Resolve conflicts for theirs
The merge SHALL accept a preferred side (mine by default, or theirs) for all conflicts, and a set of
conflict keys to resolve for theirs. A conflict resolved for theirs SHALL be applied to the result and
reported as resolved; the others SHALL keep mine and stay open.

#### Scenario: Prefer theirs
- **WHEN** the node conflict above is merged preferring theirs
- **THEN** the mine file is saved with x = 200 and the conflict is reported as resolved for theirs

#### Scenario: Take one conflict
- **WHEN** two node conflicts are reported and the next merge names only the first one's key to take
- **THEN** the first node has theirs' bounds, the second keeps mine's and is still reported as open

### Requirement: Merge writes only the mine aird
The merge SHALL write only the mine `.aird` file. It SHALL NOT modify base, theirs or any `.model`
file, and SHALL NOT expose the loaded representation for editing; other resolutions are made by
editing the mine file and merging again.

#### Scenario: Other files unchanged
- **WHEN** a merge runs, clean or conflicting
- **THEN** base, theirs and every `.model` file are byte-identical afterwards

### Requirement: Repeatable merge
The merge SHALL be repeatable on its own result: merging the saved mine file again with the same
base and theirs SHALL leave its content unchanged, merge no change again, and report the conflicts
that are still open with the same keys. A conflict the user or an AI resolves by editing the mine
file SHALL not be reported again.

#### Scenario: Merge of a clean result
- **WHEN** a clean merge result is merged again with the same base and theirs
- **THEN** the mine file content is unchanged and no change is merged

#### Scenario: Open conflict on the next run
- **WHEN** a merge left the node conflict open and the merge is run again
- **THEN** the same conflict is reported with the same key and a later run can take it for theirs

#### Scenario: Conflict fixed by editing the file
- **WHEN** a layout conflict is reported and the user edits mine so the node's bounds equal theirs
- **THEN** the next merge reports no conflict for that node

### Requirement: Sirius-compatible output
The mine file SHALL be written in the format the designer writes: `xmi:type` type information,
UTF-8 encoding, and the same element and attribute order. Elements not touched by the merge SHALL
be written as they were read.

#### Scenario: Merge without changes
- **WHEN** base, mine and theirs are the same `northwind-model/representations.aird`
- **THEN** the saved mine file is byte-identical to that file

### Requirement: Every difference and conflict is classified by origin
Each difference and each conflict SHALL carry one origin, and the merge SHALL count merged changes
per origin: `NOISE` (bookkeeping such as `changeId`, `UIState`, computed tooltip text), `GENERATED`
(content Sirius derives from the model) or `USER` (layout, style, expanded state, hand-created
representations and elements).

#### Scenario: Moved box is a user change
- **WHEN** a node's bounds were changed differently on both sides
- **THEN** the conflict is classified `USER`

#### Scenario: Changed tooltip is noise
- **WHEN** only an element's tooltip text differs between older and newer
- **THEN** the difference is classified `NOISE`

#### Scenario: Model-initialised tree item is generated
- **WHEN** an item of a tree representation initialised from the model differs between older and newer
- **THEN** the difference is classified `GENERATED`

### Requirement: Noise never conflicts
`NOISE` differences SHALL never be reported as conflicts. A representation's `changeId` changed on
both sides SHALL resolve to the larger value. Other noise SHALL keep mine.

#### Scenario: changeId bumped on both sides
- **WHEN** `mine` and `theirs` both change the same representation's `changeId`
- **THEN** no conflict is reported and the saved mine file has the larger `changeId`

### Requirement: Generated content is not merged item by item
For representations generated from the model, the merge SHALL keep mine's items and SHALL NOT report
conflicts caused only by regenerated items with new identifiers. It SHALL report the representation
as needing a refresh in the designer. The expanded state of an item SHALL survive when the item
still shows the same model element.

#### Scenario: Theirs regenerates, mine expands
- **WHEN** `mine` expands a tree item and `theirs` regenerates that item with a new identifier for the same model element
- **THEN** no conflict is reported, the saved tree has one expanded item for that model element, and the representation is reported for refresh

#### Scenario: Both regenerate
- **WHEN** both sides regenerate the same tree with new identifiers
- **THEN** no conflict is reported and the saved file keeps mine' items, one per model element

### Requirement: Conflicts link to their model cause
When the paired `.model` files (base, mine, theirs) are given, each difference and conflict SHALL
include the model element's own model conflict or change as its cause, if there is one. The model
files are only read.

#### Scenario: Node conflict caused by a model conflict
- **WHEN** an entity is renamed differently on both sides and its diagram node is also resized differently
- **THEN** the aird conflict names the entity's `xmi:id` and carries the model rename conflict as its cause

#### Scenario: User-only conflict
- **WHEN** two nodes conflict only on layout and their model elements are unchanged
- **THEN** the conflict names the model element and has no model cause

### Requirement: References to deleted model elements are reported
When the merged model is given, the merge SHALL report representation elements of the result whose
model element does not exist in that model. They SHALL NOT be silently dropped.

#### Scenario: Node of a deleted entity
- **WHEN** `theirs` deletes an entity and `mine` moves that entity's diagram node
- **THEN** the report lists the node as showing a deleted model element, linked to the model conflict

#### Scenario: Model link file name differs
- **WHEN** the `.aird` refers to the model as `model/northwind-esm.model` and the model files are read from another path
- **THEN** links are still matched to the model by `xmi:id`
