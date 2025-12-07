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

    @Constraint(
        name = "TabularReferenceFieldHasNonAbstractOrInitTableOperation",
        message = "Table operation cannot be ABSTRACT or INITIALIZER"
    )
    @Guard(
        method = "guardTabularReferenceFieldHasNonAbstractOrInitTableOperation"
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
        name = "TransferObjectTableHasStaticTableOperation",
        message = "Operation must be STATIC"
    )
    @Guard(method = "guardTransferObjectTableHasStaticTableOperation")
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
        name = "TabularHasInstanceOrMappedBulkTableOperation",
        message = "BULK table operation must be of type INSTANCE or MAPPED"
    )
    @Guard(method = "guardTabularHasInstanceOrMappedBulkTableOperation")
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
        name = "TabularBulkTableOperationDoesntHaveInputAndOutput",
        message = "BULK table operation should not have input or output parameter"
    )
    @Guard(method = "guardTabularBulkTableOperationDoesntHaveInputAndOutput")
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
        name = "TabularHasInstanceOrMappedRowOperation",
        message = "Row operation must be of type INSTANCE or MAPPED"
    )
    @Guard(method = "guardTabularHasInstanceOrMappedRowOperation")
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
