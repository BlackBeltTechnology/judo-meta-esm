package hu.blackbelt.judo.meta.esm.validation.rules.operation;

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import java.util.List;
import java.util.Set;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for Operation.
 *
 * Source EVL file:
 * - validations/operation/operation.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    Operation.class
)
public class OperationValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_ABSTRACT_OPERATION_BELONGS_TO_ENTITY_TYPE =
        "AbstractOperationBelongsToEntityType";
    public static final String CONSTRAINT_ABSTRACT_OPERATION_BELONGS_TO_ABSTRACT_ENTITY_TYPE =
        "AbstractOperationBelongsToAbstractEntityType";
    public static final String CONSTRAINT_ABSTRACT_OPERATION_IS_VALID =
        "AbstractOperationIsValid";
    public static final String CONSTRAINT_OVERRIDING_ABSTRACT_OPERATION_WITH_VALID_PARAMETERS =
        "OverridingAbstractOperationWithValidParameters";
    public static final String CONSTRAINT_INSTANCE_OPERATION_HAS_IMPLEMENTATION =
        "InstanceOperationHasImplementation";
    public static final String CONSTRAINT_OVERRIDING_OPERATION_WITH_VALID_PARAMETERS =
        "OverridingOperationWithValidParameters";
    public static final String CONSTRAINT_IMPLEMENTATION_OF_ABSTRACT_OPERATION_IS_STATEFUL =
        "ImplementationOfAbstractOperationIsStateful";
    public static final String CONSTRAINT_STATEFUL_FLAG_IS_VALID =
        "StatefulFlagIsValid";
    public static final String CONSTRAINT_MAPPED_OPERATION_CONTAINER_IS_MAPPED =
        "MappedOperationContainerIsMapped";
    public static final String CONSTRAINT_BINDING_OF_MAPPED_OPERATION_IS_VALID =
        "BindingOfMappedOperationIsValid";
    public static final String CONSTRAINT_BINDING_PARAMETERS_OF_MAPPED_OPERATION_ARE_VALID =
        "BindingParametersOfMappedOperationAreValid";
    public static final String CONSTRAINT_MAPPED_OPERATION_IS_VALID =
        "MappedOperationIsValid";
    public static final String CONSTRAINT_INHERITED_NAMES_AND_OWN_STATIC_OPERATION_NAME_ARE_UNIQUE =
        "InheritedNamesAndOwnStaticOperationNameAreUnique";
    public static final String CONSTRAINT_STATIC_OPERATION_HAS_IMPLEMENTATION =
        "StaticOperationHasImplementation";
    public static final String CONSTRAINT_OPERATION_NAME_IS_NOT_SETTER =
        "OperationNameIsNotSetter";
    public static final String CONSTRAINT_OPERATION_NAME_IS_NOT_GETTER =
        "OperationNameIsNotGetter";
    public static final String CONSTRAINT_INITIALIZER_OPERATION_IS_VALID =
        "InitializerOperationIsValid";
    public static final String CONSTRAINT_INHERITED_NAMES_AND_OWN_NON_STATIC_OPERATION_NAME_ARE_UNIQUE =
        "InheritedNamesAndOwnNonStaticOperationNameAreUnique";
    public static final String CONSTRAINT_UNMAPPED_TRANSFER_OBJECT_TYPE_HAS_STATIC_OPERATIONS =
        "UnmappedTransferObjectTypeHasStaticOperations";
    public static final String CONSTRAINT_STATIC_OPERATION_IS_NOT_OVERRIDEN_BY_NON_STATIC_OPERATION =
        "StaticOperationIsNotOverridenByNonStaticOperation";
    public static final String CONSTRAINT_OPERATION_INPUT_TARGET_IS_DEFINED =
        "OperationInputTargetIsDefined";
    public static final String CONSTRAINT_OPERATION_OUTPUT_TARGET_IS_DEFINED =
        "OperationOutputTargetIsDefined";
    public static final String CONSTRAINT_OPERATION_FAULT_TARGETS_ARE_DEFINED =
        "OperationFaultTargetsAreDefined";

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_ABSTRACT_OPERATION_CANNOT_HAVE_IMPLEMENTATION =
        "AbstractOperationCannotHaveImplementation";
    public static final String CRITIQUE_ABSTRACT_OPERATION_OVERRIDES_ABSTRACT_OPERATION =
        "AbstractOperationOverridesAbstractOperation";
    public static final String CRITIQUE_BINDING_IS_NOT_DEFINED_IF_ABSTRACT =
        "BindingIsNotDefinedIfAbstract";
    public static final String CRITIQUE_BINDING_IS_NOT_DEFINED_IF_INSTANCE =
        "BindingIsNotDefinedIfInstance";
    public static final String CRITIQUE_MAPPED_OPERATION_SHOULD_NOT_HAVE_IMPLEMENTATION =
        "MappedOperationShouldNotHaveImplementation";
    public static final String CRITIQUE_BINDING_IS_NOT_DEFINED_IF_STATIC =
        "BindingIsNotDefinedIfStatic";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_ABSTRACT_OPERATION =
        "guardAbstractOperation";
    public static final String GUARD_INSTANCE_OPERATION =
        "guardInstanceOperation";
    public static final String GUARD_INSTANCE_OPERATION_IMPLEMENTS_ABSTRACT =
        "guardInstanceOperationImplementsAbstract";
    public static final String GUARD_MAPPED_OPERATION = "guardMappedOperation";
    public static final String GUARD_STATIC_OPERATION = "guardStaticOperation";
    public static final String GUARD_GENERAL_OPERATION =
        "guardGeneralOperation";
    public static final String GUARD_NON_STATIC_OPERATION =
        "guardNonStaticOperation";
    public static final String GUARD_OPERATION_IN_UNMAPPED_TRANSFER_OBJECT =
        "guardOperationInUnmappedTransferObject";
    public static final String GUARD_OPERATION_INPUT_TARGET_IS_DEFINED =
        "guardOperationInputTargetIsDefined";
    public static final String GUARD_OPERATION_OUTPUT_TARGET_IS_DEFINED =
        "guardOperationOutputTargetIsDefined";
    public static final String GUARD_OPERATION_FAULT_TARGETS_ARE_DEFINED =
        "guardOperationFaultTargetsAreDefined";

    // ==================== ABSTRACT Operation Validations ====================

    /**
     * EVL: AbstractOperationBelongsToEntityType (constraint)
     * Guard: operationType == ABSTRACT
     */
    @Constraint(
        name = CONSTRAINT_ABSTRACT_OPERATION_BELONGS_TO_ENTITY_TYPE,
        message = "Container of abstract operation must be an entity type"
    )
    @Guard(method = GUARD_ABSTRACT_OPERATION)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule abstractOperationBelongsToEntityType() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            if (!(self.eContainer() instanceof EntityType)) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.namespace.NamedElement
                    ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Container of abstract operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " must be an abstract entity type"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardAbstractOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return (
            self.eContainer() != null &&
            self.getOperationType() == OperationType.ABSTRACT
        );
    }

    /**
     * EVL: AbstractOperationBelongsToAbstractEntityType (constraint)
     */
    @Constraint(
        name = CONSTRAINT_ABSTRACT_OPERATION_BELONGS_TO_ABSTRACT_ENTITY_TYPE,
        message = "Container of abstract operation must be an abstract entity type"
    )
    @Guard(method = GUARD_ABSTRACT_OPERATION)
    @Satisfies(
        constraints = {
            NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER,
            CONSTRAINT_ABSTRACT_OPERATION_BELONGS_TO_ENTITY_TYPE,
        }
    )
    public ValidationRule abstractOperationBelongsToAbstractEntityType() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            EntityType container = (EntityType) self.eContainer();

            if (!container.isAbstract()) {
                return ValidationResult.fail(
                    "Container of abstract operation: " +
                        container.getName() +
                        "." +
                        self.getName() +
                        " must be an abstract entity type"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: AbstractOperationIsValid (constraint)
     */
    @Constraint(
        name = CONSTRAINT_ABSTRACT_OPERATION_IS_VALID,
        message = "Operation cannot be abstract if it has non abstract bases"
    )
    @Guard(method = GUARD_ABSTRACT_OPERATION)
    public ValidationRule abstractOperationIsValid() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            int nonAbstractCount =
                EsmUtils.getInheritedNonAbstractOperationsByName(
                    (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer(),
                    self.getName()
                ).size();

            if (nonAbstractCount > 0) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " cannot be abstract, if it has non abstract bases."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: AbstractOperationCannotHaveImplementation (critique)
     */
    @Critique(
        name = CRITIQUE_ABSTRACT_OPERATION_CANNOT_HAVE_IMPLEMENTATION,
        message = "Abstract operation should not have implementation"
    )
    @Guard(method = GUARD_ABSTRACT_OPERATION)
    @Satisfies(constraints = CONSTRAINT_ABSTRACT_OPERATION_IS_VALID)
    public ValidationRule abstractOperationCannotHaveImplementation() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            boolean hasImplementation =
                self.getBody() != null && !self.getBody().trim().isEmpty();

            if (hasImplementation) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Abstract operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " should not have implementation."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: OverridingAbstractOperationWithValidParameters (constraint)
     */
    @Constraint(
        name = CONSTRAINT_OVERRIDING_ABSTRACT_OPERATION_WITH_VALID_PARAMETERS,
        message = "Abstract operation cannot override operations"
    )
    @Guard(method = GUARD_ABSTRACT_OPERATION)
    @Satisfies(
        constraints = {
            CONSTRAINT_ABSTRACT_OPERATION_BELONGS_TO_ABSTRACT_ENTITY_TYPE,
            CONSTRAINT_ABSTRACT_OPERATION_IS_VALID,
            CRITIQUE_ABSTRACT_OPERATION_CANNOT_HAVE_IMPLEMENTATION,
        }
    )
    public ValidationRule overridingAbstractOperationWithValidParameters() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            List<Operation> inheritedAbstract =
                EsmUtils.getInheritedAbstractOperationsByName(
                    (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer(),
                    self.getName()
                );

            // Use Stream to check if any inherited operation has incompatible parameters
            boolean hasIncompatibleParameters = inheritedAbstract
                .stream()
                .anyMatch(inherited ->
                    !EsmUtils.parametersAreCompatible(inherited, self)
                );

            if (hasIncompatibleParameters) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Abstract operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " cannot override operations."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: OverridingAbstractOperationWithValidParameters (critique - duplicate name, second one)
     * Note: This is actually a different validation checking if abstract operation overrides another abstract
     */
    @Critique(
        name = CRITIQUE_ABSTRACT_OPERATION_OVERRIDES_ABSTRACT_OPERATION,
        message = "Abstract operation is overriding an abstract operation"
    )
    @Guard(method = GUARD_ABSTRACT_OPERATION)
    @Satisfies(
        constraints = {
            CONSTRAINT_ABSTRACT_OPERATION_BELONGS_TO_ABSTRACT_ENTITY_TYPE,
            CONSTRAINT_ABSTRACT_OPERATION_IS_VALID,
            CRITIQUE_ABSTRACT_OPERATION_CANNOT_HAVE_IMPLEMENTATION,
            CONSTRAINT_OVERRIDING_ABSTRACT_OPERATION_WITH_VALID_PARAMETERS,
        }
    )
    public ValidationRule abstractOperationOverridesAbstractOperation() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            int inheritedAbstractCount =
                EsmUtils.getInheritedAbstractOperationsByName(
                    (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer(),
                    self.getName()
                ).size();

            if (inheritedAbstractCount > 0) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Abstract operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " is overriding an abstract operation."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: BindingIsNotDefinedIfAbstract (critique)
     */
    @Critique(
        name = CRITIQUE_BINDING_IS_NOT_DEFINED_IF_ABSTRACT,
        message = "Abstract operation should not have binding"
    )
    @Guard(method = GUARD_ABSTRACT_OPERATION)
    public ValidationRule bindingIsNotDefinedIfAbstract() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            boolean hasBinding =
                self.getBinding() != null &&
                !self.getBinding().trim().isEmpty();

            if (hasBinding) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Abstract operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " should not have binding."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== INSTANCE Operation Validations ====================

    /**
     * EVL: InstanceOperationHasImplementation (constraint)
     */
    @Constraint(
        name = CONSTRAINT_INSTANCE_OPERATION_HAS_IMPLEMENTATION,
        message = "Instance operation must have implementation"
    )
    @Guard(method = GUARD_INSTANCE_OPERATION)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule instanceOperationHasImplementation() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            boolean hasImplementation =
                self.isCustomImplementation() ||
                (self.getBody() != null && !self.getBody().trim().isEmpty());

            if (!hasImplementation) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Instance operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " must have implementation"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardInstanceOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return (
            self.eContainer() != null &&
            self.getOperationType() == OperationType.INSTANCE
        );
    }

    /**
     * EVL: BindingIsNotDefinedIfInstance (critique)
     */
    @Critique(
        name = CRITIQUE_BINDING_IS_NOT_DEFINED_IF_INSTANCE,
        message = "Instance operation should not have binding"
    )
    @Guard(method = GUARD_INSTANCE_OPERATION)
    public ValidationRule bindingIsNotDefinedIfInstance() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            boolean hasBinding =
                self.getBinding() != null &&
                !self.getBinding().trim().isEmpty();

            if (hasBinding) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Instance operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " should not have binding."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: OverridingOperationWithValidParameters (constraint)
     */
    @Constraint(
        name = CONSTRAINT_OVERRIDING_OPERATION_WITH_VALID_PARAMETERS,
        message = "Operation cannot override operations"
    )
    @Guard(method = GUARD_INSTANCE_OPERATION)
    public ValidationRule overridingOperationWithValidParameters() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            List<Operation> inheritedAbstract =
                EsmUtils.getInheritedAbstractOperationsByName(
                    container,
                    self.getName()
                );
            List<Operation> inheritedNonAbstract =
                EsmUtils.getInheritedNonAbstractOperationsByName(
                    container,
                    self.getName()
                );

            // Use Stream to check if any inherited operation has incompatible parameters
            boolean hasIncompatibleAbstract = inheritedAbstract
                .stream()
                .anyMatch(inherited ->
                    !EsmUtils.parametersAreCompatible(inherited, self)
                );

            boolean hasIncompatibleNonAbstract = inheritedNonAbstract
                .stream()
                .anyMatch(inherited ->
                    !EsmUtils.parametersAreCompatible(inherited, self)
                );

            if (hasIncompatibleAbstract || hasIncompatibleNonAbstract) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) container).getName();
                return ValidationResult.fail(
                    "Operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " cannot override operations."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: ImplementationOfAbstractOperationIsStateful (constraint)
     */
    @Constraint(
        name = CONSTRAINT_IMPLEMENTATION_OF_ABSTRACT_OPERATION_IS_STATEFUL,
        message = "Implementation of abstract operation must be stateful"
    )
    @Guard(method = GUARD_INSTANCE_OPERATION_IMPLEMENTS_ABSTRACT)
    public ValidationRule implementationOfAbstractOperationIsStateful() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            if (!self.isStateful()) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Implementation of abstract operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " must be stateful."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardInstanceOperationImplementsAbstract(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return (
            self.eContainer() != null &&
            self.getOperationType() == OperationType.INSTANCE &&
            !EsmUtils.getInheritedAbstractOperationsByName(
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer(),
                self.getName()
            ).isEmpty()
        );
    }

    /**
     * EVL: StatefulFlagIsValid (constraint)
     */
    @Constraint(
        name = CONSTRAINT_STATEFUL_FLAG_IS_VALID,
        message = "Stateful flag must match overloaded operations"
    )
    @Guard(method = GUARD_INSTANCE_OPERATION)
    public ValidationRule statefulFlagIsValid() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            List<Operation> inheritedNonAbstract =
                EsmUtils.getInheritedNonAbstractOperationsByName(
                    container,
                    self.getName()
                );

            // Use Stream to check if any inherited operation has mismatched stateful flag
            boolean hasStatefulMismatch = inheritedNonAbstract
                .stream()
                .anyMatch(
                    inherited -> inherited.isStateful() != self.isStateful()
                );

            if (hasStatefulMismatch) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) container).getName();
                return ValidationResult.fail(
                    "Stateful flag of operation " +
                        containerName +
                        "." +
                        self.getName() +
                        " must match the stateful flag of overloaded operations."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== MAPPED Operation Validations ====================

    /**
     * EVL: MappedOperationContainerIsMapped (constraint)
     */
    @Constraint(
        name = CONSTRAINT_MAPPED_OPERATION_CONTAINER_IS_MAPPED,
        message = "Container of mapped operation must be mapped"
    )
    @Guard(method = GUARD_MAPPED_OPERATION)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule mappedOperationContainerIsMapped() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            boolean isEntityType = self.eContainer() instanceof EntityType;
            boolean isMapped =
                self.eContainer() instanceof TransferObjectType &&
                ((TransferObjectType) self.eContainer()).getMapping() != null;

            if (isEntityType || !isMapped) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Container of mapped operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " must be mapped."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardMappedOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return (
            self.eContainer() != null &&
            self.getOperationType() == OperationType.MAPPED
        );
    }

    /**
     * EVL: BindingOfMappedOperationIsValid (constraint)
     */
    @Constraint(
        name = CONSTRAINT_BINDING_OF_MAPPED_OPERATION_IS_VALID,
        message = "Binding of mapped operation must be valid"
    )
    @Guard(method = GUARD_MAPPED_OPERATION)
    @Satisfies(constraints = CONSTRAINT_MAPPED_OPERATION_CONTAINER_IS_MAPPED)
    public ValidationRule bindingOfMappedOperationIsValid() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();

            boolean hasBinding =
                self.getBinding() != null &&
                !self.getBinding().trim().isEmpty();

            boolean bindingResolved =
                hasBinding &&
                EsmUtils.resolveBindingOfOperation(container, self).isPresent();

            if (!bindingResolved) {
                return ValidationResult.fail(
                    "Binding of mapped operation: " +
                        container.getName() +
                        "." +
                        self.getName() +
                        " must be the name of a non static operation in the mapping of the referencing transfer object type"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: BindingParametersOfMappedOperationAreValid (constraint)
     */
    @Constraint(
        name = CONSTRAINT_BINDING_PARAMETERS_OF_MAPPED_OPERATION_ARE_VALID,
        message = "Binding parameters must match"
    )
    @Guard(method = GUARD_MAPPED_OPERATION)
    @Satisfies(
        constraints = {
            CONSTRAINT_MAPPED_OPERATION_CONTAINER_IS_MAPPED,
            CONSTRAINT_BINDING_OF_MAPPED_OPERATION_IS_VALID,
        }
    )
    public ValidationRule bindingParametersOfMappedOperationAreValid() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();

            if (!EsmUtils.bindingParametersAreCompatible(container, self)) {
                return ValidationResult.fail(
                    "Binding of mapped operation: " +
                        container.getName() +
                        "." +
                        self.getName() +
                        " must match the parameters of its binding"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: MappedOperationShouldNotHaveImplementation (critique)
     */
    @Critique(
        name = CRITIQUE_MAPPED_OPERATION_SHOULD_NOT_HAVE_IMPLEMENTATION,
        message = "Mapped operation should not have implementation"
    )
    @Guard(method = GUARD_MAPPED_OPERATION)
    public ValidationRule mappedOperationShouldNotHaveImplementation() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            boolean hasImplementation =
                self.isCustomImplementation() ||
                (self.getBody() != null && !self.getBody().trim().isEmpty());

            if (hasImplementation) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Mapped operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " should not have implementation."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: MappedOperationIsValid (constraint)
     */
    @Constraint(
        name = CONSTRAINT_MAPPED_OPERATION_IS_VALID,
        message = "Mapped operation cannot override inherited operations"
    )
    @Guard(method = GUARD_MAPPED_OPERATION)
    public ValidationRule mappedOperationIsValid() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            int inheritedNonStaticCount =
                EsmUtils.getInheritedNonStaticOperationsByName(
                    container,
                    self.getName()
                ).size();

            if (inheritedNonStaticCount > 0) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) container).getName();
                return ValidationResult.fail(
                    "Mapped operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " cannot override inherited operations."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== STATIC Operation Validations ====================

    /**
     * EVL: BindingIsNotDefinedIfStatic (critique)
     */
    @Critique(
        name = CRITIQUE_BINDING_IS_NOT_DEFINED_IF_STATIC,
        message = "Static operation should not have binding"
    )
    @Guard(method = GUARD_STATIC_OPERATION)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule bindingIsNotDefinedIfStatic() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            boolean hasBinding =
                self.getBinding() != null &&
                !self.getBinding().trim().isEmpty();

            if (hasBinding) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Static operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " should not have binding."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardStaticOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return (
            self.eContainer() != null &&
            self.getOperationType() == OperationType.STATIC
        );
    }

    /**
     * EVL: InheritedNamesAndOwnStaticOperationNameAreUnique (constraint)
     */
    @Constraint(
        name = CONSTRAINT_INHERITED_NAMES_AND_OWN_STATIC_OPERATION_NAME_ARE_UNIQUE,
        message = "Static operation has the same name as inherited content(s)"
    )
    @Guard(method = GUARD_STATIC_OPERATION)
    public ValidationRule inheritedNamesAndOwnStaticOperationNameAreUnique() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            Set<String> inheritedNames =
                EsmUtils.getInheritedNamedElementNamesWithoutOperations(
                    container
                );
            Set<String> inheritedOperationNames =
                EsmUtils.getInheritedNonStaticOperationNames(container);

            boolean hasConflict =
                inheritedNames
                    .stream()
                    .anyMatch(n -> n.equalsIgnoreCase(self.getName())) ||
                inheritedOperationNames
                    .stream()
                    .anyMatch(n -> n.equalsIgnoreCase(self.getName()));

            if (hasConflict) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) container).getName();
                return ValidationResult.fail(
                    "Static operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " has the same name as inherited content(s)"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: StaticOperationHasImplementation (constraint)
     */
    @Constraint(
        name = CONSTRAINT_STATIC_OPERATION_HAS_IMPLEMENTATION,
        message = "Static operation must have implementation"
    )
    @Guard(method = GUARD_STATIC_OPERATION)
    public ValidationRule staticOperationHasImplementation() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            boolean hasImplementation =
                self.isCustomImplementation() ||
                (self.getBody() != null && !self.getBody().trim().isEmpty());

            if (!hasImplementation) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Static operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " must have implementation"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== GENERAL Operation Validations (All Types) ====================

    /**
     * EVL: OperationNameIsNotSetter (constraint)
     */
    @Constraint(
        name = CONSTRAINT_OPERATION_NAME_IS_NOT_SETTER,
        message = "Operation name cannot be an attribute or relation setter"
    )
    @Guard(method = GUARD_GENERAL_OPERATION)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule operationNameIsNotSetter() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            List<String> memberNames =
                EsmUtils.getAllDataMemberAndRelationFeatureNames(container);

            boolean isSetter = memberNames
                .stream()
                .anyMatch(n -> self.getName().equalsIgnoreCase("set" + n));

            if (isSetter) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) container).getName();
                return ValidationResult.fail(
                    "Name of operation " +
                        containerName +
                        "." +
                        self.getName() +
                        " cannot be an attribute or relation setter."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardGeneralOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return self.eContainer() != null;
    }

    /**
     * EVL: OperationNameIsNotGetter (constraint)
     */
    @Constraint(
        name = CONSTRAINT_OPERATION_NAME_IS_NOT_GETTER,
        message = "Operation name cannot be an attribute or relation getter"
    )
    @Guard(method = GUARD_GENERAL_OPERATION)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule operationNameIsNotGetter() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            List<String> memberNames =
                EsmUtils.getAllDataMemberAndRelationFeatureNames(container);

            boolean isGetter = memberNames
                .stream()
                .anyMatch(n -> self.getName().equalsIgnoreCase("get" + n));

            if (isGetter) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) container).getName();
                return ValidationResult.fail(
                    "Name of operation " +
                        containerName +
                        "." +
                        self.getName() +
                        " cannot be an attribute or relation getter."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: InitializerOperationIsValid (constraint)
     */
    @Constraint(
        name = CONSTRAINT_INITIALIZER_OPERATION_IS_VALID,
        message = "Initializer operation must be static without input"
    )
    @Guard(method = GUARD_GENERAL_OPERATION)
    public ValidationRule initializerOperationIsValid() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            if (self.isInitializer()) {
                boolean isValid =
                    self.getOperationType() == OperationType.STATIC &&
                    self.getInput() == null;

                if (!isValid) {
                    String containerName =
                        ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                    return ValidationResult.fail(
                        "Initializer operation: " +
                            containerName +
                            "." +
                            self.getName() +
                            " must be static without input."
                    );
                }
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: InheritedNamesAndOwnNonStaticOperationNameAreUnique (constraint)
     */
    @Constraint(
        name = CONSTRAINT_INHERITED_NAMES_AND_OWN_NON_STATIC_OPERATION_NAME_ARE_UNIQUE,
        message = "Operation has the same name as inherited content(s)"
    )
    @Guard(method = GUARD_NON_STATIC_OPERATION)
    public ValidationRule inheritedNamesAndOwnNonStaticOperationNameAreUnique() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            Set<String> inheritedNames =
                EsmUtils.getInheritedNamedElementNamesWithoutOperations(
                    container
                );

            boolean hasConflict = inheritedNames
                .stream()
                .anyMatch(n -> n.equalsIgnoreCase(self.getName()));

            if (hasConflict) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) container).getName();
                return ValidationResult.fail(
                    "Operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " has the same name as inherited content(s)"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardNonStaticOperation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return (
            self.eContainer() != null &&
            self.getOperationType() != OperationType.STATIC
        );
    }

    /**
     * EVL: UnmappedTransferObjectTypeHasStaticOperations (constraint)
     */
    @Constraint(
        name = CONSTRAINT_UNMAPPED_TRANSFER_OBJECT_TYPE_HAS_STATIC_OPERATIONS,
        message = "Operation must be static in unmapped transfer object type"
    )
    @Guard(method = GUARD_OPERATION_IN_UNMAPPED_TRANSFER_OBJECT)
    public ValidationRule unmappedTransferObjectTypeHasStaticOperations() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            if (self.getOperationType() != OperationType.STATIC) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " must be static in unmapped transfer object type"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardOperationInUnmappedTransferObject(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return (
            self.eContainer() instanceof TransferObjectType &&
            ((TransferObjectType) self.eContainer()).getMapping() == null
        );
    }

    /**
     * EVL: StaticOperationIsNotOverridenByNonStaticOperation (constraint)
     */
    @Constraint(
        name = CONSTRAINT_STATIC_OPERATION_IS_NOT_OVERRIDEN_BY_NON_STATIC_OPERATION,
        message = "Non-static operation cannot override static operation"
    )
    @Guard(method = GUARD_NON_STATIC_OPERATION)
    public ValidationRule staticOperationIsNotOverridenByNonStaticOperation() {
        return (element, ctx) -> {
            Operation self = (Operation) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            int inheritedStaticCount =
                EsmUtils.getInheritedStaticOperationsByName(
                    container,
                    self.getName()
                ).size();

            if (inheritedStaticCount > 0) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) container).getName();
                return ValidationResult.fail(
                    "Non-static operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " cannot override static operation."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Operation Parameter Target Validations ====================

    public boolean guardOperationInputTargetIsDefined(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return self.eContainer() != null && self.getInput() != null;
    }

    /**
     * EVL: OperationInputTargetIsDefined (constraint)
     */
    @Constraint(
        name = CONSTRAINT_OPERATION_INPUT_TARGET_IS_DEFINED,
        message = "Operation input parameter has no target defined"
    )
    @Guard(method = GUARD_OPERATION_INPUT_TARGET_IS_DEFINED)
    public ValidationRule operationInputTargetIsDefined() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            if (self.getInput().getTarget() == null) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " input parameter has no target defined."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardOperationOutputTargetIsDefined(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return self.eContainer() != null && self.getOutput() != null;
    }

    /**
     * EVL: OperationOutputTargetIsDefined (constraint)
     */
    @Constraint(
        name = CONSTRAINT_OPERATION_OUTPUT_TARGET_IS_DEFINED,
        message = "Operation output parameter has no target defined"
    )
    @Guard(method = GUARD_OPERATION_OUTPUT_TARGET_IS_DEFINED)
    public ValidationRule operationOutputTargetIsDefined() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            if (self.getOutput().getTarget() == null) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " output parameter has no target defined."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardOperationFaultTargetsAreDefined(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Operation self = (Operation) element;
        return self.eContainer() != null && !self.getFaults().isEmpty();
    }

    /**
     * EVL: OperationFaultTargetsAreDefined (constraint)
     */
    @Constraint(
        name = CONSTRAINT_OPERATION_FAULT_TARGETS_ARE_DEFINED,
        message = "Operation has fault parameters with no target defined"
    )
    @Guard(method = GUARD_OPERATION_FAULT_TARGETS_ARE_DEFINED)
    public ValidationRule operationFaultTargetsAreDefined() {
        return (element, ctx) -> {
            Operation self = (Operation) element;

            boolean allFaultsHaveTarget = self.getFaults().stream()
                .allMatch(f -> f.getTarget() != null);

            if (!allFaultsHaveTarget) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Operation: " +
                        containerName +
                        "." +
                        self.getName() +
                        " has fault parameters with no target defined."
                );
            }

            return ValidationResult.pass();
        };
    }
}
