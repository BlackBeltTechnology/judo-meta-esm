# Designer Services Spec Delta

## MODIFIED Requirements

### Requirement: Services Code Organization
The Services.java class SHALL organize code with helper methods to reduce duplication while maintaining all public method signatures unchanged.

#### Scenario: Consolidated type checking
- **WHEN** multiple methods need to check ESM element types
- **THEN** shared helper methods in EsmUtils SHALL be used for common type checking patterns

#### Scenario: Consolidated member access
- **WHEN** methods access DataFeatureReference or RelationFeatureReference members
- **THEN** null-safe helper methods SHALL handle the common getMember() + null check pattern

#### Scenario: Consolidated icon resolution
- **WHEN** setDefaultIcon methods need to determine icon paths based on DataMember types
- **THEN** a shared private helper method SHALL resolve the icon path

#### Scenario: Public API unchanged
- **WHEN** any refactoring is performed on Services.java
- **THEN** all public method signatures SHALL remain unchanged
- **AND** all existing behavior SHALL be preserved
