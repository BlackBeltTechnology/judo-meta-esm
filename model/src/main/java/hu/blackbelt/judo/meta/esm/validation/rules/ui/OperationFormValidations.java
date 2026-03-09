package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.ui.ConfirmationType;
import hu.blackbelt.judo.meta.esm.ui.MenuItem;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    OperationForm.class
)
public class OperationFormValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_OPERATION_IS_VALID =
        "OperationIsValid";
    public static final String CONSTRAINT_CONFIRMATION_CONDITION_IS_SET =
        "ConfirmationConditionIsSet";
    public static final String CONSTRAINT_CONFIRMATION_CONDITION_IS_VALID =
        "ConfirmationConditionIsValid";
    public static final String CONSTRAINT_CONFIRMATION_CONDITION_IS_BOOLEAN_TYPE =
        "ConfirmationConditionIsBooleanType";
    public static final String CONSTRAINT_CONFIRMATION_MESSAGE_IS_SET_FOR_CONDITIONAL =
        "ConfirmationMessageIsSetForConditional";
    public static final String CONSTRAINT_CONFIRMATION_MESSAGE_IS_SET_FOR_MANDATORY =
        "ConfirmationMessageIsSetForMandatory";
    public static final String CONSTRAINT_MAPPED_INPUT_TARGET_TABLE_IS_DEFINED =
        "MappedInputTargetTableIsDefined";
    public static final String CONSTRAINT_MAPPED_INPUT_TARGET_TABLE_HAS_COLUMN =
        "MappedInputTargetTableHasColumn";
    public static final String CONSTRAINT_MAPPED_INPUT_TARGET_HAS_ATTRIBUTES =
        "MappedInputTargetHasAttributes";
    public static final String CONSTRAINT_OPERATION_MEMBER_IS_RESOLVABLE =
        "OperationMemberIsResolvable";
    public static final String CONSTRAINT_OPERATION_MUST_BE_STATIC_IN_FORM =
        "OperationMustBeStaticInForm";

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_OPERATION_FORM_HAS_LABEL_OR_ICON =
        "OperationFormHasLabelOrIcon";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_OPERATION_IS_VALID =
        "guardOperationIsValid";
    public static final String GUARD_CONFIRMATION_CONDITION_IS_SET =
        "guardConfirmationConditionIsSet";
    public static final String GUARD_CONFIRMATION_CONDITION_IS_VALID =
        "guardConfirmationConditionIsValid";
    public static final String GUARD_CONFIRMATION_CONDITION_IS_BOOLEAN_TYPE =
        "guardConfirmationConditionIsBooleanType";
    public static final String GUARD_CONFIRMATION_MESSAGE_IS_SET_FOR_CONDITIONAL =
        "guardConfirmationMessageIsSetForConditional";
    public static final String GUARD_CONFIRMATION_MESSAGE_IS_SET_FOR_MANDATORY =
        "guardConfirmationMessageIsSetForMandatory";
    public static final String GUARD_OPERATION_FORM_HAS_LABEL_OR_ICON =
        "guardOperationFormHasLabelOrIcon";
    public static final String GUARD_MAPPED_INPUT_TARGET_TABLE_IS_DEFINED =
        "guardMappedInputTargetTableIsDefined";
    public static final String GUARD_MAPPED_INPUT_TARGET_TABLE_HAS_COLUMN =
        "guardMappedInputTargetTableHasColumn";
    public static final String GUARD_MAPPED_INPUT_TARGET_HAS_ATTRIBUTES =
        "guardMappedInputTargetHasAttributes";
    public static final String GUARD_OPERATION_MEMBER_IS_RESOLVABLE =
        "guardOperationMemberIsResolvable";
    public static final String GUARD_OPERATION_MUST_BE_STATIC_IN_FORM =
        "guardOperationMustBeStaticInForm";

    @Constraint(
        name = CONSTRAINT_OPERATION_IS_VALID,
        message = "Operation of operation form must belong to the root type"
    )
    @Guard(method = GUARD_OPERATION_IS_VALID)
    public ValidationRule operationIsValid() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;

            if (self.getOperationReference() == null) {
                return ValidationResult.fail(
                    "Operation: " +
                        self.getOperation() +
                        " of operation form " +
                        self.getFQName() +
                        " must belong to the root type: " +
                        ((TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardOperationIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_CONFIRMATION_CONDITION_IS_SET,
        message = "Confirmation condition must be set, because confirmation type is CONDITIONAL"
    )
    @Guard(method = GUARD_CONFIRMATION_CONDITION_IS_SET)
    public ValidationRule confirmationConditionIsSet() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;

            if (self.getConfirmationCondition() == null) {
                return ValidationResult.fail(
                    "Confirmation condition must be set, because confirmation type is CONDITIONAL" +
                        " (operation: " +
                        ((TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        "." +
                        self.getOperation() +
                        " of operation form: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationConditionIsSet(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getConfirmationType() == ConfirmationType.CONDITIONAL &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_CONFIRMATION_CONDITION_IS_VALID,
        message = "Confirmation condition must be an attribute of the root type"
    )
    @Guard(method = GUARD_CONFIRMATION_CONDITION_IS_VALID)
    public ValidationRule confirmationConditionIsValid() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            TransferObjectType root = (TransferObjectType) self
                .getRoot()
                .eContainer();

            boolean isValid = root
                .getAllAttributes()
                .stream()
                .anyMatch(a -> a == self.getConfirmationCondition());

            if (!isValid) {
                return ValidationResult.fail(
                    "Confirmation condition must be an attribute of the root type" +
                        " (operation: " +
                        root.getName() +
                        "." +
                        self.getOperation() +
                        " of operation form: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationConditionIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getConfirmationCondition() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_CONFIRMATION_CONDITION_IS_BOOLEAN_TYPE,
        message = "Confirmation condition must be a boolean attribute"
    )
    @Guard(method = GUARD_CONFIRMATION_CONDITION_IS_BOOLEAN_TYPE)
    public ValidationRule confirmationConditionIsBooleanType() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;

            if (
                !(self.getConfirmationCondition().getDataType() instanceof
                        BooleanType)
            ) {
                return ValidationResult.fail(
                    "Confirmation condition must be a boolean attribute of the root type" +
                        " (operation: " +
                        ((TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        "." +
                        self.getOperation() +
                        " of operation form: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationConditionIsBooleanType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getConfirmationCondition() != null &&
            self.getConfirmationCondition().getDataType() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_CONFIRMATION_MESSAGE_IS_SET_FOR_CONDITIONAL,
        message = "Confirmation message must be set, because confirmation type is CONDITIONAL"
    )
    @Guard(method = GUARD_CONFIRMATION_MESSAGE_IS_SET_FOR_CONDITIONAL)
    public ValidationRule confirmationMessageIsSetForConditional() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;

            if (
                self.getConfirmationMessage() == null ||
                self.getConfirmationMessage().trim().isEmpty()
            ) {
                return ValidationResult.fail(
                    "Confirmation message must be set, because confirmation type is CONDITIONAL" +
                        " (operation: " +
                        ((TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        "." +
                        self.getOperation() +
                        " of operation form: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationMessageIsSetForConditional(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getConfirmationType() == ConfirmationType.CONDITIONAL &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_CONFIRMATION_MESSAGE_IS_SET_FOR_MANDATORY,
        message = "Confirmation message must be set, because confirmation type is MANDATORY"
    )
    @Guard(method = GUARD_CONFIRMATION_MESSAGE_IS_SET_FOR_MANDATORY)
    public ValidationRule confirmationMessageIsSetForMandatory() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;

            if (
                self.getConfirmationMessage() == null ||
                self.getConfirmationMessage().trim().isEmpty()
            ) {
                return ValidationResult.fail(
                    "Confirmation message must be set, because confirmation type is MANDATORY" +
                        " (operation: " +
                        ((TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        "." +
                        self.getOperation() +
                        " of operation form: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationMessageIsSetForMandatory(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getConfirmationType() == ConfirmationType.MANDATORY &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Critique(
        name = CRITIQUE_OPERATION_FORM_HAS_LABEL_OR_ICON,
        message = "Button should have a label or an icon defined"
    )
    @Guard(method = GUARD_OPERATION_FORM_HAS_LABEL_OR_ICON)
    public ValidationRule operationFormHasLabelOrIcon() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;

            boolean hasLabel =
                self.getLabel() != null && !self.getLabel().trim().isEmpty();
            boolean hasIcon =
                self.getIconName() != null &&
                !self.getIconName().trim().isEmpty();

            if (!hasLabel && !hasIcon) {
                return ValidationResult.fail(
                    "Button should have a label or an icon defined. (operation: " +
                        ((TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        "." +
                        self.getOperation() +
                        " of operation form: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardOperationFormHasLabelOrIcon(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            !(self.eContainer() instanceof MenuItem) &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_MAPPED_INPUT_TARGET_TABLE_IS_DEFINED,
        message = "Mapped input should have a table defined"
    )
    @Guard(method = GUARD_MAPPED_INPUT_TARGET_TABLE_IS_DEFINED)
    public ValidationRule mappedInputTargetTableIsDefined() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            TransferObjectType inputTarget = (TransferObjectType) self
                .getOperationReference()
                .getMember()
                .getInput()
                .getTarget();

            if (inputTarget.getTable() == null) {
                return ValidationResult.fail(
                    "Mapped input of operation: " +
                        ((TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        "." +
                        self.getOperation() +
                        " should have a table defined."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardMappedInputTargetTableIsDefined(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getOperationReference() != null &&
            self.getOperationReference().getMember() != null &&
            self.getOperationReference().getMember().getInput() != null &&
            self
                    .getOperationReference()
                    .getMember()
                    .getInput()
                    .getTarget() instanceof
                TransferObjectType &&
            self
                .getOperationReference()
                .getMember()
                .getInput()
                .getTarget()
                .isMapped() &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_MAPPED_INPUT_TARGET_TABLE_HAS_COLUMN,
        message = "Columns are not defined for mapped input target's table"
    )
    @Guard(method = GUARD_MAPPED_INPUT_TARGET_TABLE_HAS_COLUMN)
    public ValidationRule mappedInputTargetTableHasColumn() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            TransferObjectType inputTarget = (TransferObjectType) self
                .getOperationReference()
                .getMember()
                .getInput()
                .getTarget();

            if (inputTarget.getTable().getColumns().isEmpty()) {
                return ValidationResult.fail(
                    "Columns are not defined for mapped input target's table: " +
                        ((TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        "." +
                        self.getOperation()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardMappedInputTargetTableHasColumn(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getOperationReference() != null &&
            self.getOperationReference().getMember() != null &&
            self.getOperationReference().getMember().getInput() != null &&
            self
                    .getOperationReference()
                    .getMember()
                    .getInput()
                    .getTarget() instanceof
                TransferObjectType &&
            ((TransferObjectType) self
                    .getOperationReference()
                    .getMember()
                    .getInput()
                    .getTarget()).getTable() !=
            null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_MAPPED_INPUT_TARGET_HAS_ATTRIBUTES,
        message = "Attributes are not defined for mapped input target"
    )
    @Guard(method = GUARD_MAPPED_INPUT_TARGET_HAS_ATTRIBUTES)
    public ValidationRule mappedInputTargetHasAttributes() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            TransferObjectType inputTarget = (TransferObjectType) self
                .getOperationReference()
                .getMember()
                .getInput()
                .getTarget();

            if (inputTarget.getAllAttributes().isEmpty()) {
                return ValidationResult.fail(
                    "Attributes are not defined for mapped input target: " +
                        ((TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        "." +
                        self.getOperation()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardMappedInputTargetHasAttributes(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getOperationReference() != null &&
            self.getOperationReference().getMember() != null &&
            self.getOperationReference().getMember().getInput() != null &&
            self
                    .getOperationReference()
                    .getMember()
                    .getInput()
                    .getTarget() instanceof
                TransferObjectType &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_OPERATION_MEMBER_IS_RESOLVABLE,
        message = "OperationForm operation reference cannot be resolved to a member"
    )
    @Guard(method = GUARD_OPERATION_MEMBER_IS_RESOLVABLE)
    public ValidationRule operationMemberIsResolvable() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;

            if (self.getOperationReference().getMember() == null) {
                return ValidationResult.fail(
                    "OperationForm: " +
                        self.getFQName() +
                        " operation reference cannot be resolved to a member."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardOperationMemberIsResolvable(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return self.getOperationReference() != null;
    }

    @Constraint(
        name = CONSTRAINT_OPERATION_MUST_BE_STATIC_IN_FORM,
        message = "Operation must be a static operation when used in a TransferObjectForm"
    )
    @Guard(method = GUARD_OPERATION_MUST_BE_STATIC_IN_FORM)
    public ValidationRule operationMustBeStaticInForm() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;

            if (
                self.getOperationReference().getMember().getOperationType() !=
                    OperationType.STATIC
            ) {
                return ValidationResult.fail(
                    "Operation: " +
                        self.getOperation() +
                        " of operation form " +
                        self.getFQName() +
                        " must be a static operation when used in a TransferObjectForm"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardOperationMustBeStaticInForm(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OperationForm self = (OperationForm) element;
        return (
            self.getOperationReference() != null &&
            self.getOperationReference().getMember() != null &&
            self.getRoot() instanceof TransferObjectForm
        );
    }
}
