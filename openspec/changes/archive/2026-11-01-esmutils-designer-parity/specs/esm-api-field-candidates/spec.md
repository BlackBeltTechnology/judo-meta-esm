# Spec Delta

## ADDED Requirements

### Requirement: Annotation candidates are labelled by name
`getCandidateLabel` / `getCandidateLabels` SHALL label an `Annotation` candidate by its name, as the Designer's
annotation selector displays it, and `findCandidateByLabel` SHALL resolve that name back to the annotation.

#### Scenario: Applied annotations of a transfer object
- **WHEN** the labels of `appliedAnnotations` are requested on a transfer object and the model has an annotation named `dashboard`
- **THEN** the labels SHALL contain `dashboard` and no object-identity text, and `findCandidateByLabel(to, "appliedAnnotations", "dashboard")` SHALL return that annotation
