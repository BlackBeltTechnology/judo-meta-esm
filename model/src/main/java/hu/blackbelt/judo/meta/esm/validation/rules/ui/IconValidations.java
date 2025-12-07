package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.Icon;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(Icon.class)
public class IconValidations {

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_ICON_HAS_ICON = "IconHasIcon";

    @Critique(
        name = CRITIQUE_ICON_HAS_ICON,
        message = "Icon should have an icon name defined"
    )
    public ValidationRule iconHasIcon() {
        return (element, ctx) -> {
            Icon self = (Icon) element;

            if (
                self.getIconName() == null ||
                self.getIconName().trim().isEmpty()
            ) {
                return ValidationResult.fail(
                    "Icon should have an icon name defined. (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }
}
