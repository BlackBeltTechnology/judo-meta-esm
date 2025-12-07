package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    DataColumn.class
)
public class DataColumnValidations {

    @Constraint(
        name = "DataFeatureInTableIsValid",
        message = "Attribute of data column must belong to the root type"
    )
    @Guard(method = "guardDataFeatureInTableIsValid")
    public ValidationRule dataFeatureInTableIsValid() {
        return (element, ctx) -> {
            DataColumn self = (DataColumn) element;
            TransferObjectTable table = (TransferObjectTable) self.eContainer();

            boolean isValid = EsmUtils.getAllDataMembers(
                (TransferObjectType) table.eContainer()
            )
                .stream()
                .anyMatch(dm -> dm == self.getDataFeature().getMember());

            if (!isValid) {
                return ValidationResult.fail(
                    "Attribute: " +
                        self.getDataFeature().getMember().getName() +
                        " of data column " +
                        self.getFQName() +
                        " must belong to the root type: " +
                        ((TransferObjectType) table.eContainer()).getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardDataFeatureInTableIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataColumn self = (DataColumn) element;
        return (
            self.eContainer() instanceof TransferObjectTable &&
            self.getDataFeature() != null &&
            self.getDataFeature().getMember() != null
        );
    }

    @Constraint(
        name = "DataFeatureInTableReferenceIsValid",
        message = "Attribute of data column must belong to a reference of the root type"
    )
    @Guard(method = "guardDataFeatureInTableReferenceIsValid")
    public ValidationRule dataFeatureInTableReferenceIsValid() {
        return (element, ctx) -> {
            DataColumn self = (DataColumn) element;

            boolean isValid = EsmUtils.getAllRelationFeatures(
                (TransferObjectType) self.getRoot().eContainer()
            )
                .stream()
                .flatMap(r ->
                    EsmUtils.getAllDataMembers(
                        (TransferObjectType) r.getTarget()
                    ).stream()
                )
                .anyMatch(dm -> dm == self.getDataFeature().getMember());

            if (!isValid) {
                return ValidationResult.fail(
                    "Attribute: " +
                        self.getDataFeature().getMember().getName() +
                        " of data column " +
                        self.getFQName() +
                        " must belong to a reference of the root type: " +
                        ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardDataFeatureInTableReferenceIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataColumn self = (DataColumn) element;
        return (
            self.eContainer() instanceof TabularReferenceField &&
            self.getDataFeature() != null &&
            self.getDataFeature().getMember() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() != null
        );
    }

    @Critique(
        name = "DataColumnHasLabel",
        message = "Data column should have a label defined"
    )
    @Guard(method = "guardDataColumnHasLabel")
    public ValidationRule dataColumnHasLabel() {
        return (element, ctx) -> {
            DataColumn self = (DataColumn) element;

            if (self.getLabel() == null || self.getLabel().trim().isEmpty()) {
                return ValidationResult.fail(
                    "Data column should have a label defined (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardDataColumnHasLabel(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataColumn self = (DataColumn) element;
        return true;
    }
}
