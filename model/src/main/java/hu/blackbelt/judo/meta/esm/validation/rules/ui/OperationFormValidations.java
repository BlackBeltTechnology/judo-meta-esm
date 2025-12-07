package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.MenuItem;
import hu.blackbelt.judo.meta.esm.ui.ConfirmationType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(OperationForm.class)
public class OperationFormValidations {

    @Constraint(
        name = "OperationIsValid",
        message = "Operation of operation form must belong to the root type"
    )
    @Guard(method = "guardOperationIsValid")
    public ValidationRule operationIsValid() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            
            if (self.getOperationReference() == null) {
                return ValidationResult.fail("Operation: " + self.getOperation() + 
                    " of operation form " + self.getFQName() + 
                    " must belong to the root type: " + ((TransferObjectType) self.getRoot().eContainer()).getName());
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardOperationIsValid(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return self.getRoot() != null && self.getRoot().eContainer() instanceof TransferObjectType;
    }

    @Constraint(
        name = "ConfirmationConditionIsSet",
        message = "Confirmation condition must be set, because confirmation type is CONDITIONAL"
    )
    @Guard(method = "guardConfirmationConditionIsSet")
    public ValidationRule confirmationConditionIsSet() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            
            if (self.getConfirmationCondition() == null) {
                return ValidationResult.fail("Confirmation condition must be set, because confirmation type is CONDITIONAL" +
                    " (operation: " + ((TransferObjectType) self.getRoot().eContainer()).getName() + "." + self.getOperation() + 
                    " of operation form: " + self.getFQName() + ")");
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationConditionIsSet(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return self.getConfirmationType() == ConfirmationType.CONDITIONAL &&
               self.getRoot() != null && 
               self.getRoot().eContainer() instanceof TransferObjectType;
    }

    @Constraint(
        name = "ConfirmationConditionIsValid",
        message = "Confirmation condition must be an attribute of the root type"
    )
    @Guard(method = "guardConfirmationConditionIsValid")
    public ValidationRule confirmationConditionIsValid() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            TransferObjectType root = (TransferObjectType) self.getRoot().eContainer();
            
            boolean isValid = root.getAllAttributes().stream()
                .anyMatch(a -> a == self.getConfirmationCondition());
            
            if (!isValid) {
                return ValidationResult.fail("Confirmation condition must be an attribute of the root type" +
                    " (operation: " + root.getName() + "." + self.getOperation() + 
                    " of operation form: " + self.getFQName() + ")");
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationConditionIsValid(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return self.getConfirmationCondition() != null &&
               self.getRoot() != null && 
               self.getRoot().eContainer() instanceof TransferObjectType;
    }

    @Constraint(
        name = "ConfirmationConditionIsBooleanType",
        message = "Confirmation condition must be a boolean attribute"
    )
    @Guard(method = "guardConfirmationConditionIsBooleanType")
    public ValidationRule confirmationConditionIsBooleanType() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            
            if (!(self.getConfirmationCondition().getDataType() instanceof BooleanType)) {
                return ValidationResult.fail("Confirmation condition must be a boolean attribute of the root type" +
                    " (operation: " + ((TransferObjectType) self.getRoot().eContainer()).getName() + "." + self.getOperation() + 
                    " of operation form: " + self.getFQName() + ")");
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationConditionIsBooleanType(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return self.getConfirmationCondition() != null &&
               self.getConfirmationCondition().getDataType() != null &&
               self.getRoot() != null && 
               self.getRoot().eContainer() instanceof TransferObjectType;
    }

    @Constraint(
        name = "ConfirmationMessageIsSetForConditional",
        message = "Confirmation message must be set, because confirmation type is CONDITIONAL"
    )
    @Guard(method = "guardConfirmationMessageIsSetForConditional")
    public ValidationRule confirmationMessageIsSetForConditional() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            
            if (self.getConfirmationMessage() == null || self.getConfirmationMessage().trim().isEmpty()) {
                return ValidationResult.fail("Confirmation message must be set, because confirmation type is CONDITIONAL" +
                    " (operation: " + ((TransferObjectType) self.getRoot().eContainer()).getName() + "." + self.getOperation() + 
                    " of operation form: " + self.getFQName() + ")");
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationMessageIsSetForConditional(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return self.getConfirmationType() == ConfirmationType.CONDITIONAL &&
               self.getRoot() != null && 
               self.getRoot().eContainer() instanceof TransferObjectType;
    }

    @Constraint(
        name = "ConfirmationMessageIsSetForMandatory",
        message = "Confirmation message must be set, because confirmation type is MANDATORY"
    )
    @Guard(method = "guardConfirmationMessageIsSetForMandatory")
    public ValidationRule confirmationMessageIsSetForMandatory() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            
            if (self.getConfirmationMessage() == null || self.getConfirmationMessage().trim().isEmpty()) {
                return ValidationResult.fail("Confirmation message must be set, because confirmation type is MANDATORY" +
                    " (operation: " + ((TransferObjectType) self.getRoot().eContainer()).getName() + "." + self.getOperation() + 
                    " of operation form: " + self.getFQName() + ")");
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardConfirmationMessageIsSetForMandatory(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return self.getConfirmationType() == ConfirmationType.MANDATORY &&
               self.getRoot() != null && 
               self.getRoot().eContainer() instanceof TransferObjectType;
    }

    @Critique(
        name = "OperationFormHasLabelOrIcon",
        message = "Button should have a label or an icon defined"
    )
    @Guard(method = "guardOperationFormHasLabelOrIcon")
    public ValidationRule operationFormHasLabelOrIcon() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            
            boolean hasLabel = self.getLabel() != null && !self.getLabel().trim().isEmpty();
            boolean hasIcon = self.getIconName() != null && !self.getIconName().trim().isEmpty();
            
            if (!hasLabel && !hasIcon) {
                return ValidationResult.fail("Button should have a label or an icon defined. (operation: " + 
                    ((TransferObjectType) self.getRoot().eContainer()).getName() + "." + self.getOperation() + 
                    " of operation form: " + self.getFQName() + ")");
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardOperationFormHasLabelOrIcon(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return !(self.eContainer() instanceof MenuItem) &&
               self.getRoot() != null && 
               self.getRoot().eContainer() instanceof TransferObjectType;
    }

    @Constraint(
        name = "MappedInputTargetTableIsDefined",
        message = "Mapped input should have a table defined"
    )
    @Guard(method = "guardMappedInputTargetTableIsDefined")
    public ValidationRule mappedInputTargetTableIsDefined() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            TransferObjectType inputTarget = (TransferObjectType) self.getOperationReference().getMember().getInput().getTarget();
            
            if (inputTarget.getTable() == null) {
                return ValidationResult.fail("Mapped input of operation: " + 
                    ((TransferObjectType) self.getRoot().eContainer()).getName() + "." + self.getOperation() + 
                    " should have a table defined.");
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardMappedInputTargetTableIsDefined(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return self.getOperationReference() != null &&
               self.getOperationReference().getMember() != null &&
               self.getOperationReference().getMember().getInput() != null &&
               self.getOperationReference().getMember().getInput().getTarget() instanceof TransferObjectType &&
               self.getOperationReference().getMember().getInput().getTarget().isMapped() &&
               self.getRoot() != null && 
               self.getRoot().eContainer() instanceof TransferObjectType;
    }

    @Constraint(
        name = "MappedInputTargetTableHasColumn",
        message = "Columns are not defined for mapped input target's table"
    )
    @Guard(method = "guardMappedInputTargetTableHasColumn")
    public ValidationRule mappedInputTargetTableHasColumn() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            TransferObjectType inputTarget = (TransferObjectType) self.getOperationReference().getMember().getInput().getTarget();
            
            if (inputTarget.getTable().getColumns().isEmpty()) {
                return ValidationResult.fail("Columns are not defined for mapped input target's table: " + 
                    ((TransferObjectType) self.getRoot().eContainer()).getName() + "." + self.getOperation());
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardMappedInputTargetTableHasColumn(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return self.getOperationReference() != null &&
               self.getOperationReference().getMember() != null &&
               self.getOperationReference().getMember().getInput() != null &&
               self.getOperationReference().getMember().getInput().getTarget() instanceof TransferObjectType &&
               ((TransferObjectType) self.getOperationReference().getMember().getInput().getTarget()).getTable() != null &&
               self.getRoot() != null && 
               self.getRoot().eContainer() instanceof TransferObjectType;
    }

    @Constraint(
        name = "MappedInputTargetHasAttributes",
        message = "Attributes are not defined for mapped input target"
    )
    @Guard(method = "guardMappedInputTargetHasAttributes")
    public ValidationRule mappedInputTargetHasAttributes() {
        return (element, ctx) -> {
            OperationForm self = (OperationForm) element;
            TransferObjectType inputTarget = (TransferObjectType) self.getOperationReference().getMember().getInput().getTarget();
            
            if (inputTarget.getAllAttributes().isEmpty()) {
                return ValidationResult.fail("Attributes are not defined for mapped input target: " + 
                    ((TransferObjectType) self.getRoot().eContainer()).getName() + "." + self.getOperation());
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardMappedInputTargetHasAttributes(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        OperationForm self = (OperationForm) element;
        return self.getOperationReference() != null &&
               self.getOperationReference().getMember() != null &&
               self.getOperationReference().getMember().getInput() != null &&
               self.getOperationReference().getMember().getInput().getTarget() instanceof TransferObjectType &&
               self.getRoot() != null && 
               self.getRoot().eContainer() instanceof TransferObjectType;
    }
}
