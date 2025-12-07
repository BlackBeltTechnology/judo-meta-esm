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

    // ==================== ABSTRACT Operation Validations ====================

    /**
     * EVL: AbstractOperationBelongsToEntityType (constraint)
     * Guard: operationType == ABSTRACT
     */
    @Constraint(
        name = "AbstractOperationBelongsToEntityType",
        message = "Container of abstract operation must be an entity type"
    )
    @Guard(method = "guardAbstractOperation")
    @Satisfies(constraints = "NamedElementHasContainer")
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
        name = "AbstractOperationBelongsToAbstractEntityType",
        message = "Container of abstract operation must be an abstract entity type"
    )
    @Guard(method = "guardAbstractOperation")
    @Satisfies(
        constraints = {
            "NamedElementHasContainer", "AbstractOperationBelongsToEntityType",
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
        name = "AbstractOperationIsValid",
        message = "Operation cannot be abstract if it has non abstract bases"
    )
    @Guard(method = "guardAbstractOperation")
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
        name = "AbstractOperationCannotHaveImplementation",
        message = "Abstract operation should not have implementation"
    )
    @Guard(method = "guardAbstractOperation")
    @Satisfies(constraints = "AbstractOperationIsValid")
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
        name = "OverridingAbstractOperationWithValidParameters",
        message = "Abstract operation cannot override operations"
    )
    @Guard(method = "guardAbstractOperation")
    @Satisfies(
        constraints = {
            "AbstractOperationBelongsToAbstractEntityType",
            "AbstractOperationIsValid",
            "AbstractOperationCannotHaveImplementation",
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
        name = "AbstractOperationOverridesAbstractOperation",
        message = "Abstract operation is overriding an abstract operation"
    )
    @Guard(method = "guardAbstractOperation")
    @Satisfies(
        constraints = {
            "AbstractOperationBelongsToAbstractEntityType",
            "AbstractOperationIsValid",
            "AbstractOperationCannotHaveImplementation",
            "OverridingAbstractOperationWithValidParameters",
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
        name = "BindingIsNotDefinedIfAbstract",
        message = "Abstract operation should not have binding"
    )
    @Guard(method = "guardAbstractOperation")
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
        name = "InstanceOperationHasImplementation",
        message = "Instance operation must have implementation"
    )
    @Guard(method = "guardInstanceOperation")
    @Satisfies(constraints = "NamedElementHasContainer")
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
        name = "BindingIsNotDefinedIfInstance",
        message = "Instance operation should not have binding"
    )
    @Guard(method = "guardInstanceOperation")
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
        name = "OverridingOperationWithValidParameters",
        message = "Operation cannot override operations"
    )
    @Guard(method = "guardInstanceOperation")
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
        name = "ImplementationOfAbstractOperationIsStateful",
        message = "Implementation of abstract operation must be stateful"
    )
    @Guard(method = "guardInstanceOperationImplementsAbstract")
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
        name = "StatefulFlagIsValid",
        message = "Stateful flag must match overloaded operations"
    )
    @Guard(method = "guardInstanceOperation")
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
        name = "MappedOperationContainerIsMapped",
        message = "Container of mapped operation must be mapped"
    )
    @Guard(method = "guardMappedOperation")
    @Satisfies(constraints = "NamedElementHasContainer")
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
        name = "BindingOfMappedOperationIsValid",
        message = "Binding of mapped operation must be valid"
    )
    @Guard(method = "guardMappedOperation")
    @Satisfies(constraints = "MappedOperationContainerIsMapped")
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
        name = "BindingParametersOfMappedOperationAreValid",
        message = "Binding parameters must match"
    )
    @Guard(method = "guardMappedOperation")
    @Satisfies(
        constraints = {
            "MappedOperationContainerIsMapped",
            "BindingOfMappedOperationIsValid",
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
        name = "MappedOperationShouldNotHaveImplementation",
        message = "Mapped operation should not have implementation"
    )
    @Guard(method = "guardMappedOperation")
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
        name = "MappedOperationIsValid",
        message = "Mapped operation cannot override inherited operations"
    )
    @Guard(method = "guardMappedOperation")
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
        name = "BindingIsNotDefinedIfStatic",
        message = "Static operation should not have binding"
    )
    @Guard(method = "guardStaticOperation")
    @Satisfies(constraints = "NamedElementHasContainer")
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
        name = "InheritedNamesAndOwnStaticOperationNameAreUnique",
        message = "Static operation has the same name as inherited content(s)"
    )
    @Guard(method = "guardStaticOperation")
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
        name = "StaticOperationHasImplementation",
        message = "Static operation must have implementation"
    )
    @Guard(method = "guardStaticOperation")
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
        name = "OperationNameIsNotSetter",
        message = "Operation name cannot be an attribute or relation setter"
    )
    @Guard(method = "guardGeneralOperation")
    @Satisfies(constraints = "NamedElementHasContainer")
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
        name = "OperationNameIsNotGetter",
        message = "Operation name cannot be an attribute or relation getter"
    )
    @Guard(method = "guardGeneralOperation")
    @Satisfies(constraints = "NamedElementHasContainer")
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
        name = "InitializerOperationIsValid",
        message = "Initializer operation must be static without input"
    )
    @Guard(method = "guardGeneralOperation")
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
        name = "InheritedNamesAndOwnNonStaticOperationNameAreUnique",
        message = "Operation has the same name as inherited content(s)"
    )
    @Guard(method = "guardNonStaticOperation")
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
        name = "UnmappedTransferObjectTypeHasStaticOperations",
        message = "Operation must be static in unmapped transfer object type"
    )
    @Guard(method = "guardOperationInUnmappedTransferObject")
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
        name = "StaticOperationIsNotOverridenByNonStaticOperation",
        message = "Non-static operation cannot override static operation"
    )
    @Guard(method = "guardNonStaticOperation")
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
}
