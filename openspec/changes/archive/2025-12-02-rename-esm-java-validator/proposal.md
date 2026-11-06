# Proposal: Rename EsmJavaValidator to EsmValidator

## Summary

Rename `EsmJavaValidator` class and all related test classes from `EsmJavaValidation*Test` to `EsmValidation*Test` to simplify naming and reflect that the Java validator is now the primary validation mechanism.

## Motivation

The current naming convention includes "Java" in the class names:
- `EsmJavaValidator` - main validator class
- `EsmJavaValidationNamespaceTest`, `EsmJavaValidationStructureTest`, etc. - test classes

The "Java" prefix was used to distinguish from the EVL-based validation during the migration period. Now that the Java validation framework is complete and serves as the primary validation mechanism, the naming can be simplified to:
- `EsmValidator` - main validator class  
- `EsmValidationNamespaceTest`, `EsmValidationStructureTest`, etc. - test classes

This aligns with standard Java naming conventions and removes the now-redundant "Java" qualifier.

## Scope

### In Scope
- Rename `EsmJavaValidator.java` to `EsmValidator.java`
- Rename all `EsmJavaValidation*Test.java` test classes to `EsmValidation*Test.java`
- Update all imports and references to the renamed classes
- Update documentation referencing these classes

### Out of Scope
- Internal method names (e.g., `validateEsm()` remains unchanged)
- Validation rule classes (no changes to `*Validations.java` classes)
- Core framework classes (`ValidationContext`, `ValidationRegistry`, etc.)

## Impact

### Files to Rename
| Current Name | New Name |
|--------------|----------|
| `EsmJavaValidator.java` | `EsmValidator.java` |
| `EsmJavaValidationNamespaceTest.java` | `EsmValidationNamespaceTest.java` |
| `EsmJavaValidationStructureTest.java` | `EsmValidationStructureTest.java` |
| `EsmJavaValidationTypeTest.java` | `EsmValidationTypeTest.java` |
| `EsmJavaValidationMeasureTest.java` | `EsmValidationMeasureTest.java` |
| `EsmJavaValidationOperationTest.java` | `EsmValidationOperationTest.java` |
| `EsmJavaValidationAccesspointTest.java` | `EsmValidationAccesspointTest.java` |
| `EsmJavaValidationUITest.java` | `EsmValidationUITest.java` |

### Documentation Updates
- `docs/validation/java-validation-framework.md` - Update class references
- `docs/validation/README.md` - Update any references
- `openspec/changes/add-java-validation-framework/` - Update references in existing proposal docs

## Risk Assessment

**Low Risk** - This is a straightforward refactoring:
- No functional changes to validation logic
- No API changes beyond class/file names
- All changes are mechanical find-and-replace operations
- Tests will verify correctness after renaming

## Acceptance Criteria

1. All renamed files compile successfully
2. All 61+ validation tests pass
3. No references to old class names remain in source code
4. Documentation is updated with new class names
