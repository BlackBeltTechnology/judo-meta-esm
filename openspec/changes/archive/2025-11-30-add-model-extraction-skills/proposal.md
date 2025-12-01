# Change: Add Claude Skills for Model Extraction

## Why

AI agents working with this codebase need to understand the ESM metamodel structure, the AQL expressions used in the Sirius designer, and the Java service methods that provide custom operations. Currently, agents must manually parse complex XML and Java files which is error-prone and time-consuming. Dedicated extraction skills will provide structured, agent-friendly output for:

1. **AQL expressions** from odesign files - These expressions define diagram behavior, validations, and UI logic
2. **Model elements** from ecore files - These define the metamodel structure (classes, attributes, operations, references)
3. **Service methods** from Services.java - These provide custom Java operations callable from AQL expressions in the odesign

## What Changes

- Add `.claude/skills/extract-aql.md` - Claude skill to extract AQL expressions from odesign files
- Add `.claude/skills/extract-ecore.md` - Claude skill to extract model elements from ecore files
- Add `.claude/skills/extract-services.md` - Claude skill to extract service methods from Services.java and map them to AQL usage

## Impact

- Affected specs: None (new capability)
- Affected code: `.claude/skills/` directory (new files only)
- No breaking changes - purely additive functionality
