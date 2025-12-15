package hu.blackbelt.judo.meta.esm.validation.rules.operation;

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.RangeType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for Parameter.
 *
 * Source EVL file:
 * - validations/operation/parameter.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    Parameter.class
)
public class ParameterValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_FAULT_CARDINALITY_IS_VALID =
        "FaultCardinalityIsValid";
    public static final String CONSTRAINT_DERIVED_RANGE_HAS_RANGE_EXPRESSION =
        "DerivedRangeHasRangeExpression";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_FAULT_PARAMETER = "guardFaultParameter";
    public static final String GUARD_DERIVED_RANGE_INPUT =
        "guardDerivedRangeInput";

    /**
     * EVL: FaultCardinalityIsValid (constraint)
     * Check: Fault parameters must have cardinality 1..1
     */
    @Constraint(
        name = CONSTRAINT_FAULT_CARDINALITY_IS_VALID,
        message = "Cardinality of fault parameter must be 1..1"
    )
    @Guard(method = GUARD_FAULT_PARAMETER)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule faultCardinalityIsValid() {
        return (element, ctx) -> {
            Parameter self = (Parameter) element;
            Operation operation = (Operation) self.eContainer();

            boolean cardinalityValid =
                self.getLower() == 1 && self.getUpper() == 1;

            if (!cardinalityValid) {
                String operationContainerName =
                    operation.eContainer() instanceof
                            hu.blackbelt.judo.meta.esm.namespace.NamedElement
                        ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) operation.eContainer()).getName()
                        : "unknown";
                return ValidationResult.fail(
                    "Cardinality of fault parameter: " +
                        operationContainerName +
                        "." +
                        operation.getName() +
                        "." +
                        self.getName() +
                        " must be 1..1"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardFaultParameter(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Parameter self = (Parameter) element;
        if (!(self.eContainer() instanceof Operation)) {
            return false;
        }
        Operation operation = (Operation) self.eContainer();
        return (
            operation.getFaults() != null &&
            operation.getFaults().contains(self)
        );
    }

    /**
     * EVL: DerivedRangeHasRangeExpression (constraint)
     * Check: Derived range input parameters must have range expression
     */
    @Constraint(
        name = CONSTRAINT_DERIVED_RANGE_HAS_RANGE_EXPRESSION,
        message = "Derived range expression must be defined"
    )
    @Guard(method = GUARD_DERIVED_RANGE_INPUT)
    public ValidationRule derivedRangeHasRangeExpression() {
        return (element, ctx) -> {
            Parameter self = (Parameter) element;
            Operation operation = (Operation) self.eContainer();

            boolean hasExpression =
                self.getRangeExpression() != null &&
                !self.getRangeExpression().trim().isEmpty();

            if (!hasExpression) {
                String operationContainerName =
                    operation.eContainer() instanceof
                            hu.blackbelt.judo.meta.esm.namespace.NamedElement
                        ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) operation.eContainer()).getName()
                        : "unknown";
                return ValidationResult.fail(
                    "Derived range expression of the input of operation: " +
                        operationContainerName +
                        "." +
                        operation.getName() +
                        " must be defined."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardDerivedRangeInput(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Parameter self = (Parameter) element;
        if (!(self.eContainer() instanceof Operation)) {
            return false;
        }
        Operation operation = (Operation) self.eContainer();
        return (
            self.getRangeType() == RangeType.DERIVED &&
            operation.getInput() != null &&
            operation.getInput() == self
        );
    }
}
