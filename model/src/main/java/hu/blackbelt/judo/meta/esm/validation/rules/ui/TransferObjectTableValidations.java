package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    TransferObjectTable.class
)
public class TransferObjectTableValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_EXPOSED_TRANSFER_OBJECT_TABLE_HAS_COLUMNS =
        "ExposedTransferObjectTableHasColumns";
    public static final String CONSTRAINT_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES =
        "ExposedTableTargetHasAttributes";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_EXPOSED_TRANSFER_OBJECT_TABLE_HAS_COLUMNS =
        "guardExposedTransferObjectTableHasColumns";
    public static final String GUARD_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES =
        "guardExposedTableTargetHasAttributes";

    @Constraint(
        name = CONSTRAINT_EXPOSED_TRANSFER_OBJECT_TABLE_HAS_COLUMNS,
        message = "Columns are not defined for the viewable table"
    )
    // Note: No @Guard - the @Satisfies serves as the guard (like EVL's "guard: self.satisfies(...)")
    @Satisfies(constraints = CONSTRAINT_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES)
    public ValidationRule exposedTransferObjectTableHasColumns() {
        return (element, ctx) -> {
            TransferObjectTable self = (TransferObjectTable) element;

            if (self.getColumns().isEmpty()) {
                // Collect human actor accesses for error message
                String accessPaths = ctx
                    .getAllInstances(Access.class)
                    .stream()
                    .filter(
                        a ->
                            a.getUpper() != 1 &&
                            a.eContainer() instanceof ActorType &&
                            ((ActorType) a.eContainer()).getKind() ==
                            ActorKind.HUMAN &&
                            a.getTarget() == self.eContainer()
                    )
                    .map(
                        a ->
                            ((ActorType) a.eContainer()).getName() +
                            "." +
                            a.getName()
                    )
                    .collect(Collectors.joining(", "));

                return ValidationResult.fail(
                    "Columns are not defined for the viewable table of " +
                        ((TransferObjectType) self.eContainer()).getName() +
                        ". (" +
                        accessPaths +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardExposedTransferObjectTableHasColumns(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectTable self = (TransferObjectTable) element;
        return self.eContainer() instanceof TransferObjectType;
    }

    @Constraint(
        name = CONSTRAINT_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES,
        message = "Columns are not defined for the viewable table"
    )
    @Guard(method = GUARD_EXPOSED_TABLE_TARGET_HAS_ATTRIBUTES)
    public ValidationRule exposedTableTargetHasAttributes() {
        return (element, ctx) -> {
            TransferObjectTable self = (TransferObjectTable) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();

            if (container.getAllAttributes().isEmpty()) {
                return ValidationResult.fail(
                    "Columns are not defined for the viewable table of " +
                        container.getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardExposedTableTargetHasAttributes(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectTable self = (TransferObjectTable) element;

        if (!(self.eContainer() instanceof TransferObjectType)) {
            return false;
        }

        TransferObjectType container = (TransferObjectType) self.eContainer();

        // Check if there are any human actor accesses with upper != 1 pointing to this table's container
        return ctx
            .getAllInstances(Access.class)
            .stream()
            .anyMatch(
                a ->
                    a.getUpper() != 1 &&
                    a.eContainer() instanceof ActorType &&
                    ((ActorType) a.eContainer()).getKind() == ActorKind.HUMAN &&
                    a.getTarget() == container
            );
    }
}
