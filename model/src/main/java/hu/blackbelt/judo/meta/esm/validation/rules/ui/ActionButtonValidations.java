package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    ActionButton.class
)
public class ActionButtonValidations {

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_ACTION_BUTTON_HAS_LABEL_OR_ICON =
        "ActionButtonHasLabelOrIcon";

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
}
