package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    TableOperation.class
)
public class TableOperationValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_TABULAR_REFERENCE_FIELD_HAS_NON_ABSTRACT_OR_INIT_TABLE_OPERATION =
        "TabularReferenceFieldHasNonAbstractOrInitTableOperation";
    public static final String CONSTRAINT_TRANSFER_OBJECT_TABLE_HAS_STATIC_TABLE_OPERATION =
        "TransferObjectTableHasStaticTableOperation";
    public static final String CONSTRAINT_TABULAR_HAS_INSTANCE_OR_MAPPED_BULK_TABLE_OPERATION =
        "TabularHasInstanceOrMappedBulkTableOperation";
    public static final String CONSTRAINT_TABULAR_BULK_TABLE_OPERATION_DOESNT_HAVE_INPUT_AND_OUTPUT =
        "TabularBulkTableOperationDoesntHaveInputAndOutput";
    public static final String CONSTRAINT_TABULAR_HAS_INSTANCE_OR_MAPPED_ROW_OPERATION =
        "TabularHasInstanceOrMappedRowOperation";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_TABULAR_REFERENCE_FIELD_HAS_NON_ABSTRACT_OR_INIT_TABLE_OPERATION =
        "guardTabularReferenceFieldHasNonAbstractOrInitTableOperation";
    public static final String GUARD_TRANSFER_OBJECT_TABLE_HAS_STATIC_TABLE_OPERATION =
        "guardTransferObjectTableHasStaticTableOperation";
    public static final String GUARD_TABULAR_HAS_INSTANCE_OR_MAPPED_BULK_TABLE_OPERATION =
        "guardTabularHasInstanceOrMappedBulkTableOperation";
    public static final String GUARD_TABULAR_BULK_TABLE_OPERATION_DOESNT_HAVE_INPUT_AND_OUTPUT =
        "guardTabularBulkTableOperationDoesntHaveInputAndOutput";
    public static final String GUARD_TABULAR_HAS_INSTANCE_OR_MAPPED_ROW_OPERATION =
        "guardTabularHasInstanceOrMappedRowOperation";

    @Constraint(
        name = CONSTRAINT_TABULAR_REFERENCE_FIELD_HAS_NON_ABSTRACT_OR_INIT_TABLE_OPERATION,
        message = "Table operation cannot be ABSTRACT or INITIALIZER"
    )
    @Guard(
        method = GUARD_TABULAR_REFERENCE_FIELD_HAS_NON_ABSTRACT_OR_INIT_TABLE_OPERATION
    )
    public ValidationRule tabularReferenceFieldHasNonAbstractOrInitTableOperation() {
        return (element, ctx) -> {
            TableOperation self = (TableOperation) element;

            if (
                self.getOperation().getOperationType() ==
                    OperationType.ABSTRACT ||
                self.getOperation().getOperationType() ==
                OperationType.INITIALIZER
            ) {
                return ValidationResult.fail(
                    "In field \"" +
                        ((NamedElement) self.eContainer()).getName() +
                        "\", the table operation \"" +
                        self.getOperationForm().getName() +
                        "\" cannot be ABSTRACT or INITIALIZER."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardTabularReferenceFieldHasNonAbstractOrInitTableOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TableOperation self = (TableOperation) element;
        return (
            self.eContainer() instanceof TabularReferenceField &&
            self.isTableOperation() &&
            !self.isIsBulk() &&
            self.getOperation() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_TRANSFER_OBJECT_TABLE_HAS_STATIC_TABLE_OPERATION,
        message = "Operation must be STATIC"
    )
    @Guard(method = GUARD_TRANSFER_OBJECT_TABLE_HAS_STATIC_TABLE_OPERATION)
    public ValidationRule transferObjectTableHasStaticTableOperation() {
        return (element, ctx) -> {
            TableOperation self = (TableOperation) element;

            if (
                self.getOperation().getOperationType() != OperationType.STATIC
            ) {
                return ValidationResult.fail(
                    "In table \"" +
                        ((NamedElement) self.eContainer()).getName() +
                        "\", the operation \"" +
                        self.getOperationForm().getName() +
                        "\" must be STATIC."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardTransferObjectTableHasStaticTableOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TableOperation self = (TableOperation) element;
        return (
            self.eContainer() instanceof TransferObjectTable &&
            self.isTableOperation() &&
            !self.isIsBulk() &&
            self.getOperation() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_TABULAR_HAS_INSTANCE_OR_MAPPED_BULK_TABLE_OPERATION,
        message = "BULK table operation must be of type INSTANCE or MAPPED"
    )
    @Guard(method = GUARD_TABULAR_HAS_INSTANCE_OR_MAPPED_BULK_TABLE_OPERATION)
    public ValidationRule tabularHasInstanceOrMappedBulkTableOperation() {
        return (element, ctx) -> {
            TableOperation self = (TableOperation) element;

            if (
                self.getOperation().getOperationType() !=
                    OperationType.INSTANCE &&
                self.getOperation().getOperationType() != OperationType.MAPPED
            ) {
                return ValidationResult.fail(
                    "For the tabular \"" +
                        ((NamedElement) self.eContainer()).getName() +
                        "\", the BULK table operation \"" +
                        self.getOperationForm().getName() +
                        "\" must be of type INSTANCE or MAPPED."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardTabularHasInstanceOrMappedBulkTableOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TableOperation self = (TableOperation) element;
        return (
            self.isTableOperation() &&
            self.isIsBulk() &&
            self.getOperation() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_TABULAR_BULK_TABLE_OPERATION_DOESNT_HAVE_INPUT_AND_OUTPUT,
        message = "BULK table operation should not have input or output parameter"
    )
    @Guard(
        method = GUARD_TABULAR_BULK_TABLE_OPERATION_DOESNT_HAVE_INPUT_AND_OUTPUT
    )
    public ValidationRule tabularBulkTableOperationDoesntHaveInputAndOutput() {
        return (element, ctx) -> {
            TableOperation self = (TableOperation) element;

            if (
                self.getOperation().getInput() != null ||
                self.getOperation().getOutput() != null
            ) {
                return ValidationResult.fail(
                    "For the tabular \"" +
                        ((NamedElement) self.eContainer()).getName() +
                        "\", the BULK table operation \"" +
                        self.getOperationForm().getName() +
                        "\" should not have input or output parameter."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardTabularBulkTableOperationDoesntHaveInputAndOutput(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TableOperation self = (TableOperation) element;
        return (
            self.isTableOperation() &&
            self.isIsBulk() &&
            self.getOperation() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_TABULAR_HAS_INSTANCE_OR_MAPPED_ROW_OPERATION,
        message = "Row operation must be of type INSTANCE or MAPPED"
    )
    @Guard(method = GUARD_TABULAR_HAS_INSTANCE_OR_MAPPED_ROW_OPERATION)
    public ValidationRule tabularHasInstanceOrMappedRowOperation() {
        return (element, ctx) -> {
            TableOperation self = (TableOperation) element;

            if (
                self.getOperation().getOperationType() !=
                    OperationType.INSTANCE &&
                self.getOperation().getOperationType() != OperationType.MAPPED
            ) {
                return ValidationResult.fail(
                    "For the tabular \"" +
                        ((NamedElement) self.eContainer()).getName() +
                        "\", the row operation \"" +
                        self.getOperationForm().getName() +
                        "\" must be of type INSTANCE or MAPPED."
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardTabularHasInstanceOrMappedRowOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TableOperation self = (TableOperation) element;
        return self.isRowOperation() && self.getOperation() != null;
    }
}
