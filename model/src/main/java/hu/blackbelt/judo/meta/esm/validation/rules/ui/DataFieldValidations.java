package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    DataField.class
)
public class DataFieldValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_DATA_FEATURE_IS_VALID =
        "DataFeatureIsValid";
    public static final String CONSTRAINT_DATA_FIELD_MEMBER_IS_RESOLVABLE =
        "DataFieldMemberIsResolvable";
    public static final String CONSTRAINT_DATA_FIELD_MEMBER_HAS_DATA_TYPE =
        "DataFieldMemberHasDataType";

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_BINARY_DATA_FIELD_HAS_LABEL_OR_ICON =
        "BinaryDataFieldHasLabelOrIcon";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_DATA_FEATURE_IS_VALID =
        "guardDataFeatureIsValid";
    public static final String GUARD_DATA_FIELD_MEMBER_HAS_DATA_TYPE =
        "guardDataFieldMemberHasDataType";
    public static final String GUARD_BINARY_DATA_FIELD_HAS_LABEL_OR_ICON =
        "guardBinaryDataFieldHasLabelOrIcon";

    @Constraint(
        name = CONSTRAINT_DATA_FEATURE_IS_VALID,
        message = "Attribute of data field must belong to the root type"
    )
    @Guard(method = GUARD_DATA_FEATURE_IS_VALID)
    public ValidationRule dataFeatureIsValid() {
        return (element, ctx) -> {
            DataField self = (DataField) element;

            boolean isValid = EsmUtils.getAllDataMembers(
                (TransferObjectType) self.getRoot().eContainer()
            )
                .stream()
                .anyMatch(dm -> dm == self.getDataFeature().getMember());

            if (!isValid) {
                return ValidationResult.fail(
                    "Attribute: " +
                        self.getDataFeature().getMember().getName() +
                        " of data field " +
                        self.getFQName() +
                        " must belong to the root type: " +
                        ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardDataFeatureIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataField self = (DataField) element;
        return (
            self.getDataFeature() != null &&
            self.getDataFeature().getMember() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_DATA_FIELD_MEMBER_IS_RESOLVABLE,
        message = "DataField dataFeature cannot be resolved to a member"
    )
    public ValidationRule dataFieldMemberIsResolvable() {
        return (element, ctx) -> {
            DataField self = (DataField) element;

            if (self.getDataFeature().getMember() == null) {
                return ValidationResult.fail(
                    "DataField: " +
                        self.getFQName() +
                        " dataFeature cannot be resolved to a member."
                );
            }
            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_DATA_FIELD_MEMBER_HAS_DATA_TYPE,
        message = "DataField member has no data type defined"
    )
    @Guard(method = GUARD_DATA_FIELD_MEMBER_HAS_DATA_TYPE)
    @Satisfies(constraints = CONSTRAINT_DATA_FIELD_MEMBER_IS_RESOLVABLE)
    public ValidationRule dataFieldMemberHasDataType() {
        return (element, ctx) -> {
            DataField self = (DataField) element;

            if (self.getDataFeature().getMember().getDataType() == null) {
                return ValidationResult.fail(
                    "DataField: " +
                        self.getFQName() +
                        " member (" +
                        self.getDataFeature().getMember().getName() +
                        ") has no data type defined."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardDataFieldMemberHasDataType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataField self = (DataField) element;
        return (
            self.getDataFeature() != null &&
            self.getDataFeature().getMember() != null
        );
    }

    @Critique(
        name = CRITIQUE_BINARY_DATA_FIELD_HAS_LABEL_OR_ICON,
        message = "Data Field of binary data should have a label or an icon defined"
    )
    @Guard(method = GUARD_BINARY_DATA_FIELD_HAS_LABEL_OR_ICON)
    public ValidationRule binaryDataFieldHasLabelOrIcon() {
        return (element, ctx) -> {
            DataField self = (DataField) element;

            boolean hasLabel =
                self.getLabel() != null && !self.getLabel().trim().isEmpty();
            boolean hasIcon =
                self.getIconName() != null &&
                !self.getIconName().trim().isEmpty();

            if (!hasLabel && !hasIcon) {
                return ValidationResult.fail(
                    "Data Field of binary data should have a label or an icon defined. (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardBinaryDataFieldHasLabelOrIcon(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataField self = (DataField) element;
        return (
            self.getDataFeature() != null &&
            self.getDataFeature().getMember() != null &&
            self.getDataFeature().getMember().getDataType() instanceof
                BinaryType
        );
    }
}
