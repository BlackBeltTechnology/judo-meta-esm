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

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_DATA_COLUMN_MEMBER_IS_RESOLVABLE =
        "DataColumnMemberIsResolvable";
    public static final String CONSTRAINT_DATA_FEATURE_IN_TABLE_IS_VALID =
        "DataFeatureInTableIsValid";
    public static final String CONSTRAINT_DATA_FEATURE_IN_TABLE_REFERENCE_IS_VALID =
        "DataFeatureInTableReferenceIsValid";

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_DATA_COLUMN_HAS_LABEL =
        "DataColumnHasLabel";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_DATA_COLUMN_MEMBER_IS_RESOLVABLE =
        "guardDataColumnMemberIsResolvable";
    public static final String GUARD_DATA_FEATURE_IN_TABLE_IS_VALID =
        "guardDataFeatureInTableIsValid";
    public static final String GUARD_DATA_FEATURE_IN_TABLE_REFERENCE_IS_VALID =
        "guardDataFeatureInTableReferenceIsValid";
    public static final String GUARD_DATA_COLUMN_HAS_LABEL =
        "guardDataColumnHasLabel";

    @Constraint(
        name = CONSTRAINT_DATA_COLUMN_MEMBER_IS_RESOLVABLE,
        message = "DataColumn dataFeature cannot be resolved to a member"
    )
    @Guard(method = GUARD_DATA_COLUMN_MEMBER_IS_RESOLVABLE)
    public ValidationRule dataColumnMemberIsResolvable() {
        return (element, ctx) -> {
            DataColumn self = (DataColumn) element;

            if (self.getDataFeature().getMember() == null) {
                return ValidationResult.fail(
                    "DataColumn: " +
                        self.getFQName() +
                        " dataFeature cannot be resolved to a member."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardDataColumnMemberIsResolvable(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataColumn self = (DataColumn) element;
        return self.getDataFeature() != null;
    }

    @Constraint(
        name = CONSTRAINT_DATA_FEATURE_IN_TABLE_IS_VALID,
        message = "Attribute of data column must belong to the root type"
    )
    @Guard(method = GUARD_DATA_FEATURE_IN_TABLE_IS_VALID)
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
        name = CONSTRAINT_DATA_FEATURE_IN_TABLE_REFERENCE_IS_VALID,
        message = "Attribute of data column must belong to a reference of the root type"
    )
    @Guard(method = GUARD_DATA_FEATURE_IN_TABLE_REFERENCE_IS_VALID)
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
        name = CRITIQUE_DATA_COLUMN_HAS_LABEL,
        message = "Data column should have a label defined"
    )
    @Guard(method = GUARD_DATA_COLUMN_HAS_LABEL)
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
