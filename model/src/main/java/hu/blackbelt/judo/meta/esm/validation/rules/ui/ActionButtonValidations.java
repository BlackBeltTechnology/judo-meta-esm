package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.Action;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    ActionButton.class
)
public class ActionButtonValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_ACTION_BUTTON_ON_VIEW_MUST_BE_VIRTUAL =
        "ActionButtonOnViewMustBeVirtual";

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_ACTION_BUTTON_HAS_LABEL_OR_ICON =
        "ActionButtonHasLabelOrIcon";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_ACTION_BUTTON_ON_VIEW_MUST_BE_VIRTUAL =
        "guardActionButtonOnViewMustBeVirtual";

    @Critique(
        name = CRITIQUE_ACTION_BUTTON_HAS_LABEL_OR_ICON,
        message = "Action Button should have a label or an icon defined"
    )
    public ValidationRule actionButtonHasLabelOrIcon() {
        return (element, ctx) -> {
            ActionButton self = (ActionButton) element;

            boolean hasLabel =
                self.getLabel() != null && !self.getLabel().trim().isEmpty();
            boolean hasIcon =
                self.getIconName() != null &&
                !self.getIconName().trim().isEmpty();

            if (!hasLabel && !hasIcon) {
                return ValidationResult.fail(
                    "Action Button should have a label or an icon defined. (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_ACTION_BUTTON_ON_VIEW_MUST_BE_VIRTUAL,
        message = "Action button on a view page must have action type VIRTUAL"
    )
    @Guard(method = GUARD_ACTION_BUTTON_ON_VIEW_MUST_BE_VIRTUAL)
    public ValidationRule actionButtonOnViewMustBeVirtual() {
        return (element, ctx) -> {
            ActionButton self = (ActionButton) element;

            if (self.getAction() != Action.VIRTUAL) {
                return ValidationResult.fail(
                    "Action button on a view page must have action type VIRTUAL. (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardActionButtonOnViewMustBeVirtual(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ActionButton self = (ActionButton) element;
        return self.getRoot() instanceof TransferObjectView;
    }
}
