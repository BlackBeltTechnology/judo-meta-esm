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

    @Constraint(
        name = "EnabledByIsValid",
        message = "Enabled By condition must be an attribute of the root type"
    )
    @Guard(method = "guardEnabledByIsValid")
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
        name = "EnabledByIsBooleanType",
        message = "Enabled By condition must be a boolean attribute"
    )
    @Guard(method = "guardEnabledByIsBooleanType")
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
}
