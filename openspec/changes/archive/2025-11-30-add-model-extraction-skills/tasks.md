## 1. Setup

- [x] 1.1 Create `.claude/skills/` directory structure

## 2. AQL Extraction Skill

- [x] 2.1 Create `extract-aql.md` skill file with frontmatter
- [x] 2.2 Document skill purpose and usage
- [x] 2.3 Define extraction instructions for AQL expressions from odesign XML
- [x] 2.4 Include output format specification (structured JSON or markdown table)
- [x] 2.5 Add examples of expected input/output

## 3. Ecore Extraction Skill

- [x] 3.1 Create `extract-ecore.md` skill file with frontmatter
- [x] 3.2 Document skill purpose and usage
- [x] 3.3 Define extraction instructions for model elements (EClass, EAttribute, EReference, EOperation)
- [x] 3.4 Include output format specification (structured JSON or markdown table)
- [x] 3.5 Add examples of expected input/output

## 4. Services Extraction Skill

- [x] 4.1 Create `extract-services.md` skill file with frontmatter
- [x] 4.2 Document skill purpose and usage
- [x] 4.3 Define extraction instructions for Java service methods from Services.java
- [x] 4.4 Include mapping logic showing how service methods are called from AQL expressions
- [x] 4.5 Include output format specification (method signatures, parameters, return types)
- [x] 4.6 Add examples of expected input/output

## 5. Validation

- [x] 5.1 Test `extract-aql` skill against `designer/description/esm.odesign`
- [x] 5.2 Test `extract-ecore` skill against `model/model/esm.ecore`
- [x] 5.3 Test `extract-services` skill against `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/Services.java`
- [x] 5.4 Verify skills are discoverable by Claude Code
