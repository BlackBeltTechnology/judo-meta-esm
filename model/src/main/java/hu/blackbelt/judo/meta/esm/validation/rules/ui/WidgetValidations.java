package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.ui.Widget;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    Widget.class
)
public class WidgetValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_WIDGET_NAME_IS_UNIQUE_IN_CONTAINER =
        "WidgetNameIsUniqueInContainer";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_WIDGET_NAME_IS_UNIQUE_IN_CONTAINER =
        "guardWidgetNameIsUniqueInContainer";

    @Constraint(
        name = CONSTRAINT_WIDGET_NAME_IS_UNIQUE_IN_CONTAINER,
        message = "Widget name is not unique in container"
    )
    @Guard(method = GUARD_WIDGET_NAME_IS_UNIQUE_IN_CONTAINER)
    public ValidationRule widgetNameIsUniqueInContainer() {
        return (element, ctx) -> {
            Widget self = (Widget) element;

            boolean hasDuplicate = EsmUtils.getAllWidgetsOfContainer(
                self.getRoot()
            )
                .stream()
                .filter(w -> w != self)
                .anyMatch(w -> self.getName().equals(w.getName()));

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "Widget " +
                        self.getName() +
                        " name is not unique in container: " +
                        self.getRoot().getFQName() +
                        "."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardWidgetNameIsUniqueInContainer(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Widget self = (Widget) element;
        return self.getRoot() != null;
    }
}
