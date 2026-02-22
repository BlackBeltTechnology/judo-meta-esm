## ADDED Requirements

### Requirement: Operation parameter targets must be defined
The `ESM!Operation` context SHALL validate that input, output, and fault parameter targets are defined when the parameters exist.

#### Scenario: Input parameter target must be defined
- **WHEN** an Operation has an input parameter
- **THEN** `self.input.target` SHALL be defined (EVL: `OperationInputTargetIsDefined`)

#### Scenario: Output parameter target must be defined
- **WHEN** an Operation has an output parameter
- **THEN** `self.output.target` SHALL be defined (EVL: `OperationOutputTargetIsDefined`)

#### Scenario: Fault parameter targets must be defined
- **WHEN** an Operation has fault parameters
- **THEN** all fault targets SHALL be defined (EVL: `OperationFaultTargetsAreDefined`)
