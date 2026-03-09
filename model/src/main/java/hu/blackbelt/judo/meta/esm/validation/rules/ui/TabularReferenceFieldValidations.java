package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.Severity;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    TabularReferenceField.class
)
public class TabularReferenceFieldValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_EXPOSED_TARGET_DEFINED_TABLE_HAS_COLUMNS =
        "ExposedTargetDefinedTableHasColumns";
    public static final String CONSTRAINT_EXPOSED_TABLE_HAS_COLUMNS =
        "ExposedTableHasColumns";
    public static final String CONSTRAINT_RELATION_FEATURE_IS_VALID =
        "RelationFeatureIsValid";
    public static final String CONSTRAINT_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES =
        "ExposedTableTargetHasAttributes";
    public static final String CONSTRAINT_TABULAR_REFERENCE_FIELD_MEMBER_IS_RESOLVABLE =
        "TabularReferenceFieldMemberIsResolvable";

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_TABULAR_REFERENCE_HAS_LABEL_OR_ICON =
        "TabularReferenceHasLabelOrIcon";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_EXPOSED_TARGET_DEFINED_TABLE_HAS_COLUMNS =
        "guardExposedTargetDefinedTableHasColumns";
    public static final String GUARD_EXPOSED_TABLE_HAS_COLUMNS =
        "guardExposedTableHasColumns";
    public static final String GUARD_RELATION_FEATURE_IS_VALID =
        "guardRelationFeatureIsValid";
    public static final String GUARD_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES =
        "guardExposedTableTargetHasAttributes";
    public static final String GUARD_TABULAR_REFERENCE_HAS_LABEL_OR_ICON =
        "guardTabularReferenceHasLabelOrIcon";

    @Constraint(
        name = CONSTRAINT_EXPOSED_TARGET_DEFINED_TABLE_HAS_COLUMNS,
        message = "Columns are not defined for viewable (target defined) table"
    )
    @Guard(method = GUARD_EXPOSED_TARGET_DEFINED_TABLE_HAS_COLUMNS)
    @Satisfies(constraints = CONSTRAINT_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES)
    public ValidationRule exposedTargetDefinedTableHasColumns() {
        return (element, ctx) -> {
            TabularReferenceField self = (TabularReferenceField) element;

            TransferObjectType target = (TransferObjectType) self
                .getRelationFeature()
                .getMember()
                .getTarget();
            if (
                target.getTable() == null ||
                target.getTable().getColumns().isEmpty()
            ) {
                return ValidationResult.fail(
                    "Columns are not defined for viewable (target defined) table: " +
                        ((NamedElement) self.getRoot().eContainer()).getName() +
                        "." +
                        self.getRelationFeature().getMember().getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardExposedTargetDefinedTableHasColumns(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TabularReferenceField self = (TabularReferenceField) element;
        return (
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null &&
            self.getRelationFeature().getMember().getTarget() instanceof
                TransferObjectType &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType &&
            EsmUtils.isExposedByHumanActorKind(
                (TransferObjectType) self.getRoot().eContainer()
            )
        );
    }

    @Constraint(
        name = CONSTRAINT_EXPOSED_TABLE_HAS_COLUMNS,
        message = "Columns are not defined for viewable table"
    )
    @Guard(method = GUARD_EXPOSED_TABLE_HAS_COLUMNS)
    @Satisfies(constraints = CONSTRAINT_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES)
    public ValidationRule exposedTableHasColumns() {
        return (element, ctx) -> {
            TabularReferenceField self = (TabularReferenceField) element;

            if (self.getColumns().isEmpty()) {
                return ValidationResult.fail(
                    "Columns are not defined for viewable table: " +
                        ((NamedElement) self.getRoot().eContainer()).getName() +
                        "." +
                        self.getRelationFeature().getMember().getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardExposedTableHasColumns(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TabularReferenceField self = (TabularReferenceField) element;
        return (
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType &&
            EsmUtils.isExposedByHumanActorKind(
                (TransferObjectType) self.getRoot().eContainer()
            )
        );
    }

    @Constraint(
        name = CONSTRAINT_RELATION_FEATURE_IS_VALID,
        message = "Reference of tabular reference field must belong to the root type"
    )
    @Guard(method = GUARD_RELATION_FEATURE_IS_VALID)
    public ValidationRule relationFeatureIsValid() {
        return (element, ctx) -> {
            TabularReferenceField self = (TabularReferenceField) element;
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType root =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                    .getRoot()
                    .eContainer();

            boolean isValid = EsmUtils.getAllRelationFeatures(root)
                .stream()
                .anyMatch(rf -> rf == self.getRelationFeature().getMember());

            if (!isValid) {
                return ValidationResult.fail(
                    "RelationFeatureIsValid",
                    "Reference: " +
                        self.getRelationFeature().getMember().getName() +
                        " of reference field " +
                        self.getFQName() +
                        " must belong to the root type: " +
                        root.getName(),
                    Severity.ERROR,
                    self
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardRelationFeatureIsValid(
        org.eclipse.emf.ecore.EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TabularReferenceField self = (TabularReferenceField) element;
        return (
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES,
        message = "Columns are not defined for viewable table"
    )
    @Guard(method = GUARD_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES)
    public ValidationRule exposedTableTargetHasAttributes() {
        return (element, ctx) -> {
            TabularReferenceField self = (TabularReferenceField) element;

            if (
                EsmUtils.getAllDataMembers(
                    (TransferObjectType) self
                        .getRelationFeature()
                        .getMember()
                        .getTarget()
                ).isEmpty()
            ) {
                return ValidationResult.fail(
                    "Columns are not defined for viewable table: " +
                        ((NamedElement) self.getRoot().eContainer()).getName() +
                        "." +
                        self.getRelationFeature().getMember().getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardExposedTableTargetHasAttributes(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TabularReferenceField self = (TabularReferenceField) element;
        return (
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null &&
            self.getRelationFeature().getMember().getTarget() instanceof
                TransferObjectType &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType &&
            EsmUtils.isExposedByHumanActorKind(
                (TransferObjectType) self.getRoot().eContainer()
            )
        );
    }

    @Constraint(
        name = CONSTRAINT_TABULAR_REFERENCE_FIELD_MEMBER_IS_RESOLVABLE,
        message = "TabularReferenceField relationFeature cannot be resolved to a member"
    )
    public ValidationRule tabularReferenceFieldMemberIsResolvable() {
        return (element, ctx) -> {
            TabularReferenceField self = (TabularReferenceField) element;

            if (self.getRelationFeature().getMember() == null) {
                return ValidationResult.fail(
                    "TabularReferenceField: " +
                        self.getFQName() +
                        " relationFeature cannot be resolved to a member."
                );
            }
            return ValidationResult.pass();
        };
    }

    @Critique(
        name = CRITIQUE_TABULAR_REFERENCE_HAS_LABEL_OR_ICON,
        message = "Reference Field should have a label or an icon defined"
    )
    @Guard(method = GUARD_TABULAR_REFERENCE_HAS_LABEL_OR_ICON)
    public ValidationRule tabularReferenceHasLabelOrIcon() {
        return (element, ctx) -> {
            TabularReferenceField self = (TabularReferenceField) element;

            boolean hasLabel =
                self.getLabel() != null && !self.getLabel().trim().isEmpty();
            boolean hasIcon =
                self.getIconName() != null &&
                !self.getIconName().trim().isEmpty();

            if (!hasLabel && !hasIcon) {
                return ValidationResult.fail(
                    "Reference Field " +
                        self.getFQName() +
                        " should have a label or an icon defined."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardTabularReferenceHasLabelOrIcon(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TabularReferenceField self = (TabularReferenceField) element;
        return (
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null &&
            self.getRelationFeature().getMember().getRelationKind() ==
                RelationKind.ASSOCIATION
        );
    }
}
