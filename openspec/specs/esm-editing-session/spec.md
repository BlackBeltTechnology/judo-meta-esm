# esm-editing-session Specification

## Purpose
Bundle `EsmUtils` calls into named transactions on an ESM model, with rollback on failure and
undo/redo, for programmatic clients (the CLI) and on the Designer's editing domain.

## Requirements

### Requirement: Run a step as one transaction
`EsmEditingSession.execute(comment, work)` SHALL run `work` as one EMF transaction and put it on
the undo stack as one step labelled with `comment`. `EsmUtils` SHALL NOT open transactions itself.

#### Scenario: Several calls are one step
- **WHEN** a step renames an entity, moves another one and creates a mapped transfer object
- **THEN** the undo stack has one more step, labelled with the step's comment

#### Scenario: Nested steps
- **WHEN** a step executes another step inside its work
- **THEN** both are undone together by one `undo`

### Requirement: Roll back a failed step
If `work` throws, the session SHALL roll back every change the step made, put nothing on the
undo stack, and rethrow the exception thrown by `work`.

#### Scenario: Exception after a change
- **WHEN** a step renames an entity and then `EsmUtils.addSuperType` throws `IllegalArgumentException`
- **THEN** the entity has its old name, `execute` throws that `IllegalArgumentException`, and `canUndo` is unchanged

### Requirement: Undo and redo
`undo` SHALL restore the model exactly as it was before the last step, and `redo` exactly as it
was after it.

#### Scenario: Exact undo of a cascade delete
- **WHEN** a step deletes an entity that other elements refer to, and the step is undone
- **THEN** the saved model is byte-identical to the model saved before the step

#### Scenario: Exact redo
- **WHEN** an undone step is redone
- **THEN** the saved model is byte-identical to the model saved after the step

### Requirement: Every change has a comment
Every step SHALL have a comment stating the intent of the change. `execute` SHALL reject a
missing or blank comment with `IllegalArgumentException` before changing the model.
`getComments` SHALL return the comments of the steps executed since the session was created or
last saved, in execution order, excluding undone and rolled-back steps and including redone
ones; comments of nested steps SHALL be listed under the comment of their outer step.

#### Scenario: Missing comment is rejected
- **WHEN** a step is executed with a blank comment
- **THEN** `IllegalArgumentException` is thrown and the model is unchanged

#### Scenario: Comments of the session
- **WHEN** step A and step B are executed, B is undone and step C is executed
- **THEN** `getComments` returns the comments of A and C

#### Scenario: Nested comments
- **WHEN** step A executes step B inside its work
- **THEN** `getComments` returns A's comment followed by B's comment listed under it

#### Scenario: Comments reset on save
- **WHEN** the session is saved
- **THEN** `getComments` is empty

### Requirement: Validation gate
With validation set to `FAIL`, the session SHALL validate the model with the ESM EVL rules
before a step commits and SHALL roll the step back when there are errors, throwing an exception
that lists them. Warnings SHALL NOT fail a step. With validation `OFF` (default) no validation
runs.

#### Scenario: Invalid step is rolled back
- **WHEN** validation is `FAIL` and a step creates an operation without implementation
- **THEN** the step is rolled back and the exception names the failed constraint

### Requirement: Standalone or Designer domain
The session SHALL work on a new editing domain created for an `EsmModel`'s ResourceSet without
OSGi, and on an existing `TransactionalEditingDomain`, using that domain's command stack.

#### Scenario: Existing domain
- **WHEN** a session wraps an existing editing domain and executes a step
- **THEN** the step is on that domain's command stack
