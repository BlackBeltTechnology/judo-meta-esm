package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    ActionGroup.class
)
public class ActionGroupValidations {

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_FEATURED_ACTIONS_VALUE_IS_NON_NEGATIVE =
        "FeaturedActionsValueIsNonNegative";
    public static final String CRITIQUE_FEATURED_ACTIONS_VALUE_IS_VALID =
        "FeaturedActionsValueIsValid";
    public static final String CRITIQUE_ACTION_GROUP_HAS_LABEL_OR_ICON =
        "ActionGroupHasLabelOrIcon";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_ACTION_GROUP_HAS_LABEL_OR_ICON =
        "guardActionGroupHasLabelOrIcon";

    @Critique(
        name = CRITIQUE_FEATURED_ACTIONS_VALUE_IS_NON_NEGATIVE,
        message = "Number of action group's featured actions should be greater than or equal to zero"
    )
    public ValidationRule featuredActionsValueIsNonNegative() {
        return (element, ctx) -> {
            ActionGroup self = (ActionGroup) element;

            if (self.getFeaturedActions() < 0) {
                return ValidationResult.fail(
                    "Number of action group's featured actions should be greater than or equal to zero. (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    @Critique(
        name = CRITIQUE_FEATURED_ACTIONS_VALUE_IS_VALID,
        message = "Action group should not have more featured actions than actions"
    )
    public ValidationRule featuredActionsValueIsValid() {
        return (element, ctx) -> {
            ActionGroup self = (ActionGroup) element;

            if (self.getFeaturedActions() > self.getActions().size()) {
                return ValidationResult.fail(
                    "Action group should not have more featured actions than actions. (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    @Critique(
        name = CRITIQUE_ACTION_GROUP_HAS_LABEL_OR_ICON,
        message = "Action group with hidden actions should have a label or an icon defined"
    )
    @Guard(method = GUARD_ACTION_GROUP_HAS_LABEL_OR_ICON)
    public ValidationRule actionGroupHasLabelOrIcon() {
        return (element, ctx) -> {
            ActionGroup self = (ActionGroup) element;

            boolean hasLabel =
                self.getLabel() != null && !self.getLabel().trim().isEmpty();
            boolean hasIcon =
                self.getIconName() != null &&
                !self.getIconName().trim().isEmpty();

            if (!hasLabel && !hasIcon) {
                return ValidationResult.fail(
                    "Action group with hidden actions should have a label or an icon defined. (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardActionGroupHasLabelOrIcon(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ActionGroup self = (ActionGroup) element;
        return self.getFeaturedActions() < self.getActions().size();
    }
}
