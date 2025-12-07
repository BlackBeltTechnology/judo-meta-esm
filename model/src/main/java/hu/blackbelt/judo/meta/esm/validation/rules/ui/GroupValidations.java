package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.SwitchView;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(Group.class)
public class GroupValidations {

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_GROUP_HAS_LABEL_OR_ICON =
        "GroupHasLabelOrIcon";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_GROUP_HAS_LABEL_OR_ICON =
        "guardGroupHasLabelOrIcon";

    @Critique(
        name = CRITIQUE_GROUP_HAS_LABEL_OR_ICON,
        message = "Group should have a label or an icon defined"
    )
    @Guard(method = GUARD_GROUP_HAS_LABEL_OR_ICON)
    public ValidationRule groupHasLabelOrIcon() {
        return (element, ctx) -> {
            Group self = (Group) element;

            boolean hasLabel =
                self.getLabel() != null && !self.getLabel().trim().isEmpty();
            boolean hasIcon =
                self.getIconName() != null &&
                !self.getIconName().trim().isEmpty();

            if (!hasLabel && !hasIcon) {
                return ValidationResult.fail(
                    "Group of " +
                        ((SwitchView) self.eContainer()).getFQName() +
                        " should have a label or an icon defined."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardGroupHasLabelOrIcon(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Group self = (Group) element;
        return self.eContainer() instanceof SwitchView;
    }
}
