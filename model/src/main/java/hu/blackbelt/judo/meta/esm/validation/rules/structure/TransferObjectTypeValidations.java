package hu.blackbelt.judo.meta.esm.validation.rules.structure;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import java.util.*;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for TransferObjectType from transferObjectType.evl
 * Total: 16 rules (13 constraints + 3 critiques)
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    TransferObjectType.class
)
public class TransferObjectTypeValidations {

    /**
     * Helper method to get all TransferObjectTypes from the resource set using cached retrieval.
     */
    private Collection<TransferObjectType> getAllTransferObjectTypes(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(
            ctx.getResourceSet(),
            TransferObjectType.class
        );
    }

    /**
     * Helper method to get all OneWayRelationMembers from the resource set using cached retrieval.
     */
    private Collection<OneWayRelationMember> getAllOneWayRelationMembers(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(
            ctx.getResourceSet(),
            OneWayRelationMember.class
        );
    }

    /**
     * Helper method to get all Accesses from the resource set using cached retrieval.
     */
    private Collection<Access> getAllAccesses(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(ctx.getResourceSet(), Access.class);
    }

    /**
     * Helper method to get all DataMembers from the resource set using cached retrieval.
     */
    private Collection<DataMember> getAllDataMembers(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(ctx.getResourceSet(), DataMember.class);
    }

    /**
     * Helper method to get all StaticNavigations from the resource set using cached retrieval.
     */
    private Collection<StaticNavigation> getAllStaticNavigations(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(
            ctx.getResourceSet(),
            StaticNavigation.class
        );
    }

    /**
     * Helper method to get all StaticData from the resource set using cached retrieval.
     */
    private Collection<StaticData> getAllStaticData(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(ctx.getResourceSet(), StaticData.class);
    }

    // ==================== Name Uniqueness ====================

    public boolean guardTransferObjectTypeNamesAreUnique(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return (
            !(self instanceof EntityType) &&
            ctx.satisfies(element, "NamedElementIsUniqueInItsContainer")
        );
    }

    @Critique(
        name = "TransferObjectTypeNamesAreUnique",
        message = "There are two or more transfer object types of the same name"
    )
    @Guard(method = "guardTransferObjectTypeNamesAreUnique")
    public ValidationRule transferObjectTypeNamesAreUnique() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            // Get all TransferObjectTypes from the model (excluding EntityTypes)
            List<TransferObjectType> allTransferObjectTypes =
                getAllTransferObjectTypes(ctx)
                    .stream()
                    .filter(t -> !(t instanceof EntityType))
                    .filter(t -> t != self)
                    .collect(Collectors.toList());

            boolean hasDuplicate = allTransferObjectTypes
                .stream()
                .anyMatch(
                    t ->
                        t.getName() != null &&
                        t.getName().equalsIgnoreCase(self.getName())
                );

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "There are two or more transfer object types of the same name: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Mapping Validation ====================

    public boolean guardTargetOfMappingMustBeEntityType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return self.getMapping() != null;
    }

    @Constraint(
        name = "TargetOfMappingMustBeEntityType",
        message = "Target of transfer object type mapping must be entity type"
    )
    @Guard(method = "guardTargetOfMappingMustBeEntityType")
    public ValidationRule targetOfMappingMustBeEntityType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (!(self.getMapping().getTarget() instanceof EntityType)) {
                return ValidationResult.fail(
                    "Target of transfer object type (" +
                        self.getName() +
                        ") mapping must be entity type"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Inherited Operation Parameter Validations ====================

    @Constraint(
        name = "InheritedStaticOperationParametersAreValid",
        message = "Inherited static operations must have the same parameters"
    )
    public ValidationRule inheritedStaticOperationParametersAreValid() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            // Get all inherited static operations
            List<Operation> staticOperations = EsmUtils.getAllSuperTypes(self)
                .stream()
                .filter(TransferObjectType.class::isInstance)
                .map(TransferObjectType.class::cast)
                .flatMap(s -> s.getOperations().stream())
                .filter(o -> o.getOperationType() == OperationType.STATIC)
                .collect(Collectors.toList());

            // Check if any operations with the same name have incompatible parameters using Stream
            boolean hasIncompatibleParams = staticOperations
                .stream()
                .anyMatch(op ->
                    staticOperations
                        .stream()
                        .anyMatch(
                            other ->
                                op != other &&
                                op.getName() != null &&
                                op
                                    .getName()
                                    .equalsIgnoreCase(other.getName()) &&
                                !EsmUtils.parametersAreCompatible(op, other)
                        )
                );

            if (hasIncompatibleParams) {
                return ValidationResult.fail(
                    "Inherited static operations of " +
                        self.getName() +
                        " must have the same parameters."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "InheritedNonStaticOperationParametersAreValid",
        message = "Inherited operations must have the same parameters"
    )
    public ValidationRule inheritedNonStaticOperationParametersAreValid() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            // Get all inherited non-static operations
            List<Operation> nonStaticOperations = EsmUtils.getAllSuperTypes(
                self
            )
                .stream()
                .filter(TransferObjectType.class::isInstance)
                .map(TransferObjectType.class::cast)
                .flatMap(s -> s.getOperations().stream())
                .filter(o -> o.getOperationType() != OperationType.STATIC)
                .collect(Collectors.toList());

            // Check if any operations with the same name have incompatible parameters using Stream
            boolean hasIncompatibleParams = nonStaticOperations
                .stream()
                .anyMatch(op ->
                    nonStaticOperations
                        .stream()
                        .anyMatch(
                            other ->
                                op != other &&
                                op.getName() != null &&
                                op
                                    .getName()
                                    .equalsIgnoreCase(other.getName()) &&
                                !EsmUtils.parametersAreCompatible(op, other)
                        )
                );

            if (hasIncompatibleParams) {
                return ValidationResult.fail(
                    "Inherited operations of " +
                        self.getName() +
                        " must have the same parameters."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "InheritedStaticAndNonStaticOperationNamesAreUnique",
        message = "Transfer object type is inheriting static and non static operations of the same name"
    )
    public ValidationRule inheritedStaticAndNonStaticOperationNamesAreUnique() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            Set<String> staticOpNames =
                EsmUtils.getInheritedStaticOperationNames(self);
            Set<String> nonStaticOpNames =
                EsmUtils.getInheritedNonStaticOperationNames(self);

            boolean hasConflict = staticOpNames
                .stream()
                .anyMatch(name ->
                    nonStaticOpNames
                        .stream()
                        .anyMatch(other -> name.equalsIgnoreCase(other))
                );

            if (hasConflict) {
                return ValidationResult.fail(
                    self.getName() +
                        " is inheriting static and non static operations of the same name."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Multiple Inheritance Override Requirements ====================

    public boolean guardNeedToOverrideMultipleNonStaticOperationImplementations(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;

        if (!ctx.satisfies(element, "InheritanceIsNotRecursive")) {
            return false;
        }

        // Check that all super types satisfy this constraint
        return EsmUtils.getAllSuperTypes(self)
            .stream()
            .filter(s -> s != self)
            .allMatch(s ->
                ctx.satisfies(
                    s,
                    "NeedToOverrideMultipleNonStaticOperationImplementations"
                )
            );
    }

    @Constraint(
        name = "NeedToOverrideMultipleNonStaticOperationImplementations",
        message = "Operations must be implemented, because more than one implementations of the same operations are inherited"
    )
    @Guard(
        method = "guardNeedToOverrideMultipleNonStaticOperationImplementations"
    )
    public ValidationRule needToOverrideMultipleNonStaticOperationImplementations() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            List<String> multipleInherited =
                EsmUtils.getAllMultipleInheritedOperationsWithoutImplementation(
                    self
                );

            if (!multipleInherited.isEmpty()) {
                return ValidationResult.fail(
                    "Operations in " +
                        self.getName() +
                        " must be implemented, because more than one implementations of the same operations are inherited: " +
                        String.join(", ", multipleInherited)
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardNeedToOverrideMultipleStaticOperationImplementations(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;

        if (!ctx.satisfies(element, "InheritanceIsNotRecursive")) {
            return false;
        }

        // Check that all super types satisfy this constraint
        return EsmUtils.getAllSuperTypes(self)
            .stream()
            .filter(s -> s != self)
            .allMatch(s ->
                ctx.satisfies(
                    s,
                    "NeedToOverrideMultipleStaticOperationImplementations"
                )
            );
    }

    @Constraint(
        name = "NeedToOverrideMultipleStaticOperationImplementations",
        message = "Static operations must be implemented, because more than one implementations of the same operations are inherited"
    )
    @Guard(method = "guardNeedToOverrideMultipleStaticOperationImplementations")
    public ValidationRule needToOverrideMultipleStaticOperationImplementations() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            // Get all static operation names from super types
            Set<String> staticOpNames = EsmUtils.getAllSuperTypes(self)
                .stream()
                .filter(TransferObjectType.class::isInstance)
                .map(TransferObjectType.class::cast)
                .flatMap(s -> s.getOperations().stream())
                .filter(o -> o.getOperationType() == OperationType.STATIC)
                .map(o -> o.getName().toLowerCase())
                .collect(Collectors.toSet());

            // Check if any operation name needs to be overridden but isn't using Stream
            boolean needsOverride = staticOpNames
                .stream()
                .anyMatch(opName -> {
                    List<Operation> inheritedOps =
                        EsmUtils.getInheritedStaticOperationsByName(
                            self,
                            opName
                        );

                    if (inheritedOps.size() > 1) {
                        // Check if self has an override
                        boolean hasOverride = self
                            .getOperations()
                            .stream()
                            .anyMatch(
                                o ->
                                    o.getName() != null &&
                                    o.getName().equalsIgnoreCase(opName) &&
                                    o.getOperationType() == OperationType.STATIC
                            );
                        return !hasOverride;
                    }
                    return false;
                });

            if (needsOverride) {
                return ValidationResult.fail(
                    "Static operations in " +
                        self.getName() +
                        " must be implemented, because more than one implementations of the same operations are inherited"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Required Feature Binding ====================

    public boolean guardAllRequiredFeaturesHaveBindingIfCreatable(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;

        if (self instanceof EntityType) {
            return false;
        }

        // Check if used by create operation
        boolean usedByCreateRelation = getAllOneWayRelationMembers(ctx)
            .stream()
            .anyMatch(r -> r.isCreateAllowed() && r.getTarget() == self);

        boolean usedByCreateAccess = getAllAccesses(ctx)
            .stream()
            .anyMatch(a -> a.isCreateAllowed() && a.getTarget() == self);

        boolean usedByCreate = usedByCreateRelation || usedByCreateAccess;

        if (!usedByCreate) {
            return false;
        }

        // Check that all mapped relations have bindings
        boolean allMappedRelationsHaveBinding = EsmUtils.getAllRelationFeatures(
            self
        )
            .stream()
            .filter(r -> r.getMemberType() == MemberType.MAPPED)
            .allMatch(r -> ctx.satisfies(r, "BindingIsSetIfMapped"));

        // Check that all mapped data members have bindings
        boolean allMappedDataMembersHaveBinding = EsmUtils.getAllDataMembers(
            self
        )
            .stream()
            .filter(d -> d.getMemberType() == MemberType.MAPPED)
            .allMatch(d -> ctx.satisfies(d, "BindingIsDefinedIfMapped"));

        return allMappedRelationsHaveBinding && allMappedDataMembersHaveBinding;
    }

    @Constraint(
        name = "AllRequiredFeaturesHaveBindingIfCreatable",
        message = "Transfer object type is used by create operation and excludes required features"
    )
    @Guard(method = "guardAllRequiredFeaturesHaveBindingIfCreatable")
    public ValidationRule allRequiredFeaturesHaveBindingIfCreatable() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            Set<String> unboundRequired =
                EsmUtils.getUnboundRequiredFeaturesOfMappingTarget(self);

            if (!unboundRequired.isEmpty()) {
                return ValidationResult.fail(
                    self.getName() +
                        " is used by create operation and excludes required features: " +
                        String.join(", ", unboundRequired)
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== UI Type Validations ====================

    public boolean guardViewIsDefinedIfOutputType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return EsmUtils.isUiOutputType(self);
    }

    @Constraint(
        name = "ViewIsDefinedIfOutputType",
        message = "View must be defined, because it's used as an output type"
    )
    @Guard(method = "guardViewIsDefinedIfOutputType")
    public ValidationRule viewIsDefinedIfOutputType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (self.getView() == null) {
                return ValidationResult.fail(
                    "View of: " +
                        self.getName() +
                        " must be defined, because it's used as an output type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardTableIsDefinedIfOutputType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return EsmUtils.isUiOutputType(self);
    }

    @Constraint(
        name = "TableIsDefinedIfOutputType",
        message = "Table must be defined, because it's used as an output type"
    )
    @Guard(method = "guardTableIsDefinedIfOutputType")
    public ValidationRule tableIsDefinedIfOutputType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (self.getTable() == null) {
                return ValidationResult.fail(
                    "Table of: " +
                        self.getName() +
                        " must be defined, because it's used as an output type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardTableIsDefinedIfInputType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return EsmUtils.isUiInputType(self);
    }

    @Constraint(
        name = "TableIsDefinedIfInputType",
        message = "Table must be defined, because it's used as an input type"
    )
    @Guard(method = "guardTableIsDefinedIfInputType")
    public ValidationRule tableIsDefinedIfInputType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (self.getTable() == null) {
                return ValidationResult.fail(
                    "Table of: " +
                        self.getName() +
                        " must be defined, because it's used as an input type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardFormIsDefinedIfInputType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return EsmUtils.isUiInputType(self);
    }

    @Constraint(
        name = "FormIsDefinedIfInputType",
        message = "Form must be defined, because it's used as an input type"
    )
    @Guard(method = "guardFormIsDefinedIfInputType")
    public ValidationRule formIsDefinedIfInputType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (self.getForm() == null) {
                return ValidationResult.fail(
                    "Form of: " +
                        self.getName() +
                        " must be defined, because it's used as an input type."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Abstract Type Validations ====================

    public boolean guardAbstractTypeHasNonAbstractSubType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return self.isAbstract();
    }

    @Critique(
        name = "AbstractTypeHasNonAbstractSubType",
        message = "Abstract type should have a non abstract sub type"
    )
    @Guard(method = "guardAbstractTypeHasNonAbstractSubType")
    public ValidationRule abstractTypeHasNonAbstractSubType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            boolean hasNonAbstractSubType = self
                .getSubClasses()
                .stream()
                .anyMatch(c -> !c.isAbstract());

            if (!hasNonAbstractSubType) {
                return ValidationResult.fail(
                    "Abstract type: " +
                        self.getName() +
                        " should have a non abstract sub type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardRequiredAbstractTypeHasNonAbstractSubType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return self.isAbstract() && EsmUtils.isTargetOfRequiredRelation(self);
    }

    @Constraint(
        name = "RequiredAbstractTypeHasNonAbstractSubType",
        message = "Required abstract type must have a non abstract sub type"
    )
    @Guard(method = "guardRequiredAbstractTypeHasNonAbstractSubType")
    public ValidationRule requiredAbstractTypeHasNonAbstractSubType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            boolean hasNonAbstractSubType = self
                .getSubClasses()
                .stream()
                .anyMatch(c -> !c.isAbstract());

            if (!hasNonAbstractSubType) {
                return ValidationResult.fail(
                    "Required abstract type: " +
                        self.getName() +
                        " must have a non abstract sub type."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Query Parameter Type Validation ====================

    public boolean guardQueryParameterTypeShouldBeFlat(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;

        // Check if this transfer object type is used as input for any query feature
        boolean usedByDataMember = getAllDataMembers(ctx)
            .stream()
            .anyMatch(d -> d.getInput() == self);

        boolean usedByRelation = getAllOneWayRelationMembers(ctx)
            .stream()
            .anyMatch(r -> r.getInput() == self);

        boolean usedByAccess = getAllAccesses(ctx)
            .stream()
            .anyMatch(a -> a.getInput() == self);

        boolean usedByStaticNavigation = getAllStaticNavigations(ctx)
            .stream()
            .anyMatch(n -> n.getInput() == self);

        boolean usedByStaticData = getAllStaticData(ctx)
            .stream()
            .anyMatch(d -> d.getInput() == self);

        return (
            usedByDataMember ||
            usedByRelation ||
            usedByAccess ||
            usedByStaticNavigation ||
            usedByStaticData
        );
    }

    @Critique(
        name = "QueryParameterTypeShouldBeFlat",
        message = "Transfer object type should have no relations"
    )
    @Guard(method = "guardQueryParameterTypeShouldBeFlat")
    public ValidationRule queryParameterTypeShouldBeFlat() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (!self.getRelations().isEmpty()) {
                return ValidationResult.fail(
                    "Transfer object type: " +
                        self.getName() +
                        " should have no relations."
                );
            }

            return ValidationResult.pass();
        };
    }
}
