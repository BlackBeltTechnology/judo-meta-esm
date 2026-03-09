package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    MenuItemOperation.class
)
public class MenuItemOperationValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_MENU_ITEM_OPERATION_HAS_OPERATION_FORM =
        "MenuItemOperationHasOperationForm";
    public static final String CONSTRAINT_MENU_ITEM_OPERATION_HAS_TARGET_TRANSFER_OBJECT_TYPE =
        "MenuItemOperationHasTargetTransferObjectType";
    public static final String CONSTRAINT_MENU_ITEM_OPERATION_HAS_TARGET_OPERATION =
        "MenuItemOperationHasTargetOperation";

    @Constraint(
        name = CONSTRAINT_MENU_ITEM_OPERATION_HAS_OPERATION_FORM,
        message = "MenuItemOperation must have an operationForm defined"
    )
    public ValidationRule menuItemOperationHasOperationForm() {
        return (element, ctx) -> {
            MenuItemOperation self = (MenuItemOperation) element;

            if (self.getOperationForm() == null) {
                return ValidationResult.fail(
                    "MenuItemOperation: " +
                        self.getName() +
                        " must have an operationForm defined."
                );
            }
            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_MENU_ITEM_OPERATION_HAS_TARGET_TRANSFER_OBJECT_TYPE,
        message = "MenuItemOperation must have a targetTransferObjectType defined"
    )
    public ValidationRule menuItemOperationHasTargetTransferObjectType() {
        return (element, ctx) -> {
            MenuItemOperation self = (MenuItemOperation) element;

            if (self.getTargetTransferObjectType() == null) {
                return ValidationResult.fail(
                    "MenuItemOperation: " +
                        self.getName() +
                        " must have a targetTransferObjectType defined."
                );
            }
            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_MENU_ITEM_OPERATION_HAS_TARGET_OPERATION,
        message = "MenuItemOperation must have a targetOperation defined"
    )
    public ValidationRule menuItemOperationHasTargetOperation() {
        return (element, ctx) -> {
            MenuItemOperation self = (MenuItemOperation) element;

            if (self.getTargetOperation() == null) {
                return ValidationResult.fail(
                    "MenuItemOperation: " +
                        self.getName() +
                        " must have a targetOperation defined."
                );
            }
            return ValidationResult.pass();
        };
    }
}
