## Context

The ESM metamodel defines `ui::Group` as a container for UI components and actions. Currently, Groups are always fully expanded — all content is visible. Users with complex forms (many action groups, nested structures) need the ability to collapse groups to reduce visual noise.

The Group property sheet in the Sirius designer is assembled from multiple inherited property groups. The "Group" tab currently shows `VisualElement::PropertiesGroup` (Name, Label, Icon, Sub-Theme, Enabled by, Hidden by, Custom Implementation). The "Containments" tab shows container-level properties (Layout, Horizontal, Vertical, Frame) scoped to `ui::Container`.

## Goals / Non-Goals

**Goals:**
- Add `collapsible` boolean attribute to `ui::Group` in `esm.ecore`
- Add designer property control for `collapsible` on the Group tab
- Keep the change minimal and backward-compatible (default `false`)

**Non-Goals:**
- Runtime collapse behavior (handled by downstream code generators)
- `defaultCollapsed` state attribute (always starts expanded)
- Collapsible support for other containers (TabBar, Stepper, etc.)
- Validation rules (no EVL needed — collapsible is always valid)

## Decisions

### D1: Attribute on Group, not Container
**Decision:** Add `collapsible` to `ui::Group` only, not to the abstract `ui::Container`.
**Rationale:** Only Group semantically supports collapse. TabBar and Stepper have their own visibility patterns. Keeping it on Group avoids polluting the Container API.

### D2: Designer control placement — new group on GroupMain page
**Decision:** Create a new `<groups>` element in the "2. Group" category with `domainClass="ui::Group"`, and add it to the `GroupMain` page's `groups` attribute list.
**Alternatives considered:**
- Adding to `VisualElement::PropertiesGroup` — rejected because it would show for all VisualElements
- Adding to "Containments" group — rejected because that's scoped to `ui::Container`, would need a precondition hack
**Rationale:** A dedicated group scoped to `ui::Group` appears on the "Group" tab, below the existing properties, exactly where the user expects it.

### D3: Radio control (Yes/No) pattern
**Decision:** Use `properties:RadioDescription` with `true/false` candidates, matching the existing `Frame` and `Custom Implementation` patterns.
**Rationale:** Consistency with existing boolean property controls in the designer.

## Risks / Trade-offs

- [Minimal risk] Adding an attribute to a metamodel class requires EMF code regeneration via MWE2. → Standard workflow, well-tested.
- [Cosmetic] The new property appears in a separate group below "General widget properties" rather than inline. → Acceptable; matches how other class-specific properties are organized.
