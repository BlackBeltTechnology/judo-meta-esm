package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.SwitchView;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    Container.class
)
public class ContainerValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_FRAME_CONTAINER_CANNOT_CONTAIN_FRAME_CONTAINER =
        "FrameContainerCannotContainFrameContainer";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_FRAME_CONTAINER_CANNOT_CONTAIN_FRAME_CONTAINER =
        "guardFrameContainerCannotContainFrameContainer";

    @Constraint(
        name = CONSTRAINT_FRAME_CONTAINER_CANNOT_CONTAIN_FRAME_CONTAINER,
        message = "Framed group cannot contain framed groups"
    )
    @Guard(method = GUARD_FRAME_CONTAINER_CANNOT_CONTAIN_FRAME_CONTAINER)
    public ValidationRule frameContainerCannotContainFrameContainer() {
        return (element, ctx) -> {
            Container self = (Container) element;

            if (!EsmUtils.getAllInnerFrameContainers(self).isEmpty()) {
                return ValidationResult.fail(
                    "Framed group: " +
                        self.getName() +
                        " cannot contain framed groups."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardFrameContainerCannotContainFrameContainer(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Container self = (Container) element;
        return self.isFrame();
    }
}
