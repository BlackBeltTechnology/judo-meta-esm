package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.MenuItem;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    MenuItem.class
)
public class MenuItemValidations {

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_MENU_ITEM_HAS_LABEL_OR_ICON =
        "MenuItemHasLabelOrIcon";

    @Critique(
        name = CRITIQUE_MENU_ITEM_HAS_LABEL_OR_ICON,
        message = "Menu Item should have a label or an icon defined"
    )
    public ValidationRule menuItemHasLabelOrIcon() {
        return (element, ctx) -> {
            MenuItem self = (MenuItem) element;

            boolean hasLabel =
                self.getLabel() != null && !self.getLabel().trim().isEmpty();
            boolean hasIcon =
                self.getIconName() != null &&
                !self.getIconName().trim().isEmpty();

            if (!hasLabel && !hasIcon) {
                return ValidationResult.fail(
                    "Menu Item should have a label or an icon defined. (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }
}
