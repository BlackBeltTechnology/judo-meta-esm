package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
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

    @Constraint(
        name = "ExposedTargetDefinedTableHasColumns",
        message = "Columns are not defined for viewable (target defined) table"
    )
    @Guard(method = "guardExposedTargetDefinedTableHasColumns")
    @Satisfies(constraints = "ExposedTableTargetHasAttributes")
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
        name = "ExposedTableHasColumns",
        message = "Columns are not defined for viewable table"
    )
    @Guard(method = "guardExposedTableHasColumns")
    @Satisfies(constraints = "ExposedTableTargetHasAttributes")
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
        name = "RelationFeatureIsValid",
        message = "Reference of tabular reference field must belong to the root type"
    )
    @Guard(method = "guardRelationFeatureIsValid")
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
        name = "ExposedTableTargetHasAttributes",
        message = "Columns are not defined for viewable table"
    )
    @Guard(method = "guardExposedTableTargetHasAttributes")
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
}
