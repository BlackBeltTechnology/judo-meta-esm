package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.ui.Component;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    Component.class
)
public class ComponentValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_ENABLED_BY_IS_VALID =
        "EnabledByIsValid";
    public static final String CONSTRAINT_ENABLED_BY_IS_BOOLEAN_TYPE =
        "EnabledByIsBooleanType";
    public static final String CONSTRAINT_HIDDEN_BY_IS_VALID =
        "HiddenByIsValid";
    public static final String CONSTRAINT_HIDDEN_BY_IS_BOOLEAN_TYPE =
        "HiddenByIsBooleanType";
    public static final String CONSTRAINT_REQUIRED_BY_IS_VALID =
        "RequiredByIsValid";
    public static final String CONSTRAINT_REQUIRED_BY_IS_BOOLEAN_TYPE =
        "RequiredByIsBooleanType";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_ENABLED_BY_IS_VALID =
        "guardEnabledByIsValid";
    public static final String GUARD_ENABLED_BY_IS_BOOLEAN_TYPE =
        "guardEnabledByIsBooleanType";
    public static final String GUARD_HIDDEN_BY_IS_VALID =
        "guardHiddenByIsValid";
    public static final String GUARD_HIDDEN_BY_IS_BOOLEAN_TYPE =
        "guardHiddenByIsBooleanType";
    public static final String GUARD_REQUIRED_BY_IS_VALID =
        "guardRequiredByIsValid";
    public static final String GUARD_REQUIRED_BY_IS_BOOLEAN_TYPE =
        "guardRequiredByIsBooleanType";

    @Constraint(
        name = CONSTRAINT_ENABLED_BY_IS_VALID,
        message = "Enabled By condition must be an attribute of the root type"
    )
    @Guard(method = GUARD_ENABLED_BY_IS_VALID)
    public ValidationRule enabledByIsValid() {
        return (element, ctx) -> {
            Component self = (Component) element;

            boolean isOperationFormInTabularRef =
                self instanceof OperationForm &&
                self.eContainer() != null &&
                self.eContainer().eContainer() instanceof TabularReferenceField;

            boolean isValidAttribute =
                ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                        .getRoot()
                        .eContainer()).getAllAttributes()
                    .stream()
                    .anyMatch(a -> a == self.getEnabledBy());

            if (!isOperationFormInTabularRef && !isValidAttribute) {
                return ValidationResult.fail(
                    "Enabled By condition must be an attribute of the root type: " +
                        ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        " (component: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardEnabledByIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Component self = (Component) element;
        return (
            self.getEnabledBy() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_ENABLED_BY_IS_BOOLEAN_TYPE,
        message = "Enabled By condition must be a boolean attribute"
    )
    @Guard(method = GUARD_ENABLED_BY_IS_BOOLEAN_TYPE)
    public ValidationRule enabledByIsBooleanType() {
        return (element, ctx) -> {
            Component self = (Component) element;

            if (!(self.getEnabledBy().getDataType() instanceof BooleanType)) {
                return ValidationResult.fail(
                    "Enabled By condition must be a boolean attribute of the root type: " +
                        ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        " (component: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardEnabledByIsBooleanType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Component self = (Component) element;
        return (
            self.getEnabledBy() != null &&
            self.getEnabledBy().getDataType() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() != null
        );
    }

    // ==================== HiddenBy Validations ====================

    @Constraint(
        name = CONSTRAINT_HIDDEN_BY_IS_VALID,
        message = "Hidden By condition must be an attribute of the root type"
    )
    @Guard(method = GUARD_HIDDEN_BY_IS_VALID)
    public ValidationRule hiddenByIsValid() {
        return (element, ctx) -> {
            Component self = (Component) element;

            boolean isOperationFormInTabularRef =
                self instanceof OperationForm &&
                self.eContainer() != null &&
                self.eContainer().eContainer() instanceof TabularReferenceField;

            boolean isValidAttribute =
                ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                        .getRoot()
                        .eContainer()).getAllAttributes()
                    .stream()
                    .anyMatch(a -> a == self.getHiddenBy());

            if (!isOperationFormInTabularRef && !isValidAttribute) {
                return ValidationResult.fail(
                    "Hidden By condition must be an attribute of the root type: " +
                        ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        " (component: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardHiddenByIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Component self = (Component) element;
        return (
            self.getHiddenBy() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_HIDDEN_BY_IS_BOOLEAN_TYPE,
        message = "Hidden By condition must be a boolean attribute"
    )
    @Guard(method = GUARD_HIDDEN_BY_IS_BOOLEAN_TYPE)
    public ValidationRule hiddenByIsBooleanType() {
        return (element, ctx) -> {
            Component self = (Component) element;

            if (!(self.getHiddenBy().getDataType() instanceof BooleanType)) {
                return ValidationResult.fail(
                    "Hidden By condition must be a boolean attribute of the root type: " +
                        ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        " (component: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardHiddenByIsBooleanType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Component self = (Component) element;
        return (
            self.getHiddenBy() != null &&
            self.getHiddenBy().getDataType() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() != null
        );
    }

    // ==================== RequiredBy Validations (Widget context) ====================

    @Constraint(
        name = CONSTRAINT_REQUIRED_BY_IS_VALID,
        message = "Required By condition must be an attribute of the root type"
    )
    @Guard(method = GUARD_REQUIRED_BY_IS_VALID)
    public ValidationRule requiredByIsValid() {
        return (element, ctx) -> {
            hu.blackbelt.judo.meta.esm.ui.Widget self =
                (hu.blackbelt.judo.meta.esm.ui.Widget) element;

            boolean isValidAttribute =
                ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                        .getRoot()
                        .eContainer()).getAllAttributes()
                    .stream()
                    .anyMatch(a -> a == self.getRequiredBy());

            if (!isValidAttribute) {
                return ValidationResult.fail(
                    "Required By condition must be an attribute of the root type: " +
                        ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        " (component: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardRequiredByIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        if (!(element instanceof hu.blackbelt.judo.meta.esm.ui.Widget)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.ui.Widget self =
            (hu.blackbelt.judo.meta.esm.ui.Widget) element;
        return (
            self.getRequiredBy() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_REQUIRED_BY_IS_BOOLEAN_TYPE,
        message = "Required By condition must be a boolean attribute"
    )
    @Guard(method = GUARD_REQUIRED_BY_IS_BOOLEAN_TYPE)
    public ValidationRule requiredByIsBooleanType() {
        return (element, ctx) -> {
            hu.blackbelt.judo.meta.esm.ui.Widget self =
                (hu.blackbelt.judo.meta.esm.ui.Widget) element;

            if (!(self.getRequiredBy().getDataType() instanceof BooleanType)) {
                return ValidationResult.fail(
                    "Required By condition must be a boolean attribute of the root type: " +
                        ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self
                                .getRoot()
                                .eContainer()).getName() +
                        " (component: " +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardRequiredByIsBooleanType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        if (!(element instanceof hu.blackbelt.judo.meta.esm.ui.Widget)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.ui.Widget self =
            (hu.blackbelt.judo.meta.esm.ui.Widget) element;
        return (
            self.getRequiredBy() != null &&
            self.getRequiredBy().getDataType() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() != null
        );
    }
}
