## 1. ESM Metamodel

- [x] 1.1 Add `collapsible` EBoolean attribute (default false) to `ui::Group` in `model/model/esm.ecore`
- [x] 1.2 Update `model/model/esm.genmodel` to include the new attribute
- [x] 1.3 Regenerate EMF code via MWE2 workflow

## 2. Designer Property Sheet

- [x] 2.1 Add new `<groups>` element in "2. Group" category in `designer/description/esm.odesign` with `domainClass="ui::Group"`, containing a RadioDescription control for `collapsible` (Yes/No pattern matching Frame control)
- [x] 2.2 Add the new group reference to `GroupMain` page's `groups` attribute (after existing VisualElement::PropertiesGroup reference)

## 3. Verification

- [x] 3.1 Build project with `mvn clean install` to verify no compilation errors
- [x] 3.2 Verify Group property sheet shows Collapsible radio in designer
