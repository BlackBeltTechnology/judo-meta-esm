package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.MenuItemAccess;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    MenuItemAccess.class
)
public class MenuItemAccessValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_MENU_ITEM_ACCESS_HAS_ACCESS =
        "MenuItemAccessHasAccess";
    public static final String CONSTRAINT_MENU_ITEM_ACCESS_ACCESS_HAS_TARGET =
        "MenuItemAccessAccessHasTarget";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_MENU_ITEM_ACCESS_HAS_ACCESS =
        "guardMenuItemAccessHasAccess";
    public static final String GUARD_MENU_ITEM_ACCESS_ACCESS_HAS_TARGET =
        "guardMenuItemAccessAccessHasTarget";

    @Constraint(
        name = CONSTRAINT_MENU_ITEM_ACCESS_HAS_ACCESS,
        message = "MenuItemAccess must have an access reference defined"
    )
    @Guard(method = GUARD_MENU_ITEM_ACCESS_HAS_ACCESS)
    public ValidationRule menuItemAccessHasAccess() {
        return (element, ctx) -> {
            MenuItemAccess self = (MenuItemAccess) element;

            if (self.getAccess() == null) {
                return ValidationResult.fail(
                    "MenuItemAccess: " +
                        self.getName() +
                        " must have an access reference defined."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardMenuItemAccessHasAccess(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        MenuItemAccess self = (MenuItemAccess) element;
        return !self.isHidden();
    }

    @Constraint(
        name = CONSTRAINT_MENU_ITEM_ACCESS_ACCESS_HAS_TARGET,
        message = "MenuItemAccess access must have a target defined"
    )
    @Guard(method = GUARD_MENU_ITEM_ACCESS_ACCESS_HAS_TARGET)
    public ValidationRule menuItemAccessAccessHasTarget() {
        return (element, ctx) -> {
            MenuItemAccess self = (MenuItemAccess) element;

            if (self.getAccess().getTarget() == null) {
                return ValidationResult.fail(
                    "MenuItemAccess: " +
                        self.getName() +
                        " access must have a target defined."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardMenuItemAccessAccessHasTarget(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        MenuItemAccess self = (MenuItemAccess) element;
        return self.getAccess() != null;
    }
}
